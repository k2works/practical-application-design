package com.example.productionmanagement.sales.application;

import com.example.productionmanagement.sales.domain.行の誤り;
import java.util.List;

/** 受注残の移行の結果。誤りがあれば、受注は 0 件。 */
public record 受注残の移行の結果(int 受注の件数, int 数量の合計, List<行の誤り> 誤り) {

    public 受注残の移行の結果 {
        誤り = List.copyOf(誤り);
    }
}
