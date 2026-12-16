package com.example.salesmanagement.proposal.domain;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Iterator;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 提案した商品。1 つ以上で、同じ商品は重ねない。 */
@ValueObject
public record 提案商品の一覧(List<商品コード> 商品) implements Iterable<商品コード> {

    public 提案商品の一覧 {
        商品 = List.copyOf(商品);
        if (商品.isEmpty()) {
            throw new 業務ルール違反("提案する商品を 1 つ以上選んでください");
        }
        if (商品.stream().distinct().count() != 商品.size()) {
            throw new 業務ルール違反("同じ商品が重なっています");
        }
    }

    @Override
    public Iterator<商品コード> iterator() {
        return 商品.iterator();
    }
}
