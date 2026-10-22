
package com.pms.App.model;

public class Recruiter {

    private int id;
    private String companyName;
    private String designation;
    private String companyWebsite;
    private String companyAddress;
    private String contactNumber;
    private String verificationStatus;

    public Recruiter() {
    }

    public Recruiter(int id, String companyName, String designation,
                     String companyWebsite, String companyAddress,
                     String contactNumber, String verificationStatus) {
        this.id = id;
        this.companyName = companyName;
        this.designation = designation;
        this.companyWebsite = companyWebsite;
        this.companyAddress = companyAddress;
        this.contactNumber = contactNumber;
        this.verificationStatus = verificationStatus;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getCompanyWebsite() {
        return companyWebsite;
    }

    public void setCompanyWebsite(String companyWebsite) {
        this.companyWebsite = companyWebsite;
    }

    public String getCompanyAddress() {
        return companyAddress;
    }

    public void setCompanyAddress(String companyAddress) {
        this.companyAddress = companyAddress;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }
}
