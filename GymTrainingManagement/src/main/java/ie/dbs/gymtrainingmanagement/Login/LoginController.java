package ie.dbs.gymtrainingmanagement.Login;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import ie.dbs.gymtrainingmanagement.Common.FieldValidationException;
import ie.dbs.gymtrainingmanagement.Role.RoleRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/logins")
public class LoginController {
    private final LoginService _loginService;
    private final RoleRepository _roleRepository;

    public LoginController(LoginService loginService, RoleRepository roleRepository){
        _loginService = loginService;
        _roleRepository = roleRepository;
    }

    @GetMapping
    public String ListLogins(
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        page = Math.max(0, page);

        Page<Login> loginPage = _loginService.GetLogins(
                PageRequest.of(page, 10, Sort.by("userName").ascending())
        );

        model.addAttribute("logins", loginPage.getContent());
        model.addAttribute("loginPage", loginPage);

        return "login/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("loginForm", new LoginForm());
        model.addAttribute("roles", _roleRepository.findAll());
        return "login/create";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Login login = _loginService.getLoginById(id);
        if (login == null) return "redirect:/logins";

        int roleId = login.getRole() == null
                ? null : login.getRole().getId();
        LoginForm loginForm = new LoginForm(
                login.getUserName(), "", roleId, login.isActive());

        model.addAttribute("loginForm", loginForm);
        model.addAttribute("loginId", id);
        model.addAttribute("roles", _roleRepository.findAll());
        return "login/edit";
    }

    @PostMapping
    public String CreateLogin(
            @Valid @ModelAttribute("loginForm") LoginForm loginForm,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", _roleRepository.findAll());
            return "login/create";
        }

        try {
            Login savedLogin = _loginService.CreateLogin(loginForm);
            if (savedLogin != null) return "redirect:/logins";
            bindingResult.rejectValue("roleId", "role.invalid",
                    "The selected role does not exist");
        } catch (FieldValidationException e) {
            bindingResult.rejectValue(e.getField(), "invalid", e.getMessage());
        }

        model.addAttribute("roles", _roleRepository.findAll());
        return "login/create";
    }

    @PostMapping("/{id}/delete")
    public String DeleteLogin(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            _loginService.DeleteLogin(id);
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error",
                    "This login cannot be deleted because it is linked to a member or staff member. Unlink it first.");
        }
        return "redirect:/logins";
    }

    @PostMapping("/{id}")
    public String UpdateLogin(
            @PathVariable Long id,
            @Valid @ModelAttribute("loginForm") LoginForm loginForm,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("loginId", id);
            model.addAttribute("roles", _roleRepository.findAll());
            return "login/edit";
        }

        try {
            Login updatedLogin = _loginService.UpdateLogin(id, loginForm);
            if (updatedLogin != null) return "redirect:/logins";
            if (_loginService.getLoginById(id) == null) return "redirect:/logins";
            bindingResult.rejectValue("roleId", "role.invalid",
                    "The selected role does not exist");
        } catch (FieldValidationException e) {
            bindingResult.rejectValue(e.getField(), "invalid", e.getMessage());
        }

        model.addAttribute("loginId", id);
        model.addAttribute("roles", _roleRepository.findAll());
        return "login/edit";
    }
}
