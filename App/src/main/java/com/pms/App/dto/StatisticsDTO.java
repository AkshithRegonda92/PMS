package com.pms.App.dto;

import java.util.List;

public class StatisticsDTO {
    private int totalStudents;
    private int placedStudents;
    private int unplacedStudents;
    private double placementRate;
    private double averagePackageLpa;
    private double highestPackageLpa;

    private int totalDrives;
    private int totalRequests;
    private int totalApplications;

    private List<DepartmentStat> departmentStats;
    private List<CompanyStat> companyStats;

    public static class DepartmentStat {
        private String department;
        private int totalStudents;
        private int placedStudents;
        private double placementRate;
        private double averagePackageLpa;

        public DepartmentStat() {}

        public DepartmentStat(String department, int totalStudents, int placedStudents, double placementRate, double averagePackageLpa) {
            this.department = department;
            this.totalStudents = totalStudents;
            this.placedStudents = placedStudents;
            this.placementRate = placementRate;
            this.averagePackageLpa = averagePackageLpa;
        }

        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }

        public int getTotalStudents() { return totalStudents; }
        public void setTotalStudents(int totalStudents) { this.totalStudents = totalStudents; }

        public int getPlacedStudents() { return placedStudents; }
        public void setPlacedStudents(int placedStudents) { this.placedStudents = placedStudents; }

        public double getPlacementRate() { return placementRate; }
        public void setPlacementRate(double placementRate) { this.placementRate = placementRate; }

        public double getAveragePackageLpa() { return averagePackageLpa; }
        public void setAveragePackageLpa(double averagePackageLpa) { this.averagePackageLpa = averagePackageLpa; }
    }

    public static class CompanyStat {
        private String companyName;
        private int placedCount;
        private double averagePackageLpa;
        private double highestPackageLpa;

        public CompanyStat() {}

        public CompanyStat(String companyName, int placedCount, double averagePackageLpa, double highestPackageLpa) {
            this.companyName = companyName;
            this.placedCount = placedCount;
            this.averagePackageLpa = averagePackageLpa;
            this.highestPackageLpa = highestPackageLpa;
        }

        public String getCompanyName() { return companyName; }
        public void setCompanyName(String companyName) { this.companyName = companyName; }

        public int getPlacedCount() { return placedCount; }
        public void setPlacedCount(int placedCount) { this.placedCount = placedCount; }

        public double getAveragePackageLpa() { return averagePackageLpa; }
        public void setAveragePackageLpa(double averagePackageLpa) { this.averagePackageLpa = averagePackageLpa; }

        public double getHighestPackageLpa() { return highestPackageLpa; }
        public void setHighestPackageLpa(double highestPackageLpa) { this.highestPackageLpa = highestPackageLpa; }
    }

    public StatisticsDTO() {}

    public int getTotalStudents() { return totalStudents; }
    public void setTotalStudents(int totalStudents) { this.totalStudents = totalStudents; }

    public int getPlacedStudents() { return placedStudents; }
    public void setPlacedStudents(int placedStudents) { this.placedStudents = placedStudents; }

    public int getUnplacedStudents() { return unplacedStudents; }
    public void setUnplacedStudents(int unplacedStudents) { this.unplacedStudents = unplacedStudents; }

    public double getPlacementRate() { return placementRate; }
    public void setPlacementRate(double placementRate) { this.placementRate = placementRate; }

    public double getAveragePackageLpa() { return averagePackageLpa; }
    public void setAveragePackageLpa(double averagePackageLpa) { this.averagePackageLpa = averagePackageLpa; }

    public double getHighestPackageLpa() { return highestPackageLpa; }
    public void setHighestPackageLpa(double highestPackageLpa) { this.highestPackageLpa = highestPackageLpa; }

    public int getTotalDrives() { return totalDrives; }
    public void setTotalDrives(int totalDrives) { this.totalDrives = totalDrives; }

    public int getTotalRequests() { return totalRequests; }
    public void setTotalRequests(int totalRequests) { this.totalRequests = totalRequests; }

    public int getTotalApplications() { return totalApplications; }
    public void setTotalApplications(int totalApplications) { this.totalApplications = totalApplications; }

    public List<DepartmentStat> getDepartmentStats() { return departmentStats; }
    public void setDepartmentStats(List<DepartmentStat> departmentStats) { this.departmentStats = departmentStats; }

    public List<CompanyStat> getCompanyStats() { return companyStats; }
    public void setCompanyStats(List<CompanyStat> companyStats) { this.companyStats = companyStats; }
}
