/**
 * Hostel Management System - Frontend Application Logic
 *
 * Uses Vanilla JavaScript + Fetch API + Chart.js + Bootstrap 5.
 * Connects to Spring Boot REST APIs on http://localhost:8081/api/v1/...
 */

const ORIGIN = window.location.protocol.startsWith("http")
    ? window.location.origin
    : "http://localhost:8081";

const STUDENT_API = `${ORIGIN}/api/v1/hostel-students`;
const ROOM_API = `${ORIGIN}/api/v1/rooms`;
const PAYMENT_API = `${ORIGIN}/api/v1/fee-payments`;

// State caches populated from backend APIs
let studentsCache = [];
let roomsCache = [];
let paymentsCache = [];

// Sorting & Pagination state for Students table
let studentSortField = "studentId";
let studentSortAsc = true;
let studentCurrentPage = 1;
const STUDENT_PAGE_SIZE = 8;

// Chart.js instances
let feeChartInstance = null;
let roomChartInstance = null;
let admissionChartInstance = null;

// Bootstrap Modal instances
let studentModal, studentDetailsModal, roomModal, roomOccupantsModal, paymentModal, confirmDeleteModal;

// Current report data for CSV export
let currentReportRows = [];
let currentReportHeaders = [];
let currentReportFilename = "hostel_report.csv";

// ==========================================================================
// INITIALIZATION
// ==========================================================================
document.addEventListener("DOMContentLoaded", () => {
    initTheme();
    initDateDisplay();
    initModals();
    initEventListeners();
    refreshAllData();
});

function initTheme() {
    const savedTheme = localStorage.getItem("hms_theme") || "light";
    applyTheme(savedTheme);
}

function toggleTheme() {
    const current = document.documentElement.getAttribute("data-theme") || "light";
    const next = current === "light" ? "dark" : "light";
    applyTheme(next);
    localStorage.setItem("hms_theme", next);
}

function applyTheme(theme) {
    document.documentElement.setAttribute("data-theme", theme);
    const icon = document.getElementById("themeIcon");
    if (icon) {
        icon.className = theme === "dark" ? "bi bi-sun-fill text-warning" : "bi bi-moon-stars-fill";
    }
    if (studentsCache.length > 0 || roomsCache.length > 0) {
        renderCharts();
    }
}

function initDateDisplay() {
    const el = document.getElementById("currentDateDisplay");
    if (el) {
        const now = new Date();
        el.textContent = now.toLocaleDateString("en-IN", {
            weekday: "long", year: "numeric", month: "long", day: "numeric"
        });
    }
}

function initModals() {
    studentModal = new bootstrap.Modal(document.getElementById("studentModal"));
    studentDetailsModal = new bootstrap.Modal(document.getElementById("studentDetailsModal"));
    roomModal = new bootstrap.Modal(document.getElementById("roomModal"));
    roomOccupantsModal = new bootstrap.Modal(document.getElementById("roomOccupantsModal"));
    paymentModal = new bootstrap.Modal(document.getElementById("paymentModal"));
    confirmDeleteModal = new bootstrap.Modal(document.getElementById("confirmDeleteModal"));
}

function initEventListeners() {
    // Student form & live pending fee calculation
    document.getElementById("studentForm").addEventListener("submit", handleStudentSubmit);
    document.getElementById("totalFees").addEventListener("input", updateCalculatedPendingFee);
    document.getElementById("feesPaid").addEventListener("input", updateCalculatedPendingFee);

    // Room form
    document.getElementById("roomForm").addEventListener("submit", handleRoomSubmit);

    // Payment form & student balance preview
    document.getElementById("paymentForm").addEventListener("submit", handlePaymentSubmit);
    document.getElementById("paymentStudentSelect").addEventListener("change", updateSelectedStudentBalance);

    // Filters & search
    document.getElementById("studentSearchInput").addEventListener("input", () => { studentCurrentPage = 1; renderStudentsTable(); });
    document.getElementById("studentRoomFilter").addEventListener("change", () => { studentCurrentPage = 1; renderStudentsTable(); });
    document.getElementById("studentFeeStatusFilter").addEventListener("change", () => { studentCurrentPage = 1; renderStudentsTable(); });

    document.getElementById("roomSearchInput").addEventListener("input", renderRoomsTable);
    document.getElementById("roomStatusFilter").addEventListener("change", renderRoomsTable);

    document.getElementById("feeSearchInput").addEventListener("input", renderFeeSectionTables);
    document.getElementById("feeStatusFilter").addEventListener("change", renderFeeSectionTables);

    // Global search jumps to Students section
    document.getElementById("globalSearchInput").addEventListener("input", (e) => {
        const val = e.target.value;
        document.getElementById("studentSearchInput").value = val;
        if (val.trim().length > 0) {
            navigateTo("students-section");
        }
        studentCurrentPage = 1;
        renderStudentsTable();
    });
}

// ==========================================================================
// NAVIGATION & SIDEBAR
// ==========================================================================
function navigateTo(sectionId, btnEl) {
    document.querySelectorAll(".app-section").forEach(sec => sec.classList.add("d-none"));
    const target = document.getElementById(sectionId);
    if (target) target.classList.remove("d-none");

    document.querySelectorAll(".sidebar-link").forEach(link => link.classList.remove("active"));
    const activeBtn = btnEl || document.querySelector(`.sidebar-link[data-section="${sectionId}"]`);
    if (activeBtn) activeBtn.classList.add("active");

    const titles = {
        "dashboard-section": "Dashboard",
        "students-section": "Student Management",
        "rooms-section": "Room Management",
        "fees-section": "Fees & Payments",
        "reports-section": "Reports & Analytics"
    };
    document.getElementById("pageTitle").textContent = titles[sectionId] || "HostelPro";

    if (sectionId === "reports-section" && currentReportRows.length === 0) {
        const firstTab = document.querySelector("#reportTypeTabs .nav-link");
        switchReportTab("pending-fees", firstTab);
    }

    toggleSidebar(false);
}

function toggleSidebar(show) {
    const sidebar = document.getElementById("sidebar");
    const backdrop = document.getElementById("sidebarBackdrop");
    if (show) {
        sidebar.classList.add("show");
        backdrop.classList.add("show");
    } else {
        sidebar.classList.remove("show");
        backdrop.classList.remove("show");
    }
}

