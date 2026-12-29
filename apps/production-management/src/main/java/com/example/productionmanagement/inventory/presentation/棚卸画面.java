package com.example.productionmanagement.inventory.presentation;

import java.util.stream.Collectors;
import com.example.productionmanagement.inventory.domain.棚卸明細一覧;
import com.example.productionmanagement.inventory.application.棚卸の実施;
import com.example.productionmanagement.inventory.application.製品在庫の照会;
import com.example.productionmanagement.inventory.domain.棚卸;
import com.example.productionmanagement.inventory.domain.棚卸明細;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 棚卸の画面（S-11）。 */
@Controller
public class 棚卸画面 {

    private final 棚卸の実施 実施;
    private final 製品在庫の照会 照会;

    public 棚卸画面(棚卸の実施 実施, 製品在庫の照会 照会) {
        this.実施 = 実施;
        this.照会 = 照会;
    }

    @GetMapping("/stocktakings")
    ModelAndView 一覧() {
        return new ModelAndView("inventory/stocktakings").addObject("stocktakings", 実施.一覧().値());
    }

    @PostMapping("/stocktakings")
    ModelAndView 始める() {
        try {
            return 開き直す(実施.始める().番号());
        } catch (業務ルール違反 違反) {
            return 断る(一覧(), 違反);
        }
    }

    @GetMapping("/stocktakings/{number}")
    ModelAndView 表示する(@PathVariable String number) {
        棚卸 棚卸 = 実施.照会(number);
        製品一覧 製品 = 照会.製品();
        return new ModelAndView("inventory/stocktaking")
                .addObject("stocktaking", 棚卸)
                .addObject("open", 棚卸.確定前())
                .addObject("rows", 棚卸.明細().値().stream().map(明細 -> 行(明細, 製品)).toList());
    }

    @PostMapping("/stocktakings/{number}")
    ModelAndView 保存する(@PathVariable String number, @RequestParam MultiValueMap<String, String> 値,
            RedirectAttributes 引き継ぎ) {
        try {
            棚卸の入力 入力 = 棚卸の入力.読む(値);
            実施.入力する(number, 入力.版(), 入力.明細());
            引き継ぎ.addFlashAttribute("message", "入力を保存しました。在庫は、確定するまで変わりません");
            return 開き直す(number);
        } catch (業務ルール違反 違反) {
            return 断る(表示する(number), 違反);
        }
    }

    @PostMapping(value = "/stocktakings/{number}", params = "action=confirm")
    ModelAndView 確定する(@PathVariable String number, @RequestParam MultiValueMap<String, String> 値,
            RedirectAttributes 引き継ぎ) {
        try {
            棚卸の入力 入力 = 棚卸の入力.読む(値);
            知らせる(実施.確定する(number, 入力.版(), 入力.明細()), 引き継ぎ);
            return 開き直す(number);
        } catch (業務ルール違反 違反) {
            return 断る(表示する(number), 違反);
        }
    }

    private static void 知らせる(棚卸明細一覧 動いた, RedirectAttributes 引き継ぎ) {
        if (動いた.値().isEmpty()) {
            引き継ぎ.addFlashAttribute("message", "棚卸を確定し、在庫を更新しました");
            return;
        }
        引き継ぎ.addFlashAttribute("error", "棚卸を始めた後に在庫が動いたので、確定していません。"
                + "次の製品は帳簿の数を取り直しました。数え直してください: " + 動いた.値().stream()
                        .map(明細 -> 明細.製品().値()).collect(Collectors.joining("、")));
    }

    private 棚卸の行の表示 行(棚卸明細 明細, 製品一覧 製品) {
        int 引当済 = 実施.引当済数(明細.製品());
        boolean 数えた = 明細.実数() != null;
        return new 棚卸の行の表示(明細.製品().値(), 製品.選ぶ(明細.製品()).内容().名称().値(), 明細.帳簿数(),
                数えた ? 明細.実数().toString() : "", 数えた ? String.valueOf(明細.差異()) : "", 明細.理由(), 引当済,
                数えた && 引当済 > 明細.実数(), 実施.出荷の指示中の数(明細.製品()));
    }

    private static ModelAndView 開き直す(String 番号) {
        return new ModelAndView("redirect:/stocktakings/{number}").addObject("number", 番号);
    }

    private static ModelAndView 断る(ModelAndView 画面, 業務ルール違反 違反) {
        画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        return 画面.addObject("error", 違反.getMessage());
    }
}
