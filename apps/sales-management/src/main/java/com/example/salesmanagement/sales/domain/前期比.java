package com.example.salesmanagement.sales.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 今期の売上と、前期の売上の比べ方。前期が 0 のときは、割合で比べない。 */
@ValueObject
public record 前期比(long 今期, long 前期) {

    private static final BigDecimal 百 = BigDecimal.valueOf(100);
    private static final int 割合の小数桁 = 1;

    public boolean 比べられる() {
        return 前期 != 0;
    }

    public long 増減() {
        return 今期 - 前期;
    }

    /** 増減の割合（％）。小数第 1 位で四捨五入する。前期が 0 のときは空。 */
    public Optional<BigDecimal> 割合() {
        if (!比べられる()) {
            return Optional.empty();
        }
        return Optional.of(BigDecimal.valueOf(増減()).multiply(百)
                .divide(BigDecimal.valueOf(前期).abs(), 割合の小数桁, RoundingMode.HALF_UP));
    }

    /** 今期が前期の何パーセントか（例：105%、96.5%）。小数第 1 位で四捨五入し、末尾の 0 は書かない。前期が 0 なら「前期なし」。 */
    public String 比率の表示() {
        return 割合()
                .map(割合 -> 割合.add(百).stripTrailingZeros().toPlainString() + "%")
                .orElse("前期なし");
    }

    /** 画面に出す文字。増えたら「+」、減ったら「-」、変わらなければ符号なし。 */
    public String 表示() {
        return 割合().map(割合 -> 符号(割合) + 割合.abs().toPlainString() + "%").orElse("前期なし");
    }

    private static String 符号(BigDecimal 割合) {
        return switch (割合.signum()) {
            case 1 -> "+";
            case -1 -> "-";
            default -> "";
        };
    }
}
