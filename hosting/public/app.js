// AK Airconditioning Cross-Platform Web App + PWA + Direct APK Distribution
// Uses Firebase Web SDK v10 (modular CDN ESM) — no private credentials exposed.

const FIREBASE_SDK_VERSION = "10.14.1";
const ADMIN_EMAIL = "shaikhabuhafs1@gmail.com";
const PROGRESS_STEPS = [
  "Pending",
  "Confirmed",
  "Technician Assigned",
  "In Progress",
  "Completed"
];

const I18N = {
  en: {
    heroBadge: "Pune's Trusted HVAC • Web, Android APK & iPhone PWA",
    heroTitle: "Precision Cooling.<br/>On Android, iPhone & Web.",
    heroSubtitle:
      "Access AK Airconditioning instantly without app store delays. Download the direct Android APK or add our Progressive Web App to your iPhone Home Screen to book certified technicians and track tickets live.",
    downloadAndroid: "Download for Android",
    installIphone: "Install on iPhone",
    googleSignIn: "Sign in with Google",
    ourServicesTitle: "HVAC Services & AMC Plans",
    amcTitle: "Annual Maintenance Contracts (AMC)"
  },
  hi: {
    heroBadge: "पुणे की विश्वसनीय HVAC सेवा • वेब, Android APK व iPhone PWA",
    heroTitle: "तेज़ कूलिंग।<br/>Android, iPhone और वेब पर।",
    heroSubtitle:
      "बिना ऐप स्टोर इंतज़ार के AK Airconditioning तुरंत खोलें। Android APK डाउनलोड करें या iPhone Safari में Home Screen पर जोड़ें और लाइव बुकिंग ट्रैक करें।",
    downloadAndroid: "Android APK डाउनलोड",
    installIphone: "iPhone पर इंस्टॉल करें",
    googleSignIn: "Google से साइन इन करें",
    ourServicesTitle: "हमारी HVAC सेवाएं व AMC प्लान",
    amcTitle: "वार्षिक रखरखाव पैकेज (AMC)"
  }
};

const state = {
  lang: "en",
  category: "All",
  services: [...window.AK_DEFAULT_CATALOG.services],
  amcPlans: [...window.AK_DEFAULT_CATALOG.amcPlans],
  settings: { ...window.AK_DEFAULT_CATALOG.companySettings },
  user: null,
  isAdmin: false,
  releaseInfo: null,
  firebaseReady: false,
  auth: null,
  db: null,
  fsModules: null,
  authModules: null,
  unsubs: [],
  trackUnsub: null
};

const $ = (id) => document.getElementById(id);

