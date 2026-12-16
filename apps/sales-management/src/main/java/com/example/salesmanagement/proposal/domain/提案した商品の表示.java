package com.example.salesmanagement.proposal.domain;

import java.util.Iterator;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 履歴に出す、提案した商品の並び。 */
@ValueObject
public record 提案した商品の表示(List<提案した商品> 商品) implements Iterable<提案した商品> {

    public 提案した商品の表示 {
        商品 = List.copyOf(商品);
    }

    @Override
    public Iterator<提案した商品> iterator() {
        return 商品.iterator();
    }
}
