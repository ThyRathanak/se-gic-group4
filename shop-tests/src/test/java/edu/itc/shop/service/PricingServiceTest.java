package edu.itc.shop.service;

import java.math.BigDecimal;
import java.util.List;

import edu.itc.shop.domain.Money;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("PricingService")
class PricingServiceTest {

    private static TaxTable taxTable;
    private PricingService pricingService;

    @BeforeAll
    static void loadTaxTable() {
        taxTable = TaxTable.load("eu-2026");
    }

    @BeforeEach
    void setUp() {
        pricingService = new PricingService(taxTable);
    }

    @AfterEach
    void tearDown() {
        pricingService = null;
    }

    @Test
    @DisplayName("gross() for DE adds 19 % VAT and breakdown has 3 lines")
    void grossForGermany() {
        Money net = Money.of("10.00");
        Money gross = pricingService.gross(net, "DE");

        assertAll("gross",
                () -> assertEquals(new BigDecimal("11.90"), gross.amount()),
                () -> assertEquals(Money.EUR, gross.currency()),
                () -> assertEquals(3, pricingService.breakdown(net, "DE").size()));
    }

    @Test
    @DisplayName("gross() for empty country code adds no VAT")
    void grossForEmptyCountryAddsNoVat() {
        Money gross = pricingService.gross(Money.of("10.00"), "");
        assertEquals(Money.of("10.00"), gross);
    }

    @Test
    @DisplayName("breakdown() for FR returns net, VAT 20 %, and gross lines")
    void breakdownForFrance() {
        List<PriceLine> lines = pricingService.breakdown(Money.of("100.00"), "FR");

        assertThat(lines)
                .extracting(PriceLine::label, PriceLine::amount)
                .containsExactly(
                        tuple("net", Money.of("100.00")),
                        tuple("VAT 20 %", Money.of("20.00")),
                        tuple("gross", Money.of("120.00")));
    }

    @Nested
    @DisplayName("when country is unknown")
    class WhenCountryIsUnknown {

        @Test
        @DisplayName("gross() throws IllegalArgumentException naming the unknown country XX")
        void grossThrowsForUnknownCountry() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> pricingService.gross(Money.of("10.00"), "XX"));
            assertTrue(ex.getMessage().contains("XX"));
        }
    }
}
