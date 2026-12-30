package com.example.accounting.journal.domain;

import java.util.stream.Stream;
import java.util.stream.Collectors;
import java.util.Optional;
import java.util.Map;
import java.util.LinkedHashMap;
import com.example.accounting.shared.記録の内容;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 仕訳の内容。
 * 利用者が入力する、起票日と摘要と明細。貸借が一致しなくても作れる。
 */
@ValueObject
public record 仕訳の内容(起票日 日付, 摘要 摘要, 仕訳明細の集まり 明細, boolean 決算整理) {

    /** 通常の仕訳の内容。 */
    public 仕訳の内容(起票日 日付, 摘要 摘要, 仕訳明細の集まり 明細) {
        this(日付, 摘要, 明細, false);
    }

    /** 利用者が区分に「決算整理」を選んだ内容。 */
    public 仕訳の内容 決算整理にする() {
        return new 仕訳の内容(日付, 摘要, 明細, true);
    }

    /** 変更の前後として残す内容。明細は、行番号と側ごとに 1 項目にする。 */
    public 記録の内容 記録の内容() {
        Map<String, String> 項目 = new LinkedHashMap<>();
        項目.put("起票日", 日付.値().toString());
        項目.put("区分", 決算整理 ? "決算整理" : "通常");
        項目.put("摘要", 摘要.値());
        明細.値().forEach(行 -> 行.貸借明細().forEach(一件 ->
                項目.put("明細 " + 行.番号().値() + " " + 一件.側().name(), 明細の文(一件))));
        return new 記録の内容(項目);
    }

    private static String 明細の文(仕訳貸借明細 明細) {
        return Stream.of(
                        Optional.of(明細.科目().値()),
                        Optional.of(明細.金額().値().値().toPlainString()),
                        Optional.of("税区分 " + 明細.税区分().値()),
                        明細.内訳().取引先().map(コード -> "取引先 " + コード.値()),
                        明細.内訳().製品().map(コード -> "製品 " + コード.値()))
                .flatMap(Optional::stream)
                .collect(Collectors.joining(" "));
    }
}
