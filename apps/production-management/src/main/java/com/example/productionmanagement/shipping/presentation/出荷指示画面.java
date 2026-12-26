package com.example.productionmanagement.shipping.presentation;

import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shipping.application.出荷の指示;
import com.example.productionmanagement.shipping.application.出荷待ちの照会;
import com.example.productionmanagement.shipping.domain.出荷;
import com.example.productionmanagement.shipping.domain.出荷待ち;
import com.example.productionmanagement.shipping.domain.納期遅れ;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 出荷指示の画面（S-12）。引当済の受注明細を一覧し、出荷日を決めて指示する。 */
@Controller
public class 出荷指示画面 {

    private final 出荷待ちの照会 照会;
    private final 出荷の指示 指示;

    public 出荷指示画面(出荷待ちの照会 照会, 出荷の指示 指示) {
        this.照会 = 照会;
        this.指示 = 指示;
    }

    @GetMapping("/shipping-instructions")
    ModelAndView 一覧する() {
        製品一覧 製品 = 照会.製品();
        return new ModelAndView("shipping/shipping-instructions").addObject("lines",
                照会.一覧().値().stream().map(待ち -> 出荷待ちの表示.作る(待ち, 製品)).toList());
    }

    @GetMapping("/shipping-instructions/{order}/{line}")
    ModelAndView 表示する(@PathVariable String order, @PathVariable int line) {
        return 照会.一つ(番号にする(order, line))
                .map(待ち -> 画面を作る(待ち, 指示の入力.既定(待ち.出荷日の既定(照会.今日()))))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping("/shipping-instructions/{order}/{line}")
    ModelAndView 指示する(@PathVariable String order, @PathVariable int line, 指示の入力 入力, RedirectAttributes 次の画面) {
        受注明細番号 番号 = 番号にする(order, line);
        try {
            出荷 出荷 = 指示.指示する(番号, 入力.内容());
            次の画面.addFlashAttribute("message", "%s の %d 行目の出荷を指示しました。出荷番号は %s、出荷日は %s です。"
                    .formatted(order, line, 出荷.番号().値(), 出荷.出荷予定日()));
        } catch (納期遅れ 警告) {
            return 断る(番号, 入力, 警告).addObject("late", true);
        } catch (登録済み 違反) {
            ModelAndView 画面 = 断る(番号, 入力, 違反);
            画面.setStatus(HttpStatus.CONFLICT);
            return 画面;
        } catch (業務ルール違反 違反) {
            return 断る(番号, 入力, 違反);
        }
        return new ModelAndView("redirect:/shipping-instructions");
    }

    /** 指示できなくなった受注明細のときは、一覧に戻して理由を示す。 */
    private ModelAndView 断る(受注明細番号 番号, 指示の入力 入力, 業務ルール違反 違反) {
        ModelAndView 画面 = 照会.一つ(番号).map(待ち -> 画面を作る(待ち, 入力.入れ直す())).orElseGet(this::一覧する);
        画面.addObject("error", 違反.getMessage()).setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        return 画面;
    }

    private ModelAndView 画面を作る(出荷待ち 待ち, 指示の入力 入力) {
        return new ModelAndView("shipping/shipping-instruction")
                .addObject("line", 出荷待ちの表示.作る(待ち, 照会.製品())).addObject("input", 入力);
    }

    private static 受注明細番号 番号にする(String 受注, int 行) {
        return new 受注明細番号(new 受注番号(受注), 行);
    }
}
