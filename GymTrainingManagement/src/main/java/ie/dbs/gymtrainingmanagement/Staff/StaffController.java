package ie.dbs.gymtrainingmanagement.Staff;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import ie.dbs.gymtrainingmanagement.Common.FieldValidationException;
import ie.dbs.gymtrainingmanagement.Gym.GymService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/** Admin only: the /staff/** rule lives in SecurityConfig. */
@Controller
@RequestMapping("/staff")
public class StaffController {
    private final StaffService staffService;
    private final GymService gymService;

    public StaffController(StaffService staffService, GymService gymService) {
        this.staffService = staffService;
        this.gymService = gymService;
    }

    @GetMapping
    public String listStaff(
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        page = Math.max(0, page);

        Page<Staff> staffPage = staffService.getStaff(
                PageRequest.of(page, 10, Sort.by("fullName").ascending())
        );

        model.addAttribute("staffList", staffPage.getContent());
        model.addAttribute("staffPage", staffPage);

        return "staff/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("staffForm", new StaffForm());
        addFormData(model, null);
        return "staff/create";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Staff staff = staffService.getStaffById(id);
        if (staff == null) return "redirect:/staff";

        // Long (not long) so a staff member without gym or login does not break the form
        Long gymId = staff.getGym() == null ? null : staff.getGym().getId();
        Long loginId = staff.getLogin() == null ? null : Long.valueOf(staff.getLogin().getId());
        StaffForm staffForm = new StaffForm(
                staff.getFullName(), staff.getEmail(), staff.getPhone(), staff.getJobTitle(),
                staff.getHireDate(), gymId, loginId, staff.isActive());

        model.addAttribute("staffForm", staffForm);
        model.addAttribute("staffId", id);
        addFormData(model, id);
        return "staff/edit";
    }

    @PostMapping
    public String createStaff(
            @Valid @ModelAttribute("staffForm") StaffForm staffForm,
            BindingResult bindingResult,
            Model model) {

        if (!bindingResult.hasErrors()) {
            try {
                staffService.createStaff(staffForm);
                return "redirect:/staff";
            } catch (FieldValidationException e) {
                bindingResult.rejectValue(e.getField(), "invalid", e.getMessage());
            }
        }

        addFormData(model, null);
        return "staff/create";
    }

    @PostMapping("/{id}")
    public String updateStaff(
            @PathVariable Long id,
            @Valid @ModelAttribute("staffForm") StaffForm staffForm,
            BindingResult bindingResult,
            Model model) {

        if (!bindingResult.hasErrors()) {
            try {
                // If the staff member no longer exists the service returns null, and we go back to the list.
                staffService.updateStaff(id, staffForm);
                return "redirect:/staff";
            } catch (FieldValidationException e) {
                bindingResult.rejectValue(e.getField(), "invalid", e.getMessage());
            }
        }

        model.addAttribute("staffId", id);
        addFormData(model, id);
        return "staff/edit";
    }

    @PostMapping("/{id}/delete")
    public String deleteStaff(@PathVariable Long id) {
        staffService.deleteStaff(id);
        return "redirect:/staff";
    }

    private void addFormData(Model model, Long staffId) {
        model.addAttribute("gyms", gymService.getAllGyms());
        model.addAttribute("logins", staffService.getAvailableLogins(staffId));
    }
}
