package com.example.productionmanagement.identity.domain;

import java.util.Optional;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/** ログインに使う ID。大文字と小文字の取り違えを防ぐため、英字は小文字だけにする。 */
@ValueObject
public record ログインID(String 値) {

    private static final Pattern 形式 = Pattern.compile("[a-z0-9._-]{1,50}");

    /** 移行の初期データにある管理者。 */
    public static final ログインID 最初の管理者 = new ログインID("admin");

    public ログインID {
        if (!形式に合う(値)) {
            throw new IllegalArgumentException("ログイン ID は、英小文字、数字、. _ - の 50 文字以内にしてください");
        }
    }

    /** 画面に入力された値を読む。形式に合わない ID の利用者はいないので、断らずに「なし」にする。 */
    public static Optional<ログインID> 読む(String 入力) {
        return Optional.of(入力).filter(ログインID::形式に合う).map(ログインID::new);
    }

    private static boolean 形式に合う(String 値) {
        return 形式.matcher(値).matches();
    }
}
