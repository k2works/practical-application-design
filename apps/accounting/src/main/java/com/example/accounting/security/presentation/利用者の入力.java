package com.example.accounting.security.presentation;

import com.example.accounting.security.domain.利用者の情報;
import com.example.accounting.security.domain.役割;
import com.example.accounting.shared.業務ルール違反;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * 利用者の入力。
 */
record 利用者の入力(String loginId, String name, String contact, String role) {

    利用者の入力 {
        loginId = Objects.requireNonNullElse(loginId, "").strip();
        name = Objects.requireNonNullElse(name, "");
        contact = Objects.requireNonNullElse(contact, "");
        role = Objects.requireNonNullElse(role, "");
    }

    static 役割 役割を読む(String 名称) {
        return Stream.of(役割.values()).filter(役割 -> 役割.名称().equals(名称)).findFirst()
                .orElseThrow(() -> new 業務ルール違反("役割を選んでください"));
    }

    static 利用者の入力 空の入力() {
        return new 利用者の入力("", "", "", "");
    }

    利用者の情報 利用者の情報() {
        return com.example.accounting.security.domain.利用者の情報.入力から(
                loginId, name, contact, 役割を読む(role));
    }
}
