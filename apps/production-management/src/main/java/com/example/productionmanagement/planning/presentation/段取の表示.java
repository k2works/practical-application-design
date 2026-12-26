package com.example.productionmanagement.planning.presentation;

/** 段取順の画面に出す、1 つの作業。 */
public record 段取の表示(
        int order, String lot, int sequence, String product, int quantity, String breakdown, String step, String mold,
        boolean sameMold, boolean movable) {
}
