package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.金額;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 販売明細の集まり。
 */
@ValueObject
public record 販売明細の集まり(List<販売明細> 明細) implements Iterable<販売明細> {

    public 販売明細の集まり {
        明細 = List.copyOf(明細);
    }

    public boolean 無い() {
        return 明細.isEmpty();
    }

    /** 本体、消費税、税込の合計の組。 */
    public 販売の金額 金額() {
        return new 販売の金額(金額の合計(), 消費税の合計(), 税込の合計());
    }

    public 金額 金額の合計() {
        return 合計(販売明細::金額);
    }

    public 金額 消費税の合計() {
        return 合計(販売明細::消費税額);
    }

    public 金額 税込の合計() {
        return 合計(販売明細::税込金額);
    }

    @Override
    public Iterator<販売明細> iterator() {
        return 明細.iterator();
    }

    private 金額 合計(Function<販売明細, 金額> 項目) {
        return 明細.stream().map(項目).reduce(金額.零, 金額::足す);
    }
}
