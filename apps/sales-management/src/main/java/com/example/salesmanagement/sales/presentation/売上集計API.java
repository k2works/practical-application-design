package com.example.salesmanagement.sales.presentation;

import com.example.salesmanagement.sales.application.売上の明細の照会;
import com.example.salesmanagement.sales.application.売上の集計の照会;
import com.example.salesmanagement.sales.domain.集計期間;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 売上の集計 API（US-20）。単位（day・week・month）と日付、または開始と終了の日付で期間を指定する。
 * 明細は CSV（UTF-8・BOM 付き）でも出力できる。
 */
@RestController
@RequestMapping("/api/v1/sales")
public class 売上集計API {

    private static final String CSV = "text/csv;charset=UTF-8";

    private final 売上の集計の照会 集計;
    private final 売上の明細の照会 明細;

    public 売上集計API(売上の集計の照会 集計, 売上の明細の照会 明細) {
        this.集計 = 集計;
        this.明細 = 明細;
    }

    @GetMapping("/summary")
    public 集計の応答 集計する(@ModelAttribute 期間の指定 指定) {
        return 集計の応答.から(集計.照会する(指定.期間()));
    }

    @GetMapping("/details.csv")
    public ResponseEntity<byte[]> 明細を出力する(@ModelAttribute 期間の指定 指定) {
        集計期間 期間 = 指定.期間();
        String csv = 売上明細のCSV.作る(明細.照会する(期間));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, CSV)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"sales_" + 期間.開始() + "_" + 期間.終了() + ".csv\"")
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }
}
