package pl.edu.tp4.inventory.validation;

import pl.edu.tp4.inventory.model.Item;

import java.util.ArrayList;
import java.util.List;

public class ItemFormValidator {

    public static class ValidationResult {
        private final List<String> errors = new ArrayList<>();
        private Item validItem;

        public void addError(String message) {
            errors.add(message);
        }

        public boolean isValid() {
            return errors.isEmpty();
        }

        public List<String> getErrors() {
            return errors;
        }

        public Item getValidItem() {
            return validItem;
        }

        public void setValidItem(Item validItem) {
            this.validItem = validItem;
        }
    }

    public static ValidationResult validateAndBuild(Integer currentId, String rawName, String rawPrice, String rawQuantity) {
        ValidationResult result = new ValidationResult();

        String name = (rawName != null) ? rawName.trim() : "";
        String priceText = (rawPrice != null) ? rawPrice.trim().replace(',', '.') : "";
        String qtyText = (rawQuantity != null) ? rawQuantity.trim() : "";

        if (name.isEmpty()) {
            result.addError("Pole „Nazwa” nie może być puste.");
        } else if (name.length() > 100) {
            result.addError("Pole „Nazwa” może mieć maksymalnie 100 znaków.");
        }

        Double price = null;
        if (priceText.isEmpty()) {
            result.addError("Pole „Cena” jest wymagane.");
        } else {
            try {
                price = Double.parseDouble(priceText);
                if (!Double.isFinite(price) || price <= 0) {
                    result.addError("Cena musi być większa od zera.");
                }
            } catch (NumberFormatException ex) {
                result.addError("Cena musi być poprawną liczbą (np. 29.99).");
            }
        }

        Integer quantity = null;
        if (qtyText.isEmpty()) {
            result.addError("Pole „Ilość” jest wymagane.");
        } else {
            try {
                quantity = Integer.parseInt(qtyText);
                if (quantity < 0) {
                    result.addError("Ilość nie może być ujemna.");
                }
            } catch (NumberFormatException ex) {
                result.addError("Ilość musi być liczbą całkowitą.");
            }
        }

        if (result.isValid()) {
            result.setValidItem(new Item(currentId, name, price, quantity));
        }

        return result;
    }
}
