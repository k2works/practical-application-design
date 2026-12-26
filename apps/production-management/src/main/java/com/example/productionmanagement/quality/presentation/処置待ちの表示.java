package com.example.productionmanagement.quality.presentation;

/** 処置を待つロット。 */
public record 処置待ちの表示(String lot, String product, int passed, int failed, String request) {
}
