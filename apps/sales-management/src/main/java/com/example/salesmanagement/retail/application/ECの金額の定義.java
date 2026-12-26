package com.example.salesmanagement.retail.application;

import com.example.salesmanagement.shared.税区分;

/**
 * EC 注文の明細の金額が、税込か税抜か（H23）。EC 基盤の製品が決まるまでの仮の決めは「税込」。
 * 切り替えるのは、{@link EC売上の起票} の定義の 1 か所だけ。
 */
enum ECの金額の定義 {
    税込(税区分.内税),
    税抜(税区分.外税);

    private final 税区分 売上の税区分;

    ECの金額の定義(税区分 売上の税区分) {
        this.売上の税区分 = 売上の税区分;
    }

    /** 課税の商品に使う税区分。非課税の商品は、この定義によらず非課税にする。 */
    税区分 課税の税区分() {
        return 売上の税区分;
    }
}
