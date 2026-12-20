
package edu.itc.shop.repository;

import edu.itc.shop.domain.Product;

import jakarta.persistence.PersistenceException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import jakarta.persistence.EntityManager;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class ProductRepositoryTest {

    @Autowired
    EntityManager entityManager;

    @Autowired
    ProductRepository repository;

    @Test
    void findByNameContainingIgnoreCase_returnsMatchingProducts() {
        entityManager.persist(new Product("KB-01", "Mechanical Keyboard", 5000));
        entityManager.persist(new Product("MS-01", "Wireless Mouse", 2500));

        entityManager.flush();
        entityManager.clear();

        var results = repository.findByNameContainingIgnoreCase("KEYBOARD");

        assertThat(results)
                .extracting(Product::sku)
                .containsExactly("KB-01");
    }

    @Test
    void findBySku_returnsEmptyWhenNotFound() {
        entityManager.persist(new Product("KB-01", "Mechanical Keyboard", 5000));
        entityManager.flush();
        entityManager.clear();

        assertThat(repository.findBySku("nope")).isEmpty();
    }

    @Test
    void duplicateSku_throwsPersistenceException() {
        entityManager.persist(new Product("KB-01", "Mechanical Keyboard", 5000));
        entityManager.flush();

        assertThatThrownBy(() -> {
            entityManager.persist(new Product("KB-01", "Another Keyboard", 6000));
            entityManager.flush();
        }).isInstanceOf(PersistenceException.class);
    }
}
