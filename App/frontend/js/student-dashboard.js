let currentUser = null;
let cachedDrives = [];

document.addEventListener("DOMContentLoaded", async () => {
    currentUser = await checkAuth("STUDENT");
    if (!currentUser) return;

    document.getElementById("navStudentName").textContent = currentUser.name || "Student";
    document.getElementById("welcomeHeading").textContent = `Welcome, ${currentUser.name || "Student"}`;

    initTabs();
    initLogout();
    await loadProfile();
    await loadDrives();
    await loadApplications();
    setupFilters();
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
// PROFILE & RESUME
// -----------------------------------------------------------------------------
async function loadProfile() {
    try {
        const profile = await apiRequest("/students/profile/me");
        if (profile) {
            document.getElementById("profRollNo").value = profile.rollNo || "";
            document.getElementById("profProgram").value = profile.program || "B.Tech";
            if (profile.branch) document.getElementById("profBranch").value = profile.branch;
            document.getElementById("profGradYear").value = profile.yearOfGraduation || 2026;
            document.getElementById("profCgpa").value = profile.cgpa || "";
            document.getElementById("profBacklogs").value = profile.backlogs ?? 0;
            document.getElementById("profSkills").value = profile.skills || "";

            const statusBadge = document.getElementById("placementStatusBadge");
            if (profile.placed) {
                statusBadge.innerHTML = `<span class="badge badge-selected" style="font-size: 13px; padding: 6px 14px;">🎉 Placed</span>`;
            } else {
                statusBadge.innerHTML = `<span class="badge badge-pending" style="font-size: 13px; padding: 6px 14px;">Looking for Opportunities</span>`;
            }

            if (profile.resumePath) {
                document.getElementById("resumeStatusText").innerHTML = `<strong>Uploaded:</strong> ${escapeHtml(profile.resumePath)}`;
                const viewContainer = document.getElementById("viewResumeBtnContainer");
                const viewLink = document.getElementById("viewResumeLink");
                viewLink.href = `${API_BASE_URL}/students/resume/${profile.resumePath}`;
                viewContainer.style.display = "block";
            }
        }
    } catch (e) {
        // Profile not completed yet, keep empty
        console.log("Profile not yet completed.");
    }
}

document.getElementById("profileForm").addEventListener("submit", async (e) => {
    e.preventDefault();

    const body = {
        rollNo: document.getElementById("profRollNo").value.trim(),
        program: document.getElementById("profProgram").value.trim(),
        branch: document.getElementById("profBranch").value,
        yearOfGraduation: parseInt(document.getElementById("profGradYear").value, 10),
        cgpa: parseFloat(document.getElementById("profCgpa").value),
        backlogs: parseInt(document.getElementById("profBacklogs").value, 10),
        skills: document.getElementById("profSkills").value.trim()
    };

    try {
        await apiRequest("/students/complete-profile/me", {
            method: "POST",
            body: JSON.stringify(body)
        });
        showAlert("Profile updated successfully!", "success");
        await loadProfile();
        await loadDrives();
    } catch (err) {
        showAlert(err.message, "error");
    }
});

document.getElementById("resumeUploadForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const fileInput = document.getElementById("resumeFile");
    if (!fileInput.files || fileInput.files.length === 0) {
        showAlert("Please select a PDF file first.", "error");
        return;
    }

    const formData = new FormData();
    formData.append("resume", fileInput.files[0]);

    const btn = document.getElementById("uploadResumeBtn");
    btn.disabled = true;
    btn.textContent = "Uploading...";

    try {
        const res = await apiRequest("/students/upload-resume/me", {
            method: "POST",
            body: formData
        });

        showAlert(res.message || "Resume uploaded successfully!", "success");
        fileInput.value = "";
        await loadProfile();
    } catch (err) {
        showAlert(err.message, "error");
    } finally {
        btn.disabled = false;
        btn.textContent = "Upload Resume";
    }
});

// -----------------------------------------------------------------------------
// PLACEMENT DRIVES
// -----------------------------------------------------------------------------
async function loadDrives() {
    const container = document.getElementById("drivesGrid");
    container.innerHTML = `<p style="color: var(--slate-500);">Loading placement drives...</p>`;

    try {
        cachedDrives = await apiRequest("/students/placement-drives/available");
        renderDrives(cachedDrives);
    } catch (err) {
        container.innerHTML = `<p style="color: var(--danger);">${escapeHtml(err.message)}</p>`;
    }
}

function renderDrives(drives) {
    const container = document.getElementById("drivesGrid");

    if (!Array.isArray(drives) || drives.length === 0) {
        container.innerHTML = `<p style="color: var(--slate-500); grid-column: 1 / -1;">No active placement drives found matching your criteria.</p>`;
        return;
    }

    container.innerHTML = drives.map(item => {
        const drive = item.drive;
        const isEligible = item.eligible;
        const reason = item.eligibilityReason;
        const alreadyApplied = item.alreadyApplied;

        return `
            <article class="item-card">
                <div>
                    <div class="item-card-top">
                        <div>
                            <h3 class="item-card-title">${escapeHtml(drive.jobRole)}</h3>
                            <div class="item-card-company">${escapeHtml(drive.companyName)}</div>
                        </div>
                        <span class="badge ${isEligible ? 'badge-eligible' : 'badge-ineligible'}">
                            ${isEligible ? 'Eligible' : 'Not Eligible'}
                        </span>
                    </div>

                    <div class="item-detail-row">
                        <span>Package (CTC)</span>
                        <strong>₹${drive.salaryLpa} LPA</strong>
                    </div>
                    <div class="item-detail-row">
                        <span>Min CGPA</span>
                        <strong>${drive.minimumCgpa}</strong>
                    </div>
                    <div class="item-detail-row">
                        <span>Max Backlogs</span>
                        <strong>${drive.maximumBacklogs}</strong>
                    </div>
                    <div class="item-detail-row">
                        <span>Eligible Branches</span>
                        <strong>${escapeHtml(drive.eligibleDepartment || 'All')}</strong>
                    </div>
                    <div class="item-detail-row">
                        <span>Deadline</span>
                        <strong>${formatDate(drive.applicationDeadline)}</strong>
                    </div>
                    <div class="item-detail-row">
                        <span>Drive Date</span>
                        <strong>${formatDate(drive.driveDate)}</strong>
                    </div>
                    <div class="item-detail-row">
                        <span>Location</span>
                        <strong>${escapeHtml(drive.jobLocation || 'Campus')}</strong>
                    </div>

                    <p class="item-card-desc">${escapeHtml(drive.jobDescription || 'No description provided.')}</p>

                    <div style="font-size: 12px; margin: 10px 0; color: ${isEligible ? 'var(--success)' : 'var(--danger)'};">
                        ℹ️ ${escapeHtml(reason)}
                    </div>
                </div>

                <div style="margin-top: 14px;">
                    ${alreadyApplied ? `
                        <button class="btn btn-outline" style="width: 100%;" disabled>
                            Applied ✓
                        </button>
                    ` : `
                        <button class="btn btn-primary apply-drive-btn"
                                style="width: 100%;"
                                data-drive-id="${drive.driveId}"
                                ${!isEligible ? 'disabled' : ''}>
                            Apply for Drive
                        </button>
                    `}
                </div>
            </article>
        `;
    }).join("");

    // Attach click events to Apply buttons
    document.querySelectorAll(".apply-drive-btn").forEach(btn => {
        btn.addEventListener("click", async (e) => {
            const driveId = btn.getAttribute("data-drive-id");
            if (!confirm("Are you sure you want to apply for this placement drive?")) return;

            btn.disabled = true;
            btn.textContent = "Applying...";

            try {
                const res = await apiRequest(`/students/placement-drives/${driveId}/apply`, {
                    method: "POST"
                });

                showAlert("Application submitted successfully!", "success");
                await loadDrives();
                await loadApplications();
            } catch (err) {
                showAlert(err.message, "error");
                btn.disabled = false;
                btn.textContent = "Apply for Drive";
            }
        });
    });
}

function setupFilters() {
    const searchInput = document.getElementById("driveSearchInput");
    const branchFilter = document.getElementById("driveBranchFilter");
    const refreshBtn = document.getElementById("refreshDrivesBtn");
    const refreshAppsBtn = document.getElementById("refreshAppsBtn");

    const applyFilter = () => {
        const query = searchInput.value.trim().toLowerCase();
        const branch = branchFilter.value.toUpperCase();

        const filtered = cachedDrives.filter(item => {
            const drive = item.drive;
            const matchesQuery = !query ||
                drive.companyName.toLowerCase().includes(query) ||
                drive.jobRole.toLowerCase().includes(query) ||
                (drive.jobDescription && drive.jobDescription.toLowerCase().includes(query));

            const matchesBranch = branch === "ALL" ||
                (drive.eligibleDepartment && (
                    drive.eligibleDepartment.toUpperCase().includes(branch) ||
                    drive.eligibleDepartment.toUpperCase() === "ALL"
                ));

            return matchesQuery && matchesBranch;
        });

        renderDrives(filtered);
    };

    searchInput.addEventListener("input", applyFilter);
    branchFilter.addEventListener("change", applyFilter);
    refreshBtn.addEventListener("click", loadDrives);
    refreshAppsBtn.addEventListener("click", loadApplications);
}

// -----------------------------------------------------------------------------
// MY APPLICATIONS
// -----------------------------------------------------------------------------
async function loadApplications() {
    const tbody = document.getElementById("applicationsTableBody");

    try {
        const apps = await apiRequest("/students/applications");
        if (!Array.isArray(apps) || apps.length === 0) {
            tbody.innerHTML = `<tr><td colspan="8" style="text-align: center; color: var(--slate-500); padding: 24px;">You have not applied for any placement drives yet.</td></tr>`;
            return;
        }

        tbody.innerHTML = apps.map(app => {
            let badgeClass = "badge-applied";
            if (app.status === "SHORTLISTED") badgeClass = "badge-shortlisted";
            if (app.status === "SELECTED") badgeClass = "badge-selected";
            if (app.status === "REJECTED") badgeClass = "badge-rejected";

            return `
                <tr>
                    <td><strong>#${app.applicationId}</strong></td>
                    <td><strong>${escapeHtml(app.companyName)}</strong></td>
                    <td>${escapeHtml(app.jobRole)}</td>
                    <td>₹${app.salaryLpa} LPA</td>
                    <td>${escapeHtml(app.jobLocation || 'Campus')}</td>
                    <td>${formatDate(app.applicationDate)}</td>
                    <td>${formatDate(app.driveDate)}</td>
                    <td><span class="badge ${badgeClass}">${escapeHtml(app.status)}</span></td>
                </tr>
            `;
        }).join("");
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="8" style="text-align: center; color: var(--danger);">${escapeHtml(err.message)}</td></tr>`;
    }
}
