package com.example.accounting.security.domain;

import com.example.accounting.shared.記録の内容;
import java.util.Map;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 登録利用者。一覧に出す内容で、パスワードは持たない。
 */
@ValueObject
public record 登録利用者(利用者の情報 情報, 利用の状態 状態) {

    /** 変更の前後として残す内容。 */
    public 記録の内容 記録の内容() {
        return new 記録の内容(Map.of(
                "利用者名", 情報.氏名(),
                "連絡先", 情報.連絡先().orElse(""),
                "役割", 情報.役割().名称(),
                "利用者状態", 状態.状態().name()));
    }

    public 登録利用者 役割を変えた(役割 新しい役割) {
        return new 登録利用者(
                new 利用者の情報(情報.ログインID(), 情報.氏名(), 新しい役割, 情報.連絡先()), 状態);
    }

    /** 仮のパスワードから、もう一度始める。役割は変えない。 */
    public 登録利用者 再開した() {
        return new 登録利用者(情報, 利用の状態.仮の());
    }

    public 登録利用者 情報を変えた(利用者の情報 新しい情報) {
        return new 登録利用者(新しい情報, 状態);
    }

    public 登録利用者 停止した() {
        return new 登録利用者(情報, new 利用の状態(利用者状態.停止, 状態.初回設定済()));
    }
}
