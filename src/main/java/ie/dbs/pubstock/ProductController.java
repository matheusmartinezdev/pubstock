
package ie.dbs.pubstock;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.math.BigDecimal;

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

    // Adds a new product with an optional sale price
    @PostMapping("/add")
    public String addProduct(@RequestParam String name,
                             @RequestParam String category,
                             @RequestParam int quantity,
                             @RequestParam(required = false) BigDecimal salePrice,
                             RedirectAttributes redirectAttributes) {

        // Prevents empty fields and negative quantities
        if (name.isBlank() || category.isBlank() || quantity < 0) {

            redirectAttributes.addFlashAttribute(
                    "error", "Invalid product details.");

            return "redirect:/";
        }

        boolean added = productService.addProduct(
                name, category, quantity, salePrice
        );

        if (added) {
            redirectAttributes.addFlashAttribute(
                    "success", "Product added successfully.");
        } else {
            redirectAttributes.addFlashAttribute(
                    "error", "Invalid sale price. Enter a positive value with up to two decimal places.");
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

    // Validates product details and sale price before saving changes
    @PostMapping("/update")
    public String updateProduct(@RequestParam int id,
                                @RequestParam String name,
                                @RequestParam String category,
                                @RequestParam(required = false) BigDecimal salePrice,
                                RedirectAttributes redirectAttributes) {

        if (name.isBlank() || category.isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "error", "Invalid product details.");

            return "redirect:/";
        }

        boolean updated = productService.updateProduct(
                id, name, category, salePrice
        );

        if (updated) {
            redirectAttributes.addFlashAttribute(
                    "success", "Product updated successfully.");
        } else {
            redirectAttributes.addFlashAttribute(
                    "error", "Unable to update product. Check the product details and sale price.");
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
