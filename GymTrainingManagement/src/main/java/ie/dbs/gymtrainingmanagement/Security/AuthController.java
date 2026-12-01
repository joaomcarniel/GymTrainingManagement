package ie.dbs.gymtrainingmanagement.Security;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

/** Shows the sign-in page. Spring Security handles the POST to /login itself. */
@Controller
public class AuthController {

    @GetMapping("/login")
    public String loginPage(Principal principal) {
        // Already signed in: skip the form.
        if (principal != null) return "redirect:/";
        return "auth/login";
    }
}
