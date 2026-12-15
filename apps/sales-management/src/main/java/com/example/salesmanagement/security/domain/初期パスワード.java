package com.example.salesmanagement.security.domain;

import com.example.salesmanagement.tour.MustSee;
import java.nio.charset.StandardCharsets;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 初期パスワード。
 * 長さを 8 文字以上とし、ログイン ID と同じものは使わせない（非機能要件 NFR-S-02）。
 */
@MustSee(topic = MustSee.題材.認証, description = "パスワードの規則（NFR-S-02）。文字列にしても値が出ないようにしている。")
@ValueObject
public record 初期パスワード(String 値) {

    private static final int 最小の文字数 = 8;
    /** bcrypt が扱える長さ。 */
    private static final int 最大のバイト数 = 72;

    public 初期パスワード(ログインID ログインID, String 値) {
        if (値.equals(ログインID.値())) {
            throw new IllegalArgumentException("ログイン ID と同じパスワードは使えません: " + ログインID.値());
        }
        this(値);
    }

    public 初期パスワード {
        if (値.isBlank() || 値.codePointCount(0, 値.length()) < 最小の文字数) {
            throw new IllegalArgumentException("パスワードは 8 文字以上にしてください");
        }
        if (値.getBytes(StandardCharsets.UTF_8).length > 最大のバイト数) {
            throw new IllegalArgumentException("パスワードが長すぎます");
        }
    }

    @Override
    public String toString() {
        return "初期パスワード[****]";
    }
}
