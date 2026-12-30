package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.仕訳内容の受け入れ;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.HttpStatus;
import jakarta.servlet.http.HttpServletResponse;
import com.example.accounting.journal.application.訂正の経緯の照会;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.journal.domain.仕訳の確定済み;
import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.application.下書きの変更;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 仕訳入力の画面（S-02）。
 * 明細の行と合計は、画面の JavaScript が動かす（ADR-007）。
 */
@Controller
public class 仕訳入力画面 {

    private final 入力の選択肢 選択肢の一覧;

    private final 下書きの変更 変更;

    private final 訂正の経緯の照会 経緯の照会;

    private final 仕訳内容の受け入れ 受け入れ;

    public 仕訳入力画面(入力の選択肢 選択肢の一覧, 下書きの変更 変更, 訂正の経緯の照会 経緯の照会,
            仕訳内容の受け入れ 受け入れ) {
        this.受け入れ = 受け入れ;
        this.経緯の照会 = 経緯の照会;
        this.選択肢の一覧 = 選択肢の一覧;
        this.変更 = 変更;
    }

    @必要な操作(操作.仕訳の記帳)
    @GetMapping("/journals/new")
    String 表示する(@RequestParam(name = "category", defaultValue = "") String category, Principal principal,
            Model model) {
        入力の元 元 = "決算整理".equals(category) ? 入力の元.新しい決算整理(決算整理の日付()) : 入力の元.新しい入力();
        return 画面(元, principal, model);
    }

    @必要な操作(操作.仕訳の記帳)
    @GetMapping("/journals/{id}/edit")
    String 修正する(@PathVariable("id") int id, Principal principal, Model model, HttpServletResponse response) {
        try {
            return 画面(入力の元.修正する下書きから作る(変更.読む(new 仕訳ID(id))), principal, model);
        } catch (仕訳の不在 e) {
            response.setStatus(HttpStatus.NOT_FOUND.value());
            return 開けない(e, principal, model);
        } catch (仕訳の確定済み e) {
            model.addAttribute("copyId", id);
            response.setStatus(HttpStatus.CONFLICT.value());
            return 開けない(e, principal, model);
        }
    }

    @必要な操作(操作.仕訳の記帳)
    @GetMapping("/journals/{id}/copy")
    String 複製する(@PathVariable("id") int id, Principal principal, Model model, HttpServletResponse response) {
        try {
            経緯の照会.複製できることを確かめる(new 仕訳ID(id));
            return 画面(入力の元.複製する内容から作る(変更.複製元(new 仕訳ID(id)), 決算整理の日付()), principal, model);
        } catch (仕訳の不在 e) {
            response.setStatus(HttpStatus.NOT_FOUND.value());
            return 開けない(e, principal, model);
        } catch (業務ルール違反 e) {
            response.setStatus(HttpStatus.CONFLICT.value());
            return 開けない(e, principal, model);
        }
    }

    private String 決算整理の日付() {
        return 受け入れ.決算整理の日付().map(LocalDate::toString).orElse("");
    }

    private static String 開けない(業務ルール違反 理由, Principal principal, Model model) {
        model.addAttribute("loginId", principal.getName());
        model.addAttribute("reason", 理由.getMessage());
        return "journal/unavailable";
    }

    private String 画面(入力の元 元, Principal principal, Model model) {
        model.addAttribute("source", 元);
        model.addAttribute("adjustmentDate", 決算整理の日付());
        model.addAttribute("loginId", principal.getName());
        選択肢の一覧.載せる(model);
        return "journal/entry";
    }
}
