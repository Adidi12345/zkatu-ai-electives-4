package kz.zkatu.electives.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "recommendation_history")
public class RecommendationHistoryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @Column(length = 150)
    private String institute;

    @Column(length = 500)
    private String interests;

    @Column(name = "career_goal")
    private String careerGoal;

    @Column(name = "top_course_code", length = 32)
    private String topCourseCode;

    @Column(name = "top_match_score", nullable = false)
    private int topMatchScore;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public UserEntity getUser() { return user; }
    public void setUser(UserEntity user) { this.user = user; }
    public String getInstitute() { return institute; }
    public void setInstitute(String institute) { this.institute = institute; }
    public String getInterests() { return interests; }
    public void setInterests(String interests) { this.interests = interests; }
    public String getCareerGoal() { return careerGoal; }
    public void setCareerGoal(String careerGoal) { this.careerGoal = careerGoal; }
    public String getTopCourseCode() { return topCourseCode; }
    public void setTopCourseCode(String topCourseCode) { this.topCourseCode = topCourseCode; }
    public int getTopMatchScore() { return topMatchScore; }
    public void setTopMatchScore(int topMatchScore) { this.topMatchScore = topMatchScore; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
