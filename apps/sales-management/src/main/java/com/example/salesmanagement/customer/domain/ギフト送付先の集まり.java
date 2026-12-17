package com.example.salesmanagement.customer.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 人の顧客のギフト送付先。有効なものは 10 件まで（Q24）。無効にしたものは数えない（Q25）。 */
@ValueObject
public record ギフト送付先の集まり(List<ギフト送付先> 全部) {

    public static final int 上限 = 10;

    public ギフト送付先の集まり {
        全部 = List.copyOf(全部);
    }

    public ギフト送付先の集まり 有効なもの() {
        return new ギフト送付先の集まり(全部.stream().filter(ギフト送付先::有効).toList());
    }

    public ギフト送付先の集まり 無効なもの() {
        return new ギフト送付先の集まり(全部.stream().filter(送付先 -> !送付先.有効()).toList());
    }

    public int 有効な件数() {
        return 有効なもの().全部().size();
    }

    /** もう 1 件足せるかを確かめる。足せないときは、直す手がかりをつけて断る。 */
    public void 足せることを確かめる() {
        if (有効な件数() >= 上限) {
            throw new 業務ルール違反("ギフト送付先は 10 件までです。使わないものを無効にしてください");
        }
    }
}
