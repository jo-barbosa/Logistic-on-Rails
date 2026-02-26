package domain;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AllocationModeTest {
    @Test
    void label_matchesExpected() {
        assertEquals("Strict", AllocationMode.STRICT.label());
        assertEquals("Partial", AllocationMode.PARTIAL.label());
    }

    @Test
    void getValues_returnsLabelsInEnumOrder() {
        String[] values = AllocationMode.getValues();
        assertArrayEquals(new String[] { "Strict", "Partial" }, values);
    }

    @Test
    void testGetValuesFromLabel(){
        assertSame(AllocationMode.STRICT, AllocationMode.fromLabel("Strict"));
        assertSame(AllocationMode.STRICT, AllocationMode.fromLabel("strict"));
        assertSame(AllocationMode.STRICT, AllocationMode.fromLabel("  STRICT  "));

        assertSame(AllocationMode.PARTIAL, AllocationMode.fromLabel("Partial"));
        assertSame(AllocationMode.PARTIAL, AllocationMode.fromLabel("partial"));
        assertSame(AllocationMode.PARTIAL, AllocationMode.fromLabel("  PARTIAL  "));
        assertThrows(IllegalArgumentException.class, () -> AllocationMode.fromLabel(""));
        assertThrows(IllegalArgumentException.class, () -> AllocationMode.fromLabel(null));
        assertThrows(IllegalArgumentException.class, () -> AllocationMode.fromLabel("NOT VALID "));
        assertThrows(IllegalArgumentException.class, () -> AllocationMode.fromLabel("alsonotvalid"));

    }
}
