package edu.itc.shop.service;

import edu.itc.shop.domain.Money;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.client.MockRestServiceServer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@RestClientTest(PriceClient.class)
@TestPropertySource(properties = "shop.price-api.base-url=http://localhost")
class PriceClientTest {

    @Autowired
    PriceClient client;

    @Autowired
    MockRestServiceServer server;

    @Test
    void currentPriceParsesSuccessfulResponse() {
        server.expect(requestTo("http://localhost/prices/KB-01"))
                .andExpect(method(GET))
                .andRespond(withSuccess(
                        "{\"sku\":\"KB-01\",\"amount\":\"49.90\",\"currency\":\"EUR\"}",
                        org.springframework.http.MediaType.APPLICATION_JSON));

        assertThat(client.currentPrice("KB-01")).isEqualTo(Money.of("49.90"));
        server.verify();
    }

    @Test
    void currentPriceTurnsServerErrorIntoPriceUnavailableException() {
        server.expect(requestTo("http://localhost/prices/KB-01"))
                .andExpect(method(GET))
                .andRespond(withServerError());

        assertThatThrownBy(() -> client.currentPrice("KB-01"))
                .isInstanceOf(PriceUnavailableException.class)
                .hasMessageContaining("500");
        server.verify();
    }
}