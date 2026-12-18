package edu.itc.shop.service;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;

import static org.junit.jupiter.api.Assertions.assertTrue;

class IdGeneratorTest {

    private static final Set<String> GENERATED_IDS = new HashSet<>();
    private final IdGenerator generator = new IdGenerator();

    @RepeatedTest(value = 200, name = "{currentRepetition}/{totalRepetitions}")
    void generatedIdsAreUnique(RepetitionInfo repetition) {
        String id = generator.nextOrderId();

        assertTrue(id.matches("ORD-[0-9A-Z]{8}"),
                "Invalid ID format: " + id);
        assertTrue(GENERATED_IDS.add(id),
                "ID collision at " + repetition.getCurrentRepetition()
                        + "/" + repetition.getTotalRepetitions() + ": " + id);
    }
}
