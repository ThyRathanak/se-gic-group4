package edu.itc.shop.domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "\n"})
    void blankSkuIsRejected(String sku) {
        assertThrows(IllegalArgumentException.class,
                () -> new Product(sku, "Name", 100));
    }
}
