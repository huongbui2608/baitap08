package vn.iotstar;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:test_rest_db;MODE=MSSQLServer;DB_CLOSE_DELAY=-1",
        "storage.location=target/test-uploads"
})
class Baitap08RestAjaxApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testSwaggerAndViews() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/category']").exists())
                .andExpect(jsonPath("$.paths['/api/product']").exists());

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("categoryTable")));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("productTable")));
    }

    @Test
    void testCategoryAndProductCrud() throws Exception {
        // 1. Seeded categories exist
        mockMvc.perform(get("/api/category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.body", hasSize(greaterThanOrEqualTo(3))));

        // 2. Add Category with image upload
        MockMultipartFile iconFile = new MockMultipartFile(
                "icon", "test.png", MediaType.IMAGE_PNG_VALUE, "fake-image".getBytes());

        MvcResult addCatRes = mockMvc.perform(multipart("/api/category/addCategory")
                        .file(iconFile)
                        .param("categoryName", "Thời trang test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.body.categoryName").value("Thời trang test"))
                .andExpect(jsonPath("$.body.icon").isNotEmpty())
                .andReturn();

        JsonNode catJson = objectMapper.readTree(addCatRes.getResponse().getContentAsString());
        long categoryId = catJson.path("body").path("categoryId").asLong();

        // 3. Update Category
        mockMvc.perform(multipart("/api/category/updateCategory")
                        .param("categoryId", String.valueOf(categoryId))
                        .param("categoryName", "Thời trang updated")
                        .with(req -> {
                            req.setMethod("PUT");
                            return req;
                        }))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.categoryName").value("Thời trang updated"));

        // 4. Add Product in that Category
        MockMultipartFile prodImg = new MockMultipartFile(
                "imageFile", "prod.png", MediaType.IMAGE_PNG_VALUE, "fake-prod".getBytes());

        MvcResult addProdRes = mockMvc.perform(multipart("/api/product/addProduct")
                        .file(prodImg)
                        .param("productName", "Áo khoác test")
                        .param("unitPrice", "450000")
                        .param("discount", "5")
                        .param("description", "Mô tả test")
                        .param("categoryId", String.valueOf(categoryId))
                        .param("quantity", "10")
                        .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.body.productName").value("Áo khoác test"))
                .andExpect(jsonPath("$.body.category.categoryId").value(categoryId))
                .andReturn();

        long productId = objectMapper.readTree(addProdRes.getResponse().getContentAsString())
                .path("body").path("productId").asLong();

        // 5. Update Product
        mockMvc.perform(multipart("/api/product/updateProduct")
                        .param("productId", String.valueOf(productId))
                        .param("productName", "Áo khoác updated")
                        .param("unitPrice", "500000")
                        .param("discount", "10")
                        .param("description", "Mô tả updated")
                        .param("categoryId", String.valueOf(categoryId))
                        .param("quantity", "20")
                        .param("status", "1")
                        .with(req -> {
                            req.setMethod("PUT");
                            return req;
                        }))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.productName").value("Áo khoác updated"))
                .andExpect(jsonPath("$.body.unitPrice").value(500000.0));

        // 6. Delete Product
        mockMvc.perform(delete("/api/product/deleteProduct")
                        .param("productId", String.valueOf(productId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true));

        // 7. Delete Category
        mockMvc.perform(delete("/api/category/deleteCategory")
                        .param("categoryId", String.valueOf(categoryId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true));
    }
}
