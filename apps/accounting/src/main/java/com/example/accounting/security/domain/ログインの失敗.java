package com.example.accounting.security.domain;

import java.time.LocalDateTime;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * ログインの失敗。
 * 続けて失敗した回数と、ロックした日時。
 */
@ValueObject
public record ログインの失敗(int 回数, Optional<LocalDateTime> ロック日時) {

    public static ログインの失敗 なし() {
        return new ログインの失敗(0, Optional.empty());
    }

    public boolean ロックされている(LocalDateTime 日時, ロックの規則 規則) {
        return ロック日時.filter(始まり -> 日時.isBefore(始まり.plus(規則.長さ()))).isPresent();
    }

    /** ロックの間の失敗では、ロックを延ばさない。ロックが解けた後は、1 回目から数え直す。 */
    public ログインの失敗 もう一度失敗する(LocalDateTime 日時, ロックの規則 規則) {
        if (ロックされている(日時, 規則)) {
            return this;
        }
        int 次の回数 = ロック日時.isPresent() ? 1 : 回数 + 1;
        return new ログインの失敗(次の回数, Optional.of(日時).filter(始まり -> 次の回数 >= 規則.回数()));
    }
}
