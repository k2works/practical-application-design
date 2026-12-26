package com.example.salesmanagement.ecorder.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.ecorder.domain.EC商品対応リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.shared.商品コード;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** EC の受信口。署名で呼び手を確かめ、同じ注文番号は取り込まず、対応表に無い商品は保留にする。ログインは使わない。 */
@SpringBootTest(properties = "sales.ec.receive.secret=test-secret")
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class EC受信口Test {

    private static final String 秘密 = "test-secret";
    private static final String パス = "/api/ec/orders";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private Clock 時計;

    @Autowired
    private EC注文リポジトリ 注文;

    @Autowired
    private EC商品対応リポジトリ 対応;

    @Autowired
    private PlatformTransactionManager 取引管理;

    private static String 本文(String 番号, String... EC商品) {
        StringBuilder 明細 = new StringBuilder();
        for (String 商品 : EC商品) {
            明細.append(明細.isEmpty() ? "" : ",")
                    .append("{\"productCode\":\"").append(商品).append("\",\"quantity\":2,\"amount\":1000}");
        }
        return "{\"orderNumber\":\"" + 番号 + "\",\"orderedAt\":\"2030-04-01T09:30:00\","
                + "\"shippingAddress\":\"東京都千代田区1-1\","
                + "\"customer\":{\"name\":\"山田 太郎\",\"email\":\"taro@example.com\","
                + "\"phone\":\"090-1234-5678\",\"consent\":true},"
                + "\"lines\":[" + 明細 + "]}";
    }

    private static String 署名(String 鍵, String 時刻, String 内容) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(鍵.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(mac.doFinal((時刻 + "." + 内容).getBytes(StandardCharsets.UTF_8)));
    }

    private ResultActions 送る(String 内容, String 鍵) throws Exception {
        String 時刻 = Long.toString(Instant.now(時計).getEpochSecond());
        return mvc.perform(post(パス).contentType(MediaType.APPLICATION_JSON).content(内容)
                .header("X-EC-Timestamp", 時刻).header("X-EC-Signature", 署名(鍵, 時刻, 内容)));
    }

    private void 対応を登録する(String EC, String 商品) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("senmu", null, List.of()));
        try {
            new TransactionTemplate(取引管理).executeWithoutResult(
                    状態 -> 対応.対応を登録する(new EC商品コード(EC), new 商品コード(商品)));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void 署名が正しければ_取り込んで_取込済と応える() throws Exception {
        String 商品 = "SKU-" + UUID.randomUUID();
        対応を登録する(商品, "P-001");
        String 番号 = "EC-" + UUID.randomUUID();

        送る(本文(番号, 商品), 秘密).andExpect(status().isOk()).andExpect(jsonPath("$.result").value("imported"));

        assertThat(注文.探す(new EC注文番号(番号))).hasValueSatisfying(
                取り込んだ -> assertThat(取り込んだ.状態()).isEqualTo(EC注文の状態.取込済));
    }

    @Test
    void 同じ注文番号の再送は_取り込まず_受信済みと応える() throws Exception {
        String 商品 = "SKU-" + UUID.randomUUID();
        対応を登録する(商品, "P-001");
        String 番号 = "EC-" + UUID.randomUUID();
        送る(本文(番号, 商品), 秘密).andExpect(status().isOk());

        送る(本文(番号, 商品), 秘密).andExpect(status().isOk()).andExpect(jsonPath("$.result").value("already-received"));
    }

    @Test
    void 対応表に無い商品があれば_保留にして取り込む() throws Exception {
        String 番号 = "EC-" + UUID.randomUUID();

        送る(本文(番号, "SKU-UNKNOWN-" + UUID.randomUUID()), 秘密)
                .andExpect(status().isOk()).andExpect(jsonPath("$.result").value("held"));

        assertThat(注文.探す(new EC注文番号(番号))).hasValueSatisfying(
                取り込んだ -> assertThat(取り込んだ.状態()).isEqualTo(EC注文の状態.保留));
    }

    @Test
    void 署名が違えば_401_で断り_取り込まない() throws Exception {
        String 番号 = "EC-" + UUID.randomUUID();

        送る(本文(番号, "SKU-X"), "wrong-secret").andExpect(status().isUnauthorized());

        assertThat(注文.探す(new EC注文番号(番号))).isEmpty();
    }

    @Test
    void 署名が無ければ_401_で断る() throws Exception {
        mvc.perform(post(パス).contentType(MediaType.APPLICATION_JSON).content(本文("EC-X", "SKU-X")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 本文の誤りは_400_で返し_個人情報を返さない() throws Exception {
        String 番号 = "EC-" + UUID.randomUUID();
        String 誤り = 本文(番号, "SKU-X").replace("\"quantity\":2", "\"quantity\":0");

        送る(誤り, 秘密).andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("山田"))))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("taro"))));
    }

    @Test
    void 本文が_JSON_でなければ_400() throws Exception {
        送る("これは JSON ではない", 秘密).andExpect(status().isBadRequest());
    }

    @Test
    void キャンセルを受けると_注文がキャンセルになり_再送は何もしない() throws Exception {
        String 商品 = "SKU-" + UUID.randomUUID();
        対応を登録する(商品, "P-001");
        String 番号 = "EC-" + UUID.randomUUID();
        送る(本文(番号, 商品), 秘密).andExpect(status().isOk());

        キャンセルを送る(番号, 秘密).andExpect(status().isOk()).andExpect(jsonPath("$.result").value("cancelled"));
        キャンセルを送る(番号, 秘密).andExpect(status().isOk()).andExpect(jsonPath("$.result").value("already-cancelled"));

        assertThat(注文.探す(new EC注文番号(番号))).hasValueSatisfying(
                取り込んだ -> assertThat(取り込んだ.状態()).isEqualTo(EC注文の状態.キャンセル));
    }

    @Test
    void 受け取っていない注文のキャンセルは_404() throws Exception {
        キャンセルを送る("EC-" + UUID.randomUUID(), 秘密).andExpect(status().isNotFound());
    }

    @Test
    void キャンセルの署名が違えば_401() throws Exception {
        キャンセルを送る("EC-" + UUID.randomUUID(), "wrong-secret").andExpect(status().isUnauthorized());
    }

    private ResultActions キャンセルを送る(String 番号, String 鍵) throws Exception {
        String 内容 = "{\"orderNumber\":\"" + 番号 + "\"}";
        String 時刻 = Long.toString(Instant.now(時計).getEpochSecond());
        return mvc.perform(post("/api/ec/order-cancellations").contentType(MediaType.APPLICATION_JSON).content(内容)
                .header("X-EC-Timestamp", 時刻).header("X-EC-Signature", 署名(鍵, 時刻, 内容)));
    }
}
