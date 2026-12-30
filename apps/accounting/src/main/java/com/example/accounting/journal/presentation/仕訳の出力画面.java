package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.仕訳の出力;
import com.example.accounting.journal.application.仕訳一覧の照会;
import com.example.accounting.journal.domain.一覧の明細;
import com.example.accounting.journal.domain.仕訳貸借明細;
import com.example.accounting.journal.presentation.確認の明細.確認の名称;
import com.example.accounting.shared.CSV文書;
import com.example.accounting.shared.CSV欄;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.操作者;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 仕訳の検索結果の CSV 出力。
 * 画面と同じ指定を受け取り、ページに関係なく、条件に合う全件の明細を出す。
 */
@Controller
public class 仕訳の出力画面 {

    private final 仕訳の出力 出力;
    private final 仕訳一覧の照会 照会;
    private final 確認の内容の組み立て 組み立て;

    仕訳の出力画面(仕訳の出力 出力, 仕訳一覧の照会 照会, 確認の内容の組み立て 組み立て) {
        this.出力 = 出力;
        this.照会 = 照会;
        this.組み立て = 組み立て;
    }

    @必要な操作(操作.仕訳の照会)
    @GetMapping("/journals.csv")
    ResponseEntity<byte[]> 検索結果(@RequestParam Map<String, String> 指定, Principal principal) {
        一覧の絞り込み 絞り込み = new 一覧の絞り込み(指定);
        Optional<String> 読めない条件 = 絞り込み.読めない条件の文();
        if (読めない条件.isPresent()) {
            return ResponseEntity.unprocessableContent()
                    .contentType(new MediaType("text", "plain", StandardCharsets.UTF_8))
                    .body(読めない条件.get().getBytes(StandardCharsets.UTF_8));
        }
        確認の名称 名称 = 組み立て.名称();
        CSV文書 文書 = CSV文書.始め()
                .行(Stream.of("仕訳番号", "起票日", "摘要", "区分", "訂正", "状態", "貸借", "勘定科目", "金額", "税区分", "取引先", "製品")
                        .map(CSV欄::文字).toArray(CSV欄[]::new))
                .続けて(出力.出力する(絞り込み.条件(照会.今日()), 絞り込み.指定の表記(), new 操作者(principal.getName()))
                        .値().stream().map(一件 -> 欄(一件, 名称)));
        return ファイル("仕訳一覧_" + 照会.今日(), 文書);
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

    private static CSV欄[] 欄(一覧の明細 一件, 確認の名称 名称) {
        仕訳貸借明細 明細 = 一件.明細();
        return new CSV欄[] {
            CSV欄.文字(一件.仕訳番号().orElse("")), CSV欄.文字(一件.起票日().toString()), CSV欄.文字(一件.摘要()),
            CSV欄.文字(一件.区分().name()), CSV欄.文字(一件.印().文()),
            CSV欄.文字(一件.仕訳番号().isPresent() ? "確定" : "下書き"), CSV欄.文字(明細.側().name()),
            CSV欄.文字(名称.科目().apply(明細.科目().値())), CSV欄.金額(明細.金額().値()),
            CSV欄.文字(名称.税区分().apply(明細.税区分().値())),
            CSV欄.文字(明細.内訳().取引先().map(コード -> 名称.取引先().apply(コード.値())).orElse("")),
            CSV欄.文字(明細.内訳().製品().map(コード -> 名称.製品().apply(コード.値())).orElse(""))};
    }
}