// ==========================================================================
// DATA LOADING (FETCH API)
// ==========================================================================
async function refreshAllData() {
    try {
        const [studentsRes, roomsRes, paymentsRes] = await Promise.all([
            fetch(STUDENT_API),
            fetch(ROOM_API),
            fetch(PAYMENT_API)
        ]);

        if (!studentsRes.ok) throw new Error("Failed to load students.");
        if (!roomsRes.ok) throw new Error("Failed to load rooms.");
        if (!paymentsRes.ok) throw new Error("Failed to load fee payments.");

        studentsCache = await studentsRes.json();
        roomsCache = await roomsRes.json();
        paymentsCache = await paymentsRes.json();

        populateRoomFilterOptions();
        renderDashboard();
        renderStudentsTable();
        renderRoomsTable();
        renderFeeSectionTables();
    } catch (err) {
        showToast(err.message || "Error connecting to backend server.", "danger");
    }
}

function populateRoomFilterOptions() {
    const filterSelect = document.getElementById("studentRoomFilter");
    const datalist = document.getElementById("roomSuggestions");
    const currentVal = filterSelect.value;

    const roomNumbers = new Set([
        ...roomsCache.map(r => r.roomNumber),
        ...studentsCache.map(s => s.roomNumber)
    ]);

    const sortedRooms = Array.from(roomNumbers).sort();

    filterSelect.innerHTML = `<option value="">All Rooms</option>` +
        sortedRooms.map(r => `<option value="${escapeHtml(r)}">${escapeHtml(r)}</option>`).join("");
    filterSelect.value = currentVal;

    datalist.innerHTML = roomsCache.map(r =>
        `<option value="${escapeHtml(r.roomNumber)}">${escapeHtml(r.roomType)} (${r.availableBeds} beds free)</option>`
    ).join("");
}

// ==========================================================================
// DASHBOARD & CHARTS
// ==========================================================================
function renderDashboard() {
    const totalStudents = studentsCache.length;
    const totalRooms = roomsCache.length;
    const occupiedRooms = roomsCache.filter(r => r.occupiedBeds > 0).length;
    const availableRooms = roomsCache.filter(r => r.availableBeds > 0).length;

    const totalFees = studentsCache.reduce((sum, s) => sum + (s.totalFees || 0), 0);
    const totalCollected = studentsCache.reduce((sum, s) => sum + (s.feesPaid || 0), 0);
    const totalPending = studentsCache.reduce((sum, s) => sum + (s.pendingFees || 0), 0);
    const pendingStudentsCount = studentsCache.filter(s => (s.pendingFees || 0) > 0).length;

    document.getElementById("kpiTotalStudents").textContent = totalStudents;
    document.getElementById("kpiTotalRooms").textContent = totalRooms;
    document.getElementById("kpiOccupiedRooms").textContent = occupiedRooms;
    document.getElementById("kpiAvailableRooms").textContent = availableRooms;
    document.getElementById("kpiTotalFees").textContent = formatINR(totalFees);
    document.getElementById("kpiFeesCollected").textContent = formatINR(totalCollected);
    document.getElementById("kpiFeesPending").textContent = formatINR(totalPending);
    document.getElementById("kpiPendingStudents").textContent = pendingStudentsCount;

    renderRecentLists();
    renderCharts();
}

function renderRecentLists() {
    // 1. Recent Admissions (sorted by admissionDate desc, then ID desc)
    const recentAdmEl = document.getElementById("recentAdmissionsList");
    const recentStudents = [...studentsCache]
        .sort((a, b) => (b.admissionDate || "").localeCompare(a.admissionDate || "") || b.studentId - a.studentId)
        .slice(0, 5);

    recentAdmEl.innerHTML = recentStudents.length === 0
        ? `<li class="list-group-item text-muted text-center py-3">No recent admissions.</li>`
        : recentStudents.map(s => `
            <li class="list-group-item d-flex justify-content-between align-items-center bg-transparent">
                <div>
                    <div class="fw-semibold">${escapeHtml(s.studentName)}</div>
                    <small class="text-muted">Room ${escapeHtml(s.roomNumber)}</small>
                </div>
                <span class="badge bg-primary-subtle text-primary">${s.admissionDate}</span>
            </li>
        `).join("");

    // 2. Recent Fee Activity
    const feeActivityEl = document.getElementById("recentFeeActivityList");
    const recentPayments = paymentsCache.slice(0, 5);

    feeActivityEl.innerHTML = recentPayments.length === 0
        ? `<li class="list-group-item text-muted text-center py-3">No payment transactions recorded yet.</li>`
        : recentPayments.map(p => `
            <li class="list-group-item d-flex justify-content-between align-items-center bg-transparent">
                <div>
                    <div class="fw-semibold">${escapeHtml(p.studentName)}</div>
                    <small class="text-muted">${p.paymentDate} &bull; ${escapeHtml(p.paymentMethod)}</small>
                </div>
                <span class="fw-bold text-success">+${formatINR(p.amountPaid)}</span>
            </li>
        `).join("");

    // 3. Pending Fee Alerts
    const alertsEl = document.getElementById("pendingAlertsList");
    const pendingList = studentsCache
        .filter(s => s.pendingFees > 0)
        .sort((a, b) => b.pendingFees - a.pendingFees)
        .slice(0, 5);

    alertsEl.innerHTML = pendingList.length === 0
        ? `<li class="list-group-item text-success text-center py-3"><i class="bi bi-check-circle me-1"></i>All student fees are cleared!</li>`
        : pendingList.map(s => `
            <li class="list-group-item d-flex justify-content-between align-items-center bg-transparent">
                <div>
                    <div class="fw-semibold">${escapeHtml(s.studentName)}</div>
                    <small class="text-muted">Room ${escapeHtml(s.roomNumber)}</small>
                </div>
                <span class="fw-bold text-danger">${formatINR(s.pendingFees)}</span>
            </li>
        `).join("");
}

