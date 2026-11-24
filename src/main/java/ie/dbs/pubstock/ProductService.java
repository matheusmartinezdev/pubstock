package ie.dbs.pubstock;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    private final List<Product> products = new ArrayList<>();

    public ProductService() {
        products.add(new Product(1, "Guinness", "Keg", 24));
        products.add(new Product(2, "Rockshore", "Keg", 18));
        products.add(new Product(3, "Jameson", "Spirit", 12));
        products.add(new Product(4, "Smirnoff", "Spirit", 3));
        products.add(new Product(5, "Heineken", "Keg", 15));
    }

    public List<Product> getProducts() {
        return products;
    }

    public void addProduct(String name, String category, int quantity) {
        int id = 1;

        for (Product product : products) {
            if (product.getId() >= id) {
                id = product.getId() + 1;
            }
        }

        products.add(new Product(id, name, category, quantity));
    }

    public int countLowStock() {
        int count = 0;

        for (Product product : products) {
            if (product.getQuantity() < 5) {
                count++;
            }
        }

        return count;
    }
    public void deleteProduct(int id) {
        products.removeIf(product -> product.getId() == id);
    }
}