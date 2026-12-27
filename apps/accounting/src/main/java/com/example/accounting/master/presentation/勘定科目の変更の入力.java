package com.example.accounting.master.presentation;

import java.util.Objects;

/**
 * 勘定科目の変更の入力。
 */
public record 勘定科目の変更の入力(String name, String costCategory, String displayOrder, String partnerRequired, int version) {

    public 勘定科目の変更の入力 {
        name = Objects.requireNonNullElse(name, "");
        costCategory = Objects.requireNonNullElse(costCategory, "");
        displayOrder = Objects.requireNonNullElse(displayOrder, "");
        partnerRequired = Objects.requireNonNullElse(partnerRequired, "");
    }
}