function escapeHtml(value) {
  return String(value ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

function formatInr(amount) {
  return "₹" + Number(amount || 0).toLocaleString("en-IN");
}

function showToast(msg) {
  const el = $("toast");
  if (!el) return;
  el.textContent = msg;
  el.classList.add("show");
  clearTimeout(showToast._timer);
  showToast._timer = setTimeout(() => el.classList.remove("show"), 3200);
}

function openModal(id) {
  const modal = $(id);
  if (modal) modal.classList.add("open");
}

function closeModal(id) {
  const modal = $(id);
  if (modal) modal.classList.remove("open");
}

function statusClass(status) {
  return "tag-status tag-" + String(status || "Pending").toLowerCase().replace(/\s+/g, "-");
}

function computePrice(service, qty) {
  const safeQty = Math.max(1, Math.min(50, Number(qty) || 1));
  const baseTotal = Math.max(0, Number(service?.basePriceInr || 0)) * safeQty;
  const visiting = Math.max(0, Number(service?.visitingChargeInr || 0));
  const promoPct = Math.min(
    90,
    Math.max(Number(service?.discountPercent || 0), Number(state.settings?.promoDiscountPercent || 0))
  );
  const discount = Math.floor((baseTotal * promoPct) / 100);
  const taxable = Math.max(0, baseTotal + visiting - discount);
  const gstPct = state.settings?.gstEnabled
    ? Math.min(28, Number(service?.gstPercent || state.settings?.defaultGstPercent || 18))
    : 0;
  const gst = Math.floor((taxable * gstPct) / 100);
  return { baseTotal, visiting, discount, gst, total: taxable + gst };
}

function isConfigPlaceholder() {
  const cfg = window.AK_FIREBASE_CONFIG || {};
  return (
    !cfg.apiKey ||
    !cfg.appId ||
    cfg.apiKey.startsWith("REPLACE_") ||
    cfg.appId.startsWith("REPLACE_")
  );
}

function detectIosAndStandalone() {
  const ua = navigator.userAgent || "";
  const isIos = /iPad|iPhone|iPod/.test(ua) || (navigator.platform === "MacIntel" && navigator.maxTouchPoints > 1);
  const isSafari = /Safari/.test(ua) && !/CriOS|FxiOS|OPiOS|EdgiOS/.test(ua);
  const isStandalone =
    window.matchMedia("(display-mode: standalone)").matches || window.navigator.standalone === true;
  return { isIos, isSafari, isStandalone };
}

// Navigation
function switchView(route) {
  const validRoutes = ["home", "services", "book", "track", "admin"];
  const target = validRoutes.includes(route) ? route : "home";
  if (target === "admin" && !state.isAdmin) {
    showToast("Admin access requires an authorized Google account.");
    return;
  }

  document.querySelectorAll(".view-panel").forEach((el) => {
    el.classList.toggle("active", el.id === `view-${target}`);
  });
  document.querySelectorAll("[data-nav]").forEach((btn) => {
    if (btn.tagName === "BUTTON") {
      btn.classList.toggle("active", btn.dataset.nav === target);
    }
  });
  window.location.hash = target;
  window.scrollTo({ top: 0, behavior: "smooth" });
}

// Language toggle
function applyLanguage() {
  const dict = I18N[state.lang] || I18N.en;
  document.querySelectorAll("[data-i18n]").forEach((el) => {
    const key = el.getAttribute("data-i18n");
    if (dict[key]) el.innerHTML = dict[key];
  });
  const toggleBtn = $("lang-toggle-btn");
  if (toggleBtn) toggleBtn.textContent = state.lang === "en" ? "हिंदी" : "EN";
  renderServices();
  renderAmcPlans();
  populateServiceSelect();
}

// Release Info Loader
async function loadReleaseInfo() {
  try {
    const res = await fetch("/downloads/release-info.json", { cache: "no-store" });
    if (!res.ok) throw new Error("Release metadata unavailable");
    const info = await res.json();
    state.releaseInfo = info;

    $("meta-version").textContent = `v${info.versionName} (Build ${info.versionCode})`;
    $("meta-size").textContent = info.apkAvailable ? info.fileSizeDisplay : "Build pending";
    $("meta-date").textContent = info.releaseDate || "—";
    $("meta-compat").textContent = `${info.minAndroidVersion || "Android 7.0+"} / iOS Safari`;

    const notesEl = $("release-notes-list");
    if (notesEl && Array.isArray(info.releaseNotes)) {
      notesEl.innerHTML = info.releaseNotes.map((n) => `<li>${escapeHtml(n)}</li>`).join("");
    }

    const modalStatus = $("apk-modal-status");
    const downloadLink = $("apk-modal-download-link");
    const shaRow = $("apk-sha-row");

    if (info.apkAvailable) {
      modalStatus.innerHTML = `<div class="alert alert-success"><strong>Signed Release Ready:</strong> v${escapeHtml(info.versionName)} • ${escapeHtml(info.fileSizeDisplay)} • Released ${escapeHtml(info.releaseDate)}</div>`;
      downloadLink.href = info.apkUrl;
      downloadLink.classList.remove("hidden");
      if (info.sha256) {
        shaRow.textContent = `SHA-256: ${info.sha256}`;
        shaRow.classList.remove("hidden");
      }
    } else {
      modalStatus.innerHTML = `<div class="alert alert-warn"><strong>Signed Release Pending:</strong> Run <span class="mono">./scripts/publish-release.sh --deploy</span> with your private upload keystore to attach the signed release APK at <span class="mono">/downloads/ak-airconditioning-release.apk</span>.</div>`;
      downloadLink.classList.add("hidden");
      shaRow.classList.add("hidden");
    }
  } catch (err) {
    console.warn("Could not load release info:", err);
  }
}

function handleApkDownload() {
  openModal("apk-modal");
  if (state.releaseInfo && state.releaseInfo.apkAvailable) {
    const a = document.createElement("a");
    a.href = state.releaseInfo.apkUrl;
    a.download = "AK-Airconditioning-release.apk";
    document.body.appendChild(a);
    a.click();
    a.remove();
    showToast("APK download started. Follow the installation guide below.");
  }
}

function handleIosInstall() {
  const { isIos, isSafari, isStandalone } = detectIosAndStandalone();
  const note = $("ios-context-note");
  if (isStandalone) {
    note.className = "alert alert-success";
    note.textContent = "AK Airconditioning is already running as an installed standalone app on your device!";
  } else if (isIos && !isSafari) {
    note.className = "alert alert-warn";
    note.textContent = "You are on iPhone/iPad but not Safari. Copy this URL and open it in Safari to use 'Add to Home Screen'.";
  } else {
    note.className = "alert alert-info";
    note.textContent = "Install AK Airconditioning directly on your iPhone Home Screen — full screen, fast, and no App Store required.";
  }
  openModal("ios-modal");
}

// Catalog Rendering
function renderCategoryChips() {
  const row = $("category-chips");
  if (!row) return;
  const cats = window.AK_DEFAULT_CATALOG.categories;
  row.innerHTML = cats
    .map(
      (cat) =>
        `<button type="button" class="chip ${state.category === cat ? "active" : ""}" data-cat="${escapeHtml(cat)}">${escapeHtml(cat)}</button>`
    )
    .join("");
  row.querySelectorAll("[data-cat]").forEach((btn) => {
    btn.addEventListener("click", () => {
      state.category = btn.dataset.cat;
      renderCategoryChips();
      renderServices();
    });
  });
}

function renderServices() {
  const grid = $("services-grid");
  if (!grid) return;
  const activeServices = state.services
    .filter((s) => s.active !== false)
    .filter((s) => state.category === "All" || s.category === state.category)
    .sort((a, b) => (a.displayOrder || 0) - (b.displayOrder || 0));

  grid.innerHTML = activeServices
    .map((svc) => {
      const title = state.lang === "hi" && svc.titleHi ? svc.titleHi : svc.title;
      const desc = state.lang === "hi" && svc.descriptionHi ? svc.descriptionHi : svc.description;
      const discount = Math.max(Number(svc.discountPercent || 0), Number(state.settings?.promoDiscountPercent || 0));
      const est = computePrice(svc, 1);
      return `
        <article class="card">
          <div class="service-meta">
            <span class="tag">${escapeHtml(svc.category)}</span>
            ${discount > 0 ? `<span class="tag tag-discount">${discount}% OFF</span>` : ""}
          </div>
          <h3 style="font-size: 1.12rem; color: var(--navy-primary); margin-bottom: 6px;">${escapeHtml(title)}</h3>
          <p style="font-size: 0.88rem; color: var(--text-muted); margin: 0;">${escapeHtml(desc)}</p>
          <div class="price-row">
            <div>
              <span style="display: block; font-size: 0.72rem; color: var(--text-muted);">${svc.commercialQuote ? "Site Survey / Est." : "Starting at"}</span>
              <span class="price-value">${formatInr(svc.basePriceInr)}</span>
              <span style="display: block; font-size: 0.72rem; color: var(--text-muted);">Est. incl. GST: ${formatInr(est.total)}</span>
            </div>
            <button type="button" class="btn btn-sm btn-navy" data-book-service="${escapeHtml(svc.id)}">${state.lang === "hi" ? "बुक करें" : "Book"}</button>
          </div>
        </article>`;
    })
    .join("");

  grid.querySelectorAll("[data-book-service]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const sel = $("book-service");
      if (sel) sel.value = btn.dataset.bookService;
      updateEstimate();
      switchView("book");
    });
  });
}

