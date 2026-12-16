package com.example.salesmanagement.proposal.presentation;

import com.example.salesmanagement.proposal.application.提案の記録;
import com.example.salesmanagement.proposal.application.提案への反応の追記;
import com.example.salesmanagement.proposal.domain.提案番号;
import com.example.salesmanagement.shared.業務ルール違反;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * S-06 提案の記録。販売の直後、または顧客の詳細から開き、提案した商品・調理法・反応を記録する（US-16）。
 * 反応は、あとから追記できる。履歴は消さない。顧客は番号だけを持ち、氏名や電話番号は画面にも記録にも残さない。
 */
@Controller
@RequestMapping("/proposals")
public class 提案記録画面 {

    private static final String 画面 = "proposal/record";
    private static final String 画面のパス = "/proposals";
    private static final String 顧客の指定 = "customer";

    private final 提案の記録 記録;
    private final 提案への反応の追記 追記;
    private final 提案画面の用意 用意;

    提案記録画面(提案の記録 記録, 提案への反応の追記 追記, 提案画面の用意 用意) {
        this.記録 = 記録;
        this.追記 = 追記;
        this.用意 = 用意;
    }

    @GetMapping
    public String 開く(@ModelAttribute 開く条件 条件, Model model) {
        model.addAttribute("done", 条件.done());
        model.addAttribute("added", 条件.added());
        用意.用意する(model, new 提案の入力(
                UUID.randomUUID(), 条件.customer(), 用意.販売の商品(条件.customer(), 条件.sale()),
                null, null, null, null, 条件.sale(), false));
        return 画面;
    }

    @PostMapping
    public String 記録する(@ModelAttribute("form") 提案の入力 入力, Model model, HttpServletResponse 応答) {
        try {
            提案番号 番号 = 記録.記録する(入力.要求にする().依頼());
            return "redirect:" + UriComponentsBuilder.fromPath(画面のパス)
                    .queryParam(顧客の指定, 入力.customer()).queryParam("done", 番号.値()).build().toUriString();
        } catch (業務ルール違反 違反) {
            用意.用意する(model, 入力);
            return 断る(model, 違反, 応答);
        }
    }

    @PostMapping("/{number}/reactions")
    public String 追記する(
            @PathVariable String number, @ModelAttribute 追記の入力 入力, Model model, HttpServletResponse 応答) {
        try {
            追記.追記する(new 提案番号(number), 入力.記録(), 入力.追記要求ID(number));
            return "redirect:" + UriComponentsBuilder.fromPath(画面のパス)
                    .queryParam(顧客の指定, 入力.customer()).queryParam("added", number).build().toUriString();
        } catch (業務ルール違反 違反) {
            用意.用意する(model, new 提案の入力(
                    UUID.randomUUID(), 入力.customer(), List.of(), null, null, null, null, null, false));
            return 断る(model, 違反, 応答);
        }
    }

    private static String 断る(Model model, 業務ルール違反 違反, HttpServletResponse 応答) {
        model.addAttribute("error", 違反.getMessage());
        応答.setStatus(HttpStatus.UNPROCESSABLE_CONTENT.value());
        return 画面;
    }
}
