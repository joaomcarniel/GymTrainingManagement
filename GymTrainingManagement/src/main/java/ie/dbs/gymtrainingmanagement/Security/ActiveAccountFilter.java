package ie.dbs.gymtrainingmanagement.Security;

import ie.dbs.gymtrainingmanagement.Login.LoginRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Re-checks the signed-in user against the database on every request.
 * Without this, a user who is deactivated, deleted or given another role would keep
 * the old access until the session times out. Here they are signed out straight away.
 */
public class ActiveAccountFilter extends OncePerRequestFilter {

    private final LoginRepository loginRepository;

    public ActiveAccountFilter(LoginRepository loginRepository) {
        this.loginRepository = loginRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)
                && !stillValid(auth)) {
            new SecurityContextLogoutHandler().logout(request, response, auth);
            response.sendRedirect(request.getContextPath() + "/login?expired");
            return;
        }
        chain.doFilter(request, response);
    }

    private boolean stillValid(Authentication auth) {
        return loginRepository.findByUserNameIgnoreCase(auth.getName())
                .filter(login -> login.isActive())
                .filter(login -> auth.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .anyMatch(SecurityRoles.authorityFor(login.getRole())::equals))
                .isPresent();
    }
}
