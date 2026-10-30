package com.pms.App.dto;

import com.pms.App.model.PlacementDrive;

public class DriveWithEligibilityDTO {
    private PlacementDrive drive;
    private boolean eligible;
    private String eligibilityReason;
    private boolean alreadyApplied;
    private String applicationStatus;

    public DriveWithEligibilityDTO() {}

    public DriveWithEligibilityDTO(PlacementDrive drive, boolean eligible, String eligibilityReason, boolean alreadyApplied, String applicationStatus) {
        this.drive = drive;
        this.eligible = eligible;
        this.eligibilityReason = eligibilityReason;
        this.alreadyApplied = alreadyApplied;
        this.applicationStatus = applicationStatus;
    }

    public PlacementDrive getDrive() { return drive; }
    public void setDrive(PlacementDrive drive) { this.drive = drive; }

    public boolean isEligible() { return eligible; }
    public void setEligible(boolean eligible) { this.eligible = eligible; }

    public String getEligibilityReason() { return eligibilityReason; }
    public void setEligibilityReason(String eligibilityReason) { this.eligibilityReason = eligibilityReason; }

    public boolean isAlreadyApplied() { return alreadyApplied; }
    public void setAlreadyApplied(boolean alreadyApplied) { this.alreadyApplied = alreadyApplied; }

    public String getApplicationStatus() { return applicationStatus; }
    public void setApplicationStatus(String applicationStatus) { this.applicationStatus = applicationStatus; }
}
