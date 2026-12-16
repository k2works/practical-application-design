package com.example.salesmanagement.security.domain;

import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 絞り込んだ監査ログ。新しい順で、最大件数までを見せる。最大件数を超える記録があるときは、超えたと分かる。
 */
@ValueObject
public record 監査ログの一覧(List<監査記録> 記録) {

    /** 一覧に見せる最大の件数。 */
    public static final int 最大件数 = 1000;

    /** 問い合わせる件数。上限を超えたかを、事実として言うために、1 件多く取る。 */
    public static final int 問い合わせる件数 = 最大件数 + 1;

    /** 問い合わせる件数を超えた分は持たない。 */
    public 監査ログの一覧 {
        記録 = List.copyOf(記録.size() > 問い合わせる件数 ? 記録.subList(0, 問い合わせる件数) : 記録);
    }

    /** 見せる記録。新しい順で、最大件数まで。 */
    public Stream<監査記録> 見せる記録() {
        return 記録.stream().limit(最大件数);
    }

    /** 最大件数を超える記録がある。見えていない記録がある、と言える。 */
    public boolean 上限を超えた() {
        return 記録.size() > 最大件数;
    }
}
