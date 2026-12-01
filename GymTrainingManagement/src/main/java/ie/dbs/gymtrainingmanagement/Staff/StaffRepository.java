package ie.dbs.gymtrainingmanagement.Staff;

import ie.dbs.gymtrainingmanagement.Login.Login;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StaffRepository extends JpaRepository<Staff, Long> {

    @Query("select s from Staff s left join fetch s.gym left join fetch s.login order by s.fullName")
    List<Staff> findAllWithDetails();

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    // How many OTHER staff members already use this login (pass -1 when creating a new one).
    @Query("select count(s) from Staff s where s.login = :login and s.id <> :staffId")
    long countOtherStaffUsingLogin(@Param("login") Login login, @Param("staffId") Long staffId);

    // A login belongs to either a member or a staff member, never both.
    @Query("select count(m) from Member m where m.login = :login")
    long countMembersUsingLogin(@Param("login") Login login);

    // Logins not linked to any member or staff member, plus the one of the staff member being edited.
    @Query("select l from Login l where " +
            "not exists (select s.id from Staff s where s.login = l and s.id <> :staffId) " +
            "and not exists (select m.id from Member m where m.login = l) " +
            "order by l.userName")
    List<Login> findAvailableLogins(@Param("staffId") Long staffId);
}
