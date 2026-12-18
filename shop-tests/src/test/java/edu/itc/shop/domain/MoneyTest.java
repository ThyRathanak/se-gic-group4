package edu.itc.shop.domain;

import java.math.BigDecimal;
import java.util.Currency;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Money")
class MoneyTest {

    @Test
    @DisplayName("of() keeps two decimals")
    void ofKeepsScale() {
        Money fromExact = Money.of("10.00");
        Money fromWhole = Money.of("10");

        assertEquals(2, fromExact.amount().scale());
        assertEquals(new BigDecimal("10.00"), fromExact.amount());
        assertEquals(2, fromWhole.amount().scale());
        assertEquals(new BigDecimal("10.00"), fromWhole.amount());
    }

    @Test
    @DisplayName("plus() adds two amounts with the same currency")
    void plusAddsTwoAmounts() {
        Money sum = Money.of("10.00").plus(Money.of("2.50"));
        assertEquals(Money.of("12.50"), sum);
    }

    @Test
    @DisplayName("times(3) multiplies the amount by three")
    void timesMultipliesAmount() {
        Money total = Money.of("10.00").times(3);
        assertEquals(Money.of("30.00"), total);
    }

    @Test
    @DisplayName("negative amount is rejected")
    void negativeAmountIsRejected() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> Money.of("-1.00"));
        assertTrue(ex.getMessage().contains("negative"));
    }

    @Test
    @DisplayName("adding two different currencies throws IllegalArgumentException")
    void addingDifferentCurrenciesThrows() {
        Money eur = Money.of("10.00");
        Money usd = new Money(new BigDecimal("10.00"), Currency.getInstance("USD"));
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> eur.plus(usd));
        assertTrue(ex.getMessage().contains("currencies"));
    }

    @Nested
    @DisplayName("rounding")
    class Rounding {

        @Test
        @DisplayName("of(\"10.005\") rounds half-up to 10.01")
        void roundsHalfUp() {
            Money rounded = Money.of("10.005");
            assertEquals(Money.of("10.01"), rounded);
        }

        @Test
        @DisplayName("percentOff(15) on 100.00 gives 85.00")
        void percentOffReducesAmount() {
            Money discounted = Money.of("100.00").percentOff(Percent.of(15));
            assertEquals(Money.of("85.00"), discounted);
        }
    }
}
