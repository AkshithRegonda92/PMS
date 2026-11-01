let currentUser = null;
let allDrivesCache = [];
let allApplicationsCache = [];
const selectedAppIds = new Set();

document.addEventListener("DOMContentLoaded", async () => {
    currentUser = await checkAuth("OFFICER");
    if (!currentUser) return;

    document.getElementById("navOfficerName").textContent = currentUser.name || "Placement Officer";

    initTabs();
    initLogout();
    setupDriveModal();
    setupFilters();

    await loadRequests();
    await loadDrives();
    await loadApplications();
    await loadStudents();
    await loadStatistics();
});

function initTabs() {
    const tabButtons = document.querySelectorAll(".tab-btn");
    tabButtons.forEach(btn => {
        btn.addEventListener("click", () => {
            tabButtons.forEach(b => b.classList.remove("active"));
            document.querySelectorAll(".tab-pane").forEach(p => p.classList.remove("active"));

            btn.classList.add("active");
            const targetId = btn.getAttribute("data-tab");
            const pane = document.getElementById(targetId);
            if (pane) pane.classList.add("active");

            // Refresh tab data when clicked
            if (targetId === "requestsTab") loadRequests();
            if (targetId === "drivesTab") loadDrives();
            if (targetId === "applicationsTab") loadApplications();
            if (targetId === "studentsTab") loadStudents();
            if (targetId === "statisticsTab") loadStatistics();
        });
    });
}

function initLogout() {
    document.getElementById("logoutBtn").addEventListener("click", handleLogout);
}

function showAlert(msg, type = "info") {
    const alertBox = document.getElementById("dashboardAlert");
    alertBox.textContent = msg;
    alertBox.className = `alert alert-${type}`;
    alertBox.style.display = "block";
    window.scrollTo({ top: 0, behavior: "smooth" });
    setTimeout(() => {
        alertBox.style.display = "none";
    }, 5000);
}

