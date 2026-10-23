
const requestsContainer = document.getElementById("requestsContainer");
const requestsMessage = document.getElementById("requestsMessage");
const refreshButton = document.getElementById("refreshButton");

async function loadRequests() {
    requestsContainer.innerHTML = "<p>Loading your requests...</p>";
    requestsMessage.textContent = "";

    refreshButton.disabled = true;

    try {
        const requests = await apiRequest("/placement-requests/my");

        if (!Array.isArray(requests) || requests.length === 0) {
            requestsContainer.innerHTML = "<p>You haven't submitted any placement requests yet.</p>";
            return;
        }

        requestsContainer.innerHTML = requests.map(request => `
            <article class="request-item">
                <h3>${escapeHtml(request.company || "Company not specified")}</h3>
                <p><strong>Job role:</strong> ${escapeHtml(request.jobRole || "Not specified")}</p>
                <p><strong>Openings:</strong> ${request.openings ?? "Not specified"}</p>
                <p><strong>Minimum CGPA:</strong> ${request.minCgpa ?? "Not specified"}</p>
                <p><strong>Required skills:</strong> ${escapeHtml(request.requiredSkills || "Not specified")}</p>
                <p><strong>Eligible branches:</strong> ${escapeHtml(request.eligibleBranches || "Not specified")}</p>
                <p><strong>Status:</strong> ${escapeHtml(request.status || "Pending")}</p>
                <p><strong>Request ID:</strong> ${request.id ?? "Not available"}</p>
            </article>
        `).join("");
    } catch (error) {
        requestsContainer.innerHTML = "";
        requestsMessage.textContent = error.message;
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

refreshButton.addEventListener("click", loadRequests);

loadRequests();
