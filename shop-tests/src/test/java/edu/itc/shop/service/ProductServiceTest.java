package edu.itc.shop.service;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.Product;
import edu.itc.shop.repository.ProductRepository;
import edu.itc.shop.testing.ProductBuilder;
import edu.itc.shop.web.dto.CreateProduct;
import edu.itc.shop.web.dto.ProductDto;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import static edu.itc.shop.testing.ProductBuilder.aProduct;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    ProductRepository repo;

    @Mock
    PriceClient prices;

    @Captor
    ArgumentCaptor<Product> savedProduct;

    final Clock clock = Clock.fixed(
            Instant.parse("2026-09-25T10:00:00Z"),
            ZoneOffset.UTC
    );

    ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService(repo, prices, clock);
    }

    @Test
    void createFetchesThePriceThenSavesTheProduct() {

        when(prices.currentPrice("KB-01"))
                .thenReturn(Money.of("49.90"));

        when(repo.save(any(Product.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ProductDto dto = service.create(
                new CreateProduct("KB-01", "Mechanical Keyboard")
        );

        verify(repo).save(savedProduct.capture());

        Product product = savedProduct.getValue();

        assertThat(product.sku()).isEqualTo("KB-01");
        assertThat(product.priceCents()).isEqualTo(4990);
        assertThat(product.createdAt()).isEqualTo(clock.instant());

        assertThat(dto.priceCents()).isEqualTo(4990);

        InOrder order = inOrder(prices, repo);

        order.verify(prices).currentPrice("KB-01");
        order.verify(repo).save(any(Product.class));
    }

    @Test
    void createDoesNotSaveWhenThePriceApiIsDown() {

        when(prices.currentPrice("KB-01"))
                .thenThrow(new PriceUnavailableException("503"));

        assertThatThrownBy(() ->
                service.create(
                        new CreateProduct("KB-01", "Mechanical Keyboard")
                )
        )
                .isInstanceOf(PriceUnavailableException.class)
                .hasMessageContaining("503");

        verify(repo, never()).save(any(Product.class));
    }

    @Test
    void getThrowsWhenProductDoesNotExist() {

        when(repo.findById(42L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(42L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("Product 42 not found");
    }

    @Test
    void restockThrowsWhenRemovingMoreThanAvailableStock() {

        Product product = aProduct()
                .withSku("KB-01")
                .withName("Mechanical Keyboard")
                .withPriceCents(4990)
                .withStock(5)
                .build();

        when(repo.findById(42L))
                .thenReturn(Optional.of(product));

        assertThatThrownBy(() -> service.restock(42L, -10))
                .isInstanceOf(InsufficientStockException.class);

        verifyNoInteractions(prices);
    }
    
    @Test
    void strictStubsDemo() {
        // No unnecessary stubbing: the test only checks its assertion.
        assertThat(1 + 1).isEqualTo(2);
    }

}