package kz.zkatu.electives;

import com.fasterxml.jackson.databind.ObjectMapper;
import kz.zkatu.electives.dto.CourseUpsertRequest;
import kz.zkatu.electives.dto.RecommendationRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ZkatuElectivesAuditTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void test01_CatalogAndFlywaySeedLoaded() throws Exception {
        mockMvc.perform(get("/api/electives"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(8))))
                .andExpect(jsonPath("$[0].code", notNullValue()));
    }

    @Test
    void test02_RoleBasedAuthorizationAndSecurity() throws Exception {
        // Unauthenticated user blocked from student and admin APIs
        mockMvc.perform(get("/api/student/plan"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/admin/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "student1", roles = {"STUDENT"})
    void test03_StudentBlockedFromAdminEndpoints() throws Exception {
        CourseUpsertRequest req = new CourseUpsertRequest();
        req.setCode("IT-9999");
        req.setTitleKk("Тест");
        req.setTitleRu("Тест");
        req.setTitleEn("Test");
        req.setInstitute("IT");
        req.setCredits(5);
        req.setSemester("5-семестр");
        req.setDescriptionKk("Desc");
        req.setDescriptionRu("Desc");
        req.setDescriptionEn("Desc");
        req.setCareerOutcome("Dev");
        req.setTags("ai");

        mockMvc.perform(post("/api/admin/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "student1", roles = {"STUDENT"})
    void test04_WeightedRecommendationScoringAndHistoryPersistence() throws Exception {
        RecommendationRequest req = new RecommendationRequest();
        req.setInstitute("Ақпараттық технологиялар институты");
        req.setInterests(List.of("ai", "data", "programming", "analytics"));
        req.setCareerGoal("Data Scientist");
        req.setLang("kk");

        mockMvc.perform(post("/api/electives/recommend")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code", is("IT-3401")))
                .andExpect(jsonPath("$[0].instituteWeightScore", is(30)))
                .andExpect(jsonPath("$[0].interestWeightScore", is(40)))
                .andExpect(jsonPath("$[0].careerWeightScore", is(20)))
                .andExpect(jsonPath("$[0].readinessWeightScore", is(10)))
                .andExpect(jsonPath("$[0].matchScore", is(100)));

        // Verify history persisted in DB
        mockMvc.perform(get("/api/student/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].topCourseCode", is("IT-3401")));
    }

    @Test
    @WithMockUser(username = "student1", roles = {"STUDENT"})
    void test05_MandatoryPrerequisiteRestriction() throws Exception {
        // IT-4501 requires IT-3401 which student1 hasn't completed yet
        mockMvc.perform(post("/api/student/plan/IT-4501"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("Mandatory prerequisite not met: IT-3401")));

        // Enroll prerequisite IT-3401 first -> succeeds
        mockMvc.perform(post("/api/student/plan/IT-3401"))
                .andExpect(status().isOk());

        // Now IT-4501 succeeds
        mockMvc.perform(post("/api/student/plan/IT-4501"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @WithMockUser(username = "student1", roles = {"STUDENT"})
    void test06_Strict25CreditMaximumLimit() throws Exception {
        // Enroll 5 courses x 5 credits = 25 credits
        for (String code : List.of("IT-3401", "IT-3405", "AG-3202", "PE-3310", "EC-3108")) {
            mockMvc.perform(post("/api/student/plan/" + code))
                    .andExpect(status().isOk());
        }

        // 6th course (30 credits) MUST fail
        mockMvc.perform(post("/api/student/plan/VT-3504"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("Credit limit exceeded: maximum allowed is 25")));

        // Remove one course and re-add succeeds
        mockMvc.perform(delete("/api/student/plan/EC-3108"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/student/plan/VT-3504"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));
    }

    @Test
    @WithMockUser(username = "student1", roles = {"STUDENT"})
    void test07_FavoritesAndPdfUnicodeGeneration() throws Exception {
        mockMvc.perform(post("/api/student/favorites/IT-3401"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.favorite", is(true)));

        mockMvc.perform(get("/api/student/favorites"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code", is("IT-3401")));

        mockMvc.perform(post("/api/student/plan/IT-3401"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/student/plan/pdf").param("lang", "kk"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void test08_AdminCrudOperationsAndValidation() throws Exception {
        // Invalid payload triggers 400 validation
        CourseUpsertRequest invalid = new CourseUpsertRequest();
        invalid.setCode("bad_code");
        mockMvc.perform(post("/api/admin/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        // Valid creation
        CourseUpsertRequest valid = new CourseUpsertRequest();
        valid.setCode("IT-3999");
        valid.setTitleKk("Кванталық есептеулер");
        valid.setTitleRu("Квантовые вычисления");
        valid.setTitleEn("Quantum Computing");
        valid.setInstitute("Ақпараттық технологиялар институты");
        valid.setCredits(5);
        valid.setSemester("6-семестр");
        valid.setDescriptionKk("Сипаттама");
        valid.setDescriptionRu("Описание");
        valid.setDescriptionEn("Description");
        valid.setCareerOutcome("Quantum Researcher");
        valid.setTags("ai,programming");

        String createdJson = mockMvc.perform(post("/api/admin/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(valid)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code", is("IT-3999")))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(createdJson).get("id").asLong();

        // Update
        valid.setCredits(4);
        mockMvc.perform(put("/api/admin/courses/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(valid)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.credits", is(4)));

        // Delete
        mockMvc.perform(delete("/api/admin/courses/" + id))
                .andExpect(status().isNoContent());
    }
}
