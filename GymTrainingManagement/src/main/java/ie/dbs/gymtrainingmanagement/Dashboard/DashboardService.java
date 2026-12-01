package ie.dbs.gymtrainingmanagement.Dashboard;

import ie.dbs.gymtrainingmanagement.Member.Member;
import ie.dbs.gymtrainingmanagement.Member.MemberRepository;
import ie.dbs.gymtrainingmanagement.WorkoutPlan.WorkoutPlan;
import ie.dbs.gymtrainingmanagement.WorkoutPlan.WorkoutPlanRepository;
import ie.dbs.gymtrainingmanagement.WorkoutPlanItem.WorkoutPlanItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class DashboardService {
    private final MemberRepository memberRepository;
    private final WorkoutPlanRepository workoutPlanRepository;
    private final WorkoutPlanItemRepository workoutPlanItemRepository;

    public DashboardService(MemberRepository memberRepository,
                            WorkoutPlanRepository workoutPlanRepository,
                            WorkoutPlanItemRepository workoutPlanItemRepository) {
        this.memberRepository = memberRepository;
        this.workoutPlanRepository = workoutPlanRepository;
        this.workoutPlanItemRepository = workoutPlanItemRepository;
    }

    /** The member profile linked to this login, or null when no member is linked to it. */
    @Transactional(readOnly = true)
    public Member findMemberByUserName(String userName) {
        return memberRepository.findByLoginUserNameIgnoreCase(userName).orElse(null);
    }

    /** The member's plans with their rows: active plans first, then the newest. */
    @Transactional(readOnly = true)
    public List<PlanView> getPlans(Long memberId) {
        return workoutPlanRepository.findByMemberIdWithDetails(memberId).stream()
                .sorted(Comparator.comparing((WorkoutPlan p) -> !p.isActive())
                        .thenComparing(WorkoutPlan::getStartDate, Comparator.reverseOrder()))
                .map(p -> new PlanView(p, workoutPlanItemRepository.findByPlanIdWithDetails(p.getId())))
                .toList();
    }
}
