package com.example.productservice;

import com.example.productservice.dto.ProductRequestDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /api/v1/products - Thất bại khi price = -500, trả về 400 Bad Request với ApiResponseError")
    void testCreateProductInvalidPrice() throws Exception {
        ProductRequestDTO request = ProductRequestDTO.builder()
                .name("Chuột Gaming Logitech G502")
                .price(-500.0)
                .stockQuantity(10)
                .build();

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.message", containsString("Giá sản phẩm phải lớn hơn 0")));
    }

    @Test
    @DisplayName("POST /api/v1/products - Thất bại khi name để trống, trả về 400 Bad Request")
    void testCreateProductBlankName() throws Exception {
        ProductRequestDTO request = ProductRequestDTO.builder()
                .name("")
                .price(100.0)
                .stockQuantity(10)
                .build();

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("Tên sản phẩm không được để trống")));
    }

    @Test
    @DisplayName("POST /api/v1/products - Thất bại khi stockQuantity < 0, trả về 400 Bad Request")
    void testCreateProductNegativeStock() throws Exception {
        ProductRequestDTO request = ProductRequestDTO.builder()
                .name("Bàn phím cơ Keychron K2")
                .price(99.0)
                .stockQuantity(-5)
                .build();

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("Số lượng tồn kho không được âm")));
    }

    @Test
    @DisplayName("POST /api/v1/products - Tạo thành công khi dữ liệu hợp lệ, trả về 201 Created")
    void testCreateProductSuccess() throws Exception {
        ProductRequestDTO request = ProductRequestDTO.builder()
                .name("Màn hình LG UltraFine 27 inch 4K")
                .price(450.0)
                .stockQuantity(15)
                .build();

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name", is("Màn hình LG UltraFine 27 inch 4K")))
                .andExpect(jsonPath("$.price", is(450.0)))
                .andExpect(jsonPath("$.stockQuantity", is(15)));
    }

    @Test
    @DisplayName("GET /api/v1/products/{id} - Trả về 404 ApiResponseError khi ID không tồn tại (Ví dụ ID 99)")
    void testGetProductNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/products/99")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", is("Sản phẩm với ID 99 không tồn tại!")));
    }

    @Test
    @DisplayName("GET /api/v1/products - Lấy danh sách sản phẩm thành công")
    void testGetAllProducts() throws Exception {
        mockMvc.perform(get("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", notNullValue()));
    }
}
