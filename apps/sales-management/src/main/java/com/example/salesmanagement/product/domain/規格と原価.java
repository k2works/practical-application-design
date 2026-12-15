package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.金額;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 内容量や入数の表記と、標準の原価。どちらも任意で、無ければ持たない（US-01）。
 */
@ValueObject
public record 規格と原価(String 規格, 金額 原価) {

    private static final int 規格の文字数 = 100;
    private static final long 原価の上限の円 = 1_000_000;

    public 規格と原価 {
        規格 = Optional.ofNullable(規格).map(String::strip).filter(表記 -> !表記.isEmpty()).orElse(null);
        if (規格 != null && 規格.length() > 規格の文字数) {
            throw new 業務ルール違反("規格は 100 文字以内で入力してください");
        }
        if (原価 != null && (原価.円() < 0 || 原価.円() > 原価の上限の円)) {
            throw new 業務ルール違反("原価は 0 円以上 1,000,000 円以下にしてください");
        }
    }

    public static 規格と原価 なし() {
        return new 規格と原価(null, null);
    }
}
