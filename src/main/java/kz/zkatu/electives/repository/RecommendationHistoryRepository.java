package kz.zkatu.electives.repository;

import kz.zkatu.electives.entity.RecommendationHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecommendationHistoryRepository extends JpaRepository<RecommendationHistoryEntity, Long> {
    List<RecommendationHistoryEntity> findTop20ByUserIdOrderByCreatedAtDesc(Long userId);
}
