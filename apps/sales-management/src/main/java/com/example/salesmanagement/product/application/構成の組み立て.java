package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.構成の候補;
import com.example.salesmanagement.product.domain.構成明細の一覧;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

/**
 * 指定された商品と数量を読み、構成に入れられることを確かめる。登録と変更で使う。
 */
@Component
class 構成の組み立て {

    private final 商品リポジトリ 商品一覧;
    private final Clock 時計;

    構成の組み立て(商品リポジトリ 商品一覧, Clock 時計) {
        this.商品一覧 = 商品一覧;
        this.時計 = 時計;
    }

    構成の候補 候補(構成明細の一覧 指定) {
        LocalDate 今日 = LocalDate.now(時計);
        // 読んだ温度帯が変わらないように押さえる。順番をそろえて、押さえ合いを避ける
        指定.明細().stream().map(明細 -> 明細.構成商品コード().値()).sorted()
                .forEach(コード -> 商品一覧.押さえる(new 商品コード(コード)));
        return new 構成の候補(指定.明細().stream()
                .map(明細 -> {
                    商品 構成商品 = 商品一覧.商品コードで探す(明細.構成商品コード())
                            .orElseThrow(() -> new 業務ルール違反("商品が見つかりません: " + 明細.構成商品コード().値()));
                    return 構成商品.構成に入れる(明細.数量(), 今日);
                })
                .toList());
    }
}
