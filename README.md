# BaiTap08 - Repo 1: RESTful API CRUD (Category & Product) + Swagger 3 + AJAX

Thực hiện **Mục 2, Mục 3, Mục 4** của Bài tập 08 (WEBPR330479 - Lập trình Web):
- Xây dựng CRUD RESTful API cho bảng `Categories` và `Products` trên **Spring Boot 3**, hỗ trợ upload file hình ảnh (`IStorageService`).
- Cấu hình **Swagger 3 / OpenAPI 3** (`springdoc-openapi-starter-webmvc-ui`).
- Xây dựng giao diện **Thymeleaf + Bootstrap 5 + jQuery AJAX** để CRUD cho cả bảng Category và Product.

## Cách chạy dự án

### Cách 1: Chạy nhanh bằng H2 Database (không cần tạo DB trước)
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

### Cách 2: Chạy bằng SQL Server
1. Tạo database `baitap08_rest` trên SQL Server và cập nhật `username` / `password` trong `src/main/resources/application.properties`.
2. Chạy:
```bash
mvn spring-boot:run
```

## Các đường dẫn chính (Port `8082`)
- Quản lý Category (AJAX): http://localhost:8082/categories
- Quản lý Product (AJAX): http://localhost:8082/products
- Swagger 3 UI: http://localhost:8082/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8082/v3/api-docs

## Danh sách REST API
### Category (`/api/category`)
- `GET /api/category` (hỗ trợ `?keyword=`)
- `GET /api/category/{id}` và `POST /api/category/getCategory?id=`
- `POST /api/category/addCategory` (`multipart/form-data`: `categoryName`, `icon`)
- `PUT /api/category/updateCategory` (`multipart/form-data`: `categoryId`, `categoryName`, `icon`)
- `DELETE /api/category/deleteCategory?categoryId=`

### Product (`/api/product`)
- `GET /api/product` (hỗ trợ `?keyword=` hoặc `?categoryId=`)
- `GET /api/product/{id}` và `POST /api/product/getProduct?id=`
- `POST /api/product/addProduct` (`multipart/form-data`: `productName`, `categoryId`, `unitPrice`, `discount`, `quantity`, `status`, `description`, `imageFile`)
- `PUT /api/product/updateProduct` (`multipart/form-data`: `productId`, ...)
- `DELETE /api/product/deleteProduct?productId=`
