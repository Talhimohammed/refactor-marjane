package com.nimbleways.springboilerplate.enums;

public enum ProductTypeEnum {

    NORMAL("NORMAL"),
    SEASONAL("SEASONAL"),
    EXPIRABLE("EXPIRABLE")
    ;

    private final String value;

    ProductTypeEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static ProductTypeEnum fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim();
        for (ProductTypeEnum type : values()) {
            if (type.value.equalsIgnoreCase(normalized) || type.name().equalsIgnoreCase(normalized)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown product type: " + value);
    }
}
