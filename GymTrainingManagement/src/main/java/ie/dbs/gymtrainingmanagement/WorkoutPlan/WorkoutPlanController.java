package ie.dbs.gymtrainingmanagement.WorkoutPlan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import ie.dbs.gymtrainingmanagement.Common.FieldValidationException;
import ie.dbs.gymtrainingmanagement.Member.MemberService;
import ie.dbs.gymtrainingmanagement.WorkoutPlanItem.WorkoutPlanItemService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import ie.dbs.gymtrainingmanagement.WorkoutPlanItem.WorkoutPlanItem;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/workout-plans")
public class WorkoutPlanController {
    private final WorkoutPlanService workoutPlanService;
    private final WorkoutPlanItemService workoutPlanItemService;
    private final MemberService memberService;

    public WorkoutPlanController(WorkoutPlanService workoutPlanService,
                                 WorkoutPlanItemService workoutPlanItemService,
                                 MemberService memberService) {
        this.workoutPlanService = workoutPlanService;
        this.workoutPlanItemService = workoutPlanItemService;
        this.memberService = memberService;
    }

    @GetMapping
    public String listWorkoutPlans(
            @RequestParam(required = false) Long memberId,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        page = Math.max(0, page);

        Page<WorkoutPlan> workoutPlanPage = workoutPlanService.getWorkoutPlans(
                memberId,
                PageRequest.of(page, 10, Sort.by("startDate").descending())
        );

        model.addAttribute("workoutPlans", workoutPlanPage.getContent());
        model.addAttribute("workoutPlanPage", workoutPlanPage);

        model.addAttribute("members", memberService.getAllMembers());
        model.addAttribute("selectedMemberId", memberId);

        return "workoutplan/list";
    }


    @GetMapping("/{id}")
    public String showWorkoutPlan(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        WorkoutPlan workoutPlan = workoutPlanService.getWorkoutPlanById(id);
        if (workoutPlan == null) return "redirect:/workout-plans";

        page = Math.max(0, page);

        Page<WorkoutPlanItem> itemPage = workoutPlanItemService.getItems(
                id,
                PageRequest.of(page, 10)
        );

        model.addAttribute("workoutPlan", workoutPlan);
        model.addAttribute("items", itemPage.getContent());
        model.addAttribute("itemPage", itemPage);

        return "workoutplan/detail";
    }

    @GetMapping("/new")
    public String showCreateForm(@RequestParam(required = false) Long memberId, Model model) {
        WorkoutPlanForm form = new WorkoutPlanForm();
        form.setMemberId(memberId);
        form.setStartDate(LocalDate.now());

        model.addAttribute("workoutPlanForm", form);
        addFormData(model);
        return "workoutplan/create";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        WorkoutPlan plan = workoutPlanService.getWorkoutPlanById(id);
        if (plan == null) return "redirect:/workout-plans";

        WorkoutPlanForm form = new WorkoutPlanForm(
                plan.getName(), plan.getMember().getId(), plan.getStartDate(),
                plan.getNotes(), plan.isActive());

        model.addAttribute("workoutPlanForm", form);
        model.addAttribute("workoutPlanId", id);
        addFormData(model);
        return "workoutplan/edit";
    }

    @PostMapping
    public String createWorkoutPlan(
            @Valid @ModelAttribute("workoutPlanForm") WorkoutPlanForm workoutPlanForm,
            BindingResult bindingResult,
            Model model) {

        if (!bindingResult.hasErrors()) {
            try {
                WorkoutPlan plan = workoutPlanService.createWorkoutPlan(workoutPlanForm);
                return "redirect:/workout-plans/" + plan.getId();
            } catch (FieldValidationException e) {
                bindingResult.rejectValue(e.getField(), "invalid", e.getMessage());
            }
        }

        addFormData(model);
        return "workoutplan/create";
    }

    @PostMapping("/{id}")
    public String updateWorkoutPlan(
            @PathVariable Long id,
            @Valid @ModelAttribute("workoutPlanForm") WorkoutPlanForm workoutPlanForm,
            BindingResult bindingResult,
            Model model) {

        if (!bindingResult.hasErrors()) {
            try {
                WorkoutPlan plan = workoutPlanService.updateWorkoutPlan(id, workoutPlanForm);
                return plan == null ? "redirect:/workout-plans" : "redirect:/workout-plans/" + id;
            } catch (FieldValidationException e) {
                bindingResult.rejectValue(e.getField(), "invalid", e.getMessage());
            }
        }

        model.addAttribute("workoutPlanId", id);
        addFormData(model);
        return "workoutplan/edit";
    }

    @PostMapping("/{id}/delete")
    public String deleteWorkoutPlan(@PathVariable Long id) {
        workoutPlanService.deleteWorkoutPlan(id);
        return "redirect:/workout-plans";
    }

    private void addFormData(Model model) {
        model.addAttribute("members", memberService.getAllMembers());
    }
}