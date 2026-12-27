package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.商品の温度帯の照会;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 温度帯の名前から、配送方法を決める表。表の中身は、H22（EC 担当への確認）が済むまで仮。値として持ち、後から直せる。
 * 注文の配送方法は、明細の商品の温度帯のうち、いちばん厳しいものの便にする（1 注文 1 配送依頼）。ただし、冷蔵と冷凍が
 * 混ざる注文は、黙って冷凍便にすると冷蔵の生肉が凍るので、決めずに断り、人が分けて扱う（レビュー IT28。H22 で確かめる）。
 */
@ValueObject
public record 配送方法の表(Map<String, 配送方法> 対応) {

    public 配送方法の表 {
        対応 = Map.copyOf(対応);
    }

    /** 仮の表：常温は常温便、冷蔵は冷蔵便、冷凍は冷凍便。 */
    public static 配送方法の表 仮の表() {
        return new 配送方法の表(Map.of("常温", 配送方法.常温便, "冷蔵", 配送方法.冷蔵便, "冷凍", 配送方法.冷凍便));
    }

    public 配送方法 決める(EC引当の行の一覧 行, 商品の温度帯の照会 温度帯) {
        Set<配送方法> 方法 = 行.行().map(一行 -> 一行の配送方法(一行.商品(), 温度帯)).collect(Collectors.toSet());
        if (方法.contains(配送方法.冷蔵便) && 方法.contains(配送方法.冷凍便)) {
            throw new 業務ルール違反("冷蔵と冷凍が混ざる注文は、1 個口にできません。人が分けて扱ってください");
        }
        return 方法.stream().reduce(配送方法::厳しい方)
                .orElseThrow(() -> new 業務ルール違反("明細が無いので、配送方法を決められません"));
    }

    private 配送方法 一行の配送方法(商品コード 商品, 商品の温度帯の照会 温度帯) {
        String 名前 = 温度帯.温度帯(商品).orElseThrow(() -> new 業務ルール違反("商品の温度帯が分からないので、配送方法を決められません"));
        配送方法 方法 = 対応.get(名前);
        if (方法 == null) {
            throw new 業務ルール違反("温度帯「" + 名前 + "」の配送方法が決まっていません");
        }
        return 方法;
    }
}
