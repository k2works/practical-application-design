package com.example.accounting.statement.domain;

import com.example.accounting.master.domain.大分類;
import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 損益の段階。
 * その段階の利益を出すまでに足し引きする大分類を持つ。利益は、前の段階からの累計になる。
 */
@ValueObject
enum 損益の段階 {
    売上総利益(大分類.収益, 大分類.原価),
    営業利益(大分類.販管費),
    経常利益(大分類.営業外収益, 大分類.営業外費用),
    税引前当期純利益(大分類.特別利益, 大分類.特別損失),
    当期純利益(大分類.法人税等);

    private final List<大分類> 足し引きする分類;

    損益の段階(大分類... 分類) {
        足し引きする分類 = List.of(分類);
    }

    Stream<大分類> 分類() {
        return 足し引きする分類.stream();
    }

    /** 帳票に示す見出し。大分類の名前と違うものがある。 */
    static String 見出し(大分類 分類) {
        return switch (分類) {
            case 収益 -> "売上高";
            case 原価 -> "売上原価";
            case 販管費 -> "販売費及び一般管理費";
            default -> 分類.name();
        };
    }
}
