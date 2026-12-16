package com.example.salesmanagement.security.presentation;

import com.example.salesmanagement.security.application.監査ログの照会;
import com.example.salesmanagement.security.domain.監査の絞り込み;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 監査ログの照会 API（US-26）。管理者だけが使える（URL と操作の対応は、画面の権限の表）。
 * 期間・利用者・操作・対象で絞り込み、CSV（UTF-8・BOM 付き）でも出力できる。
 */
@RestController
@RequestMapping("/api/v1/audit-logs")
public class 監査ログAPI {

    private static final String CSV = "text/csv;charset=UTF-8";

    private final 監査ログの照会 照会;

    public 監査ログAPI(監査ログの照会 照会) {
        this.照会 = 照会;
    }

    @GetMapping
    public 監査ログの応答 絞り込む(@ModelAttribute 監査の絞り込みの指定 指定) {
        return 監査ログの応答.から(照会.照会する(指定.絞り込み()));
    }

    @GetMapping("/export.csv")
    public ResponseEntity<byte[]> 出力する(@ModelAttribute 監査の絞り込みの指定 指定) {
        監査の絞り込み 条件 = 指定.絞り込み();
        String csv = 監査ログのCSV.作る(照会.出力する(条件));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, CSV)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"audit_" + 条件.開始() + "_" + 条件.終了() + ".csv\"")
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }
}
