package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.domain.パスワードの申し込み;
import java.util.Objects;

/** パスワードの画面の入力欄。送られなかった欄は、空として扱う。 */
record パスワードの入力(String current, String next, String confirm) {

    パスワードの申し込み 申し込み() {
        return new パスワードの申し込み(空にする(current), 空にする(next), 空にする(confirm));
    }

    private static String 空にする(String 値) {
        return Objects.requireNonNullElse(値, "");
    }

    @Override
    public String toString() {
        return "パスワードの入力[****]";
    }
}