function renderAmcPlans() {
  const grid = $("amc-grid");
  if (!grid) return;
  const activePlans = state.amcPlans
    .filter((p) => p.active !== false)
    .sort((a, b) => (a.displayOrder || 0) - (b.displayOrder || 0));

  grid.innerHTML = activePlans
    .map((plan) => {
      const name = state.lang === "hi" && plan.nameHi ? plan.nameHi : plan.name;
      const benefits = Array.isArray(plan.benefits) ? plan.benefits : [];
      return `
        <article class="card card-navy">
          <div style="display: flex; justify-content: space-between; gap: 10px; align-items: flex-start; margin-bottom: 10px;">
            <div>
              <h3 style="font-size: 1.15rem;">${escapeHtml(name)}</h3>
              <span style="font-size: 0.8rem; color: var(--sky-bright);">${Number(plan.durationMonths || 12)} Months • ${Number(plan.servicesIncluded || 2)} Visits</span>
            </div>
            <span class="mono" style="font-size: 1.35rem; font-weight: 700;">${formatInr(plan.priceInr)}</span>
          </div>
          <ul style="margin: 0 0 16px; padding-left: 18px; font-size: 0.86rem; color: rgba(255,255,255,0.9); display: grid; gap: 6px;">
            ${benefits.map((b) => `<li>${escapeHtml(b)}</li>`).join("")}
          </ul>
          <button type="button" class="btn btn-sky-bright" style="width: 100%;" data-book-amc="${escapeHtml(plan.id)}">Request AMC Plan</button>
        </article>`;
    })
    .join("");

  grid.querySelectorAll("[data-book-amc]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const plan = state.amcPlans.find((p) => p.id === btn.dataset.bookAmc);
      if (plan) {
        $("book-ac-type").value = "AMC Plan";
        const amcSvc = state.services.find((s) => s.category === "AMC") || state.services[0];
        if (amcSvc) $("book-service").value = amcSvc.id;
        $("book-problem").value = `AMC Request: ${plan.name} (${formatInr(plan.priceInr)})`;
        updateEstimate();
        switchView("book");
      }
    });
  });
}

