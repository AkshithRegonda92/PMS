const loginForm = document.getElementById("loginForm");
const loginAlert = document.getElementById("loginAlert");

loginForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;
    const button = loginForm.querySelector("button[type='submit']");

    loginAlert.style.display = "none";
    loginAlert.textContent = "";
    button.disabled = true;
    button.textContent = "Signing in...";

    try {
        const result = await apiRequest("/login", {
            method: "POST",
            body: JSON.stringify({ email, password })
        });

        // Determine target dashboard based on actual role from backend
        const role = result.role;
        if (role === "RECRUITER") {
            window.location.href = "recruiter-dashboard.html";
        } else if (role === "OFFICER") {
            window.location.href = "officer-dashboard.html";
        } else if (role === "STUDENT") {
            window.location.href = "student-dashboard.html";
        } else {
            window.location.href = "student-dashboard.html";
        }
    } catch (error) {
        loginAlert.textContent = error.message;
        loginAlert.style.display = "block";
    } finally {
        button.disabled = false;
        button.textContent = "Sign In";
    }
});
