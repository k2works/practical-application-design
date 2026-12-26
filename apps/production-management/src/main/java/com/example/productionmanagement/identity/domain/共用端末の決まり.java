package com.example.productionmanagement.identity.domain;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 現場の共用端末のログインを、いつまで続けるか（NFR-S-05）。手袋でのログインのし直しを避ける。 */
@ValueObject
public record 共用端末の決まり(LocalTime 終業, Duration 上限) {

    /** その日の終業と上限の早い方。終業の後のログインには期限がなく、ほかの利用者と同じに扱う。 */
    public Optional<LocalDateTime> 期限(LocalDateTime ログイン日時) {
        LocalDateTime 今日の終業 = ログイン日時.toLocalDate().atTime(終業);
        if (!ログイン日時.isBefore(今日の終業)) {
            return Optional.empty();
        }
        return Stream.of(今日の終業, ログイン日時.plus(上限)).min(LocalDateTime::compareTo);
    }
}
