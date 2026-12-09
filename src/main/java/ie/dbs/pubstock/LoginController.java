package ie.dbs.pubstock;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    // Displays the custom login page
    @GetMapping("/login")
    public String login() {
        return "login";
    }
}