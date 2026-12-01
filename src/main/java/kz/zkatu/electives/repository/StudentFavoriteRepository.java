package kz.zkatu.electives.repository;

import kz.zkatu.electives.entity.StudentFavoriteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudentFavoriteRepository extends JpaRepository<StudentFavoriteEntity, Long> {
    List<StudentFavoriteEntity> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<StudentFavoriteEntity> findByUserIdAndCourseCodeIgnoreCase(Long userId, String code);
}
