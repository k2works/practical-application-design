package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.顧客番号;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 統合の候補の集まり。同じ顧客は 1 件にまとめる（人が確定する。自動では統合しない）。 */
@ValueObject
public record 統合の候補の一覧(List<統合の候補> 並び) {

    public 統合の候補の一覧 {
        並び = List.copyOf(並び);
    }

    /** 電話で一致した顧客と、メールで一致した顧客から作る。電話で一致した顧客を先に並べる。 */
    public static 統合の候補の一覧 作る(List<顧客番号> 電話で一致, List<顧客番号> メールで一致) {
        Set<顧客番号> 順 = new LinkedHashSet<>(電話で一致);
        順.addAll(メールで一致);
        return new 統合の候補の一覧(順.stream()
                .map(顧客 -> new 統合の候補(顧客, 電話で一致.contains(顧客), メールで一致.contains(顧客)))
                .toList());
    }

    public Stream<統合の候補> 候補() {
        return 並び.stream();
    }

    public boolean 空か() {
        return 並び.isEmpty();
    }
}
