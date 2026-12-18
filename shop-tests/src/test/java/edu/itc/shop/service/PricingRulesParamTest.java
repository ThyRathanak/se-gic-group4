package edu.itc.shop.service;

import java.util.stream.Stream;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.Percent;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PricingRulesParamTest {

    private static final TaxTable taxes = TaxTable.load("eu-2026");
    private final PricingService pricing = new PricingService(taxes);

    @ParameterizedTest(name = "[{index}] {0} -> {1} %")
    @CsvSource({
            "DE, 19",
            "FR, 20",
            "IE, 23",
            "'', 0"
    })
    void vatRatePerCountry(String country, int expectedRate) {
        assertEquals(expectedRate, taxes.rateFor(country));
    }

    @ParameterizedTest(name = "[{index}] {0} x {1} -> {2}")
    @CsvFileSource(resources = "/fixtures/tax-rates.csv", numLinesToSkip = 1)
    void grossFromCsv(String net, String country, String gross) {
        String countryCode = country == null ? "" : country;
        assertEquals(Money.of(gross), pricing.gross(Money.of(net), countryCode));
    }

    @ParameterizedTest
    @MethodSource("discountCases")
    void discountIsApplied(Money net, Percent off, Money expected) {
        assertEquals(expected, pricing.discounted(net, off));
    }

    static Stream<Arguments> discountCases() {
        return Stream.of(
                Arguments.of(Money.of("100.00"), Percent.of(0), Money.of("100.00")),
                Arguments.of(Money.of("100.00"), Percent.of(15), Money.of("85.00")),
                Arguments.of(Money.of("0.01"), Percent.of(50), Money.of("0.01")),
                Arguments.of(Money.of("100.00"), Percent.of(100), Money.of("0.00")),
                Arguments.of(Money.of("10.00"), Percent.of(33), Money.of("6.70"))
        );
    }
}
