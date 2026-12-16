package com.example.salesmanagement.security.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 絞り込んだ監査ログ。新しい順で、最大件数までを持つ。最大件数に達したときは、見えていない記録があるかもしれない。
 */
@ValueObject
public record 監査ログの一覧(List<監査記録> 記録) {

    /** 一覧に出す最大の件数。 */
    public static final int 最大件数 = 1000;

    /** 最大件数を超えた分は持たない。 */
    public 監査ログの一覧 {
        記録 = List.copyOf(記録.size() > 最大件数 ? 記録.subList(0, 最大件数) : 記録);
    }

    /** 最大件数に達したか。達したときは、見えていない記録があるかもしれない。 */
    public boolean 上限に達した() {
        return 記録.size() >= 最大件数;
    }
}
