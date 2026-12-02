package com.ratibu.expense.domain;

/**
 * Expense classification (ADR-011 §22). Extensible via OTHER for unlisted spend.
 */
public enum ExpenseCategory {
    SUPPLIES,
    RENT,
    UTILITIES,
    TRANSPORT,
    SALARIES,
    MAINTENANCE,
    MARKETING,
    OTHER
}
