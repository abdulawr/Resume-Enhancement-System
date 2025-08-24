package com.basit.cz.completespringbootresumeenhancementsystem.dto;

import java.util.List;

public class EnhancedResumeResponse {
    private String personalInfo;
    private String summary;
    private List<String> skills;
    private List<Experience> experience;
    private List<Education> education;
    private List<String> achievements;

    public static class Experience {
        private String company;
        private String position;
        private String duration;
        private List<String> responsibilities;

        // Getters and setters
        public String getCompany() { return company; }
        public void setCompany(String company) { this.company = company; }

        public String getPosition() { return position; }
        public void setPosition(String position) { this.position = position; }

        public String getDuration() { return duration; }
        public void setDuration(String duration) { this.duration = duration; }

        public List<String> getResponsibilities() { return responsibilities; }
        public void setResponsibilities(List<String> responsibilities) { this.responsibilities = responsibilities; }
    }

    public static class Education {
        private String institution;
        private String degree;
        private String year;

        // Getters and setters
        public String getInstitution() { return institution; }
        public void setInstitution(String institution) { this.institution = institution; }

        public String getDegree() { return degree; }
        public void setDegree(String degree) { this.degree = degree; }

        public String getYear() { return year; }
        public void setYear(String year) { this.year = year; }
    }

    // Getters and setters
    public String getPersonalInfo() { return personalInfo; }
    public void setPersonalInfo(String personalInfo) { this.personalInfo = personalInfo; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }

    public List<Experience> getExperience() { return experience; }
    public void setExperience(List<Experience> experience) { this.experience = experience; }

    public List<Education> getEducation() { return education; }
    public void setEducation(List<Education> education) { this.education = education; }

    public List<String> getAchievements() { return achievements; }
    public void setAchievements(List<String> achievements) { this.achievements = achievements; }
}
