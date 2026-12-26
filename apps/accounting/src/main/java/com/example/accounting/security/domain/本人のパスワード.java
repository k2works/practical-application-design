package com.example.accounting.security.domain;

import com.example.accounting.shared.業務ルール違反;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 本人のパスワード。
 */
@ValueObject
public record 本人のパスワード(String 値) implements パスワード {

    private static final int 最小の文字数 = 8;
    /** bcrypt が扱える長さ。 */
    private static final int 最大のバイト数 = 72;
    /** 外部の漏えい一覧には問い合わせず、よく知られた例と会社に関わる語を断る。 */
    private static final Set<String> よく使われる = Set.of(
            "password", "password1", "password12", "password123", "passw0rd", "p@ssw0rd", "12345678", "123456789",
            "1234567890", "11111111", "00000000", "qwerty123", "qwertyuiop", "1q2w3e4r", "1qaz2wsx", "asdfghjkl",
            "abc12345", "abcd1234", "iloveyou", "letmein123", "welcome1", "welcome123", "admin123", "administrator",
            "changeme", "keiri123", "sekinin123", "accounting", "accounting1", "kaikei123");

    public static 本人のパスワード 決める(ログインID ログインID, String 値) {
        if (値.isBlank() || 値.codePointCount(0, 値.length()) < 最小の文字数) {
            throw new 業務ルール違反("パスワードは 8 文字以上にしてください");
        }
        if (値.getBytes(StandardCharsets.UTF_8).length > 最大のバイト数) {
            throw new 業務ルール違反("パスワードが長すぎます");
        }
        if (値.equalsIgnoreCase(ログインID.値())) {
            throw new 業務ルール違反("利用者 ID と同じパスワードは使えません");
        }
        if (よく使われる.contains(値.toLowerCase(Locale.ROOT))) {
            throw new 業務ルール違反("よく使われるパスワードは使えません");
        }
        return new 本人のパスワード(値);
    }

    @Override
    public String toString() {
        return "本人のパスワード[****]";
    }
}
