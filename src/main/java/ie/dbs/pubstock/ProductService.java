package ie.dbs.pubstock;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getProducts() {
        return productRepository.findAll();
    }

    public void addProduct(String name, String category, int quantity) {
        Product product = new Product(0, name, category, quantity);
        productRepository.save(product);
    }

    public void deleteProduct(int id) {
        productRepository.deleteById(id);
    }

    public int countLowStock() {
        int count = 0;

        for (Product product : productRepository.findAll()) {
            if (product.getQuantity() < 5) {
                count++;
            }
        }

        return count;
    }
}