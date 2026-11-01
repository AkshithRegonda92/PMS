
const requestForm = document.getElementById("requestForm");
const requestMessage = document.getElementById("requestMessage");
const submitButton = document.getElementById("submitButton");

requestForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const request = {
        company: document.getElementById("company").value.trim(),
        jobRole: document.getElementById("jobRole").value.trim(),
        salary: Number(document.getElementById("salary").value),
        openings: Number(document.getElementById("openings").value),
        minCgpa: Number(document.getElementById("minCgpa").value),
        eligibleBranches: document.getElementById("eligibleBranches").value.trim(),
        requiredSkills: document.getElementById("requiredSkills").value.trim(),
        jobDescription: document.getElementById("jobDescription").value.trim()
    };

    requestMessage.textContent = "";
    requestMessage.style.color = "#b42318";
    submitButton.disabled = true;
    submitButton.textContent = "Submitting...";

    try {
        await apiRequest("/placement-requests", {
            method: "POST",
            body: JSON.stringify(request)
        });

        requestMessage.style.color = "#16803c";
        requestMessage.textContent = "Placement request submitted successfully.";
        requestForm.reset();
    } catch (error) {
        requestMessage.textContent = error.message;
    } finally {
        submitButton.disabled = false;
        submitButton.textContent = "Submit Request";
    }
});
