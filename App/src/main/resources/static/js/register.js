let isEmailVerified = false;

const emailInput = document.getElementById("email");
const sendOtpBtn = document.getElementById("sendOtpBtn");
const otpGroup = document.getElementById("otpGroup");
const otpInput = document.getElementById("otp");
const verifyOtpBtn = document.getElementById("verifyOtpBtn");
const otpHint = document.getElementById("otpHint");
const submitRegisterBtn = document.getElementById("submitRegisterBtn");
const registerAlert = document.getElementById("registerAlert");
const registerForm = document.getElementById("registerForm");

sendOtpBtn.addEventListener("click", async () => {
    const email = emailInput.value.trim();
    if (!email) {
        showAlert("Please enter an email address first.", "error");
        return;
    }

    sendOtpBtn.disabled = true;
    sendOtpBtn.textContent = "Sending...";
    hideAlert();

    try {
        await apiRequest("/send-otp", {
            method: "POST",
            body: JSON.stringify({ email })
        });

        otpGroup.style.display = "block";
        otpHint.style.display = "block";
        otpHint.textContent = "OTP sent to your email (or check server console in dev mode).";
        showAlert("OTP has been dispatched. Please enter it below.", "info");
    } catch (err) {
        showAlert(err.message, "error");
    } finally {
        sendOtpBtn.disabled = false;
        sendOtpBtn.textContent = "Resend OTP";
    }
});

verifyOtpBtn.addEventListener("click", async () => {
    const email = emailInput.value.trim();
    const otp = otpInput.value.trim();

    if (!otp) {
        showAlert("Please enter the 6-digit OTP.", "error");
        return;
    }

    verifyOtpBtn.disabled = true;
    verifyOtpBtn.textContent = "Verifying...";
    hideAlert();

    try {
        await apiRequest("/verify-otp", {
            method: "POST",
            body: JSON.stringify({ email, otp })
        });

        isEmailVerified = true;
        emailInput.readOnly = true;
        otpInput.readOnly = true;
        sendOtpBtn.disabled = true;
        verifyOtpBtn.textContent = "Verified ✓";
        verifyOtpBtn.className = "btn btn-success";
        submitRegisterBtn.disabled = false;
        showAlert("Email verified successfully! You can now complete registration.", "success");
    } catch (err) {
        showAlert(err.message, "error");
        verifyOtpBtn.disabled = false;
        verifyOtpBtn.textContent = "Verify OTP";
    }
});

registerForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    if (!isEmailVerified) {
        showAlert("Please verify your email before registering.", "error");
        return;
    }

    const name = document.getElementById("name").value.trim();
    const email = emailInput.value.trim();
    const password = document.getElementById("password").value;
    const role = document.getElementById("role").value;

    submitRegisterBtn.disabled = true;
    submitRegisterBtn.textContent = "Creating Account...";
    hideAlert();

    try {
        const res = await apiRequest("/sign-up", {
            method: "POST",
            body: JSON.stringify({ name, email, password, role })
        });

        showAlert("Account registered successfully! Redirecting to login...", "success");
        setTimeout(() => {
            window.location.href = "index.html";
        }, 1500);
    } catch (err) {
        showAlert(err.message, "error");
        submitRegisterBtn.disabled = false;
        submitRegisterBtn.textContent = "Complete Registration";
    }
});

function showAlert(msg, type = "error") {
    registerAlert.textContent = msg;
    registerAlert.className = `alert alert-${type}`;
    registerAlert.style.display = "block";
}

function hideAlert() {
    registerAlert.textContent = "";
    registerAlert.style.display = "none";
}
