package edu.itc.shop.repository;

import edu.itc.shop.domain.Product;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
class ProductRepositoryPostgresIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    ProductRepository repository;

    @Test
    void findByNameContainingIgnoreCase_returnsMatchingProducts() {
        repository.save(new Product("KB-PG-01", "Mechanical Keyboard", 5000));
        repository.save(new Product("MS-PG-01", "Wireless Mouse", 2500));
        repository.flush();

        assertThat(repository.findByNameContainingIgnoreCase("KEYBOARD"))
                .extracting(Product::sku)
                .containsExactly("KB-PG-01");
    }

    @Test
    void searchByPattern_usesPostgresIlikeCaseInsensitiveMatch() {
        repository.save(new Product("KB-PG-02", "Mechanical Keyboard", 5000));
        repository.save(new Product("MS-PG-02", "Wireless Mouse", 2500));
        repository.flush();

        assertThat(repository.searchByPattern("%KEY%"))
                .extracting(Product::sku)
                .containsExactly("KB-PG-02");
    }
}