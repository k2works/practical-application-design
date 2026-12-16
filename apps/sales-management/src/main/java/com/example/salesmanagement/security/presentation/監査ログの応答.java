package com.example.salesmanagement.security.presentation;

import com.example.salesmanagement.security.domain.監査ログの一覧;
import com.example.salesmanagement.security.domain.監査記録;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** 監査ログの応答。新しい順で、最大件数に達したときは truncated が true になる。 */
public record 監査ログの応答(boolean truncated, List<行> items) {

    public 監査ログの応答 {
        items = List.copyOf(items);
    }

    /** 監査ログの 1 件。 */
    public record 行(
            String occurredAt, String loginId, String action, String result, String table, String recordId,
            String remark) {
    }

    static 監査ログの応答 から(監査ログの一覧 一覧) {
        return new 監査ログの応答(一覧.上限に達した(), 一覧.記録().stream().map(監査ログの応答::行にする).toList());
    }

    /** 秒まで書く（秒が 0 でも省かない）。画面・API・CSV で同じ書き方にする。 */
    static String 日時の文字(LocalDateTime 日時) {
        return DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(日時);
    }

    private static 行 行にする(監査記録 記録) {
        return new 行(日時の文字(記録.日時()), 記録.ログインID(), 記録.操作().name(), 記録.結果().name(),
                記録.対象().テーブル名(), 記録.対象().レコードID(), 記録.備考());
    }
}
