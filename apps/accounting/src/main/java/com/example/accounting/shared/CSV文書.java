package com.example.accounting.shared;

import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * CSV の文書。
 * 表計算ソフトで文字化けしないように、BOM を付けた UTF-8 にする。
 */
@ValueObject
public record CSV文書(String 本文) {

    public static CSV文書 始め() {
        return new CSV文書("\uFEFF");
    }

    public CSV文書 行(CSV欄... 欄) {
        return new CSV文書(本文 + 一行(欄));
    }

    public CSV文書 続けて(Stream<CSV欄[]> 行の並び) {
        return new CSV文書(本文 + 行の並び.map(CSV文書::一行).collect(Collectors.joining()));
    }

    private static String 一行(CSV欄... 欄) {
        return Stream.of(欄).map(CSV欄::表記).collect(Collectors.joining(",")) + "\r\n";
    }

    public byte[] バイト列() {
        return 本文.getBytes(StandardCharsets.UTF_8);
    }
}
