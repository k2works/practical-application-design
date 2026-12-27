package com.example.accounting.master.presentation;

import com.example.accounting.master.domain.マスタ名;
import com.example.accounting.master.domain.新しい製品;
import com.example.accounting.master.domain.税区分コード;
import com.example.accounting.master.domain.製品コード;
import com.example.accounting.master.domain.製品系列の指定;
import com.example.accounting.master.domain.製品系列コード;
import java.util.Optional;
import java.util.function.Function;

/**
 * 製品の読み取り。
 * 画面の文字を業務の値にする。規則の判断は、業務の値が行う。
 */
final class 製品の読み取り {

    private final 製品の入力 入力;
    private final 入力の誤り 誤り;

    製品の読み取り(製品の入力 入力, 入力の誤り 誤り) {
        this.入力 = 入力;
        this.誤り = 誤り;
    }

    /** 誤りが 1 つでもあれば空を返す。 */
    Optional<新しい製品> 読み取る() {
        Optional<製品コード> コード = 誤り.読む("code", () -> new 製品コード(入力.code().strip()));
        Optional<マスタ名> 名称 = 誤り.読む("name", () -> new マスタ名(入力.name()));
        Optional<製品系列の指定> 系列 = 誤り.読む("line", () -> new 製品系列の指定(
                あれば(入力.line(), 製品系列コード::new), あれば(入力.newLine(), マスタ名::new)));
        Optional<Optional<税区分コード>> 税区分 = 誤り.読む("tax", () -> あれば(入力.tax(), 税区分コード::new));
        if (コード.isEmpty() || 名称.isEmpty() || 系列.isEmpty() || 税区分.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new 新しい製品(コード.get(), 名称.get(), 系列.get(), 税区分.get()));
    }

    private static <T> Optional<T> あれば(String 文字, Function<String, T> 作り方) {
        return Optional.of(文字.strip()).filter(値 -> !値.isEmpty()).map(作り方);
    }
}
