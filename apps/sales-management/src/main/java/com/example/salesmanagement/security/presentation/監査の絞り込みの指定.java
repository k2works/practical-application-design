package com.example.salesmanagement.security.presentation;

import com.example.salesmanagement.security.domain.監査の絞り込み;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * 監査ログの絞り込みの指定。画面と API で同じ読み方をする。空欄は、指定なしとして扱う。
 * 期間は from・to（yyyy-MM-dd）、利用者は user（ログイン ID）、操作は action、対象は table と recordId。
 * 監査ログを開いた記録は、includeAuditViews=true のときだけ含める。
 */
public record 監査の絞り込みの指定(
        String from, String to, String user, String action, String table, String recordId,
        Boolean includeAuditViews) {

    public 監査の絞り込み 絞り込み() {
        return new 監査の絞り込み(
                日付(from), 日付(to), user, 操作(action), table, recordId, Boolean.TRUE.equals(includeAuditViews));
    }

    private static 監査操作 操作(String 値) {
        if (値 == null || 値.isBlank()) {
            return null;
        }
        try {
            return 監査操作.valueOf(値.strip());
        } catch (IllegalArgumentException e) {
            throw new 業務ルール違反("操作の種類が正しくありません", e);
        }
    }

    private static LocalDate 日付(String 値) {
        if (値 == null || 値.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(値.strip());
        } catch (DateTimeParseException e) {
            throw new 業務ルール違反("日付は yyyy-MM-dd で指定してください", e);
        }
    }
}