// -----------------------------------------------------------------------------
// TAB 1: RECRUITMENT REQUESTS (F8, U8, F9, U9)
// -----------------------------------------------------------------------------
async function loadRequests() {
    const container = document.getElementById("requestsContainer");
    container.innerHTML = `<p style="color: var(--slate-500);">Loading requests...</p>`;

    try {
        const requests = await apiRequest("/officer/placement-requests");

        if (!Array.isArray(requests) || requests.length === 0) {
            container.innerHTML = `<p style="color: var(--slate-500); padding: 16px;">No recruitment requests submitted by recruiters yet.</p>`;
            return;
        }

        container.innerHTML = `
            <div class="cards-grid">
                ${requests.map(req => {
                    let badgeClass = "badge-pending";
                    if (req.status === "APPROVED") badgeClass = "badge-approved";
                    if (req.status === "REJECTED") badgeClass = "badge-rejected";

                    return `
                        <article class="item-card">
                            <div>
                                <div class="item-card-top">
                                    <div>
                                        <h3 class="item-card-title">${escapeHtml(req.jobRole)}</h3>
                                        <div class="item-card-company">${escapeHtml(req.company)}</div>
                                    </div>
                                    <span class="badge ${badgeClass}">${escapeHtml(req.status)}</span>
                                </div>

                                <div class="item-detail-row">
                                    <span>Salary</span>
                                    <strong>₹${req.salary.toLocaleString("en-IN")} / yr</strong>
                                </div>
                                <div class="item-detail-row">
                                    <span>Openings</span>
                                    <strong>${req.openings}</strong>
                                </div>
                                <div class="item-detail-row">
                                    <span>Min CGPA</span>
                                    <strong>${req.minCgpa}</strong>
                                </div>
                                <div class="item-detail-row">
                                    <span>Eligible Branches</span>
                                    <strong>${escapeHtml(req.eligibleBranches)}</strong>
                                </div>
                                <div class="item-detail-row">
                                    <span>Required Skills</span>
                                    <strong>${escapeHtml(req.requiredSkills || 'N/A')}</strong>
                                </div>
                                <p class="item-card-desc">${escapeHtml(req.jobDescription)}</p>
                            </div>

                            <div style="margin-top: 16px; display: flex; flex-direction: column; gap: 8px;">
                                ${req.status === "PENDING" ? `
                                    <div style="display: flex; gap: 8px;">
                                        <button class="btn btn-success btn-sm update-req-status-btn"
                                                style="flex: 1;"
                                                data-id="${req.id}"
                                                data-status="APPROVED">
                                            ✓ Approve
                                        </button>
                                        <button class="btn btn-danger btn-sm update-req-status-btn"
                                                style="flex: 1;"
                                                data-id="${req.id}"
                                                data-status="REJECTED">
                                            ✗ Reject
                                        </button>
                                    </div>
                                ` : ''}

                                ${req.status === "APPROVED" ? `
                                    <button class="btn btn-primary btn-sm convert-drive-btn"
                                            data-id="${req.id}"
                                            data-company="${escapeHtml(req.company)}"
                                            data-role="${escapeHtml(req.jobRole)}"
                                            data-salary="${(req.salary / 100000).toFixed(1)}"
                                            data-cgpa="${req.minCgpa}"
                                            data-branches="${escapeHtml(req.eligibleBranches)}"
                                            data-desc="${escapeHtml(req.jobDescription)}">
                                        🚀 Launch Placement Drive from Request
                                    </button>
                                ` : ''}
                            </div>
                        </article>
                    `;
                }).join("")}
            </div>
        `;

        // Wire Approve/Reject buttons
        document.querySelectorAll(".update-req-status-btn").forEach(btn => {
            btn.addEventListener("click", async () => {
                const reqId = btn.getAttribute("data-id");
                const status = btn.getAttribute("data-status");
                if (!confirm(`Are you sure you want to mark request #${reqId} as ${status}?`)) return;

                btn.disabled = true;
                try {
                    await apiRequest(`/officer/placement-requests/${reqId}/status`, {
                        method: "PUT",
                        body: JSON.stringify({ status })
                    });
                    showAlert(`Request #${reqId} marked as ${status}.`, "success");
                    await loadRequests();
                } catch (err) {
                    showAlert(err.message, "error");
                    btn.disabled = false;
                }
            });
        });

        // Wire Convert to Drive button
        document.querySelectorAll(".convert-drive-btn").forEach(btn => {
            btn.addEventListener("click", () => {
                openDriveModalForCreate({
                    requestId: btn.getAttribute("data-id"),
                    company: btn.getAttribute("data-company"),
                    role: btn.getAttribute("data-role"),
                    salaryLpa: btn.getAttribute("data-salary"),
                    minCgpa: btn.getAttribute("data-cgpa"),
                    branches: btn.getAttribute("data-branches"),
                    desc: btn.getAttribute("data-desc")
                });
            });
        });
    } catch (err) {
        container.innerHTML = `<p style="color: var(--danger);">${escapeHtml(err.message)}</p>`;
    }
}

document.getElementById("refreshRequestsBtn").addEventListener("click", loadRequests);

