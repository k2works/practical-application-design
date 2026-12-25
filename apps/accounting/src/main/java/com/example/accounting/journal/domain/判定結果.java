package com.example.accounting.journal.domain;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 判定結果。
 * 確定できない理由を、画面に出す文で持つ。理由がなければ確定できる。
 */
@ValueObject
public record 判定結果(List<String> 理由) implements Serializable {

    public 判定結果 {
        理由 = List.copyOf(理由);
    }

    static 判定結果 満たす() {
        return new 判定結果(List.of());
    }

    static 判定結果 満たさない(String 理由) {
        return new 判定結果(List.of(理由));
    }

    public boolean 確定できる() {
        return 理由.isEmpty();
    }

    判定結果 合わせる(判定結果 ほか) {
        return new 判定結果(Stream.concat(理由.stream(), ほか.理由.stream()).toList());
    }
}
