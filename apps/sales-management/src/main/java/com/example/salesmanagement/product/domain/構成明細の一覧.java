package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * ギフトセットに詰める明細の集まり。登録した順。
 */
@ValueObject
public record 構成明細の一覧(List<構成明細> 明細) {

    public 構成明細の一覧 {
        明細 = List.copyOf(明細);
        if (明細.stream().map(構成明細::構成商品コード).distinct().count() != 明細.size()) {
            throw new 業務ルール違反("同じ商品は 1 行にまとめてください");
        }
    }
}
