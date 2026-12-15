package com.example.salesmanagement.security.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 利用者の登録と変更で決める内容（US-23）。保存済みの値は確かめずに読み、入力した値を確かめる。
 */
@ValueObject
public record 利用者の内容(ログインID ログインID, String 氏名, String 部門コード, 役割の集まり 役割) {

    private static final Pattern ログインIDの形 = Pattern.compile("[A-Za-z0-9._-]{3,50}");
    /** 利用者の画面の URL と重なる値。 */
    private static final String 登録の画面のパス = "new";
    private static final String 結果の画面のパス = "registered";
    private static final int 氏名の長さ = 100;

    public void 登録できるか確かめる() {
        String 値 = ログインID.値();
        if (!ログインIDの形.matcher(値).matches()
                || 登録の画面のパス.equals(値) || 結果の画面のパス.equals(値)) {
            throw new 業務ルール違反("ログイン ID は、半角の英数字と . _ - の 3〜50 文字にしてください");
        }
        変更できるか確かめる();
    }

    public void 変更できるか確かめる() {
        if (氏名.isBlank() || 氏名.length() > 氏名の長さ) {
            throw new 業務ルール違反("氏名は 1〜100 文字で入力してください");
        }
        if (役割.役割一覧().isEmpty()) {
            throw new 業務ルール違反("役割を 1 つ以上選んでください");
        }
    }
}
