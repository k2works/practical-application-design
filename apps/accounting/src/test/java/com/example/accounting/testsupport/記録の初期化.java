package com.example.accounting.testsupport;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 記録の初期化。
 * 利用者、税区分、大分類の科目、採番の定義は残し、移行の直後の記録に戻す。
 *
 * <p>記録する表を足したら、参照する側を先にしてここに足す。
 */
public final class 記録の初期化 {

    private static final List<String> 消す順序 = List.of(
            "DELETE FROM \"監査ログデータ\"",
            "DELETE FROM \"変更ログ\"",
            "DELETE FROM \"月次勘定科目残高\"",
            "DELETE FROM \"仕訳訂正データ\"",
            "DELETE FROM \"仕訳\"",
            "DELETE FROM \"取込データ\"",
            "DELETE FROM \"製品マスタ\"",
            "DELETE FROM \"製品系列マスタ\"",
            "DELETE FROM \"取引先マスタ\"",
            "DELETE FROM \"会計期間履歴データ\"",
            "DELETE FROM \"会計期間マスタ\"",
            "DELETE FROM \"会計年度マスタ\"",
            "DELETE FROM \"勘定科目構成マスタ\" WHERE \"勘定科目コード\" NOT LIKE '%0000'"
                    + " AND \"勘定科目コード\" NOT IN ('11000', '12000', '21000', '22000', '91000', '92000', '93000')",
            "DELETE FROM \"勘定科目マスタ\" WHERE \"勘定科目コード\" NOT LIKE '%0000'"
                    + " AND \"勘定科目コード\" NOT IN ('11000', '12000', '21000', '22000', '91000', '92000', '93000')",
            "DELETE FROM \"採番履歴データ\"",
            "DELETE FROM \"利用者マスタ\" WHERE \"作成者\" NOT IN ('system', 'mihon')",
            "UPDATE \"利用者マスタ\" SET \"連続失敗回数\" = 0, \"ロック日時\" = NULL, \"停止日時\" = NULL,"
                    + " \"利用者状態\" = '有効' WHERE \"ログインID\" IN ('keiri', 'sekinin')",
            // テストが役割や初回の設定を変えても、ほかのテストに残さない。
            "UPDATE \"利用者マスタ\" SET \"役割\" = '経理担当者', \"初回設定済\" = TRUE WHERE \"ログインID\" = 'keiri'",
            "UPDATE \"利用者マスタ\" SET \"役割\" = '管理部門の責任者', \"初回設定済\" = TRUE"
                    + " WHERE \"ログインID\" = 'sekinin'");

    private 記録の初期化() {
    }

    public static void 戻す(JdbcTemplate jdbcTemplate) {
        消す順序.forEach(jdbcTemplate::update);
    }
}
