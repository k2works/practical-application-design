package com.example.productionmanagement.production.presentation;


/** 完了の記録の 1 行。 */
public record 履歴の表示(
        String number, String quantity, String worker, String shortage, String at, String by, String correction,
        boolean superseded) {
}
