package com.pms.App.model;

import com.pms.App.enums.Branch;

import java.io.File;

public class Student extends User
{
    private String rollNo;
    private String program;
    private Branch branch;
    private int yearOfGraduation;
    private double cgpa;
    private int backlogs;
    private String skills;
    private String resumePath;
    private boolean placed;
    private PlacementDetails placementDetails;

    public String getRollNo() {
        return rollNo;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public Branch getBranch() {
        return branch;
    }

    public void setBranch(Branch branch) {
        this.branch = branch;
    }

    public int getYearOfGraduation() {
        return yearOfGraduation;
    }

    public void setYearOfGraduation(int yearOfGraduation) {
        this.yearOfGraduation = yearOfGraduation;
    }

    public double getCgpa() {
        return cgpa;
    }

    public void setCgpa(double cgpa) {
        this.cgpa = cgpa;
    }

    public int getBacklogs() {
        return backlogs;
    }

    public void setBacklogs(int backlogs) {
        this.backlogs = backlogs;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getResumePath() {
        return resumePath;
    }

    public void setResumePath(String resumePath) {
        this.resumePath = resumePath;
    }

    public boolean isPlaced() {
        return placed;
    }

    public void setPlaced(boolean placed) {
        this.placed = placed;
    }

    public PlacementDetails getPlacementDetails() {
        return placementDetails;
    }

    public void setPlacementDetails(PlacementDetails placementDetails) {
        this.placementDetails = placementDetails;
    }

    public Student(String rollNo, String program, Branch branch, int yearOfGraduation, double cgpa, int backlogs, String skills, String resumePath, boolean placed, PlacementDetails placementDetails) {
        this.rollNo = rollNo;
        this.program = program;
        this.branch = branch;
        this.yearOfGraduation = yearOfGraduation;
        this.cgpa = cgpa;
        this.backlogs = backlogs;
        this.skills = skills;
        this.resumePath = resumePath;
        this.placed = placed;
        this.placementDetails = placementDetails;
    }

    public Student() {
        super();
    }
}
