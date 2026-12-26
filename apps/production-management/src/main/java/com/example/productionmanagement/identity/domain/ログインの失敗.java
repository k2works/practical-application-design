package com.example.productionmanagement.identity.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/** ログインに続けて失敗した回数と、ロックした日時。ロックしていなければ日時はない。 */
@ValueObject
public record ログインの失敗(int 回数, LocalDateTime ロック日時) {

    public static final ログインの失敗 なし = new ログインの失敗(0, null);

    public boolean ロック中(ロックの決まり 決まり, LocalDateTime 今) {
        return ロックした() && 今.isBefore(ロック日時.plus(決まり.期間()));
    }

    /** ロックの間は数えず、期間も延ばさない。ロックが終わった後は、1 回目から数え直す。 */
    public ログインの失敗 続ける(ロックの決まり 決まり, LocalDateTime 今) {
        if (ロック中(決まり, 今)) {
            return this;
        }
        int 次の回数 = ロックした() ? 1 : 回数 + 1;
        return new ログインの失敗(次の回数, 次の回数 >= 決まり.回数() ? 今 : null);
    }

    private boolean ロックした() {
        return ロック日時 != null;
    }
}
