package com.example.accounting.ledger.presentation;

import com.example.accounting.ledger.application.元帳の選択肢の照会;
import com.example.accounting.ledger.application.帳簿の出力;
import com.example.accounting.ledger.application.総勘定元帳の照会;
import com.example.accounting.ledger.domain.元帳の条件;
import com.example.accounting.ledger.domain.照会する期間;
import com.example.accounting.ledger.domain.総勘定元帳;
import com.example.accounting.shared.CSV文書;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 試算表と総勘定元帳の CSV 出力と、印刷の記録。
 */
@Controller
public class 帳簿の出力画面 {

    private final 帳簿の出力 出力;
    private final 総勘定元帳の照会 照会;
    private final 元帳の選択肢の照会 選択肢;
    private final Clock clock;

    public 帳簿の出力画面(帳簿の出力 出力, 総勘定元帳の照会 照会, 元帳の選択肢の照会 選択肢, Clock clock) {
        this.出力 = 出力;
        this.照会 = 照会;
        this.選択肢 = 選択肢;
        this.clock = clock;
    }

    @必要な操作(操作.試算表の照会)
    @GetMapping("/trial-balance.csv")
    ResponseEntity<byte[]> 試算表(@RequestParam(name = "from", defaultValue = "") String 開始日,
            @RequestParam(name = "to", defaultValue = "") String 終了日, Principal principal) {
        照会する期間 期間 = 決める(開始日, 終了日);
        return ファイル("合計残高試算表_" + 名前の期間(期間),
                帳簿のCSV.合計残高試算表(出力.合計残高試算表(期間, new 操作者(principal.getName()))));
    }

    @必要な操作(操作.試算表の照会)
    @GetMapping("/ledger.csv")
    ResponseEntity<byte[]> 元帳(元帳の入力 入力, Principal principal) {
        照会する期間 期間 = 決める(入力.from(), 入力.to());
        総勘定元帳 元帳 = 出力.総勘定元帳(期間, 条件(入力), new 操作者(principal.getName()));
        return ファイル("総勘定元帳_" + 入力.account() + "_" + 名前の期間(期間),
                帳簿のCSV.総勘定元帳(元帳, 総勘定元帳画面.名称の表(総勘定元帳画面.計上科目(選択肢))));
    }

    /** 印刷の前に監査ログに残す。残せたときだけ、画面が印刷を開く。 */
    @必要な操作(操作.試算表の照会)
    @PostMapping("/trial-balance/print")
    ResponseEntity<Void> 試算表の印刷を残す(@RequestParam(name = "from", defaultValue = "") String 開始日,
            @RequestParam(name = "to", defaultValue = "") String 終了日, Principal principal) {
        出力.合計残高試算表(決める(開始日, 終了日), new 操作者(principal.getName()));
        return ResponseEntity.noContent().build();
    }

    @必要な操作(操作.試算表の照会)
    @PostMapping("/ledger/print")
    ResponseEntity<Void> 元帳の印刷を残す(元帳の入力 入力, Principal principal) {
        出力.総勘定元帳(決める(入力.from(), 入力.to()), 条件(入力), new 操作者(principal.getName()));
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(業務ルール違反.class)
    ResponseEntity<String> 指定の誤り(業務ルール違反 e) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT)
                .contentType(MediaType.parseMediaType("text/plain;charset=UTF-8"))
                .body(e.getMessage());
    }

    /** 開いて表示させず、ファイルとして保存させる。 */
    private static ResponseEntity<byte[]> ファイル(String 名前, CSV文書 文書) {
        ContentDisposition 保存 = ContentDisposition.attachment()
                .filename(名前 + ".csv", StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, 保存.toString())
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(文書.バイト列());
    }

    private 照会する期間 決める(String 開始日, String 終了日) {
        return 期間の指定.決める(照会.選べる期間(), 開始日, 終了日, LocalDate.now(clock))
                .orElseThrow(照会する期間::一覧にない);
    }

    private static 元帳の条件 条件(元帳の入力 入力) {
        if (入力.account().isEmpty()) {
            throw new 業務ルール違反("勘定科目を選んでください。");
        }
        return 総勘定元帳画面.条件(入力);
    }

    private static String 名前の期間(照会する期間 期間) {
        return 期間.範囲().開始日() + "_" + 期間.範囲().終了日();
    }
}
