package com.example.productionmanagement.identity.domain;

import com.example.productionmanagement.shared.監査の対象;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/** 誰が、いつ、何に、何をしたか。追記だけで、書き換えない。 */
@ValueObject
public record 監査記録(
        入力されたログインID ログインID, 監査操作 操作, 記録の結果 結果, 監査の対象 対象, LocalDateTime 日時, String 備考) {

    private static final String 利用者の表 = "利用者マスタ";

    public static 監査記録 ログインに成功(入力されたログインID ログインID, LocalDateTime 日時) {
        return new 監査記録(ログインID, 監査操作.ログイン成功, 記録の結果.成功,
                new 監査の対象(利用者の表, ログインID.値()), 日時, null);
    }

    public static 監査記録 ログインに失敗(入力されたログインID ログインID, LocalDateTime 日時, String 理由) {
        return new 監査記録(ログインID, 監査操作.ログイン失敗, 記録の結果.失敗,
                new 監査の対象(利用者の表, ログインID.値()), 日時, 理由);
    }

    /** 権限のない要求。何を求めたかは、備考に残す。 */
    public static 監査記録 拒否(入力されたログインID ログインID, LocalDateTime 日時, String 要求) {
        return new 監査記録(ログインID, 監査操作.拒否, 記録の結果.失敗,
                new 監査の対象(利用者の表, ログインID.値()), 日時, 要求);
    }

    public static 監査記録 利用者を操作(入力されたログインID 操作者, LocalDateTime 日時, ログインID 対象, 監査操作 操作) {
        return new 監査記録(操作者, 操作, 記録の結果.成功, new 監査の対象(利用者の表, 対象.値()), 日時, null);
    }

    public 監査記録 備考を付ける(String 付ける備考) {
        return new 監査記録(ログインID, 操作, 結果, 対象, 日時, 付ける備考);
    }

    public static 監査記録 確定に成功(入力されたログインID ログインID, 監査の対象 対象, LocalDateTime 日時, String 備考) {
        return new 監査記録(ログインID, 監査操作.確定, 記録の結果.成功, 対象, 日時, 備考);
    }

    public static 監査記録 訂正に成功(入力されたログインID ログインID, 監査の対象 対象, LocalDateTime 日時, String 備考) {
        return new 監査記録(ログインID, 監査操作.訂正, 記録の結果.成功, 対象, 日時, 備考);
    }

    public static 監査記録 取消に成功(入力されたログインID ログインID, 監査の対象 対象, LocalDateTime 日時, String 備考) {
        return new 監査記録(ログインID, 監査操作.取消, 記録の結果.成功, 対象, 日時, 備考);
    }
}
