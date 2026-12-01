package kz.zkatu.electives.repository;

import kz.zkatu.electives.entity.StudentEnrollmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudentEnrollmentRepository extends JpaRepository<StudentEnrollmentEntity, Long> {
    List<StudentEnrollmentEntity> findByUserIdOrderBySelectedAtAsc(Long userId);
    Optional<StudentEnrollmentEntity> findByUserIdAndCourseCodeIgnoreCase(Long userId, String code);
}
