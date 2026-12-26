package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.Objects;

/** ロットを作る受注明細として、画面から送られた値。 */
public record 明細の入力(String order, String line) {

    public 明細の入力 {
        order = Objects.requireNonNullElse(order, "");
        line = Objects.requireNonNullElse(line, "");
    }

    受注明細番号 番号() {
        try {
            return new 受注明細番号(new 受注番号(order), Integer.parseInt(line));
        } catch (NumberFormatException 例外) {
            throw (業務ルール違反) new 業務ルール違反("受注明細を選んでください").initCause(例外);
        }
    }
}
