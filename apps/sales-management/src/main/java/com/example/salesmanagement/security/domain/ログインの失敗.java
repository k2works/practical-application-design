package com.example.salesmanagement.security.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 続けて失敗した回数と、ロックした日時。
 */
@ValueObject
public record ログインの失敗(int 回数, LocalDateTime ロック日時) {

    public static ログインの失敗 なし() {
        return new ログインの失敗(0, null);
    }

    public boolean ロックされている(LocalDateTime 日時, ロックの規則 規則) {
        return ロック日時 != null && 日時.isBefore(ロック日時.plus(規則.ロックする時間()));
    }

    /** ロック中の失敗はロックを延ばさない。ロックが解けた後は数え直す。 */
    public ログインの失敗 失敗する(LocalDateTime 日時, ロックの規則 規則) {
        if (ロックされている(日時, 規則)) {
            return this;
        }
        int 次の回数 = ロック日時 == null ? 回数 + 1 : 1;
        return new ログインの失敗(次の回数, 次の回数 >= 規則.上限の回数() ? 日時 : null);
    }
}
