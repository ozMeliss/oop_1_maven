
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;

public class RangeTest {

    private RangeSet<Integer> rangeSet;
    private RangeMap<Integer, String> rangeMap;

    @BeforeEach
    void setUp() {
        rangeSet = new RangeSet<>();
        rangeMap = new RangeMap<>();
    }

    @Test
    void testRangeSetAddOperations() {
        // Arrange
        RangeSet<Integer> rangeSet = new RangeSet<>();

        // Act
        rangeSet.add(Range.closedOpen(1, 5));
        rangeSet.add(Range.closedOpen(3, 8));
        rangeSet.add(Range.closedOpen(10, 12));

        // Assert
        assertFalse(rangeSet.isEmpty());
        assertEquals(2, rangeSet.size()); // [1,8) и [10,12) после объединения
    }

    @Test
    void testRangeSetContains() {
        // Arrange
        rangeSet.add(Range.closedOpen(1, 8));
        rangeSet.add(Range.closedOpen(10, 12));

        // Act & Assert
        assertTrue(rangeSet.contains(4), "Should contain value within first range");
        assertFalse(rangeSet.contains(9), "Should not contain value between ranges");
        assertTrue(rangeSet.contains(11), "Should contain value within second range");
        assertFalse(rangeSet.contains(0), "Should not contain value below first range");
        assertFalse(rangeSet.contains(15), "Should not contain value above second range");
    }

    @Test
    void testRangeContaining() {
        // Arrange
        rangeSet.add(Range.closedOpen(1, 8));
        rangeSet.add(Range.closedOpen(10, 12));

        // Act & Assert
        Range<Integer> range6 = rangeSet.rangeContaining(6);
        assertNotNull(range6, "Should find range containing 6");
        assertTrue(range6.contains(6));

        Range<Integer> range11 = rangeSet.rangeContaining(11);
        assertNotNull(range11, "Should find range containing 11");
        assertTrue(range11.contains(11));

        assertNull(rangeSet.rangeContaining(9), "Should not find range for value between ranges");
        assertNull(rangeSet.rangeContaining(0), "Should not find range for value below ranges");
    }

    @Test
    void testRangeSetRemove() {
        // Arrange
        rangeSet.add(Range.closedOpen(1, 8));
        rangeSet.add(Range.closedOpen(10, 12));
        int initialSize = rangeSet.size();

        // Act
        rangeSet.remove(Range.closedOpen(4, 6));

        // Assert
        assertEquals(initialSize + 1, rangeSet.size()); // После удаления должно быть больше диапазонов
        assertTrue(rangeSet.contains(3), "Should contain value before removed range");
        assertFalse(rangeSet.contains(5), "Should not contain value within removed range");
        assertTrue(rangeSet.contains(7), "Should contain value after removed range");
        assertTrue(rangeSet.contains(11), "Should still contain values in other ranges");
    }

    @Test
    void testRangeMapPutOperations() {
        // Act
        rangeMap.put(Range.closedOpen(90, 100), "A");
        rangeMap.put(Range.closedOpen(80, 90), "B");
        rangeMap.put(Range.closedOpen(70, 80), "C");
        rangeMap.put(Range.closed(0, 70), "F");

        // Assert
        assertEquals(4, rangeMap.size());
        assertEquals("A", rangeMap.get(95), "Should return A for value in [90,100)");
        assertEquals("B", rangeMap.get(85), "Should return B for value in [80,90)");
        assertEquals("C", rangeMap.get(75), "Should return C for value in [70,80)");
        assertEquals("F", rangeMap.get(65), "Should return F for value in [0,70]");
        assertNull(rangeMap.get(105), "Should return null for value outside all ranges");
    }

    @Test
    void testRangeMapOverlap() {
        // Arrange
        rangeMap.put(Range.closedOpen(90, 100), "A");
        rangeMap.put(Range.closedOpen(80, 90), "B");
        rangeMap.put(Range.closedOpen(70, 80), "C");

        // Act
        rangeMap.put(Range.closed(75, 85), "Good");

        // Assert
        assertEquals("Good", rangeMap.get(80), "Should return Good for overlapping range");
        assertEquals("Good", rangeMap.get(77), "Should return Good for value in overlapping range");
        assertEquals("C", rangeMap.get(73), "Should return C for value before overlapping range");
        assertEquals("Good", rangeMap.get(82), "Should return Good for value in overlapping range");
        assertEquals("B", rangeMap.get(87), "Should return B for value after overlapping range");
    }

    @Test
    void testRangeIteration() {
        // Arrange
        StringBuilder result = new StringBuilder();

        // Act
        for (Integer i : Range.closedOpen(0, 5)) {
            result.append(i).append(" ");
        }

        // Assert
        assertEquals("0 1 2 3 4 ", result.toString(), "Should iterate through all values in range");
    }

    @Test
    void testRangeBoundaries() {
        // Act
        rangeSet.add(Range.closed(1, 5));
        rangeSet.add(Range.open(5, 10));

        // Assert
        assertTrue(rangeSet.contains(5), "Should contain 5 from closed range [1,5]");
        assertFalse(rangeSet.contains(10), "Should not contain 10 from open range (5,10)");
    }

    @Test
    void testComplexRangeScenario() {
        // Act
        rangeSet.add(Range.closedOpen(1, 5));
        rangeSet.add(Range.closedOpen(3, 8));
        rangeSet.add(Range.closedOpen(10, 15));
        rangeSet.add(Range.closedOpen(12, 18));

        // Assert
        assertTrue(rangeSet.contains(7), "Should contain value in merged range [1,8)");
        assertFalse(rangeSet.contains(8), "Should not contain upper bound of open range");
        assertFalse(rangeSet.contains(9), "Should not contain value between ranges");
        assertTrue(rangeSet.contains(12), "Should contain value in merged range [10,18)");
        assertTrue(rangeSet.contains(17), "Should contain value in merged range [10,18)");
        assertFalse(rangeSet.contains(18), "Should not contain upper bound of open range");
    }

    @Test
    void testEmptyRangeSet() {
        // Assert
        assertTrue(rangeSet.isEmpty(), "New RangeSet should be empty");
        assertEquals(0, rangeSet.size());
        assertFalse(rangeSet.contains(1), "Empty set should not contain any value");
        assertNull(rangeSet.rangeContaining(1), "Empty set should not find any range");
    }

    @Test
    void testEmptyRangeMap() {
        // Assert
        assertTrue(rangeMap.isEmpty(), "New RangeMap should be empty");
        assertEquals(0, rangeMap.size());
        assertNull(rangeMap.get(1), "Empty map should return null for any key");
    }

    @Test
    void testSingleRangeOperations() {
        // Arrange
        rangeSet.add(Range.closedOpen(5, 10));

        // Act & Assert
        assertTrue(rangeSet.contains(7));
        assertFalse(rangeSet.contains(4));
        assertFalse(rangeSet.contains(10));

        Range<Integer> foundRange = rangeSet.rangeContaining(7);
        assertNotNull(foundRange);
        assertEquals(5, foundRange.lowerEndpoint());
        assertEquals(10, foundRange.upperEndpoint());
    }

}