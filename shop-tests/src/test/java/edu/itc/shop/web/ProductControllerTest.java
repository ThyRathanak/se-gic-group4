
package edu.itc.shop.web;

import java.util.List;

import edu.itc.shop.service.ProductNotFoundException;
import edu.itc.shop.service.ProductService;
import edu.itc.shop.web.dto.ProductDto;
import edu.itc.shop.security.SecurityConfig;
import edu.itc.shop.security.JwtService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.context.annotation.Import;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@Import(SecurityConfig.class)
class ProductControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    JwtService jwtService;

    @MockitoBean
    ProductService service;

    @Test
    void listProducts_returnsProducts() throws Exception {
        when(service.search(null)).thenReturn(
                List.of(new ProductDto(1L, "KB-01", "Mechanical Keyboard", 5000, 10)));

        mvc.perform(get("/api/products").with(user("alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Mechanical Keyboard"));
    }

    @Test
    void getMissingProduct_returns404() throws Exception {
        when(service.get(999L)).thenThrow(new ProductNotFoundException(999L));

        mvc.perform(get("/api/products/999").with(user("alice")))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void createInvalidProduct_returns400() throws Exception {
        mvc.perform(post("/api/products")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku":"KB-01","name":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("name"));

        verifyNoInteractions(service);
    }

    @Test
    void createProduct_asNormalUser_returns403() throws Exception {
        mvc.perform(post("/api/products")
                        .with(user("alice"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku":"KB-01","name":"Keyboard"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void requestWithoutUser_returns401() throws Exception {
        mvc.perform(get("/api/products"))
                .andExpect(status().isUnauthorized());
    }
}
