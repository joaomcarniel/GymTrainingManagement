package ie.dbs.gymtrainingmanagement.Role;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByDescriptionIgnoreCase(String description);
}
