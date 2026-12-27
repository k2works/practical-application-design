package com.example.salesmanagement.ecorder.presentation;

import com.example.salesmanagement.ecorder.application.EC顧客の統合;
import com.example.salesmanagement.ecorder.application.EC顧客統合の照会;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客番号;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

/**
 * S-24 顧客統合（US-37）。統合待ちと統合済みの注文の一覧と、注文ごとの詳細（候補、統合、新規の顧客として登録、解除）。
 * 氏名と電話は一部を伏せて見せ、メールと住所は出さない。成功は PRG。誤りは、メッセージを出して同じ画面に戻す。
 */
@Controller
@RequestMapping("/ec-customers")
public class EC顧客統合画面 {

    private static final String 一覧の画面 = "ecorder/ec-customers";
    private static final String 詳細の画面 = "ecorder/ec-customer-detail";
    private static final Map<String, String> 完了の文 = Map.of(
            "matched", "統合しました",
            "created", "新規の顧客として登録し、統合しました",
            "unmatched", "統合を解除しました");

    private final EC顧客統合の照会 照会;
    private final EC顧客の統合 統合;

    public EC顧客統合画面(EC顧客統合の照会 照会, EC顧客の統合 統合) {
        this.照会 = 照会;
        this.統合 = 統合;
    }

    @GetMapping
    public String 一覧(Model model) {
        model.addAttribute("lists", 照会.一覧());
        return 一覧の画面;
    }

    @GetMapping("/{number}")
    public String 詳細(@PathVariable("number") String 番号, @RequestParam(name = "done", required = false) String 完了,
            Model model) {
        if (完了 != null && 完了の文.containsKey(完了)) {
            model.addAttribute("message", 完了の文.get(完了));
        }
        return 載せる(番号, model);
    }

    @PostMapping("/{number}/preview")
    public String 相手を確かめる(@PathVariable("number") String 番号, @RequestParam("customer") String 顧客, Model model) {
        try {
            model.addAttribute("preview", 照会.相手を確かめる(顧客));
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
        }
        return 載せる(番号, model);
    }

    @PostMapping("/{number}/match")
    public String 統合する(@PathVariable("number") String 番号, @RequestParam("customer") String 顧客, Model model) {
        return 実行する(番号, "matched", model, () -> 統合.統合する(new EC注文番号(番号), new 顧客番号(顧客.strip())));
    }

    @PostMapping("/{number}/new")
    public String 新規に登録する(@PathVariable("number") String 番号, Model model) {
        return 実行する(番号, "created", model, () -> 統合.新規の顧客として登録する(new EC注文番号(番号)));
    }

    @PostMapping("/{number}/unmatch")
    public String 解除する(@PathVariable("number") String 番号,
            @RequestParam(name = "reason", defaultValue = "") String 理由, Model model) {
        return 実行する(番号, "unmatched", model, () -> 統合.解除する(new EC注文番号(番号), 理由));
    }

    private String 実行する(String 番号, String 完了, Model model, Runnable 操作) {
        try {
            操作.run();
            return "redirect:/ec-customers/" + 番号 + "?done=" + 完了;
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
            return 載せる(番号, model);
        }
    }

    private String 載せる(String 番号, Model model) {
        try {
            model.addAttribute("detail", 照会.詳細(new EC注文番号(番号)));
        } catch (業務ルール違反 見つからない) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, 見つからない.getMessage(), 見つからない);
        }
        return 詳細の画面;
    }
}
