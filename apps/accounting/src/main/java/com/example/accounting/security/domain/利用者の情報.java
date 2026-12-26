package com.example.accounting.security.domain;

import com.example.accounting.shared.業務ルール違反;
import java.util.Optional;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 利用者の情報。
 */
@ValueObject
public record 利用者の情報(ログインID ログインID, String 氏名, 役割 役割, Optional<String> 連絡先) {

    private static final Pattern 利用者IDの形 = Pattern.compile("[a-z0-9._-]{3,50}");
    private static final int 氏名の文字数 = 100;
    private static final int 連絡先の文字数 = 255;

    /** 画面で入力された値から、新しい利用者を作る。 */
    public static 利用者の情報 入力から(String 利用者ID, String 氏名, String 連絡先, 役割 役割) {
        if (!利用者IDの形.matcher(利用者ID).matches()) {
            throw new 業務ルール違反("利用者 ID は、半角の英小文字、数字、. - _ で 3〜50 文字にしてください");
        }
        if (氏名.isBlank() || 氏名.length() > 氏名の文字数) {
            throw new 業務ルール違反("氏名を 100 文字までで入力してください");
        }
        if (連絡先.length() > 連絡先の文字数) {
            throw new 業務ルール違反("連絡先は 255 文字までにしてください");
        }
        return new 利用者の情報(new ログインID(利用者ID), 氏名.strip(), 役割,
                Optional.of(連絡先.strip()).filter(値 -> !値.isEmpty()));
    }
}
