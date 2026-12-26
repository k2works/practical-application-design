package com.example.salesmanagement.ecorder.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** EC 注文の受信は、どの経路でも、顧客の氏名・メール・電話・配送先をアプリのログに出さない（US-36 の NFR）。 */
@SpringBootTest(properties = "sales.ec.receive.secret=test-secret")
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class 個人情報がログに出ないTest {

    private static final String 秘密 = "test-secret";
    private static final String 氏名 = "ログ検査 太郎";
    private static final String メール = "log-check@example.com";
    private static final String 電話 = "090-7777-6666";
    private static final String 住所 = "ログ県ログ市1-2-3";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private Clock 時計;

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbc;

    private final ListAppender<ILoggingEvent> 記録 = new ListAppender<>();
    private Logger 根;

    @BeforeEach
    void ログを集め始める() {
        根 = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        記録.start();
        根.addAppender(記録);
    }

    @AfterEach
    void ログを集め終わる() {
        根.detachAppender(記録);
        記録.stop();
    }

    private static String 本文(String 番号, String 明細) {
        return "{\"orderNumber\":\"" + 番号 + "\",\"orderedAt\":\"2030-04-01T09:30:00\","
                + "\"shippingAddress\":\"" + 住所 + "\","
                + "\"customer\":{\"name\":\"" + 氏名 + "\",\"email\":\"" + メール + "\","
                + "\"phone\":\"" + 電話 + "\",\"consent\":true},"
                + "\"lines\":[" + 明細 + "]}";
    }

    private static String 署名(String 鍵, String 時刻, String 内容) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(鍵.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(mac.doFinal((時刻 + "." + 内容).getBytes(StandardCharsets.UTF_8)));
    }

    private void 送る(String 内容, String 鍵) throws Exception {
        String 時刻 = Long.toString(Instant.now(時計).getEpochSecond());
        mvc.perform(post("/api/ec/orders").contentType(MediaType.APPLICATION_JSON).content(内容)
                .header("X-EC-Timestamp", 時刻).header("X-EC-Signature", 署名(鍵, 時刻, 内容)));
    }

    private void ログに個人情報が無い() {
        String すべて = 記録.list.stream()
                .map(e -> e.getFormattedMessage() + " " + String.valueOf(e.getThrowableProxy()))
                .reduce("", (a, b) -> a + "\n" + b);
        assertThat(記録.list).isNotEmpty();
        assertThat(すべて).doesNotContain(氏名, メール, 電話, 住所, "log-check");
    }

    private static String 明細(String EC商品) {
        return "{\"productCode\":\"" + EC商品 + "\",\"quantity\":1,\"amount\":500}";
    }

    @Test
    void 署名が誤りで断る経路() throws Exception {
        送る(本文("EC-LOG-" + UUID.randomUUID(), 明細("SKU-LOG")), "wrong-secret");

        ログに個人情報が無い();
    }

    @Test
    void 本文の形が誤りで断る経路() throws Exception {
        送る("{\"customer\":{\"name\":\"" + 氏名 + "\",\"email\":\"" + メール + "\",\"phone\":\"" + 電話 + "\"", 秘密);

        ログに個人情報が無い();
    }

    @Test
    void 内容が誤りで断る経路() throws Exception {
        送る(本文("EC-LOG-" + UUID.randomUUID(), ""), 秘密);

        ログに個人情報が無い();
    }

    @Test
    void 取り込む経路は_保留でも取込済でも() throws Exception {
        送る(本文("EC-LOG-" + UUID.randomUUID(), 明細("SKU-UNKNOWN-" + UUID.randomUUID())), 秘密);

        assertThat(記録.list.stream().map(ILoggingEvent::getFormattedMessage).reduce("", String::concat))
                .doesNotContain(氏名, メール, 電話, 住所);
    }

    @Test
    void 取り込んだ注文の監査にも_個人情報は入らない() throws Exception {
        String 番号 = "EC-AUDIT-" + UUID.randomUUID();
        送る(本文(番号, 明細("SKU-UNKNOWN-" + UUID.randomUUID())), 秘密);

        String 備考 = jdbc.queryForObject("SELECT \"備考\" FROM \"監査ログデータ\" WHERE \"テーブル名\" = 'EC注文データ'"
                + " AND \"レコードID\" = ?", String.class, 番号);
        assertThat(備考).isNotBlank().doesNotContain(氏名, メール, 電話, 住所);
    }
}
