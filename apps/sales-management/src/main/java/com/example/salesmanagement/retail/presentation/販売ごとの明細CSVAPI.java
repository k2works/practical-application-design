package com.example.salesmanagement.retail.presentation;

import com.example.salesmanagement.retail.application.販売ごとの明細の照会;
import com.example.salesmanagement.retail.domain.出力の上限を超えた;
import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.shared.業務ルール違反;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 販売ごとの明細の CSV（IT7 Q14）。開始と終了の日付で期間を指定する。権限は売上の参照（`/api/v1/sales/**`）。
 */
@RestController
@RequestMapping("/api/v1/sales")
public class 販売ごとの明細CSVAPI {

    private static final String CSV = "text/csv;charset=UTF-8";

    private final 販売ごとの明細の照会 明細;

    public 販売ごとの明細CSVAPI(販売ごとの明細の照会 明細) {
        this.明細 = 明細;
    }

    @GetMapping("/sale-details.csv")
    public ResponseEntity<byte[]> 出力する(
            @RequestParam(required = false) String from, @RequestParam(required = false) String to,
            @RequestHeader(value = HttpHeaders.ACCEPT, required = false) String accept) {
        集計期間 期間 = 集計期間.任意(日付(from), 日付(to));
        String csv;
        try {
            csv = 販売ごとの明細のCSV.作る(明細.照会する(期間));
        } catch (出力の上限を超えた 超えた) {
            if (画面から開いた(accept)) {
                return 売上の画面へ戻す(期間);
            }
            throw 超えた;
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, CSV)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"sale-details_" + 期間.開始() + "_" + 期間.終了() + ".csv\"")
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }

    /** ブラウザでリンクを押したときは、HTML を受け取る。API として呼ぶときは受け取らない。 */
    private static boolean 画面から開いた(String accept) {
        return accept != null && accept.contains(MediaType.TEXT_HTML_VALUE);
    }

    private static ResponseEntity<byte[]> 売上の画面へ戻す(集計期間 期間) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION,
                        "/sales-dashboard?from=" + 期間.開始() + "&to=" + 期間.終了() + "&unit=range&csv=too-large")
                .build();
    }

    private static LocalDate 日付(String 値) {
        if (値 == null || 値.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(値);
        } catch (DateTimeParseException e) {
            throw new 業務ルール違反("日付は yyyy-MM-dd で指定してください", e);
        }
    }
}
