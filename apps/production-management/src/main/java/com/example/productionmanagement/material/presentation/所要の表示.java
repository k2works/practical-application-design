package com.example.productionmanagement.material.presentation;

import com.example.productionmanagement.material.domain.資材;
import com.example.productionmanagement.material.domain.週の過不足;
import java.math.BigDecimal;
import java.util.List;

/** 資材 1 つ分の所要と不足の表示。 */
record 所要の表示(資材の表示の行 material, String stock, String ordered, List<週の行> weeks, String shortage) {

    record 週の行(String week, String required, String arriving, String shortage) {
    }

    static 所要の表示 作る(資材 資材, 数の組 数, List<週の過不足> 週) {
        BigDecimal 不足 = 週.stream().map(週の過不足::不足).reduce(BigDecimal.ZERO, BigDecimal::max);
        return new 所要の表示(資材の表示の行.作る(資材), 文字(数.在庫()), 文字(数.発注残()),
                週.stream().map(一つ -> new 週の行(一つ.週().toString(), 文字(一つ.所要()), 文字(一つ.入る量()),
                        文字(一つ.不足()))).toList(),
                不足.signum() > 0 ? 文字(不足) : "");
    }

    record 数の組(BigDecimal 在庫, BigDecimal 発注残) {
    }

    private static String 文字(BigDecimal 数) {
        return 数.stripTrailingZeros().toPlainString();
    }
}
