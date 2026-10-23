
const requestsContainer = document.getElementById("officerRequestsContainer");
const officerMessage = document.getElementById("officerMessage");
const refreshButton = document.getElementById("refreshOfficerRequests");
const logoutButton = document.getElementById("officerLogout");

async function loadOfficerRequests() {
    requestsContainer.innerHTML = "<p>Loading placement requests...</p>";
    officerMessage.textContent = "";
    refreshButton.disabled = true;

    try {
        const requests = await apiRequest("/officer/placement-requests");

        if (!Array.isArray(requests) || requests.length === 0) {
            requestsContainer.innerHTML = "<p>No placement requests found.</p>";
            return;
        }

        requestsContainer.innerHTML = requests.map(request => `
            <article class="request-item">
                <h3>${escapeHtml(request.company || "Company not specified")}</h3>
                <p><strong>Job role:</strong> ${escapeHtml(request.jobRole || "Not specified")}</p>
                <p><strong>Salary:</strong> ₹${request.salary ?? "Not specified"}</p>
                <p><strong>Openings:</strong> ${request.openings ?? "Not specified"}</p>
                <p><strong>Minimum CGPA:</strong> ${request.minCgpa ?? "Not specified"}</p>
                <p><strong>Eligible branches:</strong> ${escapeHtml(request.eligibleBranches || "Not specified")}</p>
                <p><strong>Required skills:</strong> ${escapeHtml(request.requiredSkills || "Not specified")}</p>
                <p><strong>Description:</strong> ${escapeHtml(request.jobDescription || "Not provided")}</p>
                <p><strong>Current status:</strong> ${escapeHtml(request.status || "PENDING")}</p>
                <p><strong>Request ID:</strong> ${request.id ?? "Not available"}</p>

                <div class="request-actions">
                    <button
                        type="button"
                        class="primary-button"
                        data-request-id="${request.id}"
                        data-status="APPROVED"
                        ${request.status === "APPROVED" || request.status === "REJECTED" ? "disabled" : ""}>
                        Approve
                    </button>

                    <button
                        type="button"
                        class="primary-button"
                        data-request-id="${request.id}"
                        data-status="REJECTED"
                        ${request.status === "APPROVED" || request.status === "REJECTED" ? "disabled" : ""}>
                        Reject
                    </button>
                </div>
            </article>
        `).join("");
    } catch (error) {
        requestsContainer.innerHTML = "";
        officerMessage.textContent = error.message;
    } finally {
        refreshButton.disabled = false;
    }
}

function escapeHtml(value) {
    return String(value).replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[character]);
}

requestsContainer.addEventListener("click", async function (event) {
    const button = event.target.closest("button[data-request-id]");

    if (!button || button.disabled) {
        return;
    }

    const requestId = button.dataset.requestId;
    const status = button.dataset.status;
    const action = status === "APPROVED" ? "approve" : "reject";

    if (!confirm(`Are you sure you want to ${action} this placement request?`)) {
        return;
    }

    button.disabled = true;
    officerMessage.textContent = "";

    try {
        await apiRequest(`/officer/placement-requests/${requestId}/status`, {
            method: "PUT",
            body: JSON.stringify({ status })
        });

        officerMessage.style.color = "#16803c";
        officerMessage.textContent = `Request #${requestId} ${status.toLowerCase()} successfully.`;

        await loadOfficerRequests();
    } catch (error) {
        officerMessage.style.color = "#b42318";
        officerMessage.textContent = error.message;
        button.disabled = false;
    }
});

refreshButton.addEventListener("click", loadOfficerRequests);

logoutButton.addEventListener("click", async function () {
    logoutButton.disabled = true;
    officerMessage.textContent = "";

    try {
        await apiRequest("/logout", { method: "POST" });
        window.location.href = "index.html";
    } catch (error) {
        officerMessage.textContent = error.message;
        logoutButton.disabled = false;
    }
});

loadOfficerRequests();
