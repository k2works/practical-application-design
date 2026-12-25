package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.仕訳番号;

/**
 * 採番マスタの、番号の形。
 */
public record 採番の形(String prefix, int digits) {

    仕訳番号 番号にする(int 年度, int 連番) {
        return new 仕訳番号("%s-%d-%s".formatted(prefix, 年度, 桁をそろえる(連番)));
    }

    private String 桁をそろえる(int 連番) {
        return ("%0" + digits + "d").formatted(連番);
    }
}
