package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC商品対応リポジトリ;
import com.example.salesmanagement.shared.商品名の照会;
import java.util.List;
import org.springframework.stereotype.Component;

/** 注文の明細に、対応表で結んだ自社の商品名を添える。対応が無い、または商品が無ければ、コードだけ。 */
@Component
class 商品の見せ方 {

    private final EC商品対応リポジトリ 対応表;
    private final 商品名の照会 商品名;

    商品の見せ方(EC商品対応リポジトリ 対応表, 商品名の照会 商品名) {
        this.対応表 = 対応表;
        this.商品名 = 商品名;
    }

    List<明細の表示> 見せる(List<EC注文明細> 明細) {
        var 対応 = 対応表.現在の対応();
        return 明細.stream()
                .map(行 -> new 明細の表示(行.商品().値(), 対応.商品(行.商品()).flatMap(商品名::名称), 行.数量(), 行.金額().円()))
                .toList();
    }
}
