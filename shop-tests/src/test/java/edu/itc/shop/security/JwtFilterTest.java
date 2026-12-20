package edu.itc.shop.security;

import java.util.List;

import edu.itc.shop.service.ProductService;
import io.jsonwebtoken.JwtException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.itc.shop.web.ProductController;

@WebMvcTest(ProductController.class)
@Import({SecurityConfig.class, JwtFilter.class})
@ActiveProfiles("test")
class JwtFilterTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ProductService productService;

    @MockitoBean
    JwtService jwt;

    @Test
    void missingToken_returns401WithoutParsingJwt() throws Exception {
        mvc.perform(get("/api/products"))
                .andExpect(status().isUnauthorized());

        then(jwt).shouldHaveNoInteractions();
    }

    @Test
    void validToken_authenticatesUser() throws Exception {
        given(jwt.parse("valid-token"))
                .willReturn(new JwtClaims("alice", List.of("ROLE_USER")));

        mvc.perform(get("/api/products")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer valid-token"))
                .andExpect(status().isOk());

        then(jwt).should().parse("valid-token");
    }

    @Test
    void expiredToken_returns401WithProblemDetail() throws Exception {
        given(jwt.parse("expired-token"))
                .willThrow(new JwtException("expired"));

        mvc.perform(get("/api/products")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer expired-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("expired"));

        then(jwt).should().parse("expired-token");
    }
}