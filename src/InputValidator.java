/** Shared input and model validation rules for the lost-and-found application. */
public final class InputValidator {
    public static final int MIN_ITEM_ID = 1001;
    public static final int MAX_NAME_LENGTH = 80;
    public static final int MAX_DESCRIPTION_LENGTH = 500;
    public static final int MAX_LOCATION_LENGTH = 120;
    public static final int MAX_MENU_INPUT_LENGTH = 32;

    private InputValidator() {
        // Utility class.
    }

    public static String validateName(String value) {
        return validateText(value, "Item name", MAX_NAME_LENGTH, true);
    }

    public static String validateDescription(String value) {
        return validateText(value, "Description", MAX_DESCRIPTION_LENGTH, false);
    }

    public static String validateLocation(String value) {
        return validateText(value, "Location", MAX_LOCATION_LENGTH, true);
    }

    /** Trims text and rejects blank, oversized, control-character, or malformed values. */
    public static String validateText(String value, String field, int maxLength, boolean simpleCharactersOnly) {
        if (value == null) {
            throw new IllegalArgumentException(field + " is required.");
        }
        String normalized = value.trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be empty or whitespace-only.");
        }
        if (normalized.length() > maxLength) {
            throw new IllegalArgumentException(field + " must be at most " + maxLength + " characters.");
        }

        boolean hasLetterOrDigit = false;
        for (int offset = 0; offset < normalized.length();) {
            int codePoint = normalized.codePointAt(offset);
            offset += Character.charCount(codePoint);
            if (Character.isISOControl(codePoint)) {
                throw new IllegalArgumentException(field + " cannot contain control characters.");
            }
            if (Character.isLetterOrDigit(codePoint)) {
                hasLetterOrDigit = true;
            } else if (simpleCharactersOnly && !Character.isWhitespace(codePoint)
                    && "'’-.,()/#&".indexOf(codePoint) < 0) {
                throw new IllegalArgumentException(field + " contains unsupported special characters.");
            }
        }
        if (!hasLetterOrDigit) {
            throw new IllegalArgumentException(field + " must contain at least one letter or number.");
        }
        return normalized;
    }

    /** Accepts ASCII decimal digits only and safely rejects overflow and out-of-range values. */
    public static int parseWholeNumber(String value, String field, int minimum, int maximum) {
        if (value == null || value.isEmpty() || value.length() > MAX_MENU_INPUT_LENGTH) {
            throw new IllegalArgumentException(field + " must be a whole number.");
        }
        for (int i = 0; i < value.length(); i++) {
            if (value.charAt(i) < '0' || value.charAt(i) > '9') {
                throw new IllegalArgumentException(field + " must contain digits only.");
            }
        }
        final int number;
        try {
            number = Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " is too large.", e);
        }
        if (number < minimum || number > maximum) {
            throw new IllegalArgumentException(field + " must be between " + minimum + " and " + maximum + ".");
        }
        if (!Integer.toString(number).equals(value)) {
            throw new IllegalArgumentException(field + " must use the standard decimal format without leading zeros.");
        }
        return number;
    }

    /** Validates fields restored from storage or supplied directly to the model. */
    public static void validateItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Item record cannot be null.");
        }
        if (item.getId() < MIN_ITEM_ID) {
            throw new IllegalArgumentException("Item ID must be at least " + MIN_ITEM_ID + ".");
        }
        validateName(item.getName());
        validateDescription(item.getDescription());
        validateLocation(item.getLocation());
        if (item.getReportDate() == null || item.getReportDate().isAfter(java.time.LocalDate.now())) {
            throw new IllegalArgumentException("Report date is missing or in the future.");
        }
        if (item.getStatus() == null) {
            throw new IllegalArgumentException("Item status is required.");
        }
    }
}
