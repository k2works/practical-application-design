package com.example.productionmanagement.identity.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * ログインの画面に入力された ID。利用者の ID とは限らない。
 * どんな入力でも監査ログに残せるように、列の長さに収め、制御文字を置き換える。
 */
@ValueObject
public record 入力されたログインID(String 値) {

    private static final int 列の文字数 = 50;

    public 入力されたログインID {
        値 = 値.codePoints()
                .limit(列の文字数)
                .map(文字 -> Character.isISOControl(文字) ? '?' : 文字)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .toString();
    }
}
