package com.example.productionmanagement.identity.datasource;

import com.example.productionmanagement.identity.domain.監査記録;
import com.example.productionmanagement.identity.domain.監査記録リポジトリ;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** 監査ログのデータソース。業務とは別の接続で書くので、MyBatis のマッパーは使わない。 */
@Repository
public class 監査データソース implements 監査記録リポジトリ {

    /** 利用者 ID は、存在しないログイン ID なら NULL になる。 */
    private static final String 追記 = """
            INSERT INTO "監査ログデータ" (
                "利用者ID", "ログインID", "操作", "結果", "テーブル名", "レコードID", "操作日時", "備考", "作成者", "更新者")
            VALUES (
                (SELECT "利用者ID" FROM "利用者マスタ" WHERE "ログインID" = ?),
                ?, CAST(? AS "監査操作"), ?, ?, ?, ?, ?, ?, ?)""";

    private final JdbcClient 接続;

    public 監査データソース(@Qualifier(監査の接続の設定.書き込み) JdbcClient 接続) {
        this.接続 = 接続;
    }

    @Override
    public void 記録する(監査記録 記録) {
        String ログインID = 記録.ログインID().値();
        接続.sql(追記)
                .params(ログインID, ログインID, 記録.操作().name(), 記録.結果().name(), 記録.対象().テーブル名(),
                        記録.対象().レコードID(), 記録.日時(), 記録.備考(), ログインID, ログインID)
                .update();
    }
}
