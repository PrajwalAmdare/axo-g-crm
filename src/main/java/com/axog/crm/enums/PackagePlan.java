package com.axog.crm.enums;

public enum PackagePlan {
    COPPER,
    SILVER,
    GOLDEN,
    PLATINUM,
    DIMAND,
    BASIC, // Free
    STANDARD, // ₹2,000
    PREMIUM, // ₹5,000
    CUSTOM, // negotiated
    FREE_5YEAR; // 3 finals reward

    public String getDefaultColor() {
        switch (this) {
            case PREMIUM: return "#fef08a"; // Soft Gold/Yellow
            case STANDARD: return "#bae6fd"; // Soft Blue
            case FREE_5YEAR: return "#e2e8f0"; // Soft Gray
            case CUSTOM: return "#ebd5ff"; // Soft Purple
            case COPPER: return "#fed7aa"; // Soft Orange/Copper
            case SILVER: return "#e2e8f0"; // Soft Silver/Light Gray
            case GOLDEN: return "#fef08a"; // Soft Gold
            case PLATINUM: return "#f3e8ff"; // Soft Platinum/Lavender
            case DIMAND: return "#ccfbf1"; // Soft Diamond/Light Teal
            default: return "#ffffff";
        }
    }
}