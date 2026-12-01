package ie.dbs.gymtrainingmanagement.Dashboard;

import ie.dbs.gymtrainingmanagement.Member.Member;
import ie.dbs.gymtrainingmanagement.Security.SecurityRoles;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.List;

@Controller
public class DashboardController {
    private final DashboardService dashboardService;
    private final String memberRole;

    public DashboardController(DashboardService dashboardService,
                               @Value("${app.security.member-role:Member}") String memberRole) {
        this.dashboardService = dashboardService;
        this.memberRole = memberRole;
    }

    /** First page after signing in: members go to their dashboard, everyone else to the gyms list. */
    @GetMapping("/")
    public String home() {
        return SecurityRoles.currentUserHasRole(memberRole) ? "redirect:/dashboard" : "redirect:/gyms";
    }

    /**
     * The member's own workout plans. It is built from the signed-in user name only, never from an id in the URL,
     * so nobody can open another member's plans. Only the member role may open it (see SecurityConfig).
     */
    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        Member member = dashboardService.findMemberByUserName(principal.getName());
        model.addAttribute("member", member);

        if (member != null) {
            List<PlanView> plans = dashboardService.getPlans(member.getId());
            model.addAttribute("plans", plans);
            model.addAttribute("activePlanCount", plans.stream().filter(v -> v.getPlan().isActive()).count());
        }
        return "dashboard/index";
    }
}
