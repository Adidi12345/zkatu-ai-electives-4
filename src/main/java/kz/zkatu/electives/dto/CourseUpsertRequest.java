package kz.zkatu.electives.dto;

import jakarta.validation.constraints.*;

public class CourseUpsertRequest {
    @NotBlank(message = "Course code is required")
    @Pattern(regexp = "^[A-Z]{2,4}-[0-9]{3,4}$", message = "Code must follow format like IT-3401")
    private String code;

    @NotBlank(message = "Kazakh title is required")
    @Size(max = 255)
    private String titleKk;

    @NotBlank(message = "Russian title is required")
    @Size(max = 255)
    private String titleRu;

    @NotBlank(message = "English title is required")
    @Size(max = 255)
    private String titleEn;

    @NotBlank(message = "Institute is required")
    private String institute;

    @Min(value = 1, message = "Credits must be at least 1")
    @Max(value = 15, message = "Credits cannot exceed 15")
    private int credits;

    @NotBlank(message = "Semester is required")
    private String semester;

    @Size(max = 32)
    private String prerequisiteCode;

    @NotBlank(message = "Kazakh description is required")
    private String descriptionKk;

    @NotBlank(message = "Russian description is required")
    private String descriptionRu;

    @NotBlank(message = "English description is required")
    private String descriptionEn;

    @NotBlank(message = "Career outcome is required")
    private String careerOutcome;

    @NotBlank(message = "Tags are required")
    private String tags;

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
    public String getDescriptionKk() { return descriptionKk; }
    public void setDescriptionKk(String descriptionKk) { this.descriptionKk = descriptionKk; }
    public String getDescriptionRu() { return descriptionRu; }
    public void setDescriptionRu(String descriptionRu) { this.descriptionRu = descriptionRu; }
    public String getDescriptionEn() { return descriptionEn; }
    public void setDescriptionEn(String descriptionEn) { this.descriptionEn = descriptionEn; }
    public String getCareerOutcome() { return careerOutcome; }
    public void setCareerOutcome(String careerOutcome) { this.careerOutcome = careerOutcome; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
}
