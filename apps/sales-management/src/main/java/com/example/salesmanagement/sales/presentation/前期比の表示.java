package com.example.salesmanagement.sales.presentation;

import com.example.salesmanagement.sales.domain.前期比;
import java.math.BigDecimal;

/** 前期比を、画面に出す文字にする。表示の言葉は画面の側が持ち、ドメインは数だけを持つ。 */
final class 前期比の表示 {

    private static final BigDecimal 百 = BigDecimal.valueOf(100);
    private static final String 前期なし = "前期なし";

    private 前期比の表示() {
    }

    /** 今期が前期の何パーセントか（例：105%、96.5%）。末尾の 0 は書かない。前期が 0 なら「前期なし」。 */
    static String 比率(前期比 比) {
        return 比.割合()
                .map(割合 -> 割合.add(百).stripTrailingZeros().toPlainString() + "%")
                .orElse(前期なし);
    }

    /** 増減の割合。増えたら「+」、減ったら「-」、変わらなければ符号なし。前期が 0 なら「前期なし」。 */
    static String 増減(前期比 比) {
        return 比.割合().map(割合 -> 符号(割合) + 割合.abs().toPlainString() + "%").orElse(前期なし);
    }

    private static String 符号(BigDecimal 割合) {
        return switch (割合.signum()) {
            case 1 -> "+";
            case -1 -> "-";
            default -> "";
        };
    }
}
