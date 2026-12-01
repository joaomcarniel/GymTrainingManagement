package ie.dbs.gymtrainingmanagement.Staff;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
public class StaffForm {

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100,
            message = "Full name must contain between 2 and 100 characters")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email is not valid")
    @Size(max = 150, message = "Email can have at most 150 characters")
    private String email;

    @Pattern(regexp = "^$|^[0-9+()\\s-]{7,20}$",
            message = "Phone must have 7 to 20 characters (digits, spaces, +, - and brackets)")
    private String phone;

    @NotBlank(message = "Job title is required")
    @Size(min = 2, max = 100,
            message = "Job title must contain between 2 and 100 characters")
    private String jobTitle;

    @NotNull(message = "Hire date is required")
    @PastOrPresent(message = "Hire date cannot be in the future")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate hireDate;

    // Optional
    private Long gymId;

    // Optional
    private Long loginId;

    private boolean active = true;

    public StaffForm() {
    }

    public StaffForm(String fullName, String email, String phone, String jobTitle,
                     LocalDate hireDate, Long gymId, Long loginId, boolean active) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.jobTitle = jobTitle;
        this.hireDate = hireDate;
        this.gymId = gymId;
        this.loginId = loginId;
        this.active = active;
    }
}
