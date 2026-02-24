package com.residenciamayores.util;

import javafx.scene.control.TextFormatter;

import java.util.function.UnaryOperator;

public class ValidationUtils {

    /**
     * Solo permite números enteros (0–9)
     */
    public static TextFormatter<String> numericInteger() {

        UnaryOperator<TextFormatter.Change> filter = change -> {
            String text = change.getControlNewText();

            if (text.matches("\\d*")) {
                return change;
            }
            return null;
        };

        return new TextFormatter<>(filter);
    }

    /**
     * Permite números decimales (precio, importe)
     */
    public static TextFormatter<String> numericDecimal() {

        UnaryOperator<TextFormatter.Change> filter = change -> {
            String text = change.getControlNewText();

            if (text.matches("\\d*(\\.\\d{0,2})?")) {
                return change;
            }
            return null;
        };

        return new TextFormatter<>(filter);
    }
}
