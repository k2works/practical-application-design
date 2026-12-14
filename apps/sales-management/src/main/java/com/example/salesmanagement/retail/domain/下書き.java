package com.example.salesmanagement.retail.domain;

import java.util.Iterator;
import java.util.List;

/**
 * 入力中の販売の明細。確定するまで記録しない。
 */
public record 下書き(List<下書きの行> 行) implements Iterable<下書きの行> {

    public 下書き {
        行 = List.copyOf(行);
    }

    @Override
    public Iterator<下書きの行> iterator() {
        return 行.iterator();
    }
}
