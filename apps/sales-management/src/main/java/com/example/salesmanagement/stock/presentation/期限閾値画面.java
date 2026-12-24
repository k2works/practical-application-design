package com.example.salesmanagement.stock.presentation;

import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.stock.application.期限の閾値の変更;
import java.util.Arrays;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * S-19b 期限の閾値（US-35）。温度帯ごとの「期限間近」とする残日数を見て、変える。変えられるのは経営（専務）と管理者だけ。
 * 変えたら、変更履歴と監査に残る。
 */
@Controller
@RequestMapping("/stock/expiry-thresholds")
public class 期限閾値画面 {

    private static final String 画面 = "stock/expiry-thresholds";

    private final 期限の閾値の変更 変更;

    public 期限閾値画面(期限の閾値の変更 変更) {
        this.変更 = 変更;
    }

    @GetMapping
    public String 開く(Model model) {
        設定を載せる(model);
        return 画面;
    }

    @PostMapping
    public String 変える(@RequestParam("temperature") String 温度帯の入力, @RequestParam("days") String 日数の入力,
            Model model, RedirectAttributes 次の画面) {
        try {
            変更.変更する(温度帯の入力, 日数の入力);
        } catch (業務ルール違反 違反) {
            model.addAttribute("error", 違反.getMessage());
            設定を載せる(model);
            return 画面;
        }
        次の画面.addFlashAttribute("message", "閾値を変更しました");
        return "redirect:/stock/expiry-thresholds";
    }

    private void 設定を載せる(Model model) {
        model.addAttribute("thresholds", 変更.現在の設定());
        model.addAttribute("temperatures", Arrays.asList(温度帯.values()));
    }
}