function populateServiceSelect() {
  const sel = $("book-service");
  if (!sel) return;
  const current = sel.value;
  const active = state.services.filter((s) => s.active !== false);
  sel.innerHTML = active
    .map(
      (s) =>
        `<option value="${escapeHtml(s.id)}">${escapeHtml(state.lang === "hi" && s.titleHi ? s.titleHi : s.title)} — ${formatInr(s.basePriceInr)}</option>`
    )
    .join("");
  if (current && active.some((s) => s.id === current)) {
    sel.value = current;
  }
  updateEstimate();
}

function updateEstimate() {
  const svcId = $("book-service")?.value;
  const qty = Number($("book-qty")?.value || 1);
  const svc = state.services.find((s) => s.id === svcId) || state.services[0];
  if (!svc) return;
  const p = computePrice(svc, qty);
  $("est-base").textContent = formatInr(p.baseTotal);
  $("est-visit").textContent = formatInr(p.visiting);
  $("est-discount").textContent = `- ${formatInr(p.discount)}`;
  $("est-gst").textContent = formatInr(p.gst);
  $("est-total").textContent = formatInr(p.total);
}

// Render Booking Progress Visualizer
function renderBookingCard(bk, isAdminControls = false) {
  const currentStatus = bk.status || "Pending";
  const currentIndex = PROGRESS_STEPS.indexOf(currentStatus);

  const progressHtml =
    currentStatus === "Cancelled"
      ? `<div class="alert alert-error"><strong>Booking Cancelled</strong> — Contact us on WhatsApp or place a new booking anytime.</div>`
      : `<div class="progress-steps">
          ${PROGRESS_STEPS.map((step, i) => {
            const reached = i <= currentIndex;
            const done = step === "Completed" && reached;
            return `<div class="progress-step">
              <div class="step-dot ${done ? "done" : reached ? "reached" : ""}">${reached ? "✓" : i + 1}</div>
              <div>
                <div style="font-weight: ${i === currentIndex ? 700 : 500}; color: ${reached ? "var(--navy-primary)" : "var(--text-muted)"};">${escapeHtml(step)}</div>
              </div>
            </div>`;
          }).join("")}
        </div>`;

  const adminHtml = isAdminControls
    ? `<div style="display:flex; flex-wrap:wrap; gap:8px; margin-top:12px; padding-top:12px; border-top:1px solid var(--border);">
         <select data-admin-status="${escapeHtml(bk.id)}" style="min-height:40px; border-radius:10px; border:1px solid var(--border); padding:0 10px;">
           ${[...PROGRESS_STEPS, "Cancelled"]
             .map((st) => `<option value="${st}" ${st === currentStatus ? "selected" : ""}>${st}</option>`)
             .join("")}
         </select>
         <input data-admin-tech="${escapeHtml(bk.id)}" type="text" placeholder="Technician name" value="${escapeHtml(bk.technicianName || "")}" style="min-height:40px; border-radius:10px; border:1px solid var(--border); padding:0 10px;" />
         <button type="button" class="btn btn-sm btn-navy" data-admin-save="${escapeHtml(bk.id)}">Save Update</button>
       </div>`
    : "";

  return `
    <div class="card" style="margin-top: 12px;">
      <div style="display:flex; justify-content:space-between; align-items:flex-start; gap:10px; flex-wrap:wrap;">
        <div>
          <div style="font-size:0.72rem; color:var(--text-muted); text-transform:uppercase; font-weight:700;">Booking ID</div>
          <div class="mono" style="font-size:1.25rem; font-weight:700; color:var(--navy-primary);">${escapeHtml(bk.bookingCode)}</div>
        </div>
        <span class="tag ${statusClass(currentStatus)}">${escapeHtml(currentStatus)}</span>
      </div>
      ${progressHtml}
      <div style="margin-top:14px; font-size:0.88rem; color:var(--text-muted); display:grid; gap:4px;">
        <div><strong style="color:var(--navy-primary);">Service:</strong> ${escapeHtml(bk.serviceTitle)} (${escapeHtml(bk.acType)} × ${Number(bk.quantity || 1)})</div>
        <div><strong style="color:var(--navy-primary);">Slot:</strong> ${escapeHtml(bk.preferredDate)} • ${escapeHtml(bk.preferredTimeSlot)}</div>
        <div><strong style="color:var(--navy-primary);">Estimate:</strong> <span class="mono">${formatInr(bk.totalPriceInr)}</span></div>
        ${bk.technicianName ? `<div><strong style="color:var(--navy-primary);">Technician:</strong> ${escapeHtml(bk.technicianName)} ${escapeHtml(bk.technicianPhone || "")}</div>` : ""}
        <div><strong style="color:var(--navy-primary);">Address:</strong> ${escapeHtml(bk.serviceAddress)}</div>
      </div>
      ${adminHtml}
    </div>`;
}

