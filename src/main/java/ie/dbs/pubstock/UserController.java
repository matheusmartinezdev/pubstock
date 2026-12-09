
package ie.dbs.pubstock;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    public String users(Model model) {

        model.addAttribute("users", userService.getUsers());

        return "users";
    }

    // Displays feedback based on the account creation result
    @PostMapping("/users/add")
    public String addUser(@RequestParam String username,
                          @RequestParam String password,
                          RedirectAttributes redirectAttributes) {

        UserService.CreateStaffResult result =
                userService.createStaff(username, password);

        switch (result) {

            case CREATED:
                redirectAttributes.addFlashAttribute(
                        "success", "Staff account created successfully.");
                break;

            case INVALID_USERNAME:
                redirectAttributes.addFlashAttribute(
                        "error",
                        "Username must contain 3-30 letters, numbers, dots, hyphens or underscores.");
                break;

            case INVALID_PASSWORD:
                redirectAttributes.addFlashAttribute(
                        "error",
                        "Password must contain at least 8 characters and no more than 72 bytes.");
                break;

            case DUPLICATE_USERNAME:
                redirectAttributes.addFlashAttribute(
                        "error", "Username already exists.");
                break;
        }

        return "redirect:/users";
    }

    // Allows managers to activate or deactivate staff accounts
    @PostMapping("/users/status")
    public String updateStatus(@RequestParam int id,
                               @RequestParam boolean active,
                               RedirectAttributes redirectAttributes) {

        boolean updated = userService.setStaffActive(id, active);

        if (updated) {
            redirectAttributes.addFlashAttribute(
                    "success", "Account status updated successfully.");
        } else {
            redirectAttributes.addFlashAttribute(
                    "error", "Unable to update account status.");
        }

        return "redirect:/users";
    }

    // Allows managers to reset staff passwords
    @PostMapping("/users/reset-password")
    public String resetPassword(@RequestParam int id,
                                @RequestParam String password,
                                RedirectAttributes redirectAttributes) {

        boolean updated = userService.resetStaffPassword(id, password);

        if (updated) {
            redirectAttributes.addFlashAttribute(
                    "success", "Password reset successfully.");
        } else {
            redirectAttributes.addFlashAttribute(
                    "error", "Unable to reset password. Check the password requirements.");
        }

        return "redirect:/users";
    }
}
