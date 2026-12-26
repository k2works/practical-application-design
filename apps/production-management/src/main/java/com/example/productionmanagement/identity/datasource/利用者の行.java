package com.example.productionmanagement.identity.datasource;

import java.time.LocalDateTime;

/** 利用者マスタの行。 */
public record 利用者の行(
        String ログインID, String 利用者名, String パスワードハッシュ, String 利用者状態, int 連続失敗回数, LocalDateTime ロック日時) {
}
