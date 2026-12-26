package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.domain.ログインID;
import com.example.productionmanagement.identity.domain.利用者;
import com.example.productionmanagement.identity.domain.利用者の内容;
import com.example.productionmanagement.identity.domain.利用者名;
import com.example.productionmanagement.identity.domain.役割;
import com.example.productionmanagement.identity.domain.役割の集まり;
import com.example.productionmanagement.identity.domain.部門コード;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** 利用者の登録と変更の画面で入力された値。送られなかった欄は、空として扱う。 */
public record 利用者の入力(
        String name, String department, String loginId, List<String> roles, Boolean shared, Integer version) {

    static final 利用者の入力 最初の値 = new 利用者の入力(null, null, null, null, null, null);

    public 利用者の入力 {
        name = Objects.requireNonNullElse(name, "");
        department = Objects.requireNonNullElse(department, "");
        loginId = Objects.requireNonNullElse(loginId, "");
        roles = List.copyOf(Objects.requireNonNullElse(roles, List.of()));
        shared = Objects.requireNonNullElse(shared, false);
        version = Objects.requireNonNullElse(version, 0);
    }

    static 利用者の入力 いまの値(利用者 利用者) {
        利用者の内容 内容 = 利用者.内容();
        return new 利用者の入力(内容.名前().値(), 内容.部門().値(), 利用者.ログインID().値(),
                内容.役割().値().stream().map(Enum::name).toList(), 内容.共用端末(), 利用者.版().内容());
    }

    利用者の内容 内容(boolean 共用端末) {
        return new 利用者の内容(new 利用者名(name), new 部門コード(department),
                new 役割の集まり(roles.stream().map(役割::選ぶ).collect(Collectors.toSet())), 共用端末);
    }

    ログインID ログインID() {
        return ログインID.読む(loginId)
                .orElseThrow(() -> new 業務ルール違反("ログイン ID は、英小文字、数字、. _ - の 50 文字以内にしてください"));
    }
}
