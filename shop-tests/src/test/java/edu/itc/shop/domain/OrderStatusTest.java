package edu.itc.shop.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderStatusTest {

    @Test
    void newStatusIsEditable() {
        assertTrue(OrderStatus.NEW.isEditable());
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, names = {"PAID", "SHIPPED", "CANCELLED"})
    void closedStatusesAreNotEditable(OrderStatus status) {
        assertFalse(status.isEditable());
    }
}
