package com.example.accounting.master.presentation;

import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目名;
import com.example.accounting.master.domain.取引要素区分;
import com.example.accounting.master.domain.科目の分類;
import com.example.accounting.master.domain.表示順;
import com.example.accounting.master.domain.費用区分;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.業務ルール違反;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * 勘定科目の読み取り。
 * 画面の文字を業務の値にする。規則の判断は、業務の値が行う。
 */
final class 勘定科目の読み取り {

    private final 勘定科目の入力 入力;
    private final 入力の誤り 誤り;

    勘定科目の読み取り(勘定科目の入力 入力, 入力の誤り 誤り) {
        this.入力 = 入力;
        this.誤り = 誤り;
    }

    /** 誤りが 1 つでもあれば空を返す。 */
    Optional<勘定科目> 読み取る() {
        Optional<勘定科目コード> コード = 誤り.読む("code", () -> new 勘定科目コード(入力.code().strip()));
        Optional<勘定科目名> 名称 = 誤り.読む("name", () -> new 勘定科目名(入力.name()));
        Optional<科目の分類> 分類 = 誤り.読む("element", this::区分を読む)
                .flatMap(要素 -> 誤り.読む("costCategory", () -> new 科目の分類(要素, 費用の区分を読む())));
        Optional<Optional<表示順>> 順 = 誤り.読む("displayOrder", this::表示順を読む);
        if (コード.isEmpty() || 名称.isEmpty() || 分類.isEmpty() || 順.isEmpty()) {
            return Optional.empty();
        }
        勘定科目コード 番号 = コード.get();
        return 誤り.読む("code", () -> 勘定科目.新しく作る(
                番号, 名称.get(), 分類.get(), 順.get().orElseGet(() -> 表示順.コードと同じ(番号)))
                .取引先の要否(!入力.partnerRequired().isEmpty()));
    }

    private 取引要素区分 区分を読む() {
        return Stream.of(取引要素区分.values())
                .filter(区分 -> 区分.name().equals(入力.element()))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("区分を選んでください。"));
    }

    private Optional<費用区分> 費用の区分を読む() {
        return Stream.of(費用区分.values())
                .filter(区分 -> 区分.name().equals(入力.costCategory()))
                .findFirst();
    }

    private Optional<表示順> 表示順を読む() {
        String 文字 = 入力.displayOrder().strip();
        if (文字.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(new 表示順(Integer.parseInt(文字)));
        } catch (NumberFormatException e) {
            throw new 業務ルール違反("表示順は 1 以上の整数で入力してください。", e);
        }
    }
}
