package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.配送方法;
import java.time.LocalDateTime;
import java.util.List;

/** 梱包一覧の 1 件。顧客の個人情報は持たない。配送方法は、いまの温度帯の表で決めたもの（決められないときは空）。 */
public record 梱包の注文(EC注文番号 番号, LocalDateTime 注文日時, 配送方法 配送方法, List<梱包の品> 品) {

    public 梱包の注文 {
        品 = List.copyOf(品);
    }

    /** 画面と配送依頼に出す配送方法の名前。決められないときは、その旨。 */
    public String 配送方法の名前() {
        return 配送方法 == null ? "決められません（商品の温度帯を確認してください）" : 配送方法.name();
    }

    /** 「商品名 × 数量」を「／」でつないだ、画面と配送依頼に出す品目。 */
    public String 品目() {
        return 品.stream().map(一行 -> 一行.商品名() + " × " + 一行.数量()).collect(java.util.stream.Collectors.joining("／"));
    }
}
