package com.example.accounting.journal.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.Service;

/**
 * 仕訳確定ポリシー。
 * すべてのルールを満たす仕訳だけを確定できる。満たさない理由は、全部を示す。
 */
@Service
public final class 仕訳確定ポリシー {

    private static final List<仕訳のルール> ルール = List.of(new 貸借一致のルール(), new 明細の件数のルール());

    public 判定結果 判定する(仕訳の内容 内容) {
        return ルール.stream()
                .map(一つ -> 一つ.判定する(内容))
                .reduce(判定結果.満たす(), 判定結果::合わせる);
    }
}
