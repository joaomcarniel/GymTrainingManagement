package ie.dbs.gymtrainingmanagement.Security;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import java.security.Principal;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String loginPage(Principal principal) {
        if (principal != null) return "redirect:/";
        return "auth/login";
    }
}
