package com.example.salesmanagement.security.presentation;

import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.利用者の内容;
import com.example.salesmanagement.security.domain.役割;
import com.example.salesmanagement.security.domain.役割の集まり;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 利用者の登録と変更の入力。
 */
public record 利用者の入力(String loginId, String name, String department, List<String> roles) {

    public 利用者の入力 {
        // 欄が欠けた要求も、500 にせず入力の誤りとして理由を示す。
        loginId = Objects.requireNonNullElse(loginId, "");
        name = Objects.requireNonNullElse(name, "");
        department = Objects.requireNonNullElse(department, "");
        roles = roles == null ? List.of() : List.copyOf(roles);
    }

    static 利用者の入力 初期値() {
        return new 利用者の入力("", "", "", List.of());
    }

    static 利用者の入力 of(利用者の内容 内容) {
        return new 利用者の入力(内容.ログインID().値(), 内容.氏名(), 内容.部門コード(),
                内容.役割().役割一覧().stream().map(役割::名称).toList());
    }

    利用者の内容 内容(String ログインID) {
        return new 利用者の内容(new ログインID(ログインID), name, department, new 役割の集まり(
                roles.stream().map(役割::名称から).collect(Collectors.toSet())));
    }
}
