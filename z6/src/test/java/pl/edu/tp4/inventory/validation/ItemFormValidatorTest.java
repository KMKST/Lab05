package pl.edu.tp4.inventory.validation;

import org.junit.jupiter.api.Test;
import pl.edu.tp4.inventory.model.Item;

import static org.junit.jupiter.api.Assertions.*;

class ItemFormValidatorTest {

    @Test
    void shouldAcceptValidInput() {
        ItemFormValidator.ValidationResult result = ItemFormValidator.validateAndBuild(
                null, "  Mysz USB ", " 49,99 ", " 10 "
        );

        assertTrue(result.isValid());
        Item item = result.getValidItem();
        assertNotNull(item);
        assertEquals("Mysz USB", item.getName());
        assertEquals(49.99, item.getPrice(), 0.001);
        assertEquals(10, item.getQuantity());
    }

    @Test
    void shouldRejectInvalidInputWithoutThrowing() {
        ItemFormValidator.ValidationResult result = ItemFormValidator.validateAndBuild(
                1, "   ", "abc", "-5"
        );

        assertFalse(result.isValid());
        assertNull(result.getValidItem());
        assertEquals(3, result.getErrors().size());
    }
}
