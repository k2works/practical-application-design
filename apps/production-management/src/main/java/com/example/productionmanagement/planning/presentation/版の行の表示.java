package com.example.productionmanagement.planning.presentation;

/** 版に載った、1 つの工程の表示。 */
public record 版の行の表示(
        String machine, String date, int order, String lot, String product, String step, int quantity) {
}
