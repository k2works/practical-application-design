package com.example.accounting.journal.presentation;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.HttpStatus;
import jakarta.servlet.http.HttpServletResponse;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.journal.domain.仕訳の確定済み;
import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.application.下書きの変更;
import com.example.accounting.journal.application.仕訳に使う科目の照会;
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

    private final 仕訳に使う科目の照会 照会;

    private final 下書きの変更 変更;

    public 仕訳入力画面(仕訳に使う科目の照会 照会, 下書きの変更 変更) {
        this.照会 = 照会;
        this.変更 = 変更;
    }

    @必要な操作(操作.仕訳の記帳)
    @GetMapping("/journals/new")
    String 表示する(Principal principal, Model model) {
        return 画面(入力の元.新しい入力(), principal, model);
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
            return 画面(入力の元.複製する内容から作る(変更.複製元(new 仕訳ID(id))), principal, model);
        } catch (仕訳の不在 e) {
            response.setStatus(HttpStatus.NOT_FOUND.value());
            return 開けない(e, principal, model);
        }
    }

    private static String 開けない(業務ルール違反 理由, Principal principal, Model model) {
        model.addAttribute("loginId", principal.getName());
        model.addAttribute("reason", 理由.getMessage());
        return "journal/unavailable";
    }

    private String 画面(入力の元 元, Principal principal, Model model) {
        model.addAttribute("source", 元);
        model.addAttribute("loginId", principal.getName());
        model.addAttribute("accounts", 照会.選べる科目().値().stream().map(科目の選択肢::科目から作る).toList());
        model.addAttribute("partners", 照会.選べる取引先().値().stream().map(選択肢::取引先から作る).toList());
        model.addAttribute("products", 照会.選べる製品().値().stream().map(製品の選択肢::製品から作る).toList());
        model.addAttribute("taxCategories", 照会.選べる税区分().値().stream().map(選択肢::税区分から作る).toList());
        return "journal/entry";
    }
}
