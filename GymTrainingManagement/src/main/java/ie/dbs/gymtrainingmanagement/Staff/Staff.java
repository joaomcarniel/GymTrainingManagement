package ie.dbs.gymtrainingmanagement.Staff;

import ie.dbs.gymtrainingmanagement.Gym.Gym;
import ie.dbs.gymtrainingmanagement.Login.Login;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "staff")
@Getter
@Setter
public class Staff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "job_title", nullable = false, length = 100)
    private String jobTitle;

    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    // Optional: the gym where this person works. Empty for head office or people who work at every gym.
    @ManyToOne
    @JoinColumn(name = "gym_id")
    private Gym gym;

    // Optional: a staff member only needs a login if they will sign in to the system.
    @OneToOne
    @JoinColumn(name = "login_id", unique = true)
    private Login login;

    public Staff() {
    }

    public Staff(String fullName, String email, String phone, String jobTitle,
                 LocalDate hireDate, boolean active, Gym gym, Login login) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.jobTitle = jobTitle;
        this.hireDate = hireDate;
        this.active = active;
        this.gym = gym;
        this.login = login;
    }
}
