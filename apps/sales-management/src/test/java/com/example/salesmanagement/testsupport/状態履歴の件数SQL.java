package com.example.salesmanagement.testsupport;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 運用タスク（gulp db:history-count）が使う SQL（ops/sql/ec_status_history_count.sql）を、テストで同じファイルのまま実行する。
 * H2（dev）と PostgreSQL の両方で動くことを確かめるための道具。結果は、履歴の件数ごとの注文の数。
 */
public final class 状態履歴の件数SQL {

    /** テストの作業ディレクトリは apps/sales-management。 */
    private static final Path ファイル = Path.of("..", "..", "ops", "sql", "ec_status_history_count.sql");

    private 状態履歴の件数SQL() {
    }

    public static String 読む() {
        try {
            return Files.readString(ファイル, StandardCharsets.UTF_8);
        } catch (IOException 例外) {
            throw new UncheckedIOException("運用の SQL を読めません: " + ファイル, 例外);
        }
    }

    /** 履歴の件数 → 注文の数（件数の昇順）。 */
    public static Map<Integer, Long> 分布(JdbcTemplate jdbc) {
        Map<Integer, Long> 結果 = new LinkedHashMap<>();
        jdbc.query(読む(), 行 -> {
            結果.put(行.getInt("履歴の件数"), 行.getLong("注文の数"));
        });
        return 結果;
    }
}
