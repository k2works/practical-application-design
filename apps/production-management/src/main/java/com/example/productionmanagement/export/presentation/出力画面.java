package com.example.productionmanagement.export.presentation;

import com.example.productionmanagement.export.application.原価データの出力;
import com.example.productionmanagement.export.domain.出力の依頼;
import com.example.productionmanagement.export.domain.出力の種類;
import com.example.productionmanagement.shared.業務ルール違反;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

/** 原価データの出力の画面。 */
@Controller
public class 出力画面 {

    private final 原価データの出力 出力;
    private final Clock 時計;

    public 出力画面(原価データの出力 出力, Clock 時計) {
        this.出力 = 出力;
        this.時計 = 時計;
    }

    @GetMapping("/exports")
    ModelAndView 表示する() {
        LocalDate 先月 = LocalDate.now(時計).minusMonths(1);
        return new ModelAndView("export/exports")
                .addObject("kinds", 出力の種類.values())
                .addObject("from", 先月.withDayOfMonth(1))
                .addObject("to", 先月.withDayOfMonth(先月.lengthOfMonth()));
    }

    /** 成功すればファイル、断れば画面を返す。 */
    @PostMapping("/exports")
    Object 出力する(出力の入力 入力) {
        try {
            出力の依頼 依頼 = 入力.依頼();
            byte[] 本文 = ("\uFEFF" + 出力.出力する(依頼).文字列()).getBytes(StandardCharsets.UTF_8);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                    .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                            .filename("%s_%s_%s.csv".formatted(依頼.種類().name(), 依頼.期間().開始(),
                                    依頼.期間().終了()))
                            .build().toString())
                    .body(本文);
        } catch (業務ルール違反 違反) {
            ModelAndView 画面 = 表示する().addObject("error", 違反.getMessage());
            画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
            return 画面;
        }
    }
}
