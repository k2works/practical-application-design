package com.example.accounting.journal.datasource;

import java.time.LocalDate;

/**
 * 仕訳の行。
 */
public record 仕訳の行(int id, LocalDate entryDate, int year, int month, String description, String inputBy) {
}
