package ie.dbs.gymtrainingmanagement.Staff;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import ie.dbs.gymtrainingmanagement.Common.FieldValidationException;
import ie.dbs.gymtrainingmanagement.Gym.Gym;
import ie.dbs.gymtrainingmanagement.Gym.GymRepository;
import ie.dbs.gymtrainingmanagement.Login.Login;
import ie.dbs.gymtrainingmanagement.Login.LoginRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StaffService {
    // Used instead of null in queries, because no staff member has this id
    private static final long NO_STAFF = -1L;

    private final StaffRepository staffRepository;
    private final GymRepository gymRepository;
    private final LoginRepository loginRepository;

    public StaffService(StaffRepository staffRepository,
                        GymRepository gymRepository,
                        LoginRepository loginRepository) {
        this.staffRepository = staffRepository;
        this.gymRepository = gymRepository;
        this.loginRepository = loginRepository;
    }

    @Transactional
    public Staff createStaff(StaffForm form) {
        Gym gym = findGym(form.getGymId());
        Login login = findLogin(form.getLoginId(), NO_STAFF);

        String email = normalizeEmail(form.getEmail());
        if (staffRepository.existsByEmailIgnoreCase(email)) {
            throw emailTaken();
        }

        Staff staff = new Staff(
                form.getFullName().trim(), email, blankToNull(form.getPhone()),
                form.getJobTitle().trim(), form.getHireDate(), form.isActive(), gym, login);
        return staffRepository.save(staff);
    }

    @Transactional(readOnly = true)
    public Page<Staff> getStaff(Pageable pageable) {
        return staffRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public List<Staff> getAllStaff() {
        return staffRepository.findAll(Sort.by("fullName").ascending());
    }
    @Transactional(readOnly = true)
    public Staff getStaffById(Long id) {
        return staffRepository.findById(id).orElse(null);
    }

    /** Logins that can still be linked. Pass the staff member being edited, or null when creating. */
    @Transactional(readOnly = true)
    public List<Login> getAvailableLogins(Long staffId) {
        return staffRepository.findAvailableLogins(staffId == null ? NO_STAFF : staffId);
    }

    @Transactional
    public Staff updateStaff(Long id, StaffForm form) {
        Staff staff = staffRepository.findById(id).orElse(null);
        if (staff == null) return null;

        Gym gym = findGym(form.getGymId());
        Login login = findLogin(form.getLoginId(), id);

        String email = normalizeEmail(form.getEmail());
        if (staffRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw emailTaken();
        }

        staff.setFullName(form.getFullName().trim());
        staff.setEmail(email);
        staff.setPhone(blankToNull(form.getPhone()));
        staff.setJobTitle(form.getJobTitle().trim());
        staff.setHireDate(form.getHireDate());
        staff.setActive(form.isActive());
        staff.setGym(gym);
        staff.setLogin(login);
        return staffRepository.save(staff);
    }

    @Transactional
    public boolean deleteStaff(Long id) {
        if (!staffRepository.existsById(id)) return false;
        staffRepository.deleteById(id);
        return true;
    }

    // gymId is optional, so null means "no specific gym".
    private Gym findGym(Long gymId) {
        if (gymId == null) return null;
        return gymRepository.findById(gymId)
                .orElseThrow(() -> new FieldValidationException(
                        "gymId", "The selected gym does not exist"));
    }

    // loginId is optional, so null means "no login".
    private Login findLogin(Long loginId, long currentStaffId) {
        if (loginId == null) return null;

        Login login = loginRepository.findById(loginId)
                .orElseThrow(() -> new FieldValidationException(
                        "loginId", "The selected login does not exist"));

        if (staffRepository.countOtherStaffUsingLogin(login, currentStaffId) > 0) {
            throw new FieldValidationException(
                    "loginId", "This login is already linked to another staff member");
        }
        if (staffRepository.countMembersUsingLogin(login) > 0) {
            throw new FieldValidationException(
                    "loginId", "This login is already linked to a member");
        }
        return login;
    }

    private FieldValidationException emailTaken() {
        return new FieldValidationException("email", "Another staff member already uses this email");
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
