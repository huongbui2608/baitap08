package vn.iotstar.controller.api;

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
import vn.iotstar.model.Response;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IStorageService;

@RestController
@RequestMapping(path = "/api/category")
@Tag(name = "Category API", description = "CRUD API quản lý danh mục (Category)")
public class CategoryAPIController {

    private final ICategoryService categoryService;
    private final IStorageService storageService;

    public CategoryAPIController(ICategoryService categoryService, IStorageService storageService) {
        this.categoryService = categoryService;
        this.storageService = storageService;
    }

    @GetMapping
    @Operation(summary = "Lấy danh sách tất cả Category (hỗ trợ lọc theo keyword)")
    public ResponseEntity<Response> getAllCategory(
            @RequestParam(value = "keyword", required = false) String keyword) {
        List<Category> list = StringUtils.hasText(keyword)
                ? categoryService.findByCategoryNameContaining(keyword.trim())
                : categoryService.findAll();
        return new ResponseEntity<>(new Response(true, "Thành công", list), HttpStatus.OK);
    }

    @GetMapping(path = "/{id}")
    @Operation(summary = "Lấy chi tiết 1 Category theo ID (GET)")
    public ResponseEntity<Response> getCategoryById(@PathVariable("id") Long id) {
        Optional<Category> category = categoryService.findById(id);
        if (category.isPresent()) {
            return new ResponseEntity<>(new Response(true, "Thành công", category.get()), HttpStatus.OK);
        }
        return new ResponseEntity<>(new Response(false, "Không tìm thấy Category", null), HttpStatus.NOT_FOUND);
    }

    @PostMapping(path = "/getCategory")
    @Operation(summary = "Lấy chi tiết 1 Category theo ID (POST)")
    public ResponseEntity<Response> getCategory(@Validated @RequestParam("id") Long id) {
        Optional<Category> category = categoryService.findById(id);
        if (category.isPresent()) {
            return new ResponseEntity<>(new Response(true, "Thành công", category.get()), HttpStatus.OK);
        }
        return new ResponseEntity<>(new Response(false, "Thất bại", null), HttpStatus.NOT_FOUND);
    }

    @PostMapping(path = "/addCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Thêm mới Category (hỗ trợ upload file icon)")
    public ResponseEntity<Response> addCategory(
            @Validated @RequestParam("categoryName") String categoryName,
            @RequestParam(value = "icon", required = false) MultipartFile icon) {
        if (!StringUtils.hasText(categoryName)) {
            return new ResponseEntity<>(new Response(false, "Tên Category không được để trống", null),
                    HttpStatus.BAD_REQUEST);
        }
        Optional<Category> optCategory = categoryService.findByCategoryName(categoryName.trim());
        if (optCategory.isPresent()) {
            return new ResponseEntity<>(
                    new Response(false, "Category đã tồn tại trong hệ thống", optCategory.get()),
                    HttpStatus.BAD_REQUEST);
        }

        Category category = new Category();
        if (icon != null && !icon.isEmpty()) {
            String uuString = UUID.randomUUID().toString();
            String filename = storageService.getStorageFilename(icon, uuString);
            storageService.store(icon, filename);
            category.setIcon(filename);
        }
        category.setCategoryName(categoryName.trim());
        Category saved = categoryService.save(category);
        return new ResponseEntity<>(new Response(true, "Thêm thành công", saved), HttpStatus.OK);
    }

    @PutMapping(path = "/updateCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Cập nhật Category (hỗ trợ upload icon mới)")
    public ResponseEntity<Response> updateCategory(
            @Validated @RequestParam("categoryId") Long categoryId,
            @Validated @RequestParam("categoryName") String categoryName,
            @RequestParam(value = "icon", required = false) MultipartFile icon) {
        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return new ResponseEntity<>(new Response(false, "Không tìm thấy Category", null), HttpStatus.NOT_FOUND);
        }

        Category category = optCategory.get();
        if (icon != null && !icon.isEmpty()) {
            String uuString = UUID.randomUUID().toString();
            String filename = storageService.getStorageFilename(icon, uuString);
            storageService.store(icon, filename);
            category.setIcon(filename);
        }
        category.setCategoryName(categoryName.trim());
        Category updated = categoryService.save(category);
        return new ResponseEntity<>(new Response(true, "Cập nhật thành công", updated), HttpStatus.OK);
    }

    @DeleteMapping(path = "/deleteCategory")
    @Operation(summary = "Xóa Category theo categoryId")
    public ResponseEntity<Response> deleteCategory(@Validated @RequestParam("categoryId") Long categoryId) {
        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return new ResponseEntity<>(new Response(false, "Không tìm thấy Category", null), HttpStatus.NOT_FOUND);
        }
        Category deleted = optCategory.get();
        categoryService.delete(deleted);
        return new ResponseEntity<>(new Response(true, "Xóa thành công", deleted), HttpStatus.OK);
    }
}
