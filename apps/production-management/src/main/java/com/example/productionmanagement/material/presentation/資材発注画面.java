package com.example.productionmanagement.material.presentation;

import com.example.productionmanagement.material.application.資材の照会;
import com.example.productionmanagement.material.application.資材の発注;
import com.example.productionmanagement.material.domain.発注番号;
import com.example.productionmanagement.material.domain.発注数量;
import com.example.productionmanagement.material.domain.資材一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shared.確定要求ID;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 資材の発注の画面と発注書（US-44）。 */
@Controller
@RequestMapping("/materials/orders")
public class 資材発注画面 {

    private static final String 知らせ = "message";
    private static final String 一覧へ戻る = "redirect:/materials/orders";

    private final 資材の照会 資材の照会;
    private final 資材の発注 発注;

    public 資材発注画面(資材の照会 資材の照会, 資材の発注 発注) {
        this.資材の照会 = 資材の照会;
        this.発注 = 発注;
    }

    /** 不足の画面から開くと、資材と数量が入った状態になる。 */
    @GetMapping
    ModelAndView 表示する(@RequestParam(defaultValue = "") String material,
            @RequestParam(defaultValue = "") String quantity) {
        return 画面を作る(new 発注の入力(material, quantity, "", UUID.randomUUID().toString()));
    }

    @PostMapping
    ModelAndView 発注する(発注の入力 入力, RedirectAttributes 次の画面) {
        try {
            String 結果 = 発注.発注する(入力.依頼(), 確定要求ID.読む(入力.requestId()))
                    .map(番号 -> 番号.値() + " を発注しました。")
                    .orElse("この発注は、すでに登録されています。");
            次の画面.addFlashAttribute(知らせ, 結果);
            return new ModelAndView(一覧へ戻る);
        } catch (業務ルール違反 違反) {
            return 断る(入力, 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
    }

    @PostMapping("/{number}/receipts")
    ModelAndView 入荷する(@PathVariable String number, @RequestParam String quantity, @RequestParam int version,
            RedirectAttributes 次の画面) {
        発注の入力 空 = new 発注の入力("", "", "", UUID.randomUUID().toString());
        try {
            発注.入荷する(new 発注番号(number), 発注数量.読む(quantity), version);
        } catch (登録済み 違反) {
            return 断る(空, 違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 断る(空, 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
        次の画面.addFlashAttribute(知らせ, number + " の入荷を登録しました。");
        return new ModelAndView(一覧へ戻る);
    }

    @PostMapping("/{number}/cancel")
    ModelAndView 取り消す(@PathVariable String number, @RequestParam int version, RedirectAttributes 次の画面) {
        try {
            発注.取り消す(new 発注番号(number), version);
        } catch (登録済み 違反) {
            return 断る(new 発注の入力("", "", "", UUID.randomUUID().toString()), 違反, HttpStatus.CONFLICT);
        }
        次の画面.addFlashAttribute(知らせ, number + " を取り消しました。");
        return new ModelAndView(一覧へ戻る);
    }

    @GetMapping("/{number}/print")
    ModelAndView 発注書(@PathVariable String number) {
        資材一覧 資材 = 資材の照会.すべての資材();
        return 発注.すべての発注().探す(new 発注番号(number))
                .map(一つ -> new ModelAndView("material/purchase-order").addObject("order", 発注の表示の行.作る(一つ, 資材)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private ModelAndView 断る(発注の入力 入力, 業務ルール違反 違反, HttpStatus 状態) {
        ModelAndView 画面 = 画面を作る(入力).addObject("error", 違反.getMessage());
        画面.setStatus(状態);
        return 画面;
    }

    private ModelAndView 画面を作る(発注の入力 入力) {
        資材一覧 資材 = 資材の照会.すべての資材();
        return new ModelAndView("material/orders")
                .addObject("input", 入力)
                .addObject("materials", 資材.値().stream().map(資材の表示の行::作る).toList())
                .addObject("orders", 発注.すべての発注().値().stream()
                        .map(一つ -> 発注の表示の行.作る(一つ, 資材)).toList());
    }
}
