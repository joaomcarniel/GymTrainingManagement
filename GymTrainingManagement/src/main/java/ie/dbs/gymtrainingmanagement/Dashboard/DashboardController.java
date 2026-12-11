package ie.dbs.gymtrainingmanagement.Dashboard;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import ie.dbs.gymtrainingmanagement.Member.Member;
import ie.dbs.gymtrainingmanagement.Security.SecurityRoles;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.security.Principal;
import java.util.List;
import java.util.Locale;

@Controller
public class DashboardController {
    private final DashboardService dashboardService;
    private final String memberRole;

    public DashboardController(DashboardService dashboardService,
                               @Value("${app.security.member-role:Member}") String memberRole) {
        this.dashboardService = dashboardService;
        this.memberRole = memberRole;
    }

    @GetMapping("/")
    public String home() {
        return SecurityRoles.currentUserHasRole(memberRole) ? "redirect:/dashboard" : "redirect:/gyms";
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(defaultValue = "all") String status,
                            Principal principal, Model model) {
        String filter = switch (status.toLowerCase(Locale.ROOT)) {
            case "active" -> "active";
            case "inactive" -> "inactive";
            default -> "all";
        };

        Member member = dashboardService.findMemberByUserName(principal.getName());
        model.addAttribute("member", member);
        model.addAttribute("status", filter);
        if (member != null) {
            List<PlanView> plans = dashboardService.getPlans(member.getId());
            long activePlanCount = plans.stream()
                    .filter(v -> v.getPlan().isActive())
                    .count();
            model.addAttribute("totalPlanCount", plans.size());
            model.addAttribute("activePlanCount", activePlanCount);
            model.addAttribute("inactivePlanCount", plans.size() - activePlanCount);

            int totalExerciseCount = plans.stream()
                    .mapToInt(v -> v.getItems().size())
                    .sum();
            model.addAttribute("totalExerciseCount", totalExerciseCount);

            long membershipDays = ChronoUnit.DAYS.between(
                    member.getRegistrationDate(),
                    LocalDate.now()
            );
            model.addAttribute("membershipDays", Math.max(0, membershipDays));

            List<PlanView> visiblePlans = switch (filter) {
                case "active" -> plans.stream().filter(v -> v.getPlan().isActive()).toList();
                case "inactive" -> plans.stream().filter(v -> !v.getPlan().isActive()).toList();
                default -> plans;
            };
            model.addAttribute("plans", visiblePlans);
        }
        return "dashboard/index";
    }
}