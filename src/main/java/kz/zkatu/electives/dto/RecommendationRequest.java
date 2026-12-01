package kz.zkatu.electives.dto;

import jakarta.validation.constraints.Size;
import java.util.List;

public class RecommendationRequest {
    @Size(max = 150)
    private String institute;

    @Size(max = 200)
    private String careerGoal;

    @Size(max = 15)
    private List<String> interests;

    @Size(max = 5)
    private String lang = "kk";

    public String getInstitute() { return institute; }
    public void setInstitute(String institute) { this.institute = institute; }
    public String getCareerGoal() { return careerGoal; }
    public void setCareerGoal(String careerGoal) { this.careerGoal = careerGoal; }
    public List<String> getInterests() { return interests; }
    public void setInterests(List<String> interests) { this.interests = interests; }
    public String getLang() { return lang; }
    public void setLang(String lang) { this.lang = lang; }
}
