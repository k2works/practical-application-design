package com.example.salesmanagement.ecorder.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;

/** EC の受信の署名。HMAC-SHA256（時刻 + "." + 本文）、時刻のずれは 5 分まで、秘密が無ければすべて断る。 */
class 受信の署名検査Test {

    private static final Instant 今 = Instant.parse("2030-04-01T01:00:00Z");
    private static final String 本文 = "{\"orderNumber\":\"EC-1\"}";
    private static final String 秘密 = "test-secret";
    private final 受信の署名検査 検査 = new 受信の署名検査(秘密, Duration.ofMinutes(5));

    private static String 署名(String 鍵, String 時刻, String 内容) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(鍵.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(mac.doFinal((時刻 + "." + 内容).getBytes(StandardCharsets.UTF_8)));
    }

    private static String 時刻(Instant 時点) {
        return Long.toString(時点.getEpochSecond());
    }

    @Test
    void 正しい署名は受ける() throws Exception {
        String 時刻 = 時刻(今);

        assertThat(検査.正しいか(本文, 時刻, 署名(秘密, 時刻, 本文), 今)).isTrue();
    }

    @Test
    void 本文が変わっていれば断る() throws Exception {
        String 時刻 = 時刻(今);

        assertThat(検査.正しいか(本文 + " ", 時刻, 署名(秘密, 時刻, 本文), 今)).isFalse();
    }

    @Test
    void 秘密が違えば断る() throws Exception {
        String 時刻 = 時刻(今);

        assertThat(検査.正しいか(本文, 時刻, 署名("other-secret", 時刻, 本文), 今)).isFalse();
    }

    @Test
    void 時刻が5分を超えて離れていれば断り_ちょうどは受ける() throws Exception {
        String 古い = 時刻(今.minus(Duration.ofMinutes(5)).minusSeconds(1));
        String ちょうど = 時刻(今.minus(Duration.ofMinutes(5)));
        String 先 = 時刻(今.plus(Duration.ofMinutes(5)).plusSeconds(1));

        assertThat(検査.正しいか(本文, 古い, 署名(秘密, 古い, 本文), 今)).isFalse();
        assertThat(検査.正しいか(本文, 先, 署名(秘密, 先, 本文), 今)).isFalse();
        assertThat(検査.正しいか(本文, ちょうど, 署名(秘密, ちょうど, 本文), 今)).isTrue();
    }

    @Test
    void 欠けた_壊れたヘッダは断る() {
        assertThat(検査.正しいか(本文, null, "abcd", 今)).isFalse();
        assertThat(検査.正しいか(本文, "あしたの朝", "abcd", 今)).isFalse();
        assertThat(検査.正しいか(本文, 時刻(今), null, 今)).isFalse();
        assertThat(検査.正しいか(本文, 時刻(今), "zz-not-hex", 今)).isFalse();
    }

    @Test
    void 秘密が未設定なら_正しい署名に見えても断る() throws Exception {
        受信の署名検査 未設定 = new 受信の署名検査("", Duration.ofMinutes(5));
        String 時刻 = 時刻(今);

        assertThat(未設定.正しいか(本文, 時刻, 署名(秘密, 時刻, 本文), 今)).isFalse();
    }
}
