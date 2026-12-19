package com.example.salesmanagement.product.application;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;

/**
 * 一括登録の誤りの一覧。行番号の順。
 */
public record 行の誤り一覧(List<行の誤り> 誤り) implements Iterable<行の誤り> {

    public 行の誤り一覧 {
        誤り = List.copyOf(誤り.stream().sorted(Comparator.comparingInt(行の誤り::行番号)).toList());
    }

    public 行の誤り一覧 合わせる(行の誤り一覧 ほか) {
        return new 行の誤り一覧(Stream.concat(誤り.stream(), ほか.誤り.stream()).toList());
    }

    public int 件数() {
        return 誤り.size();
    }

    public boolean ある() {
        return !誤り.isEmpty();
    }

    @Override
    public Iterator<行の誤り> iterator() {
        return 誤り.iterator();
    }
}
