const logoutButton = document.getElementById("logoutButton");
const dashboardMessage = document.getElementById("dashboardMessage");

logoutButton.addEventListener("click", async function () {
    logoutButton.disabled = true;
    dashboardMessage.textContent = "";

    try {
        await apiRequest("/logout", {
            method: "POST"
        });

        window.location.href = "index.html";
    } catch (error) {
        dashboardMessage.textContent = error.message;
        logoutButton.disabled = false;
    }
});
