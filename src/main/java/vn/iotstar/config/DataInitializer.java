package vn.iotstar.config;

import java.util.Date;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public DataInitializer(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            return;
        }

        Category c1 = categoryRepository.save(new Category(null, "Laptop & Máy tính", null));
        Category c2 = categoryRepository.save(new Category(null, "Điện thoại", null));
        Category c3 = categoryRepository.save(new Category(null, "Phụ kiện công nghệ", null));

        Date now = new Date();
        productRepository.save(new Product(null, "Laptop Asus Vivobook 15", 15, 14500000, null,
                "Laptop văn phòng mỏng nhẹ màn hình 15.6 inch Full HD", 5.0, now, (short) 1, c1));
        productRepository.save(new Product(null, "MacBook Air M3 13 inch", 8, 27990000, null,
                "Chip Apple M3, RAM 16GB, SSD 256GB", 3.0, now, (short) 1, c1));
        productRepository.save(new Product(null, "iPhone 16 Pro 256GB", 20, 28990000, null,
                "Titan tự nhiên, chip A18 Pro, camera 48MP", 2.0, now, (short) 1, c2));
        productRepository.save(new Product(null, "Samsung Galaxy S24 Ultra", 12, 25490000, null,
                "Màn hình Dynamic AMOLED 2X, bút S-Pen tích hợp", 10.0, now, (short) 1, c2));
        productRepository.save(new Product(null, "Tai nghe Sony WH-1000XM5", 25, 6990000, null,
                "Chống ồn chủ động hàng đầu, pin 30 giờ", 8.0, now, (short) 1, c3));
        productRepository.save(new Product(null, "Chuột Logitech MX Master 3S", 30, 2390000, null,
                "Cảm biến 8000 DPI, cuộn MagSpeed siêu êm", 0.0, now, (short) 1, c3));
    }
}