// Auth UI sync
function updateAuthUi() {
  const user = state.user;
  $("header-signin-btn").classList.toggle("hidden", !!user);
  $("header-user-pill").classList.toggle("hidden", !user);
  $("book-auth-prompt").classList.toggle("hidden", !!user);
  $("nav-admin-btn").classList.toggle("hidden", !state.isAdmin);

  if (user) {
    $("header-user-name").textContent = user.displayName || user.email || "Signed In";
    const avatar = $("header-user-avatar");
    if (user.photoURL) {
      avatar.innerHTML = `<img src="${escapeHtml(user.photoURL)}" alt="" style="width:100%;height:100%;border-radius:50%;object-fit:cover;" />`;
    } else {
      avatar.textContent = (user.displayName || user.email || "U").charAt(0).toUpperCase();
    }
    if ($("book-name") && !$("book-name").value) $("book-name").value = user.displayName || "";
    if ($("book-email") && !$("book-email").value) $("book-email").value = user.email || "";
  }
}

function clearFirestoreListeners() {
  state.unsubs.forEach((u) => typeof u === "function" && u());
  state.unsubs = [];
  if (state.trackUnsub) {
    state.trackUnsub();
    state.trackUnsub = null;
  }
}

async function initFirebase() {
  if (isConfigPlaceholder()) {
    $("config-warning-banner").classList.remove("hidden");
    return;
  }
  try {
    const [appMod, authMod, fsMod] = await Promise.all([
      import(`https://www.gstatic.com/firebasejs/${FIREBASE_SDK_VERSION}/firebase-app.js`),
      import(`https://www.gstatic.com/firebasejs/${FIREBASE_SDK_VERSION}/firebase-auth.js`),
      import(`https://www.gstatic.com/firebasejs/${FIREBASE_SDK_VERSION}/firebase-firestore.js`)
    ]);

    const app = appMod.initializeApp(window.AK_FIREBASE_CONFIG);
    const auth = authMod.getAuth(app);
    await authMod.setPersistence(auth, authMod.browserLocalPersistence);
    const db = fsMod.getFirestore(app, window.AK_FIRESTORE_DATABASE_ID);

    state.auth = auth;
    state.db = db;
    state.authModules = authMod;
    state.fsModules = fsMod;
    state.firebaseReady = true;

    // Handle redirect sign-in on iPhone standalone PWAs
    authMod.getRedirectResult(auth).catch((err) => {
      if (err && err.code !== "auth/no-current-user") {
        console.warn("Redirect sign-in notice:", err);
      }
    });

    authMod.onAuthStateChanged(auth, async (user) => {
      clearFirestoreListeners();
      state.user = user;
      state.isAdmin = false;

      if (user) {
        state.isAdmin = Boolean(
          user.emailVerified && user.email && user.email.toLowerCase() === ADMIN_EMAIL.toLowerCase()
        );
        if (!state.isAdmin) {
          try {
            const adminSnap = await fsMod.getDoc(fsMod.doc(db, "admins", user.uid));
            if (adminSnap.exists()) state.isAdmin = true;
          } catch (_) {
            // non-admin read denial expected
          }
        }
        startFirestoreSync(user);
      } else {
        $("my-bookings-list").textContent = "Sign in with Google to see your saved bookings.";
        $("admin-content").innerHTML = `<p style="color:var(--text-muted);">Restricted area. Sign in with an authorized administrator Google account.</p>`;
      }
      updateAuthUi();
    });
  } catch (err) {
    console.error("Firebase initialization failed:", err);
    showToast("Could not initialize Firebase Web SDK. Check network or config.");
  }
}

