package com.example.salesmanagement.security.domain;

import com.example.salesmanagement.shared.annotation.livingdocument.MustSee;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Locale;
import java.util.Set;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 利用者のパスワード。初期パスワードと、利用者が決めるパスワードの両方に使う。
 * 長さを 8 文字以上とし、ログイン ID と同じものは使わせない（非機能要件 NFR-S-02）。
 */
@MustSee(topic = MustSee.題材.認証, description = "パスワードの規則（NFR-S-02）。文字列にしても値が出ないようにしている。")
@ValueObject
public record パスワード(String 値) {

    private static final int 最小の文字数 = 8;
    /** bcrypt が扱える長さ。 */
    private static final int 最大のバイト数 = 72;

    /** よく使われて推測されやすい値（NFR-S-02）。大文字と小文字は区別しない。 */
    private static final Set<String> 弱いパスワード = Set.of(
            "password", "password1", "password12", "password123", "passw0rd", "12345678", "123456789", "1234567890",
            "11111111", "00000000", "88888888", "abcd1234", "abc12345", "qwertyui", "qwertyuiop", "qwerty123",
            "asdfghjk", "zxcvbnm1", "1q2w3e4r", "iloveyou", "welcome1", "letmein1", "sunshine", "admin123",
            "adminadmin");

    private static final int 作る値のバイト数 = 12;
    private static final SecureRandom 乱数 = new SecureRandom();

    /** システムが発行する初期パスワード。16 文字の推測されにくい値。 */
    public static パスワード 推測されにくい値(ログインID ログインID) {
        byte[] bytes = new byte[作る値のバイト数];
        乱数.nextBytes(bytes);
        return new パスワード(ログインID, Base64.getUrlEncoder().encodeToString(bytes));
    }

    public パスワード(ログインID ログインID, String 値) {
        if (値.equals(ログインID.値())) {
            throw new IllegalArgumentException("ログイン ID と同じパスワードは使えません: " + ログインID.値());
        }
        this(値);
    }

    public パスワード {
        if (値.isBlank() || 値.codePointCount(0, 値.length()) < 最小の文字数) {
            throw new IllegalArgumentException("パスワードは 8 文字以上にしてください");
        }
        if (弱いパスワード.contains(値.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("推測されやすいパスワードは使えません");
        }
        if (値.getBytes(StandardCharsets.UTF_8).length > 最大のバイト数) {
            throw new IllegalArgumentException("パスワードが長すぎます");
        }
    }

    @Override
    public String toString() {
        return "パスワード[****]";
    }
}
