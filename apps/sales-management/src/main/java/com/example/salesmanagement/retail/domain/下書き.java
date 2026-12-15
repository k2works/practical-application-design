package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Iterator;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 入力中の販売の明細。確定するまで記録しない。
 */
@ValueObject
public record 下書き(List<下書きの行> 行) implements Iterable<下書きの行> {

    private static final int 行の上限 = 100;

    public 下書き {
        行 = List.copyOf(行);
        if (行.size() > 行の上限) {
            throw new 業務ルール違反("明細は 100 行までです");
        }
    }

    @Override
    public Iterator<下書きの行> iterator() {
        return 行.iterator();
    }
}
