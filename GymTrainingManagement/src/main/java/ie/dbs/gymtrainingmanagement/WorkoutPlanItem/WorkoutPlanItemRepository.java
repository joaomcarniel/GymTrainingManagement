package ie.dbs.gymtrainingmanagement.WorkoutPlanItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface WorkoutPlanItemRepository extends JpaRepository<WorkoutPlanItem, Long> {

    @Query(
            value = """
                SELECT i
                FROM WorkoutPlanItem i
                JOIN FETCH i.exercise e
                WHERE i.workoutPlan.id = :planId
                ORDER BY i.orderIndex, i.id
                """,
            countQuery = """
                SELECT COUNT(i)
                FROM WorkoutPlanItem i
                WHERE i.workoutPlan.id = :planId
                """
    )
    Page<WorkoutPlanItem> findByPlanIdWithDetails(
            @Param("planId") Long planId,
            Pageable pageable);

    @Query("select i from WorkoutPlanItem i join fetch i.exercise e " +
            "where i.workoutPlan.id = :planId order by i.orderIndex, i.id")
    List<WorkoutPlanItem> findByPlanIdWithDetails(@Param("planId") Long planId);

    @Query("select coalesce(max(i.orderIndex), 0) from WorkoutPlanItem i where i.workoutPlan.id = :planId")
    Integer findMaxOrderIndex(@Param("planId") Long planId);

    @Modifying
    @Query("delete from WorkoutPlanItem i where i.workoutPlan.id = :planId")
    void deleteAllByWorkoutPlanId(@Param("planId") Long planId);
}
