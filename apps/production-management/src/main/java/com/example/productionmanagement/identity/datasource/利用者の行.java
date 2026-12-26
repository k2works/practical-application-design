package com.example.productionmanagement.identity.datasource;

import java.time.LocalDateTime;

/** 利用者マスタの行。 */
public record 利用者の行(
        String ログインID, String 利用者名, String 部門コード, String パスワードハッシュ, String 利用者状態, int 連続失敗回数,
        LocalDateTime ロック日時, boolean 仮パスワード, boolean 共用端末, int バージョン, int ログインの版, String 役割) {
}
