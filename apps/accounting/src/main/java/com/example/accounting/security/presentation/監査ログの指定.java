package com.example.accounting.security.presentation;

import com.example.accounting.security.domain.監査の検索条件;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.監査操作;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

/** 監査ログの画面と CSV の指定。空の項目では絞らない。 */
public record 監査ログの指定(String from, String to, String user, String operation, String target) {

    public 監査ログの指定 {
        from = Objects.requireNonNullElse(from, "").strip();
        to = Objects.requireNonNullElse(to, "").strip();
        user = Objects.requireNonNullElse(user, "").strip();
        operation = Objects.requireNonNullElse(operation, "").strip();
        target = Objects.requireNonNullElse(target, "").strip();
    }

    監査の検索条件 条件() {
        return new 監査の検索条件(日付(from), 日付(to), 値(user),
                Stream.of(監査操作.values()).filter(一つ -> 一つ.name().equals(operation)).findFirst(), 値(target));
    }

    private static Optional<String> 値(String 文字列) {
        return Optional.of(文字列).filter(一つ -> !一つ.isEmpty());
    }

    private static Optional<LocalDate> 日付(String 文字列) {
        try {
            return 値(文字列).map(LocalDate::parse);
        } catch (DateTimeParseException e) {
            throw new 業務ルール違反("期間は、日付で指定してください。", e);
        }
    }
}
