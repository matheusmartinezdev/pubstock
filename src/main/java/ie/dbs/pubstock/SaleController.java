
package ie.dbs.pubstock;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.List;

@Controller
public class SaleController {

    private final SaleService saleService;
    private final ProductService productService;

    public SaleController(SaleService saleService,
                          ProductService productService) {

        this.saleService = saleService;
        this.productService = productService;
    }

    // Loads the sales page and daily revenue summary
    @GetMapping("/sales")
    public String sales(Model model, HttpServletRequest request) {

        List<Sale> todaySales = saleService.getTodaySales();
        List<Product> availableProducts = new ArrayList<>();

        // Only displays products with available stock and a valid price
        for (Product product : productService.getProducts()) {

            if (product.getQuantity() > 0
                    && product.getSalePrice() != null
                    && product.getSalePrice().signum() > 0) {

                availableProducts.add(product);
            }
        }

        model.addAttribute("products", availableProducts);
        model.addAttribute("sales", saleService.getSales());

        // Only provides the daily revenue summary to managers
        if (request.isUserInRole("MANAGER")) {
            model.addAttribute("todayRevenue",
                    saleService.calculateRevenue(todaySales));
        }

        model.addAttribute("todaySales", todaySales.size());

        model.addAttribute("todayUnitsSold",
                saleService.countUnitsSold(todaySales));

        return "sales";
    }

    // Registers a sale and displays the operation result
    @PostMapping("/sales/add")
    public String registerSale(@RequestParam int productId,
                               @RequestParam int quantity,
                               RedirectAttributes redirectAttributes) {

        boolean registered = saleService.registerSale(
                productId, quantity);

        if (registered) {

            redirectAttributes.addFlashAttribute(
                    "success", "Sale registered successfully.");

        } else {

            redirectAttributes.addFlashAttribute(
                    "error", "Unable to register sale. Check the product price and available stock.");
        }

        return "redirect:/sales";
    }
}
