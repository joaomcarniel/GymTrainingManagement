package ie.dbs.gymtrainingmanagement.WorkoutPlan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkoutPlanRepository extends JpaRepository<WorkoutPlan, Long> {

    @Query(
            value = """
        SELECT p
        FROM WorkoutPlan p
        LEFT JOIN FETCH p.member
        """,
            countQuery = """
        SELECT COUNT(p)
        FROM WorkoutPlan p
        """
    )
    Page<WorkoutPlan> findAllWithDetails(Pageable pageable);


    @Query(
            value = """
        SELECT p
        FROM WorkoutPlan p
        LEFT JOIN FETCH p.member
        WHERE p.member.id = :memberId
        """,
            countQuery = """
        SELECT COUNT(p)
        FROM WorkoutPlan p
        WHERE p.member.id = :memberId
        """
    )
    Page<WorkoutPlan> findByMemberIdWithDetails(
            @Param("memberId") Long memberId,
            Pageable pageable);

    @Query("""
    SELECT p
    FROM WorkoutPlan p
    LEFT JOIN FETCH p.member
    WHERE p.member.id = :memberId
    """)
    List<WorkoutPlan> findByMemberIdWithDetails(@Param("memberId") Long memberId);
}
