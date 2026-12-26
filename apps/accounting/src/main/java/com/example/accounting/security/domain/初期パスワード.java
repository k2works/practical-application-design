package com.example.accounting.security.domain;

import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 初期パスワード。
 * 長さを 8 文字以上とし、ログイン ID と同じものは使わせない（非機能要件 NFR-S-02）。
 */
@ValueObject
public record 初期パスワード(String 値) implements パスワード {

    private static final int 最小の文字数 = 8;
    private static final int 仮の文字数 = 16;
    /** 読み間違えやすい文字（l、I、O、0、1）は使わない。 */
    private static final String 仮に使う文字 = "abcdefghijkmnopqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789";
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

    /** 責任者が本人に手渡す、仮のパスワードを作る。 */
    public static 初期パスワード 仮に作る(ログインID ログインID, Random random) {
        String 値 = Stream.generate(() -> 仮に使う文字.charAt(random.nextInt(仮に使う文字.length())))
                .limit(仮の文字数).map(String::valueOf).collect(Collectors.joining());
        return new 初期パスワード(ログインID, 値);
    }

    @Override
    public String toString() {
        return "初期パスワード[****]";
    }
}
