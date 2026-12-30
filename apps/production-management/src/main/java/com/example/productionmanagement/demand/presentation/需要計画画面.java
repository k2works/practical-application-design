package com.example.productionmanagement.demand.presentation;

import com.example.productionmanagement.demand.application.需要計画の作成;
import com.example.productionmanagement.demand.domain.確定の依頼;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import java.time.LocalDate;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 需要計画の画面（US-40、41）。 */
@Controller
@RequestMapping("/demand/plans")
public class 需要計画画面 {

    private static final Pattern 数の形 = Pattern.compile("\\d{1,7}");
    private static final Pattern 月の形 = Pattern.compile("\\d{4}-(0[1-9]|1[0-2])-01");

    private final 需要計画の作成 作成;

    public 需要計画画面(需要計画の作成 作成) {
        this.作成 = 作成;
    }

    @GetMapping
    ModelAndView 表示する() {
        製品一覧 製品 = 作成.製品();
        return new ModelAndView("demand/plans")
                .addObject("demands", 作成.需要().値().stream()
                        .map(需要 -> 需要の表示の行.作る(需要, 製品.選ぶ(需要.製品()).内容().名称().値()))
                        .toList())
                .addObject("overs", 作成.発注超過().値());
    }

    @PostMapping("/{product}/{month}")
    ModelAndView 確定する(@PathVariable String product, @PathVariable String month, 確定の入力 入力,
            RedirectAttributes 次の画面) {
        try {
            作成.確定する(new 確定の依頼(new 製品コード(product), 月を読む(month), 数を読む(入力.quantity()), 入力.version(),
                    入力.forecast()));
        } catch (登録済み 違反) {
            return 断る(違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 断る(違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
        次の画面.addFlashAttribute("message", month.substring(0, 7) + " の需要計画を確定しました。");
        return new ModelAndView("redirect:/demand/plans");
    }

    private static LocalDate 月を読む(String 文) {
        if (!月の形.matcher(文).matches()) {
            throw new 業務ルール違反("需要を選び直してください");
        }
        return LocalDate.parse(文);
    }

    private static int 数を読む(String 文) {
        if (!数の形.matcher(文.strip()).matches()) {
            throw new 業務ルール違反("数量は、0〜9,999,999 の整数で入力してください");
        }
        return Integer.parseInt(文.strip());
    }

    private ModelAndView 断る(業務ルール違反 違反, HttpStatus 状態) {
        ModelAndView 画面 = 表示する().addObject("error", 違反.getMessage());
        画面.setStatus(状態);
        return 画面;
    }
}
