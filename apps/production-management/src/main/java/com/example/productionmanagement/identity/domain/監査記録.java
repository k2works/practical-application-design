package com.example.productionmanagement.identity.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/** 誰が、いつ、何をしたか。追記だけで、書き換えない。 */
@ValueObject
public record 監査記録(入力されたログインID ログインID, 監査操作 操作, 記録の結果 結果, LocalDateTime 日時, String 備考) {

    public static 監査記録 ログインに成功(入力されたログインID ログインID, LocalDateTime 日時) {
        return new 監査記録(ログインID, 監査操作.ログイン成功, 記録の結果.成功, 日時, null);
    }

    public static 監査記録 ログインに失敗(入力されたログインID ログインID, LocalDateTime 日時, String 理由) {
        return new 監査記録(ログインID, 監査操作.ログイン失敗, 記録の結果.失敗, 日時, 理由);
    }
}
