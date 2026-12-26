package com.example.productionmanagement.shipping.presentation;

import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shipping.application.出荷の取消;
import com.example.productionmanagement.shipping.application.出荷の指示;
import com.example.productionmanagement.shipping.application.出荷の照会;
import com.example.productionmanagement.shipping.application.出荷待ちの照会;
import com.example.productionmanagement.shipping.domain.出荷;
import com.example.productionmanagement.shipping.domain.出荷待ち;
import com.example.productionmanagement.shipping.domain.出荷待ち一覧;
import com.example.productionmanagement.shipping.domain.出荷番号;
import com.example.productionmanagement.shipping.domain.納期遅れ;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 出荷指示の画面（S-12、UC-12）。 */
@Controller
public class 出荷指示画面 {

    private static final String 誤り = "error";

    private final 出荷待ちの照会 照会;
    private final 出荷の照会 出荷照会;
    private final 出荷の指示 指示;
    private final 出荷の取消 取消;

    public 出荷指示画面(出荷待ちの照会 照会, 出荷の照会 出荷照会, 出荷の指示 指示, 出荷の取消 取消) {
        this.照会 = 照会;
        this.出荷照会 = 出荷照会;
        this.指示 = 指示;
        this.取消 = 取消;
    }

    @GetMapping("/shipping-instructions")
    ModelAndView 一覧する(出荷の絞り込み 絞り込み) {
        try {
            return 一覧の画面(絞り込み, 照会.一覧().絞る(絞り込み.納期の始め(), 絞り込み.納期の終わり(), 絞り込み.顧客()));
        } catch (業務ルール違反 違反) {
            ModelAndView 画面 = 一覧の画面(絞り込み, 照会.一覧()).addObject(誤り, 違反.getMessage());
            画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
            return 画面;
        }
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
            指示を出す(番号, 入力, 次の画面);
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

    @PostMapping("/shipments/{number}/cancel")
    ModelAndView 取り消す(@PathVariable String number, RedirectAttributes 次の画面) {
        try {
            取消.取り消す(new 出荷番号(number));
            次の画面.addFlashAttribute("message", number + " の出荷指示を取り消しました。");
        } catch (業務ルール違反 違反) {
            次の画面.addFlashAttribute(誤り, 違反.getMessage());
        }
        return new ModelAndView("redirect:/shipping-instructions");
    }

    private void 指示を出す(受注明細番号 番号, 指示の入力 入力, RedirectAttributes 次の画面) {
        List<受注明細番号> 対象 = Stream.concat(Stream.of(番号), 入力.一緒の明細().stream()).distinct().toList();
        出荷 出荷 = 指示.指示する(対象, 入力.内容());
        次の画面.addFlashAttribute("message", "%sの出荷を指示しました。出荷番号は %s、出荷日は %s です。"
                .formatted(出荷.受注明細().表記(), 出荷.番号().値(), 出荷.出荷予定日()));
    }

    private ModelAndView 一覧の画面(出荷の絞り込み 絞り込み, 出荷待ち一覧 待ち) {
        製品一覧 製品 = 照会.製品();
        return new ModelAndView("shipping/shipping-instructions")
                .addObject("filter", 絞り込み)
                .addObject("customers", 照会.顧客().値())
                .addObject("lines", 表にする(待ち, 製品))
                .addObject("risks", 表にする(照会.納期が近い未引当(), 製品))
                .addObject("shipments", 出荷照会.納品待ち().値().stream()
                        .map(状況 -> 出荷の表示.作る(状況, 製品)).toList());
    }

    private static List<出荷待ちの表示> 表にする(出荷待ち一覧 待ち, 製品一覧 製品) {
        return 待ち.値().stream().map(一つ -> 出荷待ちの表示.作る(一つ, 製品)).toList();
    }

    private ModelAndView 断る(受注明細番号 番号, 指示の入力 入力, 業務ルール違反 違反) {
        ModelAndView 画面 = 照会.一つ(番号).map(待ち -> 画面を作る(待ち, 入力.入れ直す()))
                .orElseGet(() -> 一覧の画面(new 出荷の絞り込み(null, null, null), 照会.一覧()));
        画面.addObject(誤り, 違反.getMessage()).setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        return 画面;
    }

    private ModelAndView 画面を作る(出荷待ち 待ち, 指示の入力 入力) {
        製品一覧 製品 = 照会.製品();
        return new ModelAndView("shipping/shipping-instruction")
                .addObject("line", 出荷待ちの表示.作る(待ち, 製品))
                .addObject("others", 表にする(照会.一覧().同じ納品先のほかの明細(待ち), 製品))
                .addObject("input", 入力);
    }

    private static 受注明細番号 番号にする(String 受注, int 行) {
        return new 受注明細番号(new 受注番号(受注), 行);
    }
}