function renderCharts() {
    const isDark = document.documentElement.getAttribute("data-theme") === "dark";
    const textColor = isDark ? "#cbd5e1" : "#475569";
    const gridColor = isDark ? "rgba(148,163,184,0.12)" : "rgba(15,23,42,0.06)";

    // Chart 1: Paid vs Pending Fees
    const collected = studentsCache.reduce((sum, s) => sum + (s.feesPaid || 0), 0);
    const pending = studentsCache.reduce((sum, s) => sum + (s.pendingFees || 0), 0);

    if (feeChartInstance) feeChartInstance.destroy();
    feeChartInstance = new Chart(document.getElementById("feeChart"), {
        type: "doughnut",
        data: {
            labels: ["Fees Collected", "Pending Fees"],
            datasets: [{
                data: [collected, pending],
                backgroundColor: ["#16a34a", "#dc2626"],
                borderWidth: 0
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { position: "bottom", labels: { color: textColor } } }
        }
    });

    // Chart 2: Student Room Distribution
    const roomCounts = {};
    studentsCache.forEach(s => {
        roomCounts[s.roomNumber] = (roomCounts[s.roomNumber] || 0) + 1;
    });
    const roomLabels = Object.keys(roomCounts).sort();
    const roomValues = roomLabels.map(k => roomCounts[k]);

    if (roomChartInstance) roomChartInstance.destroy();
    roomChartInstance = new Chart(document.getElementById("roomChart"), {
        type: "bar",
        data: {
            labels: roomLabels.length ? roomLabels : ["No Data"],
            datasets: [{
                label: "Students",
                data: roomValues.length ? roomValues : [0],
                backgroundColor: "#0891b2",
                borderRadius: 6
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: { beginAtZero: true, ticks: { stepSize: 1, color: textColor }, grid: { color: gridColor } },
                x: { ticks: { color: textColor }, grid: { display: false } }
            },
            plugins: { legend: { display: false } }
        }
    });

    // Chart 3: Monthly Admission Statistics
    const monthCounts = {};
    studentsCache.forEach(s => {
        if (s.admissionDate) {
            const monthKey = s.admissionDate.slice(0, 7); // YYYY-MM
            monthCounts[monthKey] = (monthCounts[monthKey] || 0) + 1;
        }
    });
    const monthLabels = Object.keys(monthCounts).sort();
    const monthValues = monthLabels.map(m => monthCounts[m]);

    if (admissionChartInstance) admissionChartInstance.destroy();
    admissionChartInstance = new Chart(document.getElementById("admissionChart"), {
        type: "line",
        data: {
            labels: monthLabels.length ? monthLabels : ["No Data"],
            datasets: [{
                label: "Admissions",
                data: monthValues.length ? monthValues : [0],
                borderColor: "#2563eb",
                backgroundColor: "rgba(37, 99, 235, 0.15)",
                fill: true,
                tension: 0.3
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: { beginAtZero: true, ticks: { stepSize: 1, color: textColor }, grid: { color: gridColor } },
                x: { ticks: { color: textColor }, grid: { display: false } }
            },
            plugins: { legend: { display: false } }
        }
    });
}

// ==========================================================================
// STUDENT MANAGEMENT (CRUD, SEARCH, FILTER, SORT, PAGINATION)
// ==========================================================================
function getFilteredSortedStudents() {
    const query = document.getElementById("studentSearchInput").value.trim().toLowerCase();
    const roomFilter = document.getElementById("studentRoomFilter").value;
    const statusFilter = document.getElementById("studentFeeStatusFilter").value;

    let filtered = studentsCache.filter(s => {
        const matchesQuery = !query ||
            s.studentName.toLowerCase().includes(query) ||
            s.studentId.toString().includes(query) ||
            s.roomNumber.toLowerCase().includes(query);
        const matchesRoom = !roomFilter || s.roomNumber === roomFilter;
        const matchesStatus = !statusFilter || s.paymentStatus === statusFilter;
        return matchesQuery && matchesRoom && matchesStatus;
    });

    filtered.sort((a, b) => {
        let valA = a[studentSortField];
        let valB = b[studentSortField];
        if (typeof valA === "string") valA = valA.toLowerCase();
        if (typeof valB === "string") valB = valB.toLowerCase();
        if (valA < valB) return studentSortAsc ? -1 : 1;
        if (valA > valB) return studentSortAsc ? 1 : -1;
        return 0;
    });

    return filtered;
}

function sortStudents(field) {
    if (studentSortField === field) {
        studentSortAsc = !studentSortAsc;
    } else {
        studentSortField = field;
        studentSortAsc = true;
    }
    renderStudentsTable();
}

function renderStudentsTable() {
    const filtered = getFilteredSortedStudents();
    const total = filtered.length;
    const totalPages = Math.max(1, Math.ceil(total / STUDENT_PAGE_SIZE));
    if (studentCurrentPage > totalPages) studentCurrentPage = totalPages;

    const startIdx = (studentCurrentPage - 1) * STUDENT_PAGE_SIZE;
    const pageItems = filtered.slice(startIdx, startIdx + STUDENT_PAGE_SIZE);

    document.getElementById("studentCountBadge").textContent = total;
    const tbody = document.getElementById("studentTableBody");

    if (pageItems.length === 0) {
        tbody.innerHTML = `<tr><td colspan="9" class="text-center py-4 text-muted">
            <i class="bi bi-inbox fs-3 d-block mb-1"></i>No matching student records found.
        </td></tr>`;
    } else {
        tbody.innerHTML = pageItems.map(s => `
            <tr>
                <td><span class="badge bg-secondary">#${s.studentId}</span></td>
                <td class="fw-semibold">${escapeHtml(s.studentName)}</td>
                <td><span class="badge bg-light text-dark border">${escapeHtml(s.roomNumber)}</span></td>
                <td>${s.admissionDate}</td>
                <td>${formatINR(s.totalFees)}</td>
                <td class="text-success fw-semibold">${formatINR(s.feesPaid)}</td>
                <td class="text-danger fw-semibold">${formatINR(s.pendingFees)}</td>
                <td>${renderFeeStatusBadge(s.paymentStatus)}</td>
                <td class="text-end text-nowrap">
                    <button class="btn btn-sm btn-outline-info me-1" onclick="openStudentDetails(${s.studentId})" title="View Details">
                        <i class="bi bi-eye"></i>
                    </button>
                    <button class="btn btn-sm btn-outline-primary me-1" onclick="openEditStudentModal(${s.studentId})" title="Edit">
                        <i class="bi bi-pencil-square"></i>
                    </button>
                    <button class="btn btn-sm btn-outline-danger" onclick="confirmDelete('student', ${s.studentId}, '${escapeHtml(s.studentName)}')" title="Delete">
                        <i class="bi bi-trash"></i>
                    </button>
                </td>
            </tr>
        `).join("");
    }

    const showingFrom = total === 0 ? 0 : startIdx + 1;
    const showingTo = Math.min(startIdx + STUDENT_PAGE_SIZE, total);
    document.getElementById("studentPaginationInfo").textContent = `Showing ${showingFrom}–${showingTo} of ${total} students`;

    renderPagination(totalPages);
}

function renderPagination(totalPages) {
    const ul = document.getElementById("studentPagination");
    if (totalPages <= 1) {
        ul.innerHTML = "";
        return;
    }
    let html = `<li class="page-item ${studentCurrentPage === 1 ? "disabled" : ""}">
        <button class="page-link" onclick="changeStudentPage(${studentCurrentPage - 1})">&laquo;</button></li>`;
    for (let i = 1; i <= totalPages; i++) {
        html += `<li class="page-item ${i === studentCurrentPage ? "active" : ""}">
            <button class="page-link" onclick="changeStudentPage(${i})">${i}</button></li>`;
    }
    html += `<li class="page-item ${studentCurrentPage === totalPages ? "disabled" : ""}">
        <button class="page-link" onclick="changeStudentPage(${studentCurrentPage + 1})">&raquo;</button></li>`;
    ul.innerHTML = html;
}

function changeStudentPage(page) {
    studentCurrentPage = page;
    renderStudentsTable();
}

function openAddStudentModal() {
    document.getElementById("studentModalTitle").textContent = "Add Hostel Student";
    document.getElementById("studentForm").reset();
    document.getElementById("studentId").value = "";
    document.getElementById("admissionDate").value = new Date().toISOString().split("T")[0];
    updateCalculatedPendingFee();
    studentModal.show();
}

async function openEditStudentModal(id) {
    try {
        const res = await fetch(`${STUDENT_API}/${id}`);
        if (!res.ok) throw new Error("Student not found.");
        const s = await res.json();

        document.getElementById("studentModalTitle").textContent = `Edit Student #${s.studentId}`;
        document.getElementById("studentId").value = s.studentId;
        document.getElementById("studentName").value = s.studentName;
        document.getElementById("roomNumber").value = s.roomNumber;
        document.getElementById("admissionDate").value = s.admissionDate;
        document.getElementById("totalFees").value = s.totalFees;
        document.getElementById("feesPaid").value = s.feesPaid;
        updateCalculatedPendingFee();
        studentModal.show();
    } catch (err) {
        showToast(err.message, "danger");
    }
}

function updateCalculatedPendingFee() {
    const total = parseFloat(document.getElementById("totalFees").value) || 0;
    const paid = parseFloat(document.getElementById("feesPaid").value) || 0;
    const pending = total - paid;
    const box = document.getElementById("calculatedBoxWrapper");
    const display = document.getElementById("calculatedPendingFee");

    if (pending < 0) {
        display.textContent = "Invalid: Fees Paid > Total Fees";
        box.className = "calculated-box border-danger text-danger bg-danger-subtle d-flex justify-content-between align-items-center";
    } else {
        display.textContent = formatINR(pending);
        box.className = "calculated-box d-flex justify-content-between align-items-center";
    }
}

async function handleStudentSubmit(e) {
    e.preventDefault();
    const id = document.getElementById("studentId").value;
    const studentName = document.getElementById("studentName").value.trim();
    const roomNumber = document.getElementById("roomNumber").value.trim();
    const admissionDate = document.getElementById("admissionDate").value;
    const totalFees = parseFloat(document.getElementById("totalFees").value);
    const feesPaid = parseFloat(document.getElementById("feesPaid").value);

    if (!studentName) return showToast("Student name is mandatory.", "warning");
    if (!roomNumber) return showToast("Room number is mandatory.", "warning");
    if (!admissionDate) return showToast("Admission date is mandatory.", "warning");
    if (isNaN(totalFees) || totalFees < 0) return showToast("Total fees cannot be negative.", "warning");
    if (isNaN(feesPaid) || feesPaid < 0) return showToast("Fees paid cannot be negative.", "warning");
    if (feesPaid > totalFees) return showToast("Fees paid cannot exceed total fees.", "warning");

    const payload = { studentName, roomNumber, admissionDate, totalFees, feesPaid };
    const isUpdate = Boolean(id);
    const btn = document.getElementById("saveStudentBtn");
    btn.disabled = true;

    try {
        const res = await fetch(isUpdate ? `${STUDENT_API}/${id}` : STUDENT_API, {
            method: isUpdate ? "PUT" : "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || "Failed to save student.");

        studentModal.hide();
        showToast(isUpdate ? "Student updated successfully." : "Student added successfully.", "success");
        await refreshAllData();
    } catch (err) {
        showToast(err.message, "danger");
    } finally {
        btn.disabled = false;
    }
}

async function openStudentDetails(id) {
    try {
        const [studentRes, payRes] = await Promise.all([
            fetch(`${STUDENT_API}/${id}`),
            fetch(`${PAYMENT_API}/student/${id}`)
        ]);
        if (!studentRes.ok) throw new Error("Unable to load student details.");

        const s = await studentRes.json();
        const payments = payRes.ok ? await payRes.json() : [];

        const paymentRows = payments.length === 0
            ? `<tr><td colspan="4" class="text-center text-muted py-2">No payment transactions recorded.</td></tr>`
            : payments.map(p => `
                <tr>
                    <td>#${p.paymentId}</td>
                    <td>${p.paymentDate}</td>
                    <td>${escapeHtml(p.paymentMethod)}</td>
                    <td class="text-success fw-semibold">${formatINR(p.amountPaid)}</td>
                </tr>
            `).join("");

        document.getElementById("studentDetailsBody").innerHTML = `
            <div class="row g-3 mb-3">
                <div class="col-md-6"><strong>Student ID:</strong> #${s.studentId}</div>
                <div class="col-md-6"><strong>Name:</strong> ${escapeHtml(s.studentName)}</div>
                <div class="col-md-6"><strong>Room Number:</strong> ${escapeHtml(s.roomNumber)}</div>
                <div class="col-md-6"><strong>Admission Date:</strong> ${s.admissionDate}</div>
                <div class="col-md-4"><strong>Total Fees:</strong> ${formatINR(s.totalFees)}</div>
                <div class="col-md-4"><strong>Fees Paid:</strong> <span class="text-success fw-bold">${formatINR(s.feesPaid)}</span></div>
                <div class="col-md-4"><strong>Pending:</strong> <span class="text-danger fw-bold">${formatINR(s.pendingFees)}</span></div>
            </div>
            <h6 class="fw-bold border-top pt-3">Payment History</h6>
            <table class="table table-sm table-bordered">
                <thead><tr><th>ID</th><th>Date</th><th>Method</th><th>Amount</th></tr></thead>
                <tbody>${paymentRows}</tbody>
            </table>
        `;
        studentDetailsModal.show();
    } catch (err) {
        showToast(err.message, "danger");
    }
}

// ==========================================================================
// ROOM MANAGEMENT
// ==========================================================================
function renderRoomsTable() {
    const query = document.getElementById("roomSearchInput").value.trim().toLowerCase();
    const statusFilter = document.getElementById("roomStatusFilter").value;

    const filtered = roomsCache.filter(r => {
        const matchesQuery = !query ||
            r.roomNumber.toLowerCase().includes(query) ||
            r.roomType.toLowerCase().includes(query);
        const matchesStatus = !statusFilter || r.roomStatus === statusFilter;
        return matchesQuery && matchesStatus;
    });

    document.getElementById("roomCountBadge").textContent = filtered.length;
    const tbody = document.getElementById("roomTableBody");

    if (filtered.length === 0) {
        tbody.innerHTML = `<tr><td colspan="9" class="text-center py-4 text-muted">
            <i class="bi bi-door-closed fs-3 d-block mb-1"></i>No rooms found. Click "Add Room" to create one.
        </td></tr>`;
        return;
    }

    tbody.innerHTML = filtered.map(r => {
        const pct = r.roomCapacity > 0 ? Math.round((r.occupiedBeds / r.roomCapacity) * 100) : 0;
        const barColor = pct >= 100 ? "bg-danger" : (pct > 0 ? "bg-warning" : "bg-success");
        return `
            <tr>
                <td><span class="badge bg-secondary">#${r.roomId}</span></td>
                <td class="fw-bold">${escapeHtml(r.roomNumber)}</td>
                <td>${escapeHtml(r.roomType)}</td>
                <td>${escapeHtml(r.floor || "-")}</td>
                <td>${r.roomCapacity} Beds</td>
                <td><strong>${r.occupiedBeds}</strong> / ${r.availableBeds} free</td>
                <td style="min-width: 120px;">
                    <div class="progress" style="height: 8px;">
                        <div class="progress-bar ${barColor}" style="width: ${pct}%"></div>
                    </div>
                </td>
                <td>${renderRoomStatusBadge(r.roomStatus)}</td>
                <td class="text-end text-nowrap">
                    <button class="btn btn-sm btn-outline-info me-1" onclick="viewRoomOccupants(${r.roomId}, '${escapeHtml(r.roomNumber)}')" title="View Occupants">
                        <i class="bi bi-people"></i>
                    </button>
                    <button class="btn btn-sm btn-outline-primary me-1" onclick="openEditRoomModal(${r.roomId})" title="Edit Room">
                        <i class="bi bi-pencil-square"></i>
                    </button>
                    <button class="btn btn-sm btn-outline-danger" onclick="confirmDelete('room', ${r.roomId}, 'Room ${escapeHtml(r.roomNumber)}')" title="Delete Room">
                        <i class="bi bi-trash"></i>
                    </button>
                </td>
            </tr>
        `;
    }).join("");
}

function openAddRoomModal() {
    document.getElementById("roomModalTitle").textContent = "Add Hostel Room";
    document.getElementById("roomForm").reset();
    document.getElementById("roomId").value = "";
    roomModal.show();
}

async function openEditRoomModal(id) {
    try {
        const res = await fetch(`${ROOM_API}/${id}`);
        if (!res.ok) throw new Error("Room not found.");
        const r = await res.json();

        document.getElementById("roomModalTitle").textContent = `Edit Room ${r.roomNumber}`;
        document.getElementById("roomId").value = r.roomId;
        document.getElementById("roomFormNumber").value = r.roomNumber;
        document.getElementById("roomFormType").value = r.roomType;
        document.getElementById("roomFormCapacity").value = r.roomCapacity;
        document.getElementById("roomFormFloor").value = r.floor || "";
        document.getElementById("roomFormDescription").value = r.description || "";
        roomModal.show();
    } catch (err) {
        showToast(err.message, "danger");
    }
}

async function handleRoomSubmit(e) {
    e.preventDefault();
    const id = document.getElementById("roomId").value;
    const roomNumber = document.getElementById("roomFormNumber").value.trim();
    const roomType = document.getElementById("roomFormType").value;
    const roomCapacity = parseInt(document.getElementById("roomFormCapacity").value, 10);
    const floor = document.getElementById("roomFormFloor").value.trim();
    const description = document.getElementById("roomFormDescription").value.trim();

    if (!roomNumber) return showToast("Room number is required.", "warning");
    if (isNaN(roomCapacity) || roomCapacity < 1) return showToast("Capacity must be at least 1.", "warning");

    const isUpdate = Boolean(id);
    const btn = document.getElementById("saveRoomBtn");
    btn.disabled = true;

    try {
        const res = await fetch(isUpdate ? `${ROOM_API}/${id}` : ROOM_API, {
            method: isUpdate ? "PUT" : "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ roomNumber, roomType, roomCapacity, floor, description })
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || "Failed to save room.");

        roomModal.hide();
        showToast(isUpdate ? "Room updated successfully." : "Room added successfully.", "success");
        await refreshAllData();
    } catch (err) {
        showToast(err.message, "danger");
    } finally {
        btn.disabled = false;
    }
}

async function viewRoomOccupants(roomId, roomNumber) {
    try {
        const res = await fetch(`${ROOM_API}/${roomId}/occupants`);
        if (!res.ok) throw new Error("Failed to fetch room occupants.");
        const occupants = await res.json();

        document.getElementById("roomOccupantsTitle").textContent = `Occupants in Room ${roomNumber}`;
        const body = document.getElementById("roomOccupantsBody");

        if (occupants.length === 0) {
            body.innerHTML = `<p class="text-center text-muted py-4 mb-0">No students are currently assigned to Room ${escapeHtml(roomNumber)}.</p>`;
        } else {
            body.innerHTML = `
                <table class="table table-sm table-hover">
                    <thead><tr><th>ID</th><th>Name</th><th>Admission Date</th><th>Pending Fees</th><th>Status</th></tr></thead>
                    <tbody>
                        ${occupants.map(s => `
                            <tr>
                                <td>#${s.studentId}</td>
                                <td class="fw-semibold">${escapeHtml(s.studentName)}</td>
                                <td>${s.admissionDate}</td>
                                <td>${formatINR(s.pendingFees)}</td>
                                <td>${renderFeeStatusBadge(s.paymentStatus)}</td>
                            </tr>
                        `).join("")}
                    </tbody>
                </table>
            `;
        }
        roomOccupantsModal.show();
    } catch (err) {
        showToast(err.message, "danger");
    }
}

// ==========================================================================
// FEE MANAGEMENT & PAYMENTS
// ==========================================================================
function renderFeeSectionTables() {
    const total = studentsCache.reduce((sum, s) => sum + (s.totalFees || 0), 0);
    const collected = studentsCache.reduce((sum, s) => sum + (s.feesPaid || 0), 0);
    const pending = studentsCache.reduce((sum, s) => sum + (s.pendingFees || 0), 0);

    document.getElementById("feePageTotal").textContent = formatINR(total);
    document.getElementById("feePageCollected").textContent = formatINR(collected);
    document.getElementById("feePagePending").textContent = formatINR(pending);

    const query = document.getElementById("feeSearchInput").value.trim().toLowerCase();
    const statusFilter = document.getElementById("feeStatusFilter").value;

    const filtered = studentsCache.filter(s => {
        const matchesQ = !query || s.studentName.toLowerCase().includes(query) || s.roomNumber.toLowerCase().includes(query);
        const matchesS = !statusFilter || s.paymentStatus === statusFilter;
        return matchesQ && matchesS;
    });

    const feeTbody = document.getElementById("feeStudentTableBody");
    feeTbody.innerHTML = filtered.length === 0
        ? `<tr><td colspan="8" class="text-center py-4 text-muted">No matching fee records.</td></tr>`
        : filtered.map(s => `
            <tr>
                <td>#${s.studentId}</td>
                <td class="fw-semibold">${escapeHtml(s.studentName)}</td>
                <td>${escapeHtml(s.roomNumber)}</td>
                <td>${formatINR(s.totalFees)}</td>
                <td class="text-success fw-semibold">${formatINR(s.feesPaid)}</td>
                <td class="text-danger fw-semibold">${formatINR(s.pendingFees)}</td>
                <td>${renderFeeStatusBadge(s.paymentStatus)}</td>
                <td class="text-end">
                    ${s.pendingFees > 0
                        ? `<button class="btn btn-sm btn-success" onclick="openRecordPaymentModal(${s.studentId})"><i class="bi bi-cash me-1"></i>Pay</button>`
                        : `<span class="text-muted small">Cleared</span>`}
                </td>
            </tr>
        `).join("");

    const historyTbody = document.getElementById("paymentHistoryTableBody");
    historyTbody.innerHTML = paymentsCache.length === 0
        ? `<tr><td colspan="7" class="text-center py-4 text-muted">No payment transactions recorded yet.</td></tr>`
        : paymentsCache.map(p => `
            <tr>
                <td><span class="badge bg-secondary">#${p.paymentId}</span></td>
                <td class="fw-semibold">${escapeHtml(p.studentName)}</td>
                <td>${escapeHtml(p.roomNumber)}</td>
                <td class="text-success fw-bold">${formatINR(p.amountPaid)}</td>
                <td>${p.paymentDate}</td>
                <td><span class="badge bg-info-subtle text-info border border-info-subtle">${escapeHtml(p.paymentMethod)}</span></td>
                <td class="text-muted">${escapeHtml(p.remarks || "-")}</td>
            </tr>
        `).join("");
}

function openRecordPaymentModal(preselectStudentId = null) {
    const unpaidStudents = studentsCache.filter(s => s.pendingFees > 0);
    if (unpaidStudents.length === 0) {
        return showToast("No students currently have pending fees.", "info");
    }

    const select = document.getElementById("paymentStudentSelect");
    select.innerHTML = unpaidStudents.map(s =>
        `<option value="${s.studentId}">#${s.studentId} - ${escapeHtml(s.studentName)} (Pending: ${formatINR(s.pendingFees)})</option>`
    ).join("");

    if (preselectStudentId) {
        select.value = preselectStudentId;
    }

    document.getElementById("paymentDate").value = new Date().toISOString().split("T")[0];
    document.getElementById("paymentRemarks").value = "";
    updateSelectedStudentBalance();
    paymentModal.show();
}

function updateSelectedStudentBalance() {
    const id = parseInt(document.getElementById("paymentStudentSelect").value, 10);
    const student = studentsCache.find(s => s.studentId === id);
    const infoEl = document.getElementById("paymentStudentBalanceInfo");
    const amountEl = document.getElementById("paymentAmount");

    if (student) {
        infoEl.textContent = `Current Pending Balance: ${formatINR(student.pendingFees)}`;
        amountEl.max = student.pendingFees;
        amountEl.value = student.pendingFees;
    }
}

async function handlePaymentSubmit(e) {
    e.preventDefault();
    const studentId = parseInt(document.getElementById("paymentStudentSelect").value, 10);
    const amountPaid = parseFloat(document.getElementById("paymentAmount").value);
    const paymentDate = document.getElementById("paymentDate").value;
    const paymentMethod = document.getElementById("paymentMethod").value;
    const remarks = document.getElementById("paymentRemarks").value.trim();

    if (isNaN(amountPaid) || amountPaid <= 0) {
        return showToast("Payment amount must be greater than zero.", "warning");
    }

    const btn = document.getElementById("savePaymentBtn");
    btn.disabled = true;

    try {
        const res = await fetch(PAYMENT_API, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ studentId, amountPaid, paymentDate, paymentMethod, remarks })
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || "Failed to record payment.");

        paymentModal.hide();
        showToast(`Payment of ${formatINR(amountPaid)} recorded successfully.`, "success");
        await refreshAllData();
    } catch (err) {
        showToast(err.message, "danger");
    } finally {
        btn.disabled = false;
    }
}

// ==========================================================================
// DELETE CONFIRMATION (SHARED FOR STUDENT & ROOM)
// ==========================================================================
function confirmDelete(type, id, label) {
    document.getElementById("confirmDeleteMessage").textContent =
        `Are you sure you want to permanently delete ${type} "${label}"?`;

    const btn = document.getElementById("confirmDeleteBtn");
    btn.onclick = async () => {
        btn.disabled = true;
        try {
            const url = type === "student" ? `${STUDENT_API}/${id}` : `${ROOM_API}/${id}`;
            const res = await fetch(url, { method: "DELETE" });
            const data = await res.json();
            if (!res.ok) throw new Error(data.error || `Failed to delete ${type}.`);

            confirmDeleteModal.hide();
            showToast(data.message || `${type} deleted successfully.`, "success");
            await refreshAllData();
        } catch (err) {
            showToast(err.message, "danger");
        } finally {
            btn.disabled = false;
        }
    };
    confirmDeleteModal.show();
}

// ==========================================================================
// REPORTS & CSV EXPORT
// ==========================================================================
function switchReportTab(reportKey, tabBtn) {
    document.querySelectorAll("#reportTypeTabs .nav-link").forEach(el => el.classList.remove("active"));
    if (tabBtn) tabBtn.classList.add("active");

    const filterBar = document.getElementById("reportFilterBar");

    if (reportKey === "pending-fees") {
        filterBar.innerHTML = `<div class="col-12"><small class="text-muted">Endpoint: <code>GET /api/v1/hostel-students/reports/pending-fees</code></small></div>`;
        loadStudentReport(`${STUDENT_API}/reports/pending-fees`, "pending_fees_report.csv");
    } else if (reportKey === "room-occupants") {
        const defaultRoom = roomsCache[0]?.roomNumber || studentsCache[0]?.roomNumber || "A-101";
        filterBar.innerHTML = `
            <div class="col-md-4">
                <label class="form-label small fw-semibold">Room Number</label>
                <input type="text" id="repRoomInput" class="form-control form-control-sm" value="${escapeHtml(defaultRoom)}" placeholder="e.g. A-101">
            </div>
            <div class="col-md-3">
                <button class="btn btn-primary btn-sm" onclick="runRoomOccupantsReport()"><i class="bi bi-search me-1"></i>Load Report</button>
            </div>
        `;
        runRoomOccupantsReport();
    } else if (reportKey === "admissions") {
        const year = new Date().getFullYear();
        filterBar.innerHTML = `
            <div class="col-md-3">
                <label class="form-label small fw-semibold">Start Date</label>
                <input type="date" id="repStartInput" class="form-control form-control-sm" value="${year}-01-01">
            </div>
            <div class="col-md-3">
                <label class="form-label small fw-semibold">End Date</label>
                <input type="date" id="repEndInput" class="form-control form-control-sm" value="${year}-12-31">
            </div>
            <div class="col-md-3">
                <button class="btn btn-primary btn-sm" onclick="runAdmissionsReport()"><i class="bi bi-filter me-1"></i>Filter</button>
            </div>
        `;
        runAdmissionsReport();
    } else if (reportKey === "all-students") {
        filterBar.innerHTML = `<div class="col-12"><small class="text-muted">All registered hostel students</small></div>`;
        loadStudentReport(STUDENT_API, "all_students_report.csv");
    } else if (reportKey === "paid-students") {
        filterBar.innerHTML = `<div class="col-12"><small class="text-muted">Students with zero pending fees</small></div>`;
        loadStudentReport(`${STUDENT_API}/reports/paid`, "paid_students_report.csv");
    } else if (reportKey === "room-occupancy") {
        filterBar.innerHTML = `<div class="col-12"><small class="text-muted">Room-wise capacity and live bed occupancy</small></div>`;
        loadRoomOccupancyReport();
    }
}

function runRoomOccupantsReport() {
    const roomNo = document.getElementById("repRoomInput").value.trim();
    if (!roomNo) return showToast("Please enter a room number.", "warning");
    loadStudentReport(`${STUDENT_API}/reports/room?roomNo=${encodeURIComponent(roomNo)}`, `room_${roomNo}_occupants.csv`);
}

function runAdmissionsReport() {
    const start = document.getElementById("repStartInput").value;
    const end = document.getElementById("repEndInput").value;
    if (!start || !end) return showToast("Select both start and end dates.", "warning");
    if (start > end) return showToast("Start date cannot be after end date.", "warning");
    loadStudentReport(`${STUDENT_API}/reports/admissions?start=${start}&end=${end}`, `admissions_${start}_to_${end}.csv`);
}

async function loadStudentReport(url, filename) {
    const tbody = document.getElementById("reportTableBody");
    const thead = document.getElementById("reportTableHead");
    tbody.innerHTML = `<tr><td colspan="8" class="text-center py-4"><div class="spinner-border spinner-border-sm text-primary"></div> Loading...</td></tr>`;

    try {
        const res = await fetch(url);
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || "Failed to load report.");

        thead.innerHTML = `<tr>
            <th>Student ID</th><th>Student Name</th><th>Room</th><th>Admission Date</th>
            <th>Total Fees</th><th>Fees Paid</th><th>Pending Fees</th><th>Status</th>
        </tr>`;

        const totalFees = data.reduce((sum, s) => sum + (s.totalFees || 0), 0);
        const collected = data.reduce((sum, s) => sum + (s.feesPaid || 0), 0);
        const pending = data.reduce((sum, s) => sum + (s.pendingFees || 0), 0);

        document.getElementById("reportSummaryBar").innerHTML = `
            <span><strong>Records:</strong> ${data.length}</span>
            <span><strong>Total Fees:</strong> ${formatINR(totalFees)}</span>
            <span><strong>Collected:</strong> ${formatINR(collected)}</span>
            <span><strong>Pending:</strong> ${formatINR(pending)}</span>
        `;

        currentReportHeaders = ["Student ID", "Student Name", "Room Number", "Admission Date", "Total Fees", "Fees Paid", "Pending Fees", "Status"];
        currentReportRows = data.map(s => [
            s.studentId, s.studentName, s.roomNumber, s.admissionDate, s.totalFees, s.feesPaid, s.pendingFees, s.paymentStatus
        ]);
        currentReportFilename = filename;

        tbody.innerHTML = data.length === 0
            ? `<tr><td colspan="8" class="text-center py-4 text-muted">No records match this report criteria.</td></tr>`
            : data.map(s => `
                <tr>
                    <td>#${s.studentId}</td>
                    <td class="fw-semibold">${escapeHtml(s.studentName)}</td>
                    <td>${escapeHtml(s.roomNumber)}</td>
                    <td>${s.admissionDate}</td>
                    <td>${formatINR(s.totalFees)}</td>
                    <td class="text-success">${formatINR(s.feesPaid)}</td>
                    <td class="text-danger fw-bold">${formatINR(s.pendingFees)}</td>
                    <td>${renderFeeStatusBadge(s.paymentStatus)}</td>
                </tr>
            `).join("");
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="8" class="text-center text-danger py-3">${err.message}</td></tr>`;
    }
}

async function loadRoomOccupancyReport() {
    const tbody = document.getElementById("reportTableBody");
    const thead = document.getElementById("reportTableHead");
    try {
        const res = await fetch(ROOM_API);
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || "Failed to load room occupancy report.");

        thead.innerHTML = `<tr>
            <th>Room ID</th><th>Room Number</th><th>Type</th><th>Capacity</th><th>Occupied</th><th>Available</th><th>Status</th>
        </tr>`;

        const totalCap = data.reduce((sum, r) => sum + r.roomCapacity, 0);
        const totalOcc = data.reduce((sum, r) => sum + r.occupiedBeds, 0);

        document.getElementById("reportSummaryBar").innerHTML = `
            <span><strong>Total Rooms:</strong> ${data.length}</span>
            <span><strong>Total Beds:</strong> ${totalCap}</span>
            <span><strong>Occupied Beds:</strong> ${totalOcc}</span>
            <span><strong>Available Beds:</strong> ${totalCap - totalOcc}</span>
        `;

        currentReportHeaders = ["Room ID", "Room Number", "Room Type", "Capacity", "Occupied Beds", "Available Beds", "Status"];
        currentReportRows = data.map(r => [
            r.roomId, r.roomNumber, r.roomType, r.roomCapacity, r.occupiedBeds, r.availableBeds, r.roomStatus
        ]);
        currentReportFilename = "room_occupancy_report.csv";

        tbody.innerHTML = data.length === 0
            ? `<tr><td colspan="7" class="text-center py-4 text-muted">No rooms registered.</td></tr>`
            : data.map(r => `
                <tr>
                    <td>#${r.roomId}</td>
                    <td class="fw-bold">${escapeHtml(r.roomNumber)}</td>
                    <td>${escapeHtml(r.roomType)}</td>
                    <td>${r.roomCapacity}</td>
                    <td>${r.occupiedBeds}</td>
                    <td>${r.availableBeds}</td>
                    <td>${renderRoomStatusBadge(r.roomStatus)}</td>
                </tr>
            `).join("");
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="7" class="text-center text-danger py-3">${err.message}</td></tr>`;
    }
}

function exportCurrentReportCSV() {
    if (currentReportRows.length === 0) {
        return showToast("No report data available to export.", "warning");
    }
    const csvLines = [
        currentReportHeaders.join(","),
        ...currentReportRows.map(row => row.map(val => `"${String(val ?? "").replace(/"/g, '""')}"`).join(","))
    ];
    const blob = new Blob([csvLines.join("\n")], { type: "text/csv;charset=utf-8;" });
    const link = document.createElement("a");
    link.href = URL.createObjectURL(blob);
    link.download = currentReportFilename;
    link.click();
    showToast("CSV exported successfully.", "success");
}

// ==========================================================================
// UTILITY HELPERS
// ==========================================================================
function formatINR(amount) {
    return "₹" + (Number(amount) || 0).toLocaleString("en-IN", {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    });
}

function renderFeeStatusBadge(status) {
    if (status === "PAID") return `<span class="status-badge status-paid"><i class="bi bi-check-circle-fill"></i>PAID</span>`;
    if (status === "PARTIALLY PAID") return `<span class="status-badge status-partial"><i class="bi bi-clock-fill"></i>PARTIAL</span>`;
    return `<span class="status-badge status-pending"><i class="bi bi-exclamation-circle-fill"></i>PENDING</span>`;
}

function renderRoomStatusBadge(status) {
    if (status === "AVAILABLE") return `<span class="status-badge status-available">AVAILABLE</span>`;
    if (status === "FULL") return `<span class="status-badge status-full">FULL</span>`;
    return `<span class="status-badge status-partial">PARTIAL</span>`;
}

function escapeHtml(str) {
    if (!str) return "";
    return String(str)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}

function showToast(message, type = "success") {
    const container = document.getElementById("toastContainer");
    const bgClass = type === "success" ? "bg-success"
        : type === "warning" ? "bg-warning text-dark"
        : type === "info" ? "bg-info text-dark"
        : "bg-danger";

    const toastEl = document.createElement("div");
    toastEl.className = `toast align-items-center ${type === "warning" || type === "info" ? "" : "text-white"} ${bgClass} border-0`;
    toastEl.setAttribute("role", "alert");
    toastEl.innerHTML = `
        <div class="d-flex">
            <div class="toast-body fw-semibold">${escapeHtml(message)}</div>
            <button type="button" class="btn-close ${type === "warning" || type === "info" ? "" : "btn-close-white"} me-2 m-auto" data-bs-dismiss="toast"></button>
        </div>
    `;
    container.appendChild(toastEl);
    const toast = new bootstrap.Toast(toastEl, { delay: 4000 });
    toast.show();
    toastEl.addEventListener("hidden.bs.toast", () => toastEl.remove());
}
