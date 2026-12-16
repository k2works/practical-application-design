package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.金額;
import java.util.Iterator;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 紙の控えの明細。 */
@ValueObject
public record 後入力の明細(List<後入力の行> 行) implements Iterable<後入力の行> {

    public 後入力の明細 {
        行 = List.copyOf(行);
    }

    /** 商品と個数だけの下書き。明細の組み立ては、確定と同じ道を通す。 */
    public 下書き 下書き() {
        return new 下書き(行.stream().map(一件 -> new 下書きの行(一件.商品コード(), 一件.個数())).toList());
    }

    public 金額 紙の合計() {
        return 行.stream().map(後入力の行::紙の税込金額).reduce(金額.零, 金額::足す);
    }

    @Override
    public Iterator<後入力の行> iterator() {
        return 行.iterator();
    }
}
