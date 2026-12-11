package ie.dbs.gymtrainingmanagement.Exercise;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExerciseRepository extends JpaRepository<Exercise, Long> {

    @Query("select e from Exercise e left join fetch e.equipment order by e.name")
    List<Exercise> findAllWithDetails();

    @Query(value = "select e from Exercise e left join fetch e.equipment",
            countQuery = "select count(e) from Exercise e")
    Page<Exercise> findPageWithDetails(Pageable pageable);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
