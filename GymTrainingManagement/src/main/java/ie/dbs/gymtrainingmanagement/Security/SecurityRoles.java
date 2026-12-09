package ie.dbs.gymtrainingmanagement.Security;
import ie.dbs.gymtrainingmanagement.Role.Role;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.Locale;

public final class SecurityRoles {

    private SecurityRoles() {
    }

    public static String normalise(String description) {
        if (description == null) return "NONE";
        String name = description.trim().toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "_");
        return name.isEmpty() ? "NONE" : name;
    }

    public static boolean currentUserHasRole(String roleDescription) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth instanceof AnonymousAuthenticationToken || !auth.isAuthenticated()) return false;
        String wanted = "ROLE_" + normalise(roleDescription);
        return auth.getAuthorities().stream().anyMatch(a -> wanted.equals(a.getAuthority()));
    }

    public static String authorityFor(Role role) {
        return "ROLE_" + normalise(role == null ? null : role.getDescription());
    }
}
