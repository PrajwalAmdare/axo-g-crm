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
            case COPPER: return "#fed7aa"; // Soft Orange/Copper
            case SILVER: return "#e2e8f0"; // Soft Silver/Light Gray
            case GOLDEN: return "#fef08a"; // Soft Gold
            case PLATINUM: return "#f3e8ff"; // Soft Platinum/Lavender
            case DIAMOND: 
            case DIMAND: return "#ccfbf1"; // Soft Diamond/Light Teal
            default: return "#ffffff";
        }
    }
}