package ie.dbs.gymtrainingmanagement.Security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Gives every page what the navbar and the buttons need:
 *  currentUserName - who is signed in (null when nobody is)
 *  isAdmin         - the admin role
 *  canManage       - admin or staff (members, exercises, workout plans)
 *  isMember        - the member role (sees the dashboard)
 */
@ControllerAdvice
public class CurrentUserAdvice {

    private final String adminRole;
    private final String staffRole;
    private final String memberRole;

    public CurrentUserAdvice(@Value("${app.security.admin-role:Admin}") String adminRole,
                             @Value("${app.security.staff-role:Staff}") String staffRole,
                             @Value("${app.security.member-role:Member}") String memberRole) {
        this.adminRole = adminRole;
        this.staffRole = staffRole;
        this.memberRole = memberRole;
    }

    @ModelAttribute("currentUserName")
    public String currentUserName() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth instanceof AnonymousAuthenticationToken || !auth.isAuthenticated()) return null;
        return auth.getName();
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin() {
        return SecurityRoles.currentUserHasRole(adminRole);
    }

    @ModelAttribute("canManage")
    public boolean canManage() {
        return SecurityRoles.currentUserHasRole(adminRole) || SecurityRoles.currentUserHasRole(staffRole);
    }

    @ModelAttribute("isMember")
    public boolean isMember() {
        return SecurityRoles.currentUserHasRole(memberRole);
    }
}
