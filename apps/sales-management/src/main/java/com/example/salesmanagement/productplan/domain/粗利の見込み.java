package com.example.salesmanagement.productplan.domain;

import com.example.salesmanagement.shared.金額;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 商品にする前の粗利の見込み。引き継ぐ試作の原価と、店頭の単価（どちらも税抜）の差で、保存しない。
 * 原価は、販売単位あたりの見込み（個数売りは 1 個、計量売りは 100 g）として扱う。
 */
@ValueObject
public record 粗利の見込み(金額 原価, 金額 単価) {

    private static final BigDecimal 百 = BigDecimal.valueOf(100);
    private static final long 最低の単価 = 1L;

    /** 原価が無いとき、単価が 1 円に満たないときは、見込めない。 */
    public static Optional<粗利の見込み> 見込む(Optional<金額> 原価, 金額 単価) {
        return 原価.filter(円 -> 単価.円() >= 最低の単価).map(円 -> new 粗利の見込み(円, 単価));
    }

    public 金額 粗利() {
        return 単価.引く(原価);
    }

    /** 単価に対する粗利の割合（%）。小数第 1 位まで。 */
    public BigDecimal 粗利率() {
        return BigDecimal.valueOf(粗利().円()).multiply(百).divide(BigDecimal.valueOf(単価.円()), 1, RoundingMode.HALF_UP);
    }

    public boolean 赤字() {
        return 粗利().円() < 0;
    }
}
