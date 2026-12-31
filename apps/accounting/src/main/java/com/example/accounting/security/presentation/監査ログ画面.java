package com.example.accounting.security.presentation;

import com.example.accounting.security.application.監査ログの照会;
import com.example.accounting.security.domain.監査の一件;
import com.example.accounting.shared.CSV文書;
import com.example.accounting.shared.CSV欄;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.監査操作;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;

/**
 * 監査ログの画面（S-15、US-27）。
 * 照会は管理部門の責任者と社長、CSV の出力は管理部門の責任者だけ。変更と削除の操作はない。
 */
@Controller
public class 監査ログ画面 {

    private final 監査ログの照会 照会;

    public 監査ログ画面(監査ログの照会 照会) {
        this.照会 = 照会;
    }

    @必要な操作(操作.監査ログの照会)
    @GetMapping("/audit-logs")
    ModelAndView 一覧(@ModelAttribute 監査ログの指定 指定,
            @RequestParam(name = "page", defaultValue = "1") int ページ, Principal principal) {
        ModelAndView 画面 = new ModelAndView("security/audit-logs")
                .addObject("criteria", 指定)
                .addObject("operations", 監査操作.values());
        try {
            int 今のページ = Math.max(ページ, 1);
            var 結果 = 照会.探す(指定.条件(), 今のページ, new 操作者(principal.getName()));
            画面.addObject("records", 結果.一覧().値())
                    .addObject("total", 結果.件数())
                    .addObject("page", 今のページ)
                    .addObject("hasNext", 今のページ * 監査ログの照会.一ページの件数 < 結果.件数());
        } catch (業務ルール違反 e) {
            画面.addObject("error", e.getMessage()).setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        }
        return 画面;
    }

    @必要な操作(操作.監査ログの照会)
    @GetMapping("/audit-logs/{id:\\d+}")
    ModelAndView 一件(@PathVariable("id") int 番号, Principal principal) {
        監査の一件 一件 = 照会.一件を見る(番号, new 操作者(principal.getName()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return new ModelAndView("security/audit-log").addObject("record", 一件);
    }

    @必要な操作(操作.監査ログの出力)
    @GetMapping("/audit-logs.csv")
    ResponseEntity<byte[]> 出力(@ModelAttribute 監査ログの指定 指定, Principal principal) {
        CSV文書 文書 = CSV文書.始め()
                .行(Stream.of("操作日時", "利用者 ID", "操作", "結果", "対象", "対象の番号", "備考", "変更前", "変更後")
                        .map(CSV欄::文字).toArray(CSV欄[]::new))
                .続けて(照会.出力する(指定.条件(), new 操作者(principal.getName())).値().stream().map(監査ログ画面::欄));
        ContentDisposition 保存 = ContentDisposition.attachment()
                .filename("監査ログ.csv", StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, 保存.toString())
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(文書.バイト列());
    }

    private static CSV欄[] 欄(監査の一件 一件) {
        return Stream.of(一件.操作日時().toString(), 一件.ログインID(), 一件.操作(), 一件.結果(), 一件.対象(), 一件.対象の番号(),
                        一件.備考(), 一件.変更前().map(内容 -> 並べる(内容.項目())).orElse(""),
                        一件.変更後().map(内容 -> 並べる(内容.項目())).orElse(""))
                .map(CSV欄::文字).toArray(CSV欄[]::new);
    }

    /** 項目の名前の順に並べ、1 つの欄に収める。 */
    private static String 並べる(Map<String, String> 項目) {
        return 項目.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .map(一つ -> 一つ.getKey() + "=" + 一つ.getValue())
                .collect(Collectors.joining("、"));
    }
}
