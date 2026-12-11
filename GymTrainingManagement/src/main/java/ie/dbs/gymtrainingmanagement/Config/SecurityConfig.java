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

        SavedRequestAwareAuthenticationSuccessHandler returnToRequestedPage =
                new SavedRequestAwareAuthenticationSuccessHandler();
        returnToRequestedPage.setDefaultTargetUrl("/");

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/error", "/images/**", "/css/**", "/.well-known/**").permitAll()
                        .requestMatchers("/logins/**", "/staff/**").hasRole(admin)
                        .requestMatchers(HttpMethod.GET, "/gyms", "/equipment", "/gym-equipment", "/exercises")
                                .authenticated()
                        .requestMatchers("/gyms/**", "/equipment/**", "/gym-equipment/**").hasRole(admin)
                        .requestMatchers("/exercises/**", "/members/**", "/workout-plans/**")
                                .hasAnyRole(admin, staff)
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
                            attempts.recordFailure(request.getRemoteAddr(), request.getParameter("username"));
                            new DefaultRedirectStrategy().sendRedirect(request, response, "/login?error");
                        }))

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
