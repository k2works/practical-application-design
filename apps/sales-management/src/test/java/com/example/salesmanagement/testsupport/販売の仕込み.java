package com.example.salesmanagement.testsupport;

import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 指定した日時に確定した販売と、その売上を直接入れる。取消の確かめで、前日の販売のように、画面から作れない状態を用意する。
 * 個数売り 1 個 800 円（外税 8%）の販売を、担当者 EMP-002 で 1 件作る。
 */
public final class 販売の仕込み {

    private 販売の仕込み() {
    }

    /** 店頭販売番号を返す。 */
    public static String 仕込む(JdbcTemplate jdbc, String 商品コード, LocalDateTime 日時) {
        return 仕込む(jdbc, 商品コード, 日時, false);
    }

    /** 紙の控えからの後入力の印と、控え番号（"R-" + 店頭販売番号）を付けて仕込む。販売の表は追記だけなので、後から更新はできない。 */
    public static String 仕込む(JdbcTemplate jdbc, String 商品コード, LocalDateTime 日時, boolean 後入力) {
        return 仕込む(jdbc, 商品コード, 日時, new 内容(後入力, null, 1));
    }

    /** 顧客（枝番 00。顧客番号の値）に紐づいた販売を仕込む。顧客マスタに、先に登録しておく。 */
    public static String 顧客つきで仕込む(JdbcTemplate jdbc, String 商品コード, LocalDateTime 日時, String 顧客コード) {
        return 仕込む(jdbc, 商品コード, 日時, new 内容(false, 顧客コード, 1));
    }

    /** 顧客に紐づいた、数量の多い販売を仕込む（大口の注文の見本）。 */
    public static String 顧客つきで仕込む(JdbcTemplate jdbc, String 商品コード, LocalDateTime 日時, String 顧客コード, int 数量) {
        return 仕込む(jdbc, 商品コード, 日時, new 内容(false, 顧客コード, 数量));
    }

    /** 仕込んだ販売の売上を、卸売の販路に書き換える。直営小売の集計に入らないことを確かめるため。 */
    public static void 卸売にする(JdbcTemplate jdbc, String 販売番号) {
        jdbc.update("UPDATE \"売上データ\" SET \"販路\" = CAST('卸売' AS \"販路\") WHERE \"売上番号\" = ?",
                "S-" + 販売番号.substring(3));
    }

    /** 仕込む 1 件の内容。個数売り 1 個 800 円（外税 8%）。 */
    private record 内容(boolean 後入力, String 顧客コード, int 数量) {

        int 金額() {
            return 800 * 数量;
        }

        int 税額() {
            return 64 * 数量;
        }

        String 顧客枝番() {
            return 顧客コード == null ? null : "00";
        }
    }

    private static String 仕込む(JdbcTemplate jdbc, String 商品コード, LocalDateTime 日時, 内容 内容) {
        String 番号 = "TS-" + UUID.randomUUID().toString().substring(0, 15);
        販売を仕込む(jdbc, 商品コード, 日時, 番号, 内容);
        売上を仕込む(jdbc, 商品コード, 日時, 番号, 内容);
        return 番号;
    }

    private static void 販売を仕込む(JdbcTemplate jdbc, String 商品コード, LocalDateTime 日時, String 番号, 内容 内容) {
        jdbc.update("INSERT INTO \"店頭販売データ\" (\"店頭販売番号\", \"販売日\", \"販売日時\", \"担当者コード\","
                + " \"販売金額\", \"消費税額\", \"販売合計\", \"確定要求ID\", \"後入力\", \"外部システム\","
                + " \"外部伝票番号\", \"顧客コード\", \"顧客枝番\", \"作成者\", \"更新者\")"
                + " VALUES (?, CAST(? AS DATE), ?, 'EMP-002', ?, ?, ?, ?, ?, ?, ?, ?, ?, 't', 't')",
                番号, 日時.toLocalDate().toString(), 日時, 内容.金額(), 内容.税額(), 内容.金額() + 内容.税額(),
                UUID.randomUUID(), 内容.後入力(), 内容.後入力() ? "紙の控え" : null, 内容.後入力() ? "R-" + 番号 : null,
                内容.顧客コード(), 内容.顧客枝番());
        jdbc.update("INSERT INTO \"店頭販売明細\" (\"店頭販売ID\", \"行番号\", \"商品コード\", \"商品名\", \"販売単位\","
                + " \"数量\", \"単位\", \"単価\", \"金額\", \"税区分\", \"消費税率\", \"消費税額\", \"作成者\", \"更新者\")"
                + " VALUES ((SELECT \"ID\" FROM \"店頭販売データ\" WHERE \"店頭販売番号\" = ?), 1, ?, '仕込みの商品',"
                + " CAST('個数売り' AS \"販売単位\"), ?, '個', 800, ?, CAST('外税' AS \"税区分\"), 8, ?, 't', 't')",
                番号, 商品コード, 内容.数量(), 内容.金額(), 内容.税額());
    }

    private static void 売上を仕込む(JdbcTemplate jdbc, String 商品コード, LocalDateTime 日時, String 番号, 内容 内容) {
        String 売上番号 = "S-" + 番号.substring(3);
        jdbc.update("INSERT INTO \"売上データ\" (\"売上番号\", \"売上日\", \"販路\", \"伝票区分\","
                + " \"発生元の伝票種別\", \"発生元の伝票番号\","
                + " \"担当者コード\", \"顧客コード\", \"顧客枝番\", \"売上金額\", \"消費税額\", \"売上合計\","
                + " \"ステータス\", \"作成者\", \"更新者\")"
                + " VALUES (?, CAST(? AS DATE), CAST('直営小売' AS \"販路\"), CAST('通常' AS \"伝票区分\"),"
                + " CAST('店頭販売' AS \"発生元の伝票種別\"), ?, 'EMP-002', ?, ?, ?, ?, ?,"
                + " CAST('計上済' AS \"売上ステータス\"), 't', 't')",
                売上番号, 日時.toLocalDate().toString(), 番号, 内容.顧客コード(), 内容.顧客枝番(),
                内容.金額(), 内容.税額(), 内容.金額() + 内容.税額());
        jdbc.update("INSERT INTO \"売上明細\" (\"売上ID\", \"行番号\", \"店頭販売明細ID\", \"商品コード\", \"商品名\","
                + " \"売上数量\", \"単位\", \"単価\", \"金額\", \"税区分\", \"消費税率\", \"消費税額\", \"作成者\", \"更新者\")"
                + " VALUES ((SELECT \"ID\" FROM \"売上データ\" WHERE \"売上番号\" = ?), 1,"
                + " (SELECT d.\"ID\" FROM \"店頭販売明細\" d JOIN \"店頭販売データ\" s ON s.\"ID\" = d.\"店頭販売ID\""
                + " WHERE s.\"店頭販売番号\" = ?), ?, '仕込みの商品', ?, '個', 800, ?,"
                + " CAST('外税' AS \"税区分\"), 8, ?, 't', 't')",
                売上番号, 番号, 商品コード, 内容.数量(), 内容.金額(), 内容.税額());
    }
}