function startFirestoreSync(user) {
  const { collection, doc, onSnapshot, query, where } = state.fsModules;

  // Services
  state.unsubs.push(
    onSnapshot(collection(state.db, "services"), (snap) => {
      if (!snap.empty) {
        state.services = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
        renderServices();
        populateServiceSelect();
      }
    })
  );

  // AMC plans
  state.unsubs.push(
    onSnapshot(collection(state.db, "amc_plans"), (snap) => {
      if (!snap.empty) {
        state.amcPlans = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
        renderAmcPlans();
      }
    })
  );

  // Company settings
  state.unsubs.push(
    onSnapshot(doc(state.db, "company_settings", "main"), (snap) => {
      if (snap.exists()) {
        state.settings = { ...state.settings, ...snap.data() };
        updateEstimate();
      }
    })
  );

  // Customer bookings
  const myQuery = query(collection(state.db, "bookings"), where("userId", "==", user.uid));
  state.unsubs.push(
    onSnapshot(myQuery, (snap) => {
      const container = $("my-bookings-list");
      if (snap.empty) {
        container.textContent = "You have no bookings yet. Book your first AC service above!";
        return;
      }
      const rows = snap.docs
        .map((d) => ({ id: d.id, ...d.data() }))
        .sort((a, b) => (b.createdAt?.seconds || 0) - (a.createdAt?.seconds || 0));
      container.innerHTML = rows.map((bk) => renderBookingCard(bk, false)).join("");
    })
  );

  // Admin Console
  if (state.isAdmin) {
    state.unsubs.push(
      onSnapshot(collection(state.db, "bookings"), (snap) => {
        const rows = snap.docs
          .map((d) => ({ id: d.id, ...d.data() }))
          .sort((a, b) => (b.createdAt?.seconds || 0) - (a.createdAt?.seconds || 0));
        renderAdminBookings(rows);
      })
    );
  }
}

function renderAdminBookings(rows) {
  const host = $("admin-content");
  if (!rows.length) {
    host.innerHTML = `<p style="color:var(--text-muted);">No customer bookings in Firestore yet.</p>`;
    return;
  }
  const totalRevenue = rows
    .filter((r) => r.status === "Completed")
    .reduce((sum, r) => sum + Number(r.totalPriceInr || 0), 0);
  const pendingCount = rows.filter((r) => r.status === "Pending").length;

  host.innerHTML = `
    <div class="grid-3" style="margin-bottom: 16px;">
      <div class="summary-box"><strong>Total Bookings</strong><div class="mono" style="font-size:1.5rem;">${rows.length}</div></div>
      <div class="summary-box"><strong>Pending</strong><div class="mono" style="font-size:1.5rem; color:var(--amber);">${pendingCount}</div></div>
      <div class="summary-box"><strong>Completed Revenue</strong><div class="mono" style="font-size:1.5rem; color:var(--emerald);">${formatInr(totalRevenue)}</div></div>
    </div>
    ${rows.map((r) => renderBookingCard(r, true)).join("")}
  `;

  host.querySelectorAll("[data-admin-save]").forEach((btn) => {
    btn.addEventListener("click", async () => {
      const id = btn.dataset.adminSave;
      const newStatus = host.querySelector(`[data-admin-status="${id}"]`).value;
      const techName = host.querySelector(`[data-admin-tech="${id}"]`).value.trim();
      const target = rows.find((r) => r.id === id);
      if (!target) return;
      try {
        const { doc, updateDoc, serverTimestamp } = state.fsModules;
        const history = Array.isArray(target.statusHistory) ? [...target.statusHistory] : [];
        history.push(`${newStatus} updated via Web Admin`);
        await updateDoc(doc(state.db, "bookings", id), {
          status: newStatus,
          technicianName: techName,
          statusHistory: history.slice(-20),
          updatedAt: serverTimestamp()
        });
        showToast(`Updated ${target.bookingCode} to ${newStatus}`);
      } catch (err) {
        showToast(err?.message || "Failed to update booking.");
      }
    });
  });
}

async function handleGoogleSignIn() {
  if (!state.firebaseReady) {
    showToast("Add your Firebase Web App config in firebase-web-config.js first.");
    return;
  }
  const { GoogleAuthProvider, signInWithPopup, signInWithRedirect } = state.authModules;
  const provider = new GoogleAuthProvider();
  provider.setCustomParameters({ prompt: "select_account" });
  const { isStandalone, isIos } = detectIosAndStandalone();

  try {
    if (isIos && isStandalone) {
      await signInWithRedirect(state.auth, provider);
    } else {
      await signInWithPopup(state.auth, provider);
      showToast("Signed in with Google!");
    }
  } catch (err) {
    if (err?.code === "auth/popup-blocked" || err?.code === "auth/operation-not-supported-in-this-environment") {
      await signInWithRedirect(state.auth, provider);
    } else if (err?.code === "auth/popup-closed-by-user") {
      showToast("Google Sign-In was cancelled.");
    } else {
      console.error("Google Sign-In failed:", err);
      showToast(err?.message || "Google Sign-In failed.");
    }
  }
}

