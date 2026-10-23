
const logoutButton = document.getElementById("studentLogout");
const studentMessage = document.getElementById("studentMessage");

const viewDrivesButton = document.getElementById("viewDrivesButton");
const viewApplicationsButton = document.getElementById("viewApplicationsButton");

viewDrivesButton.addEventListener("click", () => {
    studentMessage.textContent =
        "Placement drives will be available here once we connect the backend.";
});

viewApplicationsButton.addEventListener("click", () => {
    studentMessage.textContent =
        "Your applications will appear here once we connect the backend.";
});

logoutButton.addEventListener("click", async () => {
    logoutButton.disabled = true;
    studentMessage.textContent = "Logging out...";

    try {
        await apiRequest("/logout", {
            method: "POST"
        });

        window.location.href = "index.html";
    } catch (error) {
        studentMessage.textContent = error.message;
        logoutButton.disabled = false;
    }
});
