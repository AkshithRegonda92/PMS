
const loginForm = document.getElementById("loginForm");
const loginMessage = document.getElementById("loginMessage");

loginForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;
    const selectedRole = document.getElementById("role").value;
    const button = loginForm.querySelector("button[type='submit']");

    loginMessage.textContent = "";
    button.disabled = true;
    button.textContent = "Signing in...";

    try {
        const result = await apiRequest("/login", {
            method: "POST",
            body: JSON.stringify({ email, password })
        });

        if (selectedRole === "RECRUITER") {
            window.location.href = "recruiter-dashboard.html";
        } else if (selectedRole === "OFFICER") {
            window.location.href = "officer-dashboard.html";
        } else {
            window.location.href = "student-dashboard.html";
        }
    } catch (error) {
        loginMessage.textContent = error.message;
    } finally {
        button.disabled = false;
        button.textContent = "Sign in";
    }
});
