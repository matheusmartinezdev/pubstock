package ie.dbs.pubstock;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("products", productService.getProducts());
        model.addAttribute("totalProducts", productService.getProducts().size());
        model.addAttribute("lowStock", productService.countLowStock());

        return "index";
    }

    @PostMapping("/add")
    public String addProduct(@RequestParam String name,
                             @RequestParam String category,
                             @RequestParam int quantity) {

        if (!name.isBlank() && !category.isBlank() && quantity >= 0) {
            productService.addProduct(name, category, quantity);
        }

        return "redirect:/";
    }

    @PostMapping("/delete")
    public String deleteProduct(@RequestParam int id) {
        productService.deleteProduct(id);
        return "redirect:/";
    }
    @GetMapping("/edit")
    public String editProduct(@RequestParam int id, Model model) {

        Product product = productService.getProductById(id);

        if (product == null) {
            return "redirect:/";
        }

        model.addAttribute("product", product);

        return "edit";
    }

    @PostMapping("/update")
    public String updateProduct(@RequestParam int id,
                                @RequestParam String name,
                                @RequestParam String category,
                                @RequestParam int quantity) {

        if (!name.isBlank() && !category.isBlank() && quantity >= 0) {
            productService.updateProduct(id, name, category, quantity);
        }

        return "redirect:/";
    }
}