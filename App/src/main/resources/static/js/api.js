// Placement Portal API Client
const API_BASE_URL = window.location.port === "8080" ? "" : "http://localhost:8080";

async function apiRequest(path, options = {}) {
    const isFormData = options.body instanceof FormData;

    const headers = { ...options.headers };
    if (!isFormData && options.body && typeof options.body === "string") {
        headers["Content-Type"] = "application/json";
    }

    const response = await fetch(`${API_BASE_URL}${path}`, {
        ...options,
        credentials: "include",
        headers
    });

    const contentType = response.headers.get("content-type");
    let data;
    if (contentType && contentType.includes("application/json")) {
        data = await response.json();
    } else {
        data = await response.text();
    }

    if (!response.ok) {
        let message = "Request failed.";
        if (typeof data === "object" && data !== null) {
            message = data.error || data.message || JSON.stringify(data);
        } else if (data) {
            message = data;
        }
        throw new Error(message);
    }

    return data;
}

// Authentication & Session Guard for Dashboards
async function checkAuth(expectedRole) {
    try {
        const user = await apiRequest("/auth/me");
        if (expectedRole && user.role !== expectedRole) {
            // Redirect to appropriate dashboard based on actual role
            if (user.role === "STUDENT") {
                window.location.href = "student-dashboard.html";
            } else if (user.role === "RECRUITER") {
                window.location.href = "recruiter-dashboard.html";
            } else if (user.role === "OFFICER") {
                window.location.href = "officer-dashboard.html";
            }
            return null;
        }
        return user;
    } catch (err) {
        window.location.href = "index.html";
        return null;
    }
}

async function handleLogout() {
    try {
        await apiRequest("/logout", { method: "POST" });
    } catch (e) {
        console.error(e);
    } finally {
        window.location.href = "index.html";
    }
}

function escapeHtml(value) {
    if (value === null || value === undefined) return "";
    return String(value).replace(/[&<>"']/g, c => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[c]);
}

function formatDate(dateStr) {
    if (!dateStr) return "N/A";
    const d = new Date(dateStr);
    return isNaN(d) ? dateStr : d.toLocaleDateString("en-IN", { day: "numeric", month: "short", year: "numeric" });
}
