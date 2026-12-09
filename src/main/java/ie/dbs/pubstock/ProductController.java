package ie.dbs.pubstock;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;

@Controller
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Loads the dashboard and the authenticated user's name
    @GetMapping("/")
    public String home(Model model, Principal principal) {

        model.addAttribute("products", productService.getProducts());
        model.addAttribute("totalProducts", productService.getProducts().size());
        model.addAttribute("lowStock", productService.countLowStock());
        model.addAttribute("currentUser", principal.getName());

        return "index";
    }

    // Adds a new product to the stock
    @PostMapping("/add")
    public String addProduct(@RequestParam String name,
                             @RequestParam String category,
                             @RequestParam int quantity) {

        // Prevents empty fields and negative quantities
        if (!name.isBlank() && !category.isBlank() && quantity >= 0) {
            productService.addProduct(name, category, quantity);
        }

        return "redirect:/";
    }

    // Handles product deletion and displays the result on the dashboard
    @PostMapping("/delete")
    public String deleteProduct(@RequestParam int id,
                                RedirectAttributes redirectAttributes) {

        boolean deleted = productService.deleteProduct(id);

        if (deleted) {
            redirectAttributes.addFlashAttribute(
                    "success", "Product deleted successfully.");
        } else {
            redirectAttributes.addFlashAttribute(
                    "error", "This product has movement history. Archive it instead.");
        }

        return "redirect:/";
    }

    // Loads the selected product into the edit form
    @GetMapping("/edit")
    public String editProduct(@RequestParam int id, Model model) {

        Product product = productService.getProductById(id);

        // Returns to the dashboard if the product does not exist
        if (product == null) {
            return "redirect:/";
        }

        model.addAttribute("product", product);

        return "edit";
    }

    // Validates product details before saving changes
    @PostMapping("/update")
    public String updateProduct(@RequestParam int id,
                                @RequestParam String name,
                                @RequestParam String category) {

        if (!name.isBlank() && !category.isBlank()) {
            productService.updateProduct(id, name, category);
        }

        return "redirect:/";
    }

    // Archives discontinued products without deleting their history
    @PostMapping("/archive")
    public String archiveProduct(@RequestParam int id) {
        productService.archiveProduct(id);

        return "redirect:/";
    }

    // Displays products that are no longer active
    @GetMapping("/archived")
    public String archivedProducts(Model model) {
        model.addAttribute("products",
                productService.getArchivedProducts());

        return "archived";
    }

    // Restores an archived product to the active stock list
    @PostMapping("/restore")
    public String restoreProduct(@RequestParam int id) {
        productService.restoreProduct(id);

        return "redirect:/archived";
    }
}