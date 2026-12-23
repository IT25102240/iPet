package edu.it25102240.ipet.persistence;

import edu.it25102240.ipet.domain.Verdict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface PredictionRepository extends JpaRepository<Prediction, UUID> {
    Page<Prediction> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<Prediction> findByVerdictOrderByCreatedAtDesc(Verdict verdict, Pageable pageable);

    long countByVerdict(Verdict verdict);

    @Modifying
    @Query("""
        update Prediction p
        set p.feedbackCorrect = :correct, p.feedbackAt = :feedbackAt
        where p.id = :id and p.feedbackCorrect is null
        """)
    int recordFeedbackOnce(@Param("id") UUID id, @Param("correct") boolean correct,
                           @Param("feedbackAt") LocalDateTime feedbackAt);

    @Query("""
        select count(p), avg(p.latencyMs),
               sum(case when p.feedbackCorrect = true then 1 else 0 end),
               count(p.feedbackCorrect)
        from Prediction p
        """)
    List<Object[]> findSummaryAggregate();

    @Query(value = """
        SELECT CAST(created_at AS date), COUNT(*)
        FROM prediction
        WHERE created_at >= :since
        GROUP BY CAST(created_at AS date)
        ORDER BY CAST(created_at AS date)
        """, nativeQuery = true)
    List<Object[]> countDailySince(@Param("since") LocalDateTime since);

    @Query(value = """
        SELECT CASE WHEN confidence >= 1 THEN 9
                    ELSE CAST(FLOOR(confidence * 10) AS INT)
               END AS confidence_bin,
               COUNT(*)
        FROM prediction
        GROUP BY CASE WHEN confidence >= 1 THEN 9
                      ELSE CAST(FLOOR(confidence * 10) AS INT)
                 END
        ORDER BY confidence_bin
        """, nativeQuery = true)
    List<Object[]> countConfidenceBins();
}
