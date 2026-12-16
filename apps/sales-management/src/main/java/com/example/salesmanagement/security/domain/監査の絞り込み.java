package com.example.salesmanagement.security.domain;

import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 監査ログを絞り込む条件（US-26）。期間は必須で 366 日まで。利用者・操作・対象は任意で、空欄は指定なしとして扱う。
 * 対象は、表の名前と行の識別子（顧客番号など）で指す。
 */
@ValueObject
public record 監査の絞り込み(
        LocalDate 開始, LocalDate 終了, String ログインIDの指定, 監査操作 操作の指定, String テーブル名の指定, String レコードIDの指定,
        boolean 監査ログの閲覧を含む) {

    /** 見られる期間の最大の日数。 */
    public static final int 最大の日数 = 366;

    /** 監査ログを開いた記録の、表の名前。 */
    public static final String 監査ログの表 = "監査ログデータ";

    public 監査の絞り込み {
        if (開始 == null || 終了 == null) {
            throw new 業務ルール違反("期間の開始と終了を指定してください");
        }
        if (開始.isAfter(終了)) {
            throw new 業務ルール違反("期間の開始は終了以前にしてください");
        }
        if (日数(開始, 終了) > 最大の日数) {
            throw new 業務ルール違反("期間は " + 最大の日数 + " 日までにしてください");
        }
        ログインIDの指定 = 空なら無し(ログインIDの指定);
        テーブル名の指定 = 空なら無し(テーブル名の指定);
        レコードIDの指定 = 空なら無し(レコードIDの指定);
    }

    /** 期間の始まり（開始の日の 0 時）。 */
    public LocalDateTime 以降() {
        return 開始.atStartOfDay();
    }

    /** 期間の終わり（終了の翌日の 0 時。この時刻は含めない）。 */
    public LocalDateTime より前() {
        return 終了.plusDays(1).atStartOfDay();
    }

    public long 日数() {
        return 日数(開始, 終了);
    }

    private static long 日数(LocalDate 開始, LocalDate 終了) {
        return ChronoUnit.DAYS.between(開始, 終了) + 1;
    }

    /**
     * 監査ログを開いた記録（表 監査ログデータ、操作 閲覧）を、一覧から除くか。既定では除く。
     * 含める指定と、対象の表に監査ログを指定したときは、除かない。
     */
    public boolean 監査ログの閲覧を除く() {
        return !監査ログの閲覧を含む && !監査ログの表.equals(テーブル名の指定);
    }

    public Optional<String> ログインID() {
        return Optional.ofNullable(ログインIDの指定);
    }

    public Optional<監査操作> 操作() {
        return Optional.ofNullable(操作の指定);
    }

    public Optional<String> テーブル名() {
        return Optional.ofNullable(テーブル名の指定);
    }

    public Optional<String> レコードID() {
        return Optional.ofNullable(レコードIDの指定);
    }

    private static String 空なら無し(String 値) {
        return 値 == null || 値.isBlank() ? null : 値.strip();
    }
}
