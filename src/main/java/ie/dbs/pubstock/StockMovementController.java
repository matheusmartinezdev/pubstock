package ie.dbs.pubstock;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StockMovementController {

    private final StockMovementService stockMovementService;
    private final ProductService productService;

    public StockMovementController(
            StockMovementService stockMovementService,
            ProductService productService) {

        this.stockMovementService = stockMovementService;
        this.productService = productService;
    }

    // Loads the available products and movement history
    @GetMapping("/movements")
    public String movements(Model model) {

        model.addAttribute("products", productService.getProducts());

        model.addAttribute("movements",
                stockMovementService.getMovements());

        return "movements";
    }

    @PostMapping("/movements/add")
    public String addMovement(@RequestParam int productId,
                              @RequestParam String type,
                              @RequestParam int quantity,
                              RedirectAttributes redirectAttributes) {

        boolean success = stockMovementService.addMovement(
                productId, type, quantity);

        // Displays feedback after redirecting to the movements page
        if (success) {
            redirectAttributes.addFlashAttribute(
                    "success", "Movement registered successfully.");
        } else {
            redirectAttributes.addFlashAttribute(
                    "error", "Invalid movement or insufficient stock.");
        }

        return "redirect:/movements";
    }
}