async function handleSignOut() {
  if (!state.firebaseReady) return;
  await state.authModules.signOut(state.auth);
  showToast("Signed out securely.");
  if (window.location.hash === "#admin") switchView("home");
}

async function handleBookingSubmit(e) {
  e.preventDefault();
  const feedback = $("booking-feedback");
  feedback.innerHTML = "";

  const svc = state.services.find((s) => s.id === $("book-service").value) || state.services[0];
  const qty = Number($("book-qty").value || 1);
  const p = computePrice(svc, qty);
  const bookingCode = `AK-${Math.floor(100000 + Math.random() * 900000)}`;

  const payload = {
    bookingCode,
    serviceId: svc.id,
    serviceTitle: svc.title,
    acType: $("book-ac-type").value,
    quantity: qty,
    preferredDate: $("book-date").value,
    preferredTimeSlot: $("book-slot").value,
    customerName: $("book-name").value.trim(),
    customerPhone: $("book-phone").value.trim(),
    customerEmail: $("book-email").value.trim(),
    serviceAddress: $("book-address").value.trim(),
    problemDescription: $("book-problem").value.trim(),
    hasProblemPhoto: false,
    basePriceInr: p.baseTotal,
    visitingChargeInr: p.visiting,
    customChargeInr: 0,
    discountInr: p.discount,
    gstInr: p.gst,
    totalPriceInr: p.total,
    status: "Pending",
    technicianName: "",
    technicianPhone: "",
    adminNotes: "",
    emailDispatchStatus: "Email App Ready",
    statusHistory: [`Pending - Created via Web/PWA (${new Date().toISOString().slice(0, 10)})`]
  };

  if (!state.user || !state.firebaseReady) {
    const waText = encodeURIComponent(
      `Hi AK Airconditioning, I want to book ${payload.serviceTitle} (${payload.acType} x ${payload.quantity}) on ${payload.preferredDate} (${payload.preferredTimeSlot}). Name: ${payload.customerName}, Phone: ${payload.customerPhone}, Email: ${payload.customerEmail}, Address: ${payload.serviceAddress}. Est: ${formatInr(payload.totalPriceInr)}.`
    );
    feedback.innerHTML = `<div class="alert alert-info">Sign in with Google to save this booking directly in Firestore, or send it immediately via <a href="https://wa.me/917057055877?text=${waText}" target="_blank" rel="noopener"><strong>WhatsApp</strong></a>.</div>`;
    return;
  }

  try {
    const submitBtn = $("booking-submit-btn");
    submitBtn.disabled = true;
    const { doc, setDoc, serverTimestamp } = state.fsModules;
    await setDoc(doc(state.db, "bookings", bookingCode), {
      ...payload,
      userId: state.user.uid,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
    feedback.innerHTML = `<div class="alert alert-success"><strong>Booking Confirmed!</strong> Your Booking ID is <span class="mono"><strong>${escapeHtml(bookingCode)}</strong></span>. View live updates under <em>Track ID</em>.</div>`;
    $("track-code-input").value = bookingCode;
    showToast(`Booking ${bookingCode} created!`);
    $("booking-form").reset();
    $("book-date").value = getTomorrowDate();
    if (state.user) {
      $("book-name").value = state.user.displayName || "";
      $("book-email").value = state.user.email || "";
    }
    updateEstimate();
  } catch (err) {
    console.error("Booking error:", err);
    feedback.innerHTML = `<div class="alert alert-error">${escapeHtml(err?.message || "Could not create booking.")}</div>`;
  } finally {
    $("booking-submit-btn").disabled = false;
  }
}

function handleTrackSubmit(e) {
  e.preventDefault();
  const code = $("track-code-input").value.trim().toUpperCase();
  const out = $("track-result");
  if (!code) return;

  if (!state.user || !state.firebaseReady) {
    out.innerHTML = `<div class="alert alert-info">Please sign in with Google to fetch real-time status for <span class="mono">${escapeHtml(code)}</span> from Firestore.</div>`;
    return;
  }

  if (state.trackUnsub) state.trackUnsub();
  const { collection, query, where, onSnapshot } = state.fsModules;
  const q = state.isAdmin
    ? query(collection(state.db, "bookings"), where("bookingCode", "==", code))
    : query(collection(state.db, "bookings"), where("bookingCode", "==", code), where("userId", "==", state.user.uid));

  out.innerHTML = `<div class="alert alert-info">Fetching live status for <span class="mono">${escapeHtml(code)}</span>…</div>`;
  state.trackUnsub = onSnapshot(
    q,
    (snap) => {
      if (snap.empty) {
        out.innerHTML = `<div class="alert alert-warn">No booking found for <span class="mono">${escapeHtml(code)}</span> under your account.</div>`;
        return;
      }
      const docData = { id: snap.docs[0].id, ...snap.docs[0].data() };
      out.innerHTML = renderBookingCard(docData, false);
    },
    (err) => {
      out.innerHTML = `<div class="alert alert-error">${escapeHtml(err?.message || "Unable to fetch booking status.")}</div>`;
    }
  );
}

function getTomorrowDate() {
  const d = new Date(Date.now() + 86400000);
  return d.toISOString().slice(0, 10);
}

// Wire Event Listeners & Boot
function boot() {
  // Date default
  const dateInput = $("book-date");
  if (dateInput) {
    dateInput.min = new Date().toISOString().slice(0, 10);
    dateInput.value = getTomorrowDate();
  }

  // Navigation buttons
  document.querySelectorAll("[data-nav]").forEach((el) => {
    el.addEventListener("click", (ev) => {
      if (el.tagName === "A") ev.preventDefault();
      switchView(el.dataset.nav);
    });
  });

  // Modals
  document.querySelectorAll("[data-close-modal]").forEach((btn) => {
    btn.addEventListener("click", () => closeModal(btn.dataset.closeModal));
  });
  document.querySelectorAll(".modal-backdrop").forEach((backdrop) => {
    backdrop.addEventListener("click", (e) => {
      if (e.target === backdrop) backdrop.classList.remove("open");
    });
  });

  // Actions
  $("lang-toggle-btn").addEventListener("click", () => {
    state.lang = state.lang === "en" ? "hi" : "en";
    applyLanguage();
  });

  $("header-signin-btn").addEventListener("click", handleGoogleSignIn);
  $("hero-signin-btn").addEventListener("click", handleGoogleSignIn);
  $("book-signin-btn").addEventListener("click", handleGoogleSignIn);
  $("header-signout-btn").addEventListener("click", handleSignOut);

  $("hero-download-apk-btn").addEventListener("click", handleApkDownload);
  $("card-download-apk-btn").addEventListener("click", handleApkDownload);
  $("open-install-guide-btn").addEventListener("click", () => openModal("apk-modal"));

  $("hero-install-ios-btn").addEventListener("click", handleIosInstall);
  $("card-install-ios-btn").addEventListener("click", handleIosInstall);
  $("bottom-install-btn").addEventListener("click", () => {
    const { isIos } = detectIosAndStandalone();
    if (isIos) handleIosInstall();
    else handleApkDownload();
  });

  $("book-service").addEventListener("change", updateEstimate);
  $("book-qty").addEventListener("input", updateEstimate);
  $("booking-form").addEventListener("submit", handleBookingSubmit);
  $("booking-wa-btn").addEventListener("click", () => {
    const svc = state.services.find((s) => s.id === $("book-service").value) || state.services[0];
    const msg = `Hello AK Airconditioning, I want to book ${svc.title} (${$("book-ac-type").value} x ${$("book-qty").value}) on ${$("book-date").value}. Name: ${$("book-name").value}, Phone: ${$("book-phone").value}, Email: ${$("book-email").value}, Address: ${$("book-address").value}.`;
    window.open(`https://wa.me/917057055877?text=${encodeURIComponent(msg)}`, "_blank", "noopener");
  });
  $("track-form").addEventListener("submit", handleTrackSubmit);

  // Initial renders
  renderCategoryChips();
  renderServices();
  renderAmcPlans();
  populateServiceSelect();
  loadReleaseInfo();
  initFirebase();

  // Route from initial hash
  const hash = window.location.hash.replace("#", "");
  if (hash) switchView(hash);

  // Register Service Worker for offline PWA + Add to Home Screen
  if ("serviceWorker" in navigator) {
    window.addEventListener("load", () => {
      navigator.serviceWorker.register("/service-worker.js").catch((err) => {
        console.warn("Service worker registration skipped:", err);
      });
    });
  }
}

boot();
