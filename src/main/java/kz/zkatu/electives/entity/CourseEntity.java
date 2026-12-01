package kz.zkatu.electives.entity;

import jakarta.persistence.*;
import java.util.Arrays;
import java.util.List;

@Entity
@Table(name = "courses")
public class CourseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 32)
    private String code;

    @Column(name = "title_kk", nullable = false)
    private String titleKk;

    @Column(name = "title_ru", nullable = false)
    private String titleRu;

    @Column(name = "title_en", nullable = false)
    private String titleEn;

    @Column(nullable = false, length = 150)
    private String institute;

    @Column(nullable = false)
    private int credits;

    @Column(nullable = false, length = 50)
    private String semester;

    @Column(name = "prerequisite_code", length = 32)
    private String prerequisiteCode;

    @Column(name = "description_kk", nullable = false, columnDefinition = "TEXT")
    private String descriptionKk;

    @Column(name = "description_ru", nullable = false, columnDefinition = "TEXT")
    private String descriptionRu;

    @Column(name = "description_en", nullable = false, columnDefinition = "TEXT")
    private String descriptionEn;

    @Column(name = "career_outcome", nullable = false)
    private String careerOutcome;

    @Column(nullable = false, length = 500)
    private String tags;

    public List<String> getTagList() {
        if (tags == null || tags.isBlank()) return List.of();
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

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
