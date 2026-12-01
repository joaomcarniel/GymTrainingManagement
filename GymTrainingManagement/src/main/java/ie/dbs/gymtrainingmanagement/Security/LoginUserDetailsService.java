package ie.dbs.gymtrainingmanagement.Security;

import ie.dbs.gymtrainingmanagement.Login.Login;
import ie.dbs.gymtrainingmanagement.Login.LoginRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Loads a user from the "logins" table so Spring Security can check the password.
 * An inactive login is returned as a disabled user, and Spring refuses to sign it in.
 */
@Service
public class LoginUserDetailsService implements UserDetailsService {

    private final LoginRepository loginRepository;

    public LoginUserDetailsService(LoginRepository loginRepository) {
        this.loginRepository = loginRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String name = username == null ? "" : username.trim();

        Login login = loginRepository.findByUserNameIgnoreCase(name)
                .orElseThrow(() -> new UsernameNotFoundException("Unknown user"));

        return User.withUsername(login.getUserName())
                .password(login.getPassword())
                .authorities(SecurityRoles.authorityFor(login.getRole()))
                .disabled(!login.isActive())
                .build();
    }
}
