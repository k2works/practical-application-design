package com.example.salesmanagement.ecorder.presentation;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
/**
 * EC からの受信の署名を検査する。署名は HMAC-SHA256 で、対象は「時刻 + "." + 本文」。
 * 時刻が現在から許すずれを超えて離れた要求は、署名が正しくても断る（古い要求の使い回しを防ぐ）。
 * 秘密が未設定のときは、すべて断る（設定を忘れても開かない）。比較は定数時間で行う。
 */
public final class 受信の署名検査 {

    private static final String 方式 = "HmacSHA256";

    private final byte[] 秘密;
    private final Duration 許すずれ;

    public 受信の署名検査(String 秘密, Duration 許すずれ) {
        this.秘密 = 秘密 == null ? new byte[0] : 秘密.getBytes(StandardCharsets.UTF_8);
        this.許すずれ = 許すずれ;
    }

    public boolean 正しいか(String 本文, String 時刻, String 署名, Instant 今) {
        if (秘密.length == 0 || 本文 == null || 時刻 == null || 署名 == null) {
            return false;
        }
        try {
            Instant 送信時刻 = Instant.ofEpochSecond(Long.parseLong(時刻));
            return Duration.between(送信時刻, 今).abs().compareTo(許すずれ) <= 0
                    && MessageDigest.isEqual(署名を作る(時刻, 本文), HexFormat.of().parseHex(署名));
        } catch (IllegalArgumentException | DateTimeException 壊れたヘッダ) {
            return false;
        }
    }

    private byte[] 署名を作る(String 時刻, String 本文) {
        try {
            Mac mac = Mac.getInstance(方式);
            mac.init(new SecretKeySpec(秘密, 方式));
            return mac.doFinal((時刻 + "." + 本文).getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException 実行できない) {
            throw new IllegalStateException("署名の方式を使えません", 実行できない);
        }
    }
}
