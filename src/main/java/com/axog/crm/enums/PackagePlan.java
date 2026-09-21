package com.axog.crm.enums;

public enum PackagePlan {
    BASIC,
    COPPER,
    SILVER,
    GOLDEN,
    PLATINUM,
    DIAMOND,
    DIMAND, // Legacy spelling from DB
    FREE_5YEAR; // 3 finals reward

    public String getDefaultColor() {
        switch (this) {
            case BASIC: return "#e5e7eb"; // Basic Gray
            case FREE_5YEAR: return "#e2e8f0"; // Soft Gray
            case COPPER: return "#B87333"; // Copper Brown
            case SILVER: return "#C0C0C0"; // Silver Grey
            case GOLDEN: return "#FFD700"; // Gold Yellow
            case PLATINUM: return "#4CAF50"; // Green
            case DIAMOND: 
            case DIMAND: return "#87CEEB"; // Sky Blue
            default: return "#ffffff";
        }
    }
}
