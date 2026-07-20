package com.example.ecommerce.model.type;

public enum Role {
    SUPERVISOR,
    MANAGER,
    CASHIER,
    ACCOUNTANT,
    CUSTOMERS

//    public static Role fromString(String roleStr) {
//        if (roleStr == null || roleStr.trim().isEmpty()) {
//            // Default fallback if no role is supplied
//            return CASHIER;
//        }
//
//        try {
//            // Converts string to uppercase and strips extra spaces to match names perfectly
//            return Role.valueOf(roleStr.toUpperCase().trim());
//        } catch (IllegalArgumentException e) {
//            throw new RuntimeException("Invalid role type: '" + roleStr +
//                    "'. Valid options are: MANAGER, CASHIER, or ACCOUNTANT.");
//        }
//    }
}
