package ie.dbs.gymtrainingmanagement.GymEquipment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import ie.dbs.gymtrainingmanagement.Common.FieldValidationException;
import ie.dbs.gymtrainingmanagement.Equipment.EquipmentService;
import ie.dbs.gymtrainingmanagement.Gym.GymService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/gym-equipment")
public class GymEquipmentController {
    private final GymEquipmentService gymEquipmentService;
    private final GymService gymService;
    private final EquipmentService equipmentService;

    public GymEquipmentController(GymEquipmentService gymEquipmentService,
                                  GymService gymService,
                                  EquipmentService equipmentService) {
        this.gymEquipmentService = gymEquipmentService;
        this.gymService = gymService;
        this.equipmentService = equipmentService;
    }

    @GetMapping
    public String listGymEquipment(
            @RequestParam(required = false) Long gymId,
            @RequestParam(defaultValue = "0") int page,
            Model model) {
        page = Math.max(0, page);
        Page<GymEquipment> gymEquipmentPage = gymEquipmentService.getGymEquipment(
                gymId,
                PageRequest.of(page, 10, Sort.by("id").descending())
        );
        model.addAttribute("gymEquipmentList", gymEquipmentPage.getContent());
        model.addAttribute("gymEquipmentPage", gymEquipmentPage);
        model.addAttribute("gyms", gymService.getAllGyms());
        model.addAttribute("selectedGymId", gymId);
        return "gymequipment/list";
    }

    @GetMapping("/new")
    public String showCreateForm(@RequestParam(required = false) Long gymId, Model model) {
        GymEquipmentForm form = new GymEquipmentForm();
        form.setGymId(gymId);
        form.setQuantity(1);
        model.addAttribute("gymEquipmentForm", form);
        addFormData(model);
        return "gymequipment/create";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        GymEquipment gymEquipment = gymEquipmentService.getGymEquipmentById(id);
        if (gymEquipment == null) return "redirect:/gym-equipment";
        GymEquipmentForm form = new GymEquipmentForm(
                gymEquipment.getGym().getId(), gymEquipment.getEquipment().getId(),
                gymEquipment.getQuantity(), gymEquipment.getCondition());

        model.addAttribute("gymEquipmentForm", form);
        addEditData(gymEquipment, model);
        return "gymequipment/edit";
    }

    @PostMapping
    public String createGymEquipment(
            @Valid @ModelAttribute("gymEquipmentForm") GymEquipmentForm gymEquipmentForm,
            BindingResult bindingResult,
            Model model) {

        if (!bindingResult.hasErrors()) {
            try {
                gymEquipmentService.createGymEquipment(gymEquipmentForm);
                return "redirect:/gym-equipment?gymId=" + gymEquipmentForm.getGymId();
            } catch (FieldValidationException e) {
                bindingResult.rejectValue(e.getField(), "invalid", e.getMessage());
            }
        }

        addFormData(model);
        return "gymequipment/create";
    }

    @PostMapping("/{id}")
    public String updateGymEquipment(
            @PathVariable Long id,
            @Valid @ModelAttribute("gymEquipmentForm") GymEquipmentForm gymEquipmentForm,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            return prepareEditView(id, model);
        }

        gymEquipmentService.updateGymEquipment(id, gymEquipmentForm);
        return "redirect:/gym-equipment";
    }

    @PostMapping("/{id}/delete")
    public String deleteGymEquipment(@PathVariable Long id) {
        gymEquipmentService.deleteGymEquipment(id);
        return "redirect:/gym-equipment";
    }

    private void addFormData(Model model) {
        model.addAttribute("gyms", gymService.getAllGyms());
        model.addAttribute("equipmentList", equipmentService.getAllEquipment());
        model.addAttribute("conditions", EquipmentCondition.values());
    }

    private void addEditData(GymEquipment gymEquipment, Model model) {
        model.addAttribute("gymEquipmentId", gymEquipment.getId());
        model.addAttribute("gymName", gymEquipment.getGym().getName());
        model.addAttribute("equipmentName", gymEquipment.getEquipment().getName());
        model.addAttribute("conditions", EquipmentCondition.values());
    }

    private String prepareEditView(Long id, Model model) {
        GymEquipment gymEquipment = gymEquipmentService.getGymEquipmentById(id);
        if (gymEquipment == null) return "redirect:/gym-equipment";

        addEditData(gymEquipment, model);
        return "gymequipment/edit";
    }
}
