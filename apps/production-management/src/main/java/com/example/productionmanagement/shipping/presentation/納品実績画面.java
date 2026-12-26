package com.example.productionmanagement.shipping.presentation;

import com.example.productionmanagement.shipping.domain.納品;
import com.example.productionmanagement.shipping.application.遅れの理由の登録;
import java.util.Objects;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shipping.application.出荷の照会;
import com.example.productionmanagement.shipping.application.納品の登録;
import com.example.productionmanagement.shipping.domain.出荷の状況;
import com.example.productionmanagement.shipping.domain.出荷番号;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 納品実績の画面（S-13）。納品を待つ出荷を一覧し、出荷日と納品日を登録する。 */
@Controller
public class 納品実績画面 {

    private final 出荷の照会 照会;
    private final 納品の登録 登録;
    private final 遅れの理由の登録 理由の登録;

    public 納品実績画面(出荷の照会 照会, 納品の登録 登録, 遅れの理由の登録 理由の登録) {
        this.照会 = 照会;
        this.登録 = 登録;
        this.理由の登録 = 理由の登録;
    }

    @GetMapping("/deliveries")
    ModelAndView 一覧する() {
        製品一覧 製品 = 照会.製品();
        return new ModelAndView("shipping/deliveries").addObject("shipments",
                照会.納品待ち().値().stream().map(状況 -> 出荷の表示.作る(状況, 製品)).toList());
    }

    @GetMapping("/deliveries/{number}")
    ModelAndView 表示する(@PathVariable String number) {
        return 画面を作る(new 出荷番号(number), 納品の入力.既定(照会.今日()));
    }

    @PostMapping("/deliveries/{number}")
    ModelAndView 登録する(@PathVariable String number, 納品の入力 入力, RedirectAttributes 次の画面) {
        出荷番号 番号 = new 出荷番号(number);
        try {
            納品 納品 = 登録.登録する(番号, 入力.実績());
            次の画面.addFlashAttribute("message", "%s の納品実績を登録しました。製品在庫から %d 個を出荷しました。"
                    .formatted(number, 納品.実績().合計()));
        } catch (登録済み 違反) {
            return 断る(画面を作る(番号, 入力.入れ直す()), 違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 断る(画面を作る(番号, 入力.入れ直す()), 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
        return new ModelAndView("redirect:/deliveries/{number}");
    }

    @PostMapping("/deliveries/{number}/delay-reason")
    ModelAndView 理由を登録する(@PathVariable String number, String reason, RedirectAttributes 次の画面) {
        try {
            理由の登録.登録する(new 出荷番号(number), Objects.requireNonNullElse(reason, ""));
            次の画面.addFlashAttribute("message", "遅れた理由を登録しました。");
        } catch (業務ルール違反 違反) {
            次の画面.addFlashAttribute("error", 違反.getMessage());
        }
        return new ModelAndView("redirect:/deliveries/{number}");
    }

    private static ModelAndView 断る(ModelAndView 画面, 業務ルール違反 違反, HttpStatus 応答) {
        画面.addObject("error", 違反.getMessage()).setStatus(応答);
        return 画面;
    }

    private ModelAndView 画面を作る(出荷番号 番号, 納品の入力 入力) {
        出荷の状況 状況 = 照会.一つ(番号).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return new ModelAndView("shipping/delivery")
                .addObject("shipment", 出荷の表示.作る(状況, 照会.製品())).addObject("input", 入力);
    }
}
