package com.example.productionmanagement.planning.presentation;

/** 予定に届かなかったロット。 */
public record 一部完了の表示(String number, String product, int quantity, String version,
        boolean continuable, boolean continuing, boolean splittable) {
}
