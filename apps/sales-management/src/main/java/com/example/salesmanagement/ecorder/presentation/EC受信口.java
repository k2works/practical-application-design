package com.example.salesmanagement.ecorder.presentation;

import com.example.salesmanagement.ecorder.application.EC注文のキャンセル;
import com.example.salesmanagement.ecorder.application.EC注文の取込;
import com.example.salesmanagement.ecorder.application.キャンセルの結果;
import com.example.salesmanagement.ecorder.application.取込の結果;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/**
 * EC からの注文とキャンセルの受信口。ログインは使わず、署名（HMAC-SHA256）で呼び手を確かめる。
 * 署名を確かめる前は、本文を読まない。誤りの応答にも、ログにも、顧客の個人情報を出さない。
 * 製品が決まるまでの仮の入口で、製品が決まったら、この口の形だけを差し替える。
 */
@RestController
@RequestMapping("/api/ec")
public class EC受信口 {

    private static final Logger LOG = LoggerFactory.getLogger(EC受信口.class);
    private static final String 受信の操作者 = "ec-receiver";

    private final 受信の署名検査 署名検査;
    private final EC注文の取込 取込;
    private final EC注文のキャンセル キャンセル;
    private final Clock 時計;

    public EC受信口(受信の署名検査 署名検査, EC注文の取込 取込, EC注文のキャンセル キャンセル, Clock 時計) {
        this.署名検査 = 署名検査;
        this.取込 = 取込;
        this.キャンセル = キャンセル;
        this.時計 = 時計;
    }

    @PostMapping(value = "/orders", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> 注文を受ける(
            @RequestBody String 本文,
            @RequestHeader(name = "X-EC-Timestamp", required = false) String 時刻,
            @RequestHeader(name = "X-EC-Signature", required = false) String 署名) {
        return 署名を確かめて(本文, 時刻, 署名, () -> ResponseEntity.ok(Map.of("result", 取り込む(本文).コード())));
    }

    @PostMapping(value = "/order-cancellations", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> キャンセルを受ける(
            @RequestBody String 本文,
            @RequestHeader(name = "X-EC-Timestamp", required = false) String 時刻,
            @RequestHeader(name = "X-EC-Signature", required = false) String 署名) {
        return 署名を確かめて(本文, 時刻, 署名, () -> キャンセルする(本文));
    }

    private ResponseEntity<Object> 署名を確かめて(String 本文, String 時刻, String 署名, Supplier<ResponseEntity<Object>> 処理) {
        if (!署名検査.正しいか(本文, 時刻, 署名, 時計.instant())) {
            LOG.warn("EC の受信を断った: 署名が正しくない");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        try {
            return 処理.get();
        } catch (JacksonException _) {
            LOG.warn("EC の受信を断った: 本文の形が正しくない");
            return 誤り("注文の形が正しくありません");
        } catch (業務ルール違反 内容の誤り) {
            LOG.warn("EC の受信を断った: 内容が正しくない");
            return 誤り(内容の誤り.getMessage());
        }
    }

    private 取込の結果 取り込む(String 本文) {
        受信した注文 受信 = JsonMapper.shared().readValue(本文, 受信した注文.class);
        EC注文番号 番号 = new EC注文番号(受信.orderNumber());
        EC注文の内容 内容 = 受信.内容にする();
        return 受信の操作者として(() -> 取込.取り込む(番号, 内容));
    }

    private ResponseEntity<Object> キャンセルする(String 本文) {
        受信したキャンセル 受信 = JsonMapper.shared().readValue(本文, 受信したキャンセル.class);
        EC注文番号 番号 = new EC注文番号(受信.orderNumber());
        キャンセルの結果 結果 = 受信の操作者として(() -> キャンセル.取り消す(番号));
        if (結果 == キャンセルの結果.注文なし) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(Map.of("result", 結果.コード()));
    }

    /** ログイン利用者のいない受信口では、監査と作成者に残す操作者を、受信の専用の名前にする。 */
    private static <T> T 受信の操作者として(Supplier<T> 処理) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(受信の操作者, null, List.of()));
        try {
            return 処理.get();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private static ResponseEntity<Object> 誤り(String 理由) {
        return ResponseEntity.badRequest().body(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, 理由));
    }
}
