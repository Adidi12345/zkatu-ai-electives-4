package kz.zkatu.electives.dto;

import java.util.List;

public class CourseDto {
    private Long id;
    private String code;
    private String titleKk;
    private String titleRu;
    private String titleEn;
    private String institute;
    private int credits;
    private String semester;
    private String prerequisiteCode;
    private boolean prerequisiteMet;
    private String descriptionKk;
    private String descriptionRu;
    private String descriptionEn;
    private String careerOutcome;
    private List<String> tags;
    private int matchScore;
    private int instituteWeightScore;
    private int interestWeightScore;
    private int careerWeightScore;
    private int readinessWeightScore;
    private String aiReason;
    private boolean favorite;
    private boolean enrolled;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getTitleKk() { return titleKk; }
    public void setTitleKk(String titleKk) { this.titleKk = titleKk; }
    public String getTitleRu() { return titleRu; }
    public void setTitleRu(String titleRu) { this.titleRu = titleRu; }
    public String getTitleEn() { return titleEn; }
    public void setTitleEn(String titleEn) { this.titleEn = titleEn; }
    public String getInstitute() { return institute; }
    public void setInstitute(String institute) { this.institute = institute; }
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    public String getPrerequisiteCode() { return prerequisiteCode; }
    public void setPrerequisiteCode(String prerequisiteCode) { this.prerequisiteCode = prerequisiteCode; }
    public boolean isPrerequisiteMet() { return prerequisiteMet; }
    public void setPrerequisiteMet(boolean prerequisiteMet) { this.prerequisiteMet = prerequisiteMet; }
    public String getDescriptionKk() { return descriptionKk; }
    public void setDescriptionKk(String descriptionKk) { this.descriptionKk = descriptionKk; }
    public String getDescriptionRu() { return descriptionRu; }
    public void setDescriptionRu(String descriptionRu) { this.descriptionRu = descriptionRu; }
    public String getDescriptionEn() { return descriptionEn; }
    public void setDescriptionEn(String descriptionEn) { this.descriptionEn = descriptionEn; }
    public String getCareerOutcome() { return careerOutcome; }
    public void setCareerOutcome(String careerOutcome) { this.careerOutcome = careerOutcome; }
    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }
    public int getMatchScore() { return matchScore; }
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }
    public int getInstituteWeightScore() { return instituteWeightScore; }
    public void setInstituteWeightScore(int instituteWeightScore) { this.instituteWeightScore = instituteWeightScore; }
    public int getInterestWeightScore() { return interestWeightScore; }
    public void setInterestWeightScore(int interestWeightScore) { this.interestWeightScore = interestWeightScore; }
    public int getCareerWeightScore() { return careerWeightScore; }
    public void setCareerWeightScore(int careerWeightScore) { this.careerWeightScore = careerWeightScore; }
    public int getReadinessWeightScore() { return readinessWeightScore; }
    public void setReadinessWeightScore(int readinessWeightScore) { this.readinessWeightScore = readinessWeightScore; }
    public String getAiReason() { return aiReason; }
    public void setAiReason(String aiReason) { this.aiReason = aiReason; }
    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }
    public boolean isEnrolled() { return enrolled; }
    public void setEnrolled(boolean enrolled) { this.enrolled = enrolled; }
}
