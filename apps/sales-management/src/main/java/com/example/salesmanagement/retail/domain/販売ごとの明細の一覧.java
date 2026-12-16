package com.example.salesmanagement.retail.domain;

import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 期間の、販売ごとの明細。出せる行数には上限がある。 */
@ValueObject
public record 販売ごとの明細の一覧(List<販売ごとの明細の行> 行) implements Iterable<販売ごとの明細の行> {

    /** 1 回に出せる行数。これを超える期間は、狭めてもらう。 */
    public static final int 最大行数 = 10_000;

    public 販売ごとの明細の一覧 {
        行 = List.copyOf(行);
    }

    public boolean 上限を超えた() {
        return 行.size() > 最大行数;
    }

    /** 上限までの行。 */
    public Stream<販売ごとの明細の行> 出す行() {
        return 行.stream().limit(最大行数);
    }

    @Override
    public Iterator<販売ごとの明細の行> iterator() {
        return 行.iterator();
    }
}
