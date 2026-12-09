package ie.dbs.gymtrainingmanagement.GymEquipment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GymEquipmentRepository extends JpaRepository<GymEquipment, Long> {

    // "join fetch" loads gym and equipment in the same query, so the list page does not run one query per row.
    @Query("select ge from GymEquipment ge join fetch ge.gym g join fetch ge.equipment e " +
            "order by g.name, e.name")
    List<GymEquipment> findAllWithDetails();

    @Query("select ge from GymEquipment ge join fetch ge.gym g join fetch ge.equipment e " +
            "where g.id = :gymId order by e.name")
    List<GymEquipment> findByGymIdWithDetails(@Param("gymId") Long gymId);

    boolean existsByGymIdAndEquipmentId(Long gymId, Long equipmentId);


    @Query(
            value = """
                SELECT ge
                FROM GymEquipment ge
                LEFT JOIN FETCH ge.gym
                LEFT JOIN FETCH ge.equipment
                """,
            countQuery = """
                SELECT COUNT(ge)
                FROM GymEquipment ge
                """
    )
    Page<GymEquipment> findAllWithDetails(Pageable pageable);


    @Query(
            value = """
                SELECT ge
                FROM GymEquipment ge
                LEFT JOIN FETCH ge.gym
                LEFT JOIN FETCH ge.equipment
                WHERE ge.gym.id = :gymId
                """,
            countQuery = """
                SELECT COUNT(ge)
                FROM GymEquipment ge
                WHERE ge.gym.id = :gymId
                """
    )
    Page<GymEquipment> findByGymIdWithDetails(
            @Param("gymId") Long gymId,
            Pageable pageable);
}
