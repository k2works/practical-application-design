package com.example.accounting.master.presentation;

import com.example.accounting.shared.業務ルール違反;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * 入力の誤り。
 * 項目ごとに文を集め、複数の誤りを一度に示す。
 */
final class 入力の誤り {

    private final Map<String, String> 項目ごとの文 = new LinkedHashMap<>();

    /** 値を作れなければ、その理由を項目の誤りとして残す。 */
    <T> Optional<T> 読む(String 項目, Supplier<T> 作り方) {
        try {
            return Optional.of(作り方.get());
        } catch (業務ルール違反 e) {
            項目ごとの文.put(項目, e.getMessage());
            return Optional.empty();
        }
    }

    Map<String, String> 文() {
        return Map.copyOf(項目ごとの文);
    }
}
