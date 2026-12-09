package ie.dbs.gymtrainingmanagement.Login;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import ie.dbs.gymtrainingmanagement.Common.FieldValidationException;
import ie.dbs.gymtrainingmanagement.Role.Role;
import ie.dbs.gymtrainingmanagement.Role.RoleRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class LoginService {
    private final LoginRepository loginRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginService(LoginRepository loginRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.loginRepository = loginRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Login CreateLogin(LoginForm loginForm) {
        String userName = loginForm.getUserName().trim();
        if (loginRepository.existsByUserNameIgnoreCase(userName)) {
            throw new FieldValidationException("userName", "This user name is already taken");
        }

        Role role = roleRepository
                .findById(loginForm.getRoleId().longValue()).orElse(null);
        if (role == null) return null;

        Login login = new Login(
                userName,
                encodePassword(loginForm.getPassword()),   // hashed
                role,
                loginForm.isActive());
        return loginRepository.save(login);
    }

    @Transactional(readOnly = true)
    public Page<Login> GetLogins(Pageable pageable) {
        return loginRepository.findAll(pageable);
    }
    @Transactional(readOnly = true)
    public Login getLoginById(Long id) {
        return loginRepository.findById(id).orElse(null);
    }


    @Transactional
    public boolean DeleteLogin(Long id) {
        if (!loginRepository.existsById(id)) return false;
        loginRepository.deleteById(id);
        // Forces the delete now, so a foreign key error (login still linked to a member or staff member)
        // is thrown here and the controller can show a message.
        loginRepository.flush();
        return true;
    }

    @Transactional
    public Login UpdateLogin(Long id, LoginForm form) {
        Login login = loginRepository.findById(id).orElse(null);
        if (login == null) return null;

        Role role = roleRepository
                .findById(form.getRoleId().longValue()).orElse(null);
        if (role == null) return null;

        // Only re-hash if a new password was typed in
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            login.setPassword(encodePassword(form.getPassword()));
        }
        login.setActive(form.isActive());
        login.setRole(role);
        return loginRepository.save(login);
    }

    /** BCrypt only uses the first 72 bytes, and refuses longer passwords. */
    private String encodePassword(String rawPassword) {
        if (rawPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new FieldValidationException("password", "Password is too long");
        }
        return passwordEncoder.encode(rawPassword);
    }
}
