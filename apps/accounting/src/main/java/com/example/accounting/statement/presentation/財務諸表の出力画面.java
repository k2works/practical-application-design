package com.example.accounting.statement.presentation;

import com.example.accounting.shared.CSV文書;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.statement.application.科目別の残高;
import com.example.accounting.statement.application.財務諸表の出力;
import com.example.accounting.statement.application.財務諸表の照会;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.LocalDate;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 財務諸表と科目別の残高の CSV 出力（US-22）。
 * 締めていない月は、未確定の数字であることの確認がなければ出さない。
 */
@Controller
public class 財務諸表の出力画面 {

    private final 財務諸表の照会 照会;
    private final 財務諸表の出力 出力;

    public 財務諸表の出力画面(財務諸表の照会 照会, 財務諸表の出力 出力) {
        this.照会 = 照会;
        this.出力 = 出力;
    }

    @必要な操作(操作.試算表の照会)
    @GetMapping("/financial-statements.csv")
    ResponseEntity<byte[]> 財務諸表(@ModelAttribute 財務諸表の指定 指定,
            @RequestParam(name = "confirmed", defaultValue = "false") boolean 確認した, Principal principal) {
        LocalDate 末日 = 選べる末日(指定.to());
        boolean 未確定 = 確かめる(末日, 確認した);
        操作者 操作者 = new 操作者(principal.getName());
        CSV文書 文書 = 指定.損益計算書である()
                ? 財務諸表のCSV.損益計算書(出力.損益計算書を出す(末日, 指定.集計(), 操作者).表(), 末日)
                : 財務諸表のCSV.貸借対照表(出力.貸借対照表を出す(末日, 操作者).表(), 末日);
        return ファイル(指定.帳票() + "_" + 末日, 未確定, 文書);
    }

    @必要な操作(操作.試算表の照会)
    @GetMapping("/account-balances.csv")
    ResponseEntity<byte[]> 科目別の残高(@ModelAttribute 財務諸表の指定 指定,
            @RequestParam(name = "confirmed", defaultValue = "false") boolean 確認した, Principal principal) {
        LocalDate 末日 = 選べる末日(指定.to());
        boolean 未確定 = 確かめる(末日, 確認した);
        科目別の残高 内容 = 出力.科目別の残高を出す(末日, new 操作者(principal.getName()));
        return ファイル("科目別残高_" + 内容.期間().開始日() + "_" + 末日, 未確定,
                財務諸表のCSV.科目別の残高(内容));
    }

    @ExceptionHandler(業務ルール違反.class)
    ResponseEntity<String> 指定の誤り(業務ルール違反 e) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT)
                .contentType(MediaType.parseMediaType("text/plain;charset=UTF-8"))
                .body(e.getMessage());
    }

    private LocalDate 選べる末日(String 指定) {
        return 照会.選べる月の末日().stream().filter(末日 -> 末日.toString().equals(指定)).findFirst()
                .orElseThrow(() -> new 業務ルール違反("期間は、一覧の月から選んでください。"));
    }

    /** 未確定かを返す。未確定なのに確認がなければ、断る。 */
    private boolean 確かめる(LocalDate 末日, boolean 確認した) {
        boolean 未確定 = 照会.未確定(末日);
        if (未確定 && !確認した) {
            throw new 業務ルール違反("締めていない期間です。未確定の数字であることを確認してから出力してください。");
        }
        return 未確定;
    }

    private static ResponseEntity<byte[]> ファイル(String 名前, boolean 未確定, CSV文書 文書) {
        ContentDisposition 保存 = ContentDisposition.attachment()
                .filename(名前 + (未確定 ? "_暫定" : "") + ".csv", StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, 保存.toString())
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(文書.バイト列());
    }
}
