package ie.dbs.gymtrainingmanagement.Config;

import ie.dbs.gymtrainingmanagement.Login.Login;
import ie.dbs.gymtrainingmanagement.Login.LoginRepository;
import ie.dbs.gymtrainingmanagement.Role.Role;
import ie.dbs.gymtrainingmanagement.Role.RoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * Start-up helper, in two steps:
 *  1. Makes sure the three roles exist (admin, staff, member), creating any that are missing.
 *     There is no page to manage roles, so this keeps the roles used by SecurityConfig in the database.
 *  2. With every page behind a login, an empty database has no way in.
 *     When the password below is set, the first start creates an admin login.
 * It never overwrites an existing login. Remove the password from the configuration afterwards.
 *
 *   app.security.bootstrap-admin-username   (default "admin")
 *   app.security.bootstrap-admin-password   (set it with the APP_SECURITY_BOOTSTRAP_ADMIN_PASSWORD environment variable)
 */
@Component
public class BootstrapAdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(BootstrapAdminInitializer.class);

    private final LoginRepository loginRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;
    private final String adminRole;
    private final String staffRole;
    private final String memberRole;

    public BootstrapAdminInitializer(LoginRepository loginRepository,
                                     RoleRepository roleRepository,
                                     PasswordEncoder passwordEncoder,
                                     @Value("${app.security.bootstrap-admin-username:admin}") String username,
                                     @Value("${app.security.bootstrap-admin-password:}") String password,
                                     @Value("${app.security.admin-role:Admin}") String adminRole,
                                     @Value("${app.security.staff-role:Staff}") String staffRole,
                                     @Value("${app.security.member-role:Member}") String memberRole) {
        this.loginRepository = loginRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
        this.adminRole = adminRole;
        this.staffRole = staffRole;
        this.memberRole = memberRole;
    }

    @Override
    public void run(ApplicationArguments args) {
        ensureRole(adminRole);
        ensureRole(staffRole);
        ensureRole(memberRole);

        if (password == null || password.isBlank()) return;

        if (password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            log.error("Bootstrap admin not created: the password must have 8 to 72 characters.");
            return;
        }
        if (loginRepository.existsByUserNameIgnoreCase(username)) {
            log.info("Bootstrap admin '{}' already exists, nothing to do. Remove the bootstrap password setting.", username);
            return;
        }

        Role role = ensureRole(adminRole);

        loginRepository.save(new Login(username, passwordEncoder.encode(password), role, true));
        log.warn("Created bootstrap admin login '{}'. Remove app.security.bootstrap-admin-password now.", username);
    }

    private Role ensureRole(String description) {
        return roleRepository.findByDescriptionIgnoreCase(description).orElseGet(() -> {
            Role created = new Role();
            created.setDescription(description);
            log.info("Created role '{}'", description);
            return roleRepository.save(created);
        });
    }
}
