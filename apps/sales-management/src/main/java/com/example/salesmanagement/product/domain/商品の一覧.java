package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.商品コード;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 商品の一覧。
 */
@ValueObject
public record 商品の一覧(List<商品> 商品) implements Iterable<商品> {

    public 商品の一覧 {
        商品 = List.copyOf(商品);
    }

    /** 指定日に店頭で売れる内容を、並びのまま取り出す。売れない商品は含まない。 */
    public Stream<店頭の商品> 店頭の商品(LocalDate 指定日) {
        return 商品.stream().flatMap(項目 -> 項目.店頭の商品(指定日).stream());
    }

    /** 商品コードの順序で並べ替える。並べ方は、呼び出し側が決める。 */
    public 商品の一覧 並べ替える(Comparator<商品コード> 順序) {
        Comparator<商品> 比較 = (左, 右) -> 順序.compare(左.商品コード(), 右.商品コード());
        return new 商品の一覧(商品.stream().sorted(比較).toList());
    }

    @Override
    public Iterator<商品> iterator() {
        return 商品.iterator();
    }
}
