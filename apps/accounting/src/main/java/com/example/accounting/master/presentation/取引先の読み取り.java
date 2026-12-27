package com.example.accounting.master.presentation;

import com.example.accounting.master.domain.マスタ名;
import com.example.accounting.master.domain.取引先;
import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.取引先区分;
import com.example.accounting.master.domain.登録番号;
import java.util.Optional;

/**
 * 取引先の読み取り。
 * 画面の文字を業務の値にする。規則の判断は、業務の値が行う。
 */
final class 取引先の読み取り {

    private final 取引先の入力 入力;
    private final 入力の誤り 誤り;

    取引先の読み取り(取引先の入力 入力, 入力の誤り 誤り) {
        this.入力 = 入力;
        this.誤り = 誤り;
    }

    /** 誤りが 1 つでもあれば空を返す。 */
    Optional<取引先> 読み取る() {
        Optional<取引先コード> コード = 誤り.読む("code", () -> new 取引先コード(入力.code().strip()));
        Optional<マスタ名> 名称 = 誤り.読む("name", () -> new マスタ名(入力.name()));
        Optional<取引先区分> 区分 = 誤り.読む("kind", () -> 取引先区分.名称から(入力.kind()));
        Optional<Optional<登録番号>> 番号 = 誤り.読む("registration",
                () -> Optional.of(入力.registration().strip()).filter(値 -> !値.isEmpty()).map(登録番号::new));
        if (コード.isEmpty() || 名称.isEmpty() || 区分.isEmpty() || 番号.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new 取引先(コード.get(), 名称.get(), 区分.get(), 番号.get(), true));
    }
}
