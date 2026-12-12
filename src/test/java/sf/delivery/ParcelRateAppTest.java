package sf.delivery;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ParcelRateAppTest {
    @ParameterizedTest
    @CsvSource({"1, local, 220", "1000, local, 220", "1001, local, 290",
            "1500, remote, 390", "30000, remote, 3750"})
    void quotesByStartedKilogram(String grams, String zone, int expectedRub) {
        assertEquals(expectedRub, ParcelRateApp.priceRub(grams, zone));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"0", "-1", "01500", "1.5", "30001", "10000000000"})
    void rejectsInvalidWeight(String grams) {
        assertThrows(IllegalArgumentException.class, () -> ParcelRateApp.priceRub(grams, "local"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"nearby", "REMOTE"})
    void rejectsInvalidZone(String zone) {
        assertThrows(IllegalArgumentException.class, () -> ParcelRateApp.priceRub("1500", zone));
    }
}
