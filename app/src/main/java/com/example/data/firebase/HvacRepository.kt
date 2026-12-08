package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.AmcPlan
import com.example.data.model.BookingStatus
import com.example.data.model.CompanySettings
import com.example.data.model.DefaultCatalogSeed
import com.example.data.model.HvacService
import com.example.data.model.ServiceBooking
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale

private const val PRIMARY_ADMIN_EMAIL = "shaikhabuhafs1@gmail.com"

class HvacRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun isPrimaryAdminSession(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(PRIMARY_ADMIN_EMAIL, ignoreCase = true)
    }

    fun observeIsAdmin(userId: String, userEmail: String?, isEmailVerified: Boolean): Flow<Boolean> {
        if (userId.isBlank()) return flowOf(false)
        if (isEmailVerified && userEmail.equals(PRIMARY_ADMIN_EMAIL, ignoreCase = true)) {
            return flowOf(true)
        }
        val path = "admins/$userId"
        return db.collection("admins").document(userId)
            .snapshots()
            .map { snapshot -> snapshot.exists() }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    emit(false)
                } else {
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    emit(false)
                }
            }
    }

    fun observeServices(): Flow<List<HvacService>> = flow {
        val uid = requireUserId()
        val path = "services"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        HvacService::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.displayOrder }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAmcPlans(): Flow<List<AmcPlan>> = flow {
        val uid = requireUserId()
        val path = "amc_plans"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AmcPlan::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.displayOrder }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCompanySettings(): Flow<CompanySettings> = flow {
        val uid = requireUserId()
        val path = "company_settings/main"
        emitAll(
            db.collection("company_settings").document("main")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            CompanySettings::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: DefaultCatalogSeed.defaultCompanySettings
                    } else {
                        DefaultCatalogSeed.defaultCompanySettings
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeCustomerBookings(userId: String): Flow<List<ServiceBooking>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user query." }
        val path = "bookings"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ServiceBooking::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllBookingsForAdmin(): Flow<List<ServiceBooking>> = flow {
        val uid = requireUserId()
        val path = "bookings"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ServiceBooking::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeBookingByCode(
        bookingCode: String,
        userId: String,
        isAdmin: Boolean
    ): Flow<ServiceBooking?> {
        val normalized = bookingCode.trim().uppercase(Locale.US)
        if (normalized.length < 5) return flowOf(null)
        return flow {
            val uid = requireUserId()
            val path = "bookings"
            val query = if (isAdmin) {
                db.collection(path).whereEqualTo("bookingCode", normalized).limit(1)
            } else {
                db.collection(path).whereEqualTo("userId", uid)
            }
            emitAll(
                query.snapshots()
                    .map { snapshot ->
                        val items = snapshot.toObjects(
                            ServiceBooking::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                        items.firstOrNull { it.bookingCode.equals(normalized, ignoreCase = true) }
                    }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val toLog = firestoreError ?: (error as? Exception)
                        if (toLog != null && auth.currentUser?.uid == uid) {
                            handleFirestoreError(toLog, OperationType.LIST, path)
                        }
                        throw error
                    }
            )
        }
    }

    suspend fun seedInitialCatalogIfAdmin(): Result<Unit> {
        var path = "services"
        return try {
            val uid = requireUserId()
            if (!isPrimaryAdminSession()) {
                val adminDoc = db.collection("admins").document(uid).get().await()
                if (!adminDoc.exists()) return Result.success(Unit)
            }
            val existingServices = db.collection("services").limit(1).get().await()
            if (existingServices.isEmpty) {
                val batch = db.batch()
                DefaultCatalogSeed.defaultServices.forEach { service ->
                    val ref = db.collection("services").document(service.id)
                    batch.set(ref, service.toCreateMap())
                }
                batch.commit().await()
            }
            path = "amc_plans"
            val existingAmc = db.collection("amc_plans").limit(1).get().await()
            if (existingAmc.isEmpty) {
                val batch = db.batch()
                DefaultCatalogSeed.defaultAmcPlans.forEach { plan ->
                    val ref = db.collection("amc_plans").document(plan.id)
                    batch.set(ref, plan.toCreateMap())
                }
                batch.commit().await()
            }
            path = "company_settings/main"
            val settingsRef = db.collection("company_settings").document("main")
            if (!settingsRef.get().await().exists()) {
                settingsRef.set(DefaultCatalogSeed.defaultCompanySettings.toMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createBooking(booking: ServiceBooking): Result<ServiceBooking> {
        var docPath = "bookings"
        return try {
            val uid = requireUserId()
            require(booking.customerName.trim().length >= 2) { "Customer name must be at least 2 characters." }
            require(booking.customerPhone.trim().length >= 8) { "Valid phone number is required." }
            require(booking.customerEmail.trim().contains("@") && booking.customerEmail.trim().length >= 5) {
                "Valid email address is required."
            }
            require(booking.serviceAddress.trim().length >= 5) { "Full Pune service address is required." }
            require(booking.quantity in 1..50) { "Quantity must be between 1 and 50." }

            val docRef = db.collection("bookings").document()
            docPath = docRef.path
            val prepared = booking.copy(
                userId = uid,
                status = BookingStatus.PENDING.value,
                technicianName = "",
                technicianPhone = "",
                adminNotes = "",
                statusHistory = listOf("Pending • Ticket Created (${booking.preferredDate})")
            )
            docRef.set(prepared.toCreateMap()).await()
            Result.success(prepared.copy(id = docRef.id))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun cancelCustomerBooking(booking: ServiceBooking): Result<Unit> {
        val docPath = "bookings/${booking.id}"
        return try {
            val uid = requireUserId()
            require(booking.id.isNotBlank()) { "Booking ID is missing." }
            check(booking.userId == uid) { "Cannot cancel another customer's booking." }
            check(booking.parsedStatus != BookingStatus.COMPLETED && booking.parsedStatus != BookingStatus.CANCELLED) {
                "Completed or already cancelled bookings cannot be changed."
            }
            val updatedHistory = (booking.statusHistory + "Cancelled • By Customer").takeLast(20)
            db.collection("bookings").document(booking.id).update(
                mapOf(
                    "status" to BookingStatus.CANCELLED.value,
                    "statusHistory" to updatedHistory,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateBookingAsAdmin(
        booking: ServiceBooking,
        newStatus: BookingStatus,
        technicianName: String,
        technicianPhone: String,
        adminNotes: String,
        adjustedTotalPriceInr: Int? = null
    ): Result<Unit> {
        val docPath = "bookings/${booking.id}"
        return try {
            requireUserId()
            require(booking.id.isNotBlank()) { "Booking ID is missing." }
            val cleanTechName = technicianName.trim().take(80)
            val cleanTechPhone = technicianPhone.trim().take(20)
            val cleanNotes = adminNotes.trim().take(1000)

            val historyEntry = buildString {
                append(newStatus.value)
                if (cleanTechName.isNotBlank() && newStatus == BookingStatus.TECHNICIAN_ASSIGNED) {
                    append(" • ").append(cleanTechName)
                }
            }
            val updatedHistory = if (booking.statusHistory.lastOrNull() == historyEntry) {
                booking.statusHistory
            } else {
                (booking.statusHistory + historyEntry).takeLast(20)
            }

            val payload = mutableMapOf<String, Any>(
                "status" to newStatus.value,
                "technicianName" to cleanTechName,
                "technicianPhone" to cleanTechPhone,
                "adminNotes" to cleanNotes,
                "statusHistory" to updatedHistory,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (adjustedTotalPriceInr != null && adjustedTotalPriceInr >= 0) {
                payload["totalPriceInr"] = adjustedTotalPriceInr.coerceIn(0, 2000000)
            }
            db.collection("bookings").document(booking.id).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveService(service: HvacService): Result<Unit> {
        var docPath = "services"
        return try {
            requireUserId()
            require(service.title.trim().length >= 3) { "Service title must be at least 3 characters." }
            require(service.description.trim().length >= 5) { "Service description must be at least 5 characters." }
            val docRef = if (service.id.isNotBlank()) {
                db.collection("services").document(service.id)
            } else {
                db.collection("services").document()
            }
            docPath = docRef.path
            val isUpdate = service.id.isNotBlank() && docRef.get().await().exists()
            if (isUpdate) {
                docRef.update(service.toUpdateMap()).await()
            } else {
                docRef.set(service.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleServiceActive(service: HvacService): Result<Unit> {
        val docPath = "services/${service.id}"
        return try {
            requireUserId()
            require(service.id.isNotBlank()) { "Service ID missing." }
            db.collection("services").document(service.id).update(
                mapOf(
                    "active" to !service.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteService(serviceId: String): Result<Unit> {
        val docPath = "services/$serviceId"
        return try {
            requireUserId()
            require(serviceId.isNotBlank()) { "Service ID missing." }
            db.collection("services").document(serviceId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveAmcPlan(plan: AmcPlan): Result<Unit> {
        var docPath = "amc_plans"
        return try {
            requireUserId()
            require(plan.name.trim().length >= 3) { "AMC plan name must be at least 3 characters." }
            val docRef = if (plan.id.isNotBlank()) {
                db.collection("amc_plans").document(plan.id)
            } else {
                db.collection("amc_plans").document()
            }
            docPath = docRef.path
            val isUpdate = plan.id.isNotBlank() && docRef.get().await().exists()
            if (isUpdate) {
                docRef.update(plan.toUpdateMap()).await()
            } else {
                docRef.set(plan.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAmcPlan(planId: String): Result<Unit> {
        val docPath = "amc_plans/$planId"
        return try {
            requireUserId()
            require(planId.isNotBlank()) { "AMC plan ID missing." }
            db.collection("amc_plans").document(planId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveCompanySettings(settings: CompanySettings): Result<Unit> {
        val docPath = "company_settings/main"
        return try {
            requireUserId()
            require(settings.companyName.trim().length >= 2) { "Company name is required." }
            require(settings.email.trim().length >= 5) { "Business email is required." }
            db.collection("company_settings").document("main").set(settings.toMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
