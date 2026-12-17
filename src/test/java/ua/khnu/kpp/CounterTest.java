package ua.khnu.kpp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class CounterTest {
    @Test
    void incrementsFromTwoToThree() {
        Counter counter = new Counter(2);

        assertEquals(2, counter.value());
        counter.increment();
        assertEquals(3, counter.value());
    }

    @Test
    void rejectsInvalidOperations() {
        assertThrows(IllegalArgumentException.class, () -> new Counter(-1));

        Counter counter = new Counter(Integer.MAX_VALUE);
        assertThrows(IllegalStateException.class, counter::increment);
    }
}   