package com.example.productionmanagement.inventory.presentation;

/** 棚卸の 1 製品の表示。 */
public record 棚卸の行の表示(
        String code, String name, int book, String counted, String difference, String reason, int allocated,
        boolean overAllocated, int shipping) {
}
