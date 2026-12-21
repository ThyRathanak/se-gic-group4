package edu.itc.shop.web;

import edu.itc.shop.domain.Money;
import edu.itc.shop.security.JwtService;
import edu.itc.shop.service.PriceClient;
import edu.itc.shop.web.dto.ProductDto;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
@ActiveProfiles("test")
class ProductApiIT {

    @Autowired
    TestRestTemplate rest;

    @Autowired
    JwtService jwt;

    @MockitoBean
    PriceClient priceClient;

    @Test
    void adminCanCreateThenReadProduct() {
        given(priceClient.currentPrice("IT-KB-01")).willReturn(Money.of("49.90"));

        HttpHeaders headers = adminHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>(
                "{\"sku\":\"IT-KB-01\",\"name\":\"Integration Keyboard\"}", headers);

        ResponseEntity<ProductDto> created = rest.exchange(
                "/api/products", HttpMethod.POST, request, ProductDto.class);

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getHeaders().getLocation()).isNotNull();

        ResponseEntity<ProductDto> fetched = rest.exchange(
                created.getHeaders().getLocation(), HttpMethod.GET,
                new HttpEntity<>(adminHeaders()), ProductDto.class);

        assertThat(fetched.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(fetched.getBody()).isNotNull();
        assertThat(fetched.getBody().name()).isEqualTo("Integration Keyboard");
    }

    @Test
    void missingProductReturnsProblemDetail() {
        ResponseEntity<ProblemDetail> response = rest.exchange(
                "/api/products/999", HttpMethod.GET,
                new HttpEntity<>(adminHeaders()), ProblemDetail.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getDetail()).isEqualTo("Product 999 not found");
    }

    private HttpHeaders adminHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(jwt.issue("admin", List.of("ROLE_ADMIN")));
        return headers;
    }
}