// -----------------------------------------------------------------------------
// TAB 2: PLACEMENT DRIVES (F9, U9)
// -----------------------------------------------------------------------------
async function loadDrives() {
    const tbody = document.getElementById("drivesTableBody");

    try {
        allDrivesCache = await apiRequest("/api/placement-drives");

        // Populate Applications drive filter
        const appDriveSelect = document.getElementById("appDriveFilter");
        if (appDriveSelect) {
            const currentVal = appDriveSelect.value;
            appDriveSelect.innerHTML = `<option value="0">All Placement Drives</option>` +
                allDrivesCache.map(d => `<option value="${d.driveId}" ${currentVal == d.driveId ? 'selected' : ''}>#${d.driveId} - ${escapeHtml(d.companyName)} (${escapeHtml(d.jobRole)})</option>`).join("");
        }

        if (!Array.isArray(allDrivesCache) || allDrivesCache.length === 0) {
            tbody.innerHTML = `<tr><td colspan="10" style="text-align: center; color: var(--slate-500); padding: 20px;">No placement drives created yet.</td></tr>`;
            return;
        }

        tbody.innerHTML = allDrivesCache.map(d => {
            const badgeClass = d.status === "OPEN" ? "badge-open" : "badge-closed";
            return `
                <tr>
                    <td><strong>#${d.driveId}</strong></td>
                    <td><strong>${escapeHtml(d.companyName)}</strong></td>
                    <td>${escapeHtml(d.jobRole)}</td>
                    <td>₹${d.salaryLpa} LPA</td>
                    <td>${d.minimumCgpa}</td>
                    <td>${d.maximumBacklogs}</td>
                    <td>${escapeHtml(d.eligibleDepartment)}</td>
                    <td>${formatDate(d.applicationDeadline)}</td>
                    <td><span class="badge ${badgeClass}">${escapeHtml(d.status)}</span></td>
                    <td>
                        <div style="display: flex; gap: 6px;">
                            <button class="btn btn-outline btn-sm edit-drive-btn" data-id="${d.driveId}">Edit</button>
                            <button class="btn btn-danger btn-sm delete-drive-btn" data-id="${d.driveId}">Delete</button>
                        </div>
                    </td>
                </tr>
            `;
        }).join("");

        // Wire Edit Drive buttons
        document.querySelectorAll(".edit-drive-btn").forEach(btn => {
            btn.addEventListener("click", () => {
                const driveId = parseInt(btn.getAttribute("data-id"), 10);
                const drive = allDrivesCache.find(d => d.driveId === driveId);
                if (drive) openDriveModalForEdit(drive);
            });
        });

        // Wire Delete Drive buttons
        document.querySelectorAll(".delete-drive-btn").forEach(btn => {
            btn.addEventListener("click", async () => {
                const driveId = btn.getAttribute("data-id");
                if (!confirm(`Are you sure you want to delete drive #${driveId}?`)) return;

                try {
                    await apiRequest(`/api/placement-drives/${driveId}`, { method: "DELETE" });
                    showAlert("Placement drive deleted successfully.", "success");
                    await loadDrives();
                } catch (err) {
                    showAlert(err.message, "error");
                }
            });
        });
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="10" style="text-align: center; color: var(--danger);">${escapeHtml(err.message)}</td></tr>`;
    }
}

document.getElementById("refreshDrivesBtn").addEventListener("click", loadDrives);

// -----------------------------------------------------------------------------
// DRIVE MODAL (CREATE / EDIT)
// -----------------------------------------------------------------------------
function setupDriveModal() {
    const modal = document.getElementById("driveModal");
    const openBtn = document.getElementById("openNewDriveModalBtn");
    const closeBtn = document.getElementById("closeDriveModalBtn");
    const cancelBtn = document.getElementById("cancelDriveModalBtn");

    openBtn.addEventListener("click", () => openDriveModalForCreate());
    closeBtn.addEventListener("click", () => modal.classList.remove("active"));
    cancelBtn.addEventListener("click", () => modal.classList.remove("active"));

    modal.addEventListener("click", (e) => {
        if (e.target === modal) modal.classList.remove("active");
    });

    document.getElementById("driveForm").addEventListener("submit", async (e) => {
        e.preventDefault();

        const driveId = document.getElementById("driveFormId").value;
        const requestIdVal = document.getElementById("driveFormRequestId").value;

        const body = {
            requestId: requestIdVal ? parseInt(requestIdVal, 10) : null,
            companyName: document.getElementById("driveCompany").value.trim(),
            jobRole: document.getElementById("driveRole").value.trim(),
            salaryLpa: parseFloat(document.getElementById("driveSalary").value),
            minimumCgpa: parseFloat(document.getElementById("driveMinCgpa").value),
            maximumBacklogs: parseInt(document.getElementById("driveMaxBacklogs").value, 10),
            eligibleDepartment: document.getElementById("driveBranches").value.trim(),
            graduationYear: parseInt(document.getElementById("driveGradYear").value, 10),
            jobLocation: document.getElementById("driveLocation").value.trim(),
            applicationDeadline: document.getElementById("driveDeadline").value,
            driveDate: document.getElementById("driveDate").value,
            status: document.getElementById("driveStatus").value,
            jobDescription: document.getElementById("driveDesc").value.trim()
        };

        const saveBtn = document.getElementById("saveDriveBtn");
        saveBtn.disabled = true;
        saveBtn.textContent = "Saving...";

        try {
            if (driveId) {
                await apiRequest(`/api/placement-drives/${driveId}`, {
                    method: "PUT",
                    body: JSON.stringify(body)
                });
                showAlert("Placement drive updated successfully!", "success");
            } else {
                await apiRequest("/api/placement-drives", {
                    method: "POST",
                    body: JSON.stringify(body)
                });
                showAlert("Placement drive created successfully!", "success");
            }

            modal.classList.remove("active");
            await loadDrives();
        } catch (err) {
            alert(err.message);
        } finally {
            saveBtn.disabled = false;
            saveBtn.textContent = "Save Drive";
        }
    });
}

function openDriveModalForCreate(prefill = {}) {
    document.getElementById("driveModalTitle").textContent = "Create New Placement Drive";
    document.getElementById("driveForm").reset();
    document.getElementById("driveFormId").value = "";
    document.getElementById("driveFormRequestId").value = prefill.requestId || "";

    if (prefill.company) document.getElementById("driveCompany").value = prefill.company;
    if (prefill.role) document.getElementById("driveRole").value = prefill.role;
    if (prefill.salaryLpa) document.getElementById("driveSalary").value = prefill.salaryLpa;
    if (prefill.minCgpa) document.getElementById("driveMinCgpa").value = prefill.minCgpa;
    if (prefill.branches) document.getElementById("driveBranches").value = prefill.branches;
    if (prefill.desc) document.getElementById("driveDesc").value = prefill.desc;

    // Default dates
    const today = new Date();
    const inTwoWeeks = new Date(today.getTime() + 14 * 24 * 60 * 60 * 1000);
    const inThreeWeeks = new Date(today.getTime() + 21 * 24 * 60 * 60 * 1000);
    document.getElementById("driveDeadline").value = inTwoWeeks.toISOString().split("T")[0];
    document.getElementById("driveDate").value = inThreeWeeks.toISOString().split("T")[0];
    document.getElementById("driveLocation").value = "Campus / Hybrid";
    document.getElementById("driveGradYear").value = 2026;
    document.getElementById("driveMaxBacklogs").value = 0;

    document.getElementById("driveModal").classList.add("active");
}

function openDriveModalForEdit(drive) {
    document.getElementById("driveModalTitle").textContent = `Edit Placement Drive #${drive.driveId}`;
    document.getElementById("driveFormId").value = drive.driveId;
    document.getElementById("driveFormRequestId").value = drive.requestId || "";

    document.getElementById("driveCompany").value = drive.companyName || "";
    document.getElementById("driveRole").value = drive.jobRole || "";
    document.getElementById("driveSalary").value = drive.salaryLpa || "";
    document.getElementById("driveMinCgpa").value = drive.minimumCgpa || "";
    document.getElementById("driveMaxBacklogs").value = drive.maximumBacklogs ?? 0;
    document.getElementById("driveBranches").value = drive.eligibleDepartment || "";
    document.getElementById("driveGradYear").value = drive.graduationYear || 2026;
    document.getElementById("driveLocation").value = drive.jobLocation || "";
    document.getElementById("driveDeadline").value = drive.applicationDeadline || "";
    document.getElementById("driveDate").value = drive.driveDate || "";
    document.getElementById("driveStatus").value = drive.status || "OPEN";
    document.getElementById("driveDesc").value = drive.jobDescription || "";

    document.getElementById("driveModal").classList.add("active");
}

// -----------------------------------------------------------------------------
// TAB 3: STUDENT APPLICATIONS (F13, U13)
// -----------------------------------------------------------------------------
async function loadApplications() {
    const tbody = document.getElementById("applicationsTableBody");
    const status = document.getElementById("appStatusFilter").value;
    const search = document.getElementById("appSearchInput").value.trim();
    const driveId = document.getElementById("appDriveFilter") ? document.getElementById("appDriveFilter").value : "0";

    const params = new URLSearchParams();
    if (driveId && driveId !== "0") params.append("driveId", driveId);
    if (status && status !== "ALL") params.append("status", status);
    if (search) params.append("search", search);

    try {
        allApplicationsCache = await apiRequest(`/officer/applications?${params.toString()}`);
        if (!Array.isArray(allApplicationsCache) || allApplicationsCache.length === 0) {
            tbody.innerHTML = `<tr><td colspan="11" style="text-align: center; color: var(--slate-500); padding: 24px;">No student applications found.</td></tr>`;
            updateSelectedAppsCount();
            return;
        }

        tbody.innerHTML = allApplicationsCache.map(app => {
            let badgeClass = "badge-applied";
            if (app.status === "SHORTLISTED") badgeClass = "badge-shortlisted";
            if (app.status === "SELECTED") badgeClass = "badge-selected";
            if (app.status === "REJECTED") badgeClass = "badge-rejected";

            const isChecked = selectedAppIds.has(app.applicationId);

            return `
                <tr>
                    <td style="text-align: center;">
                        <input type="checkbox" class="app-row-checkbox" value="${app.applicationId}" ${isChecked ? 'checked' : ''} style="cursor: pointer;">
                    </td>
                    <td><strong>#${app.applicationId}</strong></td>
                    <td><strong>${escapeHtml(app.studentName)}</strong></td>
                    <td>${escapeHtml(app.studentRollNo || 'N/A')}</td>
                    <td>${escapeHtml(app.studentBranch || 'N/A')}</td>
                    <td><strong>${app.studentCgpa || 'N/A'}</strong></td>
                    <td>${escapeHtml(app.companyName)}<br><small style="color: var(--slate-500);">${escapeHtml(app.jobRole)}</small></td>
                    <td>${formatDate(app.applicationDate)}</td>
                    <td>
                        ${app.studentResumePath ? `
                            <a href="${API_BASE_URL}/students/resume/${app.studentResumePath}" target="_blank" class="resume-link">
                                📄 View PDF
                            </a>
                        ` : '<span style="color: var(--slate-400);">No resume</span>'}
                    </td>
                    <td><span class="badge ${badgeClass}">${escapeHtml(app.status)}</span></td>
                    <td>
                        <select class="change-app-status-select" data-app-id="${app.applicationId}" style="padding: 4px 8px; font-size: 12px;">
                            <option value="APPLIED" ${app.status === 'APPLIED' ? 'selected' : ''}>APPLIED</option>
                            <option value="SHORTLISTED" ${app.status === 'SHORTLISTED' ? 'selected' : ''}>SHORTLISTED</option>
                            <option value="SELECTED" ${app.status === 'SELECTED' ? 'selected' : ''}>SELECTED (Placed)</option>
                            <option value="REJECTED" ${app.status === 'REJECTED' ? 'selected' : ''}>REJECTED</option>
                        </select>
                    </td>
                </tr>
            `;
        }).join("");

        // Wire Select-All Checkbox
        const selectAllCheckbox = document.getElementById("selectAllAppsCheckbox");
        if (selectAllCheckbox) {
            selectAllCheckbox.checked = allApplicationsCache.length > 0 && allApplicationsCache.every(a => selectedAppIds.has(a.applicationId));
        }

        // Wire Individual Checkboxes
        document.querySelectorAll(".app-row-checkbox").forEach(cb => {
            cb.addEventListener("change", () => {
                const appId = parseInt(cb.value, 10);
                if (cb.checked) {
                    selectedAppIds.add(appId);
                } else {
                    selectedAppIds.delete(appId);
                }
                updateSelectedAppsCount();
                if (selectAllCheckbox) {
                    selectAllCheckbox.checked = allApplicationsCache.every(a => selectedAppIds.has(a.applicationId));
                }
            });
        });

        // Wire Status Change dropdowns
        document.querySelectorAll(".change-app-status-select").forEach(select => {
            select.addEventListener("change", async () => {
                const appId = select.getAttribute("data-app-id");
                const newStatus = select.value;

                if (newStatus === "SELECTED") {
                    if (!confirm(`Marking this application as SELECTED will officially record this student as PLACED with company offer. Confirm?`)) {
                        loadApplications();
                        return;
                    }
                }

                try {
                    await apiRequest(`/officer/applications/${appId}/status`, {
                        method: "PUT",
                        body: JSON.stringify({ status: newStatus })
                    });
                    showAlert(`Application #${appId} status updated to ${newStatus}.`, "success");
                    await loadApplications();
                    await loadStatistics();
                } catch (err) {
                    alert(err.message);
                    loadApplications();
                }
            });
        });

        updateSelectedAppsCount();
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="11" style="text-align: center; color: var(--danger);">${escapeHtml(err.message)}</td></tr>`;
    }
}

function updateSelectedAppsCount() {
    const countEl = document.getElementById("selectedAppsCount");
    if (countEl) countEl.textContent = selectedAppIds.size;
}

// Wire Select All Checkbox Click
const selectAllCb = document.getElementById("selectAllAppsCheckbox");
if (selectAllCb) {
    selectAllCb.addEventListener("change", (e) => {
        const isChecked = e.target.checked;
        allApplicationsCache.forEach(app => {
            if (isChecked) {
                selectedAppIds.add(app.applicationId);
            } else {
                selectedAppIds.delete(app.applicationId);
            }
        });
        document.querySelectorAll(".app-row-checkbox").forEach(cb => cb.checked = isChecked);
        updateSelectedAppsCount();
    });
}

// Wire 1-Click Bulk Status Buttons
document.querySelectorAll(".bulk-status-btn").forEach(btn => {
    btn.addEventListener("click", async () => {
        if (selectedAppIds.size === 0) {
            showAlert("Please select at least one application using the checkboxes.", "info");
            return;
        }

        const newStatus = btn.getAttribute("data-status");

        if (newStatus === "SELECTED") {
            if (!confirm(`Marking ${selectedAppIds.size} applications as SELECTED will officially record these students as PLACED with company offer. Confirm?`)) {
                return;
            }
        } else {
            if (!confirm(`Update ${selectedAppIds.size} selected applications to ${newStatus}?`)) {
                return;
            }
        }

        btn.disabled = true;
        try {
            const res = await apiRequest("/officer/applications/bulk-status", {
                method: "PUT",
                body: JSON.stringify({
                    applicationIds: Array.from(selectedAppIds),
                    status: newStatus
                })
            });

            showAlert(res.message || `${selectedAppIds.size} applications updated to ${newStatus}.`, "success");
            selectedAppIds.clear();
            const selectAll = document.getElementById("selectAllAppsCheckbox");
            if (selectAll) selectAll.checked = false;

            await loadApplications();
            await loadStatistics();
        } catch (err) {
            showAlert(err.message, "error");
        } finally {
            btn.disabled = false;
        }
    });
});

// Wire 1-Click Sync Recruiter Shortlist Button
const syncShortlistBtn = document.getElementById("syncShortlistBtn");
if (syncShortlistBtn) {
    syncShortlistBtn.addEventListener("click", async () => {
        const driveId = document.getElementById("appDriveFilter") ? document.getElementById("appDriveFilter").value : "0";
        const driveParam = driveId && driveId !== "0" ? `?driveId=${driveId}` : "";
        const promptMsg = driveId && driveId !== "0"
            ? `Sync recruiter candidate shortlists for Drive #${driveId} and mark all their applications as SHORTLISTED?`
            : "Sync recruiter candidate shortlists across all drives and mark all their applications as SHORTLISTED?";

        if (!confirm(promptMsg)) return;

        syncShortlistBtn.disabled = true;
        syncShortlistBtn.textContent = "Syncing...";

        try {
            const res = await apiRequest(`/officer/applications/sync-shortlist${driveParam}`, {
                method: "POST"
            });

            showAlert(res.message || "Shortlist synced successfully!", "success");
            await loadApplications();
            await loadStatistics();
        } catch (err) {
            showAlert(err.message, "error");
        } finally {
            syncShortlistBtn.disabled = false;
            syncShortlistBtn.textContent = "⚡ Sync Recruiter Shortlist";
        }
    });
}

