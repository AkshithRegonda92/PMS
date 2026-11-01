let currentUser = null;
let currentProfile = null;
let activeRequestId = null;
let eligibleStudentsCache = [];
let viewingShortlistOnly = false;

document.addEventListener("DOMContentLoaded", async () => {
    currentUser = await checkAuth("RECRUITER");
    if (!currentUser) return;

    document.getElementById("navRecruiterName").textContent = currentUser.name || "Recruiter";
    document.getElementById("recruiterWelcomeHeading").textContent = `Welcome, ${currentUser.name || "Recruiter"}`;

    initTabs();
    initLogout();
    await loadCompanyProfile();
    await loadMyRequests();
    setupModalEvents();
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
// COMPANY PROFILE
// -----------------------------------------------------------------------------
async function loadCompanyProfile() {
    try {
        currentProfile = await apiRequest("/recruiters/profile/me");
        if (currentProfile) {
            document.getElementById("compName").value = currentProfile.companyName || "";
            document.getElementById("compDesignation").value = currentProfile.designation || "";
            document.getElementById("compPhone").value = currentProfile.contactNumber || "";
            document.getElementById("compWebsite").value = currentProfile.companyWebsite || "";
            document.getElementById("compAddress").value = currentProfile.companyAddress || "";

            // Pre-fill company name in new request form
            document.getElementById("reqCompany").value = currentProfile.companyName || "";

            document.getElementById("companyBadge").innerHTML = `
                <span class="badge badge-verified" style="font-size: 13px; padding: 6px 14px;">
                    🏢 ${escapeHtml(currentProfile.companyName)}
                </span>
            `;
        }
    } catch (e) {
        console.log("Recruiter profile not created yet.");
        showAlert("Please complete your company profile to start submitting requests.", "info");
    }
}

document.getElementById("recruiterProfileForm").addEventListener("submit", async (e) => {
    e.preventDefault();

    const body = {
        companyName: document.getElementById("compName").value.trim(),
        designation: document.getElementById("compDesignation").value.trim(),
        contactNumber: document.getElementById("compPhone").value.trim(),
        companyWebsite: document.getElementById("compWebsite").value.trim(),
        companyAddress: document.getElementById("compAddress").value.trim()
    };

    try {
        await apiRequest("/recruiters/register/me", {
            method: "POST",
            body: JSON.stringify(body)
        });

        showAlert("Company profile saved successfully!", "success");
        await loadCompanyProfile();
    } catch (err) {
        showAlert(err.message, "error");
    }
});

// -----------------------------------------------------------------------------
// SUBMIT PLACEMENT REQUEST
// -----------------------------------------------------------------------------
document.getElementById("newRequestForm").addEventListener("submit", async (e) => {
    e.preventDefault();

    const body = {
        company: document.getElementById("reqCompany").value.trim(),
        jobRole: document.getElementById("reqJobRole").value.trim(),
        salary: parseInt(document.getElementById("reqSalary").value, 10),
        openings: parseInt(document.getElementById("reqOpenings").value, 10),
        minCgpa: parseFloat(document.getElementById("reqMinCgpa").value),
        eligibleBranches: document.getElementById("reqBranches").value.trim(),
        requiredSkills: document.getElementById("reqSkills").value.trim(),
        jobDescription: document.getElementById("reqDescription").value.trim()
    };

    const submitBtn = document.getElementById("submitRequestBtn");
    submitBtn.disabled = true;
    submitBtn.textContent = "Submitting...";

    try {
        await apiRequest("/placement-requests", {
            method: "POST",
            body: JSON.stringify(body)
        });

        showAlert("Placement request submitted successfully! It is now pending review.", "success");
        document.getElementById("newRequestForm").reset();
        if (currentProfile) {
            document.getElementById("reqCompany").value = currentProfile.companyName;
        }

        // Switch to My Requests tab
        document.querySelector('[data-tab="myRequestsTab"]').click();
        await loadMyRequests();
    } catch (err) {
        showAlert(err.message, "error");
    } finally {
        submitBtn.disabled = false;
        submitBtn.textContent = "Submit Recruitment Request";
    }
});

// -----------------------------------------------------------------------------
// MY REQUESTS LIST
// -----------------------------------------------------------------------------
async function loadMyRequests() {
    const container = document.getElementById("requestsListContainer");
    container.innerHTML = `<p style="color: var(--slate-500);">Loading requests...</p>`;

    try {
        const requests = await apiRequest("/placement-requests/my");
        if (!Array.isArray(requests) || requests.length === 0) {
            container.innerHTML = `
                <div style="text-align: center; padding: 32px 20px; color: var(--slate-500);">
                    <p>You have not submitted any recruitment requests yet.</p>
                    <button class="btn btn-primary" onclick="document.querySelector('[data-tab=\\'submitRequestTab\\']').click()">
                        Submit Your First Request
                    </button>
                </div>
            `;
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
                                    <strong>₹${req.salary.toLocaleString("en-IN")} / year</strong>
                                </div>
                                <div class="item-detail-row">
                                    <span>Openings</span>
                                    <strong>${req.openings} positions</strong>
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
                                ${req.status === "APPROVED" ? `
                                    <button class="btn btn-blue view-candidates-btn"
                                            data-request-id="${req.id}"
                                            data-role="${escapeHtml(req.jobRole)}">
                                        👥 View Eligible Candidates & Shortlist
                                    </button>
                                ` : ''}

                                ${req.status === "PENDING" ? `
                                    <button class="btn btn-danger btn-sm cancel-request-btn" data-request-id="${req.id}">
                                        Cancel Request
                                    </button>
                                ` : ''}
                            </div>
                        </article>
                    `;
                }).join("")}
            </div>
        `;

        // Wire View Candidates button
        document.querySelectorAll(".view-candidates-btn").forEach(btn => {
            btn.addEventListener("click", () => {
                const reqId = parseInt(btn.getAttribute("data-request-id"), 10);
                const role = btn.getAttribute("data-role");
                openCandidatesModal(reqId, role);
            });
        });

        // Wire Cancel Request button
        document.querySelectorAll(".cancel-request-btn").forEach(btn => {
            btn.addEventListener("click", async () => {
                const reqId = btn.getAttribute("data-request-id");
                if (!confirm("Are you sure you want to cancel this pending recruitment request?")) return;

                btn.disabled = true;
                try {
                    await apiRequest(`/placement-requests/${reqId}`, { method: "DELETE" });
                    showAlert("Recruitment request cancelled successfully.", "success");
                    await loadMyRequests();
                } catch (err) {
                    showAlert(err.message, "error");
                    btn.disabled = false;
                }
            });
        });
    } catch (err) {
        container.innerHTML = `<p style="color: var(--danger);">${escapeHtml(err.message)}</p>`;
    }
}

document.getElementById("refreshRequestsBtn").addEventListener("click", loadMyRequests);

// -----------------------------------------------------------------------------
// CANDIDATES MODAL & SHORTLISTING
// -----------------------------------------------------------------------------
function setupModalEvents() {
    const modal = document.getElementById("candidatesModal");
    const closeBtn = document.getElementById("closeCandidatesModalBtn");

    closeBtn.addEventListener("click", () => {
        modal.classList.remove("active");
    });

    modal.addEventListener("click", (e) => {
        if (e.target === modal) modal.classList.remove("active");
    });

    document.getElementById("filterAllEligibleBtn").addEventListener("click", (e) => {
        viewingShortlistOnly = false;
        document.getElementById("filterAllEligibleBtn").classList.add("btn-primary");
        document.getElementById("filterAllEligibleBtn").classList.remove("btn-outline");
        document.getElementById("filterShortlistedBtn").classList.remove("btn-primary");
        document.getElementById("filterShortlistedBtn").classList.add("btn-outline");
        renderCandidatesTable();
    });

    document.getElementById("filterShortlistedBtn").addEventListener("click", (e) => {
        viewingShortlistOnly = true;
        document.getElementById("filterShortlistedBtn").classList.add("btn-primary");
        document.getElementById("filterShortlistedBtn").classList.remove("btn-outline");
        document.getElementById("filterAllEligibleBtn").classList.remove("btn-primary");
        document.getElementById("filterAllEligibleBtn").classList.add("btn-outline");
        renderCandidatesTable();
    });
}

async function openCandidatesModal(requestId, role) {
    activeRequestId = requestId;
    viewingShortlistOnly = false;

    document.getElementById("modalTitle").textContent = `Candidates for: ${role}`;
    document.getElementById("modalSubtitle").textContent = `Request #${requestId} - Students meeting CGPA and branch eligibility`;
    document.getElementById("candidatesModal").classList.add("active");

    const tbody = document.getElementById("candidatesTableBody");
    tbody.innerHTML = `<tr><td colspan="8" style="text-align: center; color: var(--slate-500); padding: 20px;">Fetching eligible candidates...</td></tr>`;

    try {
        eligibleStudentsCache = await apiRequest(`/recruiters/requests/${requestId}/eligible-students`);
        renderCandidatesTable();
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="8" style="text-align: center; color: var(--danger);">${escapeHtml(err.message)}</td></tr>`;
    }
}

function renderCandidatesTable() {
    const tbody = document.getElementById("candidatesTableBody");
    const students = viewingShortlistOnly
        ? eligibleStudentsCache.filter(s => s.shortlisted)
        : eligibleStudentsCache;

    if (!students || students.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="8" style="text-align: center; color: var(--slate-500); padding: 24px;">
                    ${viewingShortlistOnly ? 'No candidates shortlisted yet.' : 'No eligible students found matching this criteria.'}
                </td>
            </tr>
        `;
        return;
    }

    tbody.innerHTML = students.map(s => `
        <tr>
            <td><strong>${escapeHtml(s.rollNo)}</strong></td>
            <td>${escapeHtml(s.name)}</td>
            <td>${escapeHtml(s.branch)}</td>
            <td><strong>${s.cgpa}</strong></td>
            <td>${s.backlogs}</td>
            <td style="max-width: 180px; font-size: 12px; color: var(--slate-600);">${escapeHtml(s.skills || 'N/A')}</td>
            <td>
                ${s.resumePath ? `
                    <a href="${API_BASE_URL}/students/resume/${s.resumePath}" target="_blank" class="resume-link">
                        📄 View PDF
                    </a>
                ` : '<span style="color: var(--slate-400);">No resume</span>'}
            </td>
            <td>
                ${s.shortlisted ? `
                    <button class="btn btn-sm btn-outline toggle-shortlist-btn"
                            data-student-id="${s.id}"
                            data-action="remove"
                            style="color: var(--danger); border-color: var(--danger-border);">
                        Remove Shortlist
                    </button>
                ` : `
                    <button class="btn btn-sm btn-primary toggle-shortlist-btn"
                            data-student-id="${s.id}"
                            data-action="add">
                        ★ Shortlist
                    </button>
                `}
            </td>
        </tr>
    `).join("");

    // Wire Shortlist / Remove buttons
    tbody.querySelectorAll(".toggle-shortlist-btn").forEach(btn => {
        btn.addEventListener("click", async () => {
            const studentId = parseInt(btn.getAttribute("data-student-id"), 10);
            const action = btn.getAttribute("data-action");

            btn.disabled = true;
            try {
                if (action === "add") {
                    await apiRequest(`/recruiters/requests/${activeRequestId}/shortlist/${studentId}`, {
                        method: "POST"
                    });
                    const target = eligibleStudentsCache.find(s => s.id === studentId);
                    if (target) target.shortlisted = true;
                } else {
                    await apiRequest(`/recruiters/requests/${activeRequestId}/shortlist/${studentId}`, {
                        method: "DELETE"
                    });
                    const target = eligibleStudentsCache.find(s => s.id === studentId);
                    if (target) target.shortlisted = false;
                }
                renderCandidatesTable();
            } catch (err) {
                alert(err.message);
                btn.disabled = false;
            }
        });
    });
}
