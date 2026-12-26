package com.example.productionmanagement.shipping.presentation;

import com.example.productionmanagement.shared.入力の文字列;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/** 出荷指示の一覧の絞り込み。 */
public record 出荷の絞り込み(String from, String to, String customer) {

    public 出荷の絞り込み {
        from = Objects.requireNonNullElse(from, "");
        to = Objects.requireNonNullElse(to, "");
        customer = Objects.requireNonNullElse(customer, "");
    }

    Optional<LocalDate> 納期の始め() {
        return 日付(from);
    }

    Optional<LocalDate> 納期の終わり() {
        return 日付(to);
    }

    Optional<String> 顧客() {
        return Optional.of(customer).filter(コード -> !コード.isEmpty());
    }

    private static Optional<LocalDate> 日付(String 入力) {
        return Optional.of(入力).filter(値 -> !値.isEmpty()).map(値 -> new 入力の文字列("納期", 値).日付());
    }
}