document.getElementById("appStatusFilter").addEventListener("change", loadApplications);
if (document.getElementById("appDriveFilter")) {
    document.getElementById("appDriveFilter").addEventListener("change", loadApplications);
}
document.getElementById("appSearchInput").addEventListener("input", () => {
    clearTimeout(window.appSearchDebounce);
    window.appSearchDebounce = setTimeout(loadApplications, 300);
});
document.getElementById("refreshAppsBtn").addEventListener("click", loadApplications);

// -----------------------------------------------------------------------------
// TAB 4: STUDENT DIRECTORY (F14, U14)
// -----------------------------------------------------------------------------
async function loadStudents() {
    const tbody = document.getElementById("studentsTableBody");
    const query = document.getElementById("studentSearchQuery").value.trim();
    const branch = document.getElementById("studentBranchFilter").value;
    const placed = document.getElementById("studentPlacedFilter").value;

    const params = new URLSearchParams();
    if (query) params.append("query", query);
    if (branch && branch !== "ALL") params.append("branch", branch);
    if (placed && placed !== "ALL") params.append("placed", placed);

    try {
        const students = await apiRequest(`/officer/students?${params.toString()}`);
        if (!Array.isArray(students) || students.length === 0) {
            tbody.innerHTML = `<tr><td colspan="10" style="text-align: center; color: var(--slate-500); padding: 24px;">No student records found matching the search criteria.</td></tr>`;
            return;
        }

        tbody.innerHTML = students.map(s => `
            <tr>
                <td><strong>${escapeHtml(s.rollNo)}</strong></td>
                <td><strong>${escapeHtml(s.name)}</strong></td>
                <td>${escapeHtml(s.email)}</td>
                <td>${escapeHtml(s.branch)}</td>
                <td>${s.yearOfGraduation}</td>
                <td><strong>${s.cgpa}</strong></td>
                <td>${s.backlogs}</td>
                <td style="max-width: 160px; font-size: 12px; color: var(--slate-600);">${escapeHtml(s.skills || 'N/A')}</td>
                <td>
                    ${s.resumePath ? `
                        <a href="${API_BASE_URL}/students/resume/${s.resumePath}" target="_blank" class="resume-link">
                            📄 PDF
                        </a>
                    ` : '<span style="color: var(--slate-400);">None</span>'}
                </td>
                <td>
                    <span class="badge ${s.placed ? 'badge-selected' : 'badge-pending'}">
                        ${s.placed ? 'Placed' : 'Unplaced'}
                    </span>
                </td>
            </tr>
        `).join("");
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="10" style="text-align: center; color: var(--danger);">${escapeHtml(err.message)}</td></tr>`;
    }
}

document.getElementById("searchStudentsBtn").addEventListener("click", loadStudents);
document.getElementById("studentSearchQuery").addEventListener("keydown", (e) => {
    if (e.key === "Enter") loadStudents();
});
document.getElementById("studentBranchFilter").addEventListener("change", loadStudents);
document.getElementById("studentPlacedFilter").addEventListener("change", loadStudents);

// -----------------------------------------------------------------------------
// TAB 5: PLACEMENT STATISTICS (F15, U15)
// -----------------------------------------------------------------------------
async function loadStatistics() {
    try {
        const stats = await apiRequest("/officer/statistics");

        document.getElementById("statTotalStudents").textContent = stats.totalStudents;
        document.getElementById("statPlacedStudents").textContent = stats.placedStudents;
        document.getElementById("statUnplacedSubtext").textContent = `${stats.unplacedStudents} unplaced`;
        document.getElementById("statPlacementRate").textContent = `${stats.placementRate}%`;
        document.getElementById("statAvgPackage").textContent = `₹${stats.averagePackageLpa} LPA`;
        document.getElementById("statMaxPackage").textContent = `₹${stats.highestPackageLpa} LPA`;
        document.getElementById("statTotalDrives").textContent = stats.totalDrives;

        // Department stats
        const deptTbody = document.getElementById("deptStatsTableBody");
        if (Array.isArray(stats.departmentStats) && stats.departmentStats.length > 0) {
            deptTbody.innerHTML = stats.departmentStats.map(d => `
                <tr>
                    <td><strong>${escapeHtml(d.department)}</strong></td>
                    <td>${d.totalStudents}</td>
                    <td>${d.placedStudents}</td>
                    <td><strong>${d.placementRate}%</strong></td>
                    <td>₹${d.averagePackageLpa} LPA</td>
                </tr>
            `).join("");
        } else {
            deptTbody.innerHTML = `<tr><td colspan="5" style="text-align: center; color: var(--slate-500);">No department data available.</td></tr>`;
        }

        // Company stats
        const compTbody = document.getElementById("companyStatsTableBody");
        if (Array.isArray(stats.companyStats) && stats.companyStats.length > 0) {
            compTbody.innerHTML = stats.companyStats.map(c => `
                <tr>
                    <td><strong>${escapeHtml(c.companyName)}</strong></td>
                    <td>${c.placedCount} students</td>
                    <td>₹${c.averagePackageLpa} LPA</td>
                    <td>₹${c.highestPackageLpa} LPA</td>
                </tr>
            `).join("");
        } else {
            compTbody.innerHTML = `<tr><td colspan="4" style="text-align: center; color: var(--slate-500);">No placements recorded yet.</td></tr>`;
        }
    } catch (err) {
        console.error("Failed to load statistics:", err);
    }
}

function setupFilters() {
    // Already attached inline in respective section loaders
}
