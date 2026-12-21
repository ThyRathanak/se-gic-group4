package edu.itc.shop.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class ProductQueryTest {

    @Autowired
    ProductRepository repository;

    @Test
    @Sql("/fixtures/products.sql")
    void countByPriceCentsLessThan_returnsTwoProducts() {
        assertThat(repository.countByPriceCentsLessThan(2000)).isEqualTo(2);
    }
}