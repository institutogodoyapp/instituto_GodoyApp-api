package com.alangodoy.studioApp.infrastructure;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
public class MonetaryConverter {

    public static BigDecimal convertSafely(Object value) {
        return convertSafely(value, BigDecimal.ZERO);
    }

    public static BigDecimal convertSafely(Object value, BigDecimal defaultValue) {
        if (value == null) {
            return defaultValue;
        }

        try {
            if (value instanceof BigDecimal) {
                return (BigDecimal) value;
            } else if (value instanceof Number) {
                return new BigDecimal(value.toString());
            } else if (value instanceof String) {
                String strValue = ((String) value).trim();
                return strValue.isEmpty() ? defaultValue : new BigDecimal(strValue);
            }
        } catch (NumberFormatException e) {
            return defaultValue;
        }

        return defaultValue;
    }
}
