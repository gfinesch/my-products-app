package it.eng.gen.ai;

public enum OrderStatus {
    CREATED("CREATED"),
    PAID("PAID"),
    SHIPPED("SHIPPED"),
    CANCELLED("CANCELLED");

    private final String value;

    OrderStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static OrderStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("status cannot be null or blank");
        }
        String normalizedValue = value.trim().toUpperCase();
        for (OrderStatus status : OrderStatus.values()) {
            if (status.value.equals(normalizedValue)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid status: " + value + ". Allowed values: CREATED, PAID, SHIPPED, CANCELLED");
    }
}
