package ie.dbs.gymtrainingmanagement.Config;

import ie.dbs.gymtrainingmanagement.Login.LoginRepository;
import ie.dbs.gymtrainingmanagement.Security.ActiveAccountFilter;
import ie.dbs.gymtrainingmanagement.Security.LoginAttemptService;
import ie.dbs.gymtrainingmanagement.Security.LoginRateLimitFilter;
import ie.dbs.gymtrainingmanagement.Security.SecurityRoles;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;

/**
 * Security layers, from the outside in:
 *  1. Every URL needs a signed-in user, except the login page.
 *  2. Passwords are checked against BCrypt hashes (never stored or compared in plain text).
 *  3. Inactive logins are refused. Same generic message as a wrong password, so nobody can probe which user names exist.
 *  4. Repeated failures from one address are blocked for a while (LoginRateLimitFilter).
 *  5. Deactivated, deleted or re-roled users are signed out on their next request (ActiveAccountFilter).
 *  6. Three levels of access (role descriptions come from application.properties):
 *     - admin:  everything, including logins (/logins/**) and staff (/staff/**).
 *     - staff:  members, exercises and workout plans; gyms and equipment are read-only.
 *     - member: read-only gyms, equipment, gym equipment and exercises, plus their own /dashboard.
 *     Enforced here, and the buttons are hidden in the pages.
 *  7. CSRF protection, a new session id on sign-in, and Spring's default security headers stay on.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           LoginAttemptService attempts,
                                           LoginRepository loginRepository,
                                           @Value("${app.security.admin-role:Admin}") String adminRoleName,
                                           @Value("${app.security.staff-role:Staff}") String staffRoleName,
                                           @Value("${app.security.member-role:Member}") String memberRoleName)
            throws Exception {

        String admin = SecurityRoles.normalise(adminRoleName);
        String staff = SecurityRoles.normalise(staffRoleName);
        String member = SecurityRoles.normalise(memberRoleName);

        // After signing in, go back to the page the user asked for, or to "/" (members go to
        // their dashboard, everyone else to the gyms list).
        SavedRequestAwareAuthenticationSuccessHandler returnToRequestedPage =
                new SavedRequestAwareAuthenticationSuccessHandler();
        returnToRequestedPage.setDefaultTargetUrl("/");

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/error", "/images/**", "/css/**").permitAll()
                        // Admin only
                        .requestMatchers("/logins/**", "/staff/**").hasRole(admin)
                        // Every signed-in user (admin, staff, member) can open these lists, read-only.
                        .requestMatchers(HttpMethod.GET, "/gyms", "/equipment", "/gym-equipment", "/exercises")
                                .authenticated()
                        // Changing gyms and equipment is admin only.
                        .requestMatchers("/gyms/**", "/equipment/**", "/gym-equipment/**").hasRole(admin)
                        // Exercises, members and workout plans (with their rows) are managed by admin and staff.
                        .requestMatchers("/exercises/**", "/members/**", "/workout-plans/**")
                                .hasAnyRole(admin, staff)
                        // A member's own dashboard.
                        .requestMatchers("/dashboard").hasRole(member)
                        .anyRequest().authenticated())

                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .successHandler((request, response, authentication) -> {
                            attempts.recordSuccess(request.getRemoteAddr(), request.getParameter("username"));
                            returnToRequestedPage.onAuthenticationSuccess(request, response, authentication);
                        })
                        .failureHandler((request, response, exception) -> {
                            // Wrong user, wrong password and inactive account all look the same on purpose.
                            attempts.recordFailure(request.getRemoteAddr(), request.getParameter("username"));
                            new DefaultRedirectStrategy().sendRedirect(request, response, "/login?error");
                        }))

                // Logging out is a POST with a CSRF token (see the navbar).
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID"))

                .addFilterBefore(new LoginRateLimitFilter(attempts), UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(new ActiveAccountFilter(loginRepository), AuthorizationFilter.class);

        return http.build();
    }
}
