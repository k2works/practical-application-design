package com.example.accounting.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * CSV の欄。
 * 表計算ソフトが数式として実行しないように、文字の欄は作り方で守る。
 */
@ValueObject
public record CSV欄(String 表記) {

    private static final String 数式の始まり = "=+-@";

    public static CSV欄 文字(String 値) {
        boolean 数式に見える = !値.isEmpty() && 数式の始まり.indexOf(値.charAt(0)) >= 0;
        return 囲む(数式に見える ? "'" + 値 : 値);
    }

    public static CSV欄 金額(金額 値) {
        return new CSV欄(値.値().toPlainString());
    }

    public static CSV欄 空() {
        return new CSV欄("");
    }

    private static CSV欄 囲む(String 値) {
        boolean 囲みが要る = 値.chars().anyMatch(字 -> ",\"\r\n".indexOf(字) >= 0);
        return new CSV欄(囲みが要る ? '"' + 値.replace("\"", "\"\"") + '"' : 値);
    }
}
