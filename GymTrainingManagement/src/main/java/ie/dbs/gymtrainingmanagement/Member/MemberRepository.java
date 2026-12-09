package ie.dbs.gymtrainingmanagement.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;

import ie.dbs.gymtrainingmanagement.Login.Login;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {

    @Query("select m from Member m join fetch m.gym left join fetch m.login order by m.fullName")
    List<Member> findAllWithDetails();

    // The member whose login has this user name (a login is linked to at most one member).
    Optional<Member> findByLoginUserNameIgnoreCase(String userName);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    // How many OTHER members already use this login (pass -1 when creating a new member).
    @Query("select count(m) from Member m where m.login = :login and m.id <> :memberId")
    long countOtherMembersUsingLogin(@Param("login") Login login, @Param("memberId") Long memberId);

    // A login belongs to either a member or a staff member, never both.
    @Query("select count(s) from Staff s where s.login = :login")
    long countStaffUsingLogin(@Param("login") Login login);

    // Logins not linked to any member or staff member, plus the one of the member being edited.
    @Query("select l from Login l where " +
            "not exists (select m.id from Member m where m.login = l and m.id <> :memberId) " +
            "and not exists (select s.id from Staff s where s.login = l) " +
            "order by l.userName")
    List<Login> findAvailableLogins(@Param("memberId") Long memberId);

    @Query(
            value = """
                SELECT m
                FROM Member m
                LEFT JOIN FETCH m.gym
                LEFT JOIN FETCH m.login
                """,
            countQuery = """
                SELECT COUNT(m)
                FROM Member m
                """
    )
    Page<Member> findAllWithDetails(Pageable pageable);
}
