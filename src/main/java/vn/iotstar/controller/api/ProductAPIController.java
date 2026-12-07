package vn.iotstar.controller.api;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.model.Response;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;
import vn.iotstar.service.IStorageService;

@RestController
@RequestMapping(path = "/api/product")
@Tag(name = "Product API", description = "CRUD API quản lý sản phẩm (Product)")
public class ProductAPIController {

    private final IProductService productService;
    private final ICategoryService categoryService;
    private final IStorageService storageService;

    public ProductAPIController(IProductService productService,
                                ICategoryService categoryService,
                                IStorageService storageService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.storageService = storageService;
    }

    @GetMapping
    @Operation(summary = "Lấy danh sách tất cả Product (hỗ trợ lọc theo keyword hoặc categoryId)")
    public ResponseEntity<Response> getAllProduct(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "categoryId", required = false) Long categoryId) {
        List<Product> list;
        if (categoryId != null) {
            list = productService.findByCategoryId(categoryId);
        } else if (StringUtils.hasText(keyword)) {
            list = productService.findByProductNameContaining(keyword.trim());
        } else {
            list = productService.findAll();
        }
        return new ResponseEntity<>(new Response(true, "Thành công", list), HttpStatus.OK);
    }

    @GetMapping(path = "/{id}")
    @Operation(summary = "Lấy chi tiết 1 Product theo ID (GET)")
    public ResponseEntity<Response> getProductById(@PathVariable("id") Long id) {
        Optional<Product> product = productService.findById(id);
        if (product.isPresent()) {
            return new ResponseEntity<>(new Response(true, "Thành công", product.get()), HttpStatus.OK);
        }
        return new ResponseEntity<>(new Response(false, "Không tìm thấy sản phẩm", null), HttpStatus.NOT_FOUND);
    }

    @PostMapping(path = "/getProduct")
    @Operation(summary = "Lấy chi tiết 1 Product theo ID (POST)")
    public ResponseEntity<Response> getProduct(@Validated @RequestParam("id") Long id) {
        return getProductById(id);
    }

    @PostMapping(path = "/addProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Thêm mới Product (hỗ trợ upload hình ảnh)")
    public ResponseEntity<Response> addProduct(
            @Validated @RequestParam("productName") String productName,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @Validated @RequestParam("unitPrice") Double unitPrice,
            @RequestParam(value = "discount", defaultValue = "0") Double discount,
            @Validated @RequestParam("description") String description,
            @Validated @RequestParam("categoryId") Long categoryId,
            @Validated @RequestParam("quantity") Integer quantity,
            @RequestParam(value = "status", defaultValue = "1") Short status) {

        if (!StringUtils.hasText(productName)) {
            return new ResponseEntity<>(new Response(false, "Tên sản phẩm không được để trống", null),
                    HttpStatus.BAD_REQUEST);
        }

        Optional<Product> optProduct = productService.findByProductName(productName.trim());
        if (optProduct.isPresent()) {
            return new ResponseEntity<>(
                    new Response(false, "Sản phẩm này đã tồn tại trong hệ thống", optProduct.get()),
                    HttpStatus.BAD_REQUEST);
        }

        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return new ResponseEntity<>(new Response(false, "Category không tồn tại", null),
                    HttpStatus.BAD_REQUEST);
        }

        Product product = new Product();
        product.setProductName(productName.trim());
        product.setUnitPrice(unitPrice);
        product.setDiscount(discount != null ? discount : 0.0);
        product.setDescription(description);
        product.setQuantity(quantity);
        product.setStatus(status != null ? status : (short) 1);
        product.setCategory(optCategory.get());
        product.setCreateDate(new Timestamp(System.currentTimeMillis()));

        if (imageFile != null && !imageFile.isEmpty()) {
            String uuString = UUID.randomUUID().toString();
            String filename = storageService.getStorageFilename(imageFile, uuString);
            storageService.store(imageFile, filename);
            product.setImages(filename);
        }

        Product saved = productService.save(product);
        return new ResponseEntity<>(new Response(true, "Thêm sản phẩm thành công", saved), HttpStatus.OK);
    }

    @PutMapping(path = "/updateProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Cập nhật Product (hỗ trợ upload hình ảnh mới)")
    public ResponseEntity<Response> updateProduct(
            @Validated @RequestParam("productId") Long productId,
            @Validated @RequestParam("productName") String productName,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @Validated @RequestParam("unitPrice") Double unitPrice,
            @RequestParam(value = "discount", defaultValue = "0") Double discount,
            @Validated @RequestParam("description") String description,
            @Validated @RequestParam("categoryId") Long categoryId,
            @Validated @RequestParam("quantity") Integer quantity,
            @RequestParam(value = "status", defaultValue = "1") Short status) {

        Optional<Product> optProduct = productService.findById(productId);
        if (optProduct.isEmpty()) {
            return new ResponseEntity<>(new Response(false, "Không tìm thấy sản phẩm", null), HttpStatus.NOT_FOUND);
        }

        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return new ResponseEntity<>(new Response(false, "Category không tồn tại", null), HttpStatus.BAD_REQUEST);
        }

        Product product = optProduct.get();
        product.setProductName(productName.trim());
        product.setUnitPrice(unitPrice);
        product.setDiscount(discount != null ? discount : 0.0);
        product.setDescription(description);
        product.setQuantity(quantity);
        product.setStatus(status != null ? status : (short) 1);
        product.setCategory(optCategory.get());

        if (imageFile != null && !imageFile.isEmpty()) {
            String uuString = UUID.randomUUID().toString();
            String filename = storageService.getStorageFilename(imageFile, uuString);
            storageService.store(imageFile, filename);
            product.setImages(filename);
        }

        Product updated = productService.save(product);
        return new ResponseEntity<>(new Response(true, "Cập nhật sản phẩm thành công", updated), HttpStatus.OK);
    }

    @DeleteMapping(path = "/deleteProduct")
    @Operation(summary = "Xóa Product theo productId")
    public ResponseEntity<Response> deleteProduct(@Validated @RequestParam("productId") Long productId) {
        Optional<Product> optProduct = productService.findById(productId);
        if (optProduct.isEmpty()) {
            return new ResponseEntity<>(new Response(false, "Không tìm thấy sản phẩm", null), HttpStatus.NOT_FOUND);
        }
        Product deleted = optProduct.get();
        productService.delete(deleted);
        return new ResponseEntity<>(new Response(true, "Xóa sản phẩm thành công", deleted), HttpStatus.OK);
    }
}
