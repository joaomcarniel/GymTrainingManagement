package ie.dbs.gymtrainingmanagement.Login;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LoginRepository extends JpaRepository<Login, Long> {

    Optional<Login> findByUserNameIgnoreCase(String userName);

    boolean existsByUserNameIgnoreCase(String userName);
}
