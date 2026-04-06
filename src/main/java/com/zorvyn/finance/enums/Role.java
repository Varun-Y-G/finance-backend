package com.zorvyn.finance.enums;

public enum Role {
    VIEWER,    // Read-only: can view dashboard and records
    ANALYST,   // Read + summaries: can view records and analytics
    ADMIN      // Full access: manage records and users
}
