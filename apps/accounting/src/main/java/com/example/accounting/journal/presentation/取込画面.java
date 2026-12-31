package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.仕訳の取込;
import com.example.accounting.journal.application.取込の管理;
import com.example.accounting.journal.application.取込の結果;
import com.example.accounting.journal.domain.取込の検証結果;
import com.example.accounting.journal.domain.取込種別;
import com.example.accounting.journal.domain.取込番号;
import com.example.accounting.shared.CSV文書;
import com.example.accounting.shared.CSV欄;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.stream.Stream;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 取込の画面（S-04、US-13）。
 * ファイルの内容を確かめた結果を見てから取り込む。取り込みは一覧から取り消せる。
 */
@Controller
public class 取込画面 {

    private static final String 確認中 = "importPending";

    private final 仕訳の取込 取込;
    private final 取込の管理 管理;

    public 取込画面(仕訳の取込 取込, 取込の管理 管理) {
        this.取込 = 取込;
        this.管理 = 管理;
    }

    @必要な操作(操作.仕訳の記帳)
    @GetMapping("/imports")
    ModelAndView 表示する() {
        return 画面();
    }

    @必要な操作(操作.仕訳の記帳)
    @GetMapping("/imports/template.csv")
    ResponseEntity<byte[]> ひな形() {
        CSV文書 文書 = CSV文書.始め().行(Stream.of("伝票番号", "起票日", "貸借", "勘定科目コード", "金額", "税区分コード",
                "取引先コード", "製品コード", "摘要").map(CSV欄::文字).toArray(CSV欄[]::new));
        ContentDisposition 保存 = ContentDisposition.attachment()
                .filename("取込のひな形.csv", StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, 保存.toString())
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(文書.バイト列());
    }

    @必要な操作(操作.仕訳の記帳)
    @PostMapping("/imports/check")
    ModelAndView 確かめる(@RequestParam("file") MultipartFile ファイル, @RequestParam("kind") 取込種別 種別,
            HttpSession session) {
        session.removeAttribute(確認中);
        try {
            確認中の取込 対象 = new 確認中の取込(種別, ファイル.getOriginalFilename(), 内容(ファイル));
            取込の検証結果 結果 = 取込.確かめる(種別, 対象.ファイル名(), 対象.内容());
            if (結果.取り込める()) {
                session.setAttribute(確認中, 対象);
            }
            return 画面().addObject("result", 結果).addObject("kind", 種別)
                    .addObject("fileName", 対象.ファイル名());
        } catch (業務ルール違反 e) {
            return 断る(e.getMessage());
        }
    }

    @必要な操作(操作.仕訳の記帳)
    @PostMapping("/imports")
    ModelAndView 取り込む(HttpSession session, Principal principal, RedirectAttributes 次の画面) {
        if (!(session.getAttribute(確認中) instanceof 確認中の取込 対象)) {
            return 断る("ファイルを選んで、内容を確かめてから取り込んでください。");
        }
        session.removeAttribute(確認中);
        try {
            取込の結果 結果 = 取込.取り込む(対象.種別(), 対象.ファイル名(), 対象.内容(), new 操作者(principal.getName()));
            if (!結果.検証().取り込める()) {
                return 画面().addObject("result", 結果.検証()).addObject("fileName", 対象.ファイル名());
            }
            次の画面.addFlashAttribute("message", 取り込んだ知らせ(結果));
            return new ModelAndView("redirect:/imports");
        } catch (業務ルール違反 e) {
            return 断る(e.getMessage());
        }
    }

    @必要な操作(操作.仕訳の記帳)
    @GetMapping("/imports/{number}/cancel")
    ModelAndView 取り消しを確かめる(@PathVariable("number") String 番号) {
        return 管理.一覧().値().stream()
                .filter(記録 -> 記録.番号().値().equals(番号) && 記録.取り消せる())
                .findFirst()
                .map(記録 -> new ModelAndView("journal/import-cancel").addObject("record", 記録))
                .orElseGet(() -> 断る("この取り込みは、取り消せません。"));
    }

    @必要な操作(操作.仕訳の記帳)
    @PostMapping("/imports/{number}/cancel")
    ModelAndView 取り消す(@PathVariable("number") String 番号, Principal principal, RedirectAttributes 次の画面) {
        try {
            管理.取り消す(new 取込番号(番号), new 操作者(principal.getName()));
        } catch (業務ルール違反 e) {
            return 断る(e.getMessage());
        }
        次の画面.addFlashAttribute("message", "取り込み %s を取り消し、下書きを削除しました。".formatted(番号));
        return new ModelAndView("redirect:/imports");
    }

    /** ファイルを付けずに送られたとき。 */
    @ExceptionHandler(MultipartException.class)
    ModelAndView ファイルがない() {
        return 断る("CSV ファイルを選んでください。");
    }

    private static String 取り込んだ知らせ(取込の結果 結果) {
        String 番号 = 結果.番号().map(取込番号::値).orElseThrow();
        return "取り込みました（%s、下書き %d 件）。仕訳一覧で確かめて、確定してください。".formatted(番号, 結果.検証().伝票().件数());
    }

    private ModelAndView 画面() {
        return new ModelAndView("journal/import")
                .addObject("kinds", 取込種別.values())
                .addObject("records", 管理.一覧().値());
    }

    private ModelAndView 断る(String 理由) {
        ModelAndView 画面 = 画面().addObject("error", 理由);
        画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        return 画面;
    }

    private static byte[] 内容(MultipartFile ファイル) {
        try {
            return ファイル.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
