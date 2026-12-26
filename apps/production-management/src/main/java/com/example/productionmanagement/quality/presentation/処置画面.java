package com.example.productionmanagement.quality.presentation;

import com.example.productionmanagement.quality.domain.処置の依頼;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.quality.application.処置の登録;
import com.example.productionmanagement.quality.application.検査の照会;
import com.example.productionmanagement.quality.application.検査の選択肢の照会;
import com.example.productionmanagement.quality.domain.不合格の処置;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.確定要求ID;
import java.util.UUID;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 不合格の処置を決める画面。 */
@Controller
public class 処置画面 {

    private final 検査の照会 照会;
    private final 処置の登録 処置の受付;
    private final 検査の選択肢の照会 選択肢の照会;

    public 処置画面(検査の照会 照会, 処置の登録 処置の受付, 検査の選択肢の照会 選択肢の照会) {
        this.照会 = 照会;
        this.処置の受付 = 処置の受付;
        this.選択肢の照会 = 選択肢の照会;
    }

    @GetMapping("/dispositions")
    ModelAndView 一覧する() {
        製品一覧 製品 = 選択肢の照会.選択肢().製品();
        return new ModelAndView("quality/dispositions").addObject("lots", 照会.処置待ちの検査().stream()
                .map(検査 -> new 処置待ちの表示(検査.ロット().値(), 製品.選ぶ(検査.製品()).内容().名称().値(),
                        検査.内容().数().合格(), 検査.内容().数().不合格(), UUID.randomUUID().toString()))
                .toList());
    }

    @PostMapping("/production-lots/{number}/discard")
    String 廃棄する(@PathVariable String number, @RequestParam String request, @RequestParam String reason,
            RedirectAttributes 次の画面) {
        try {
            不合格の処置 処置 = 処置の受付.廃棄する(new ロット番号(number), 依頼(reason, request));
            次の画面.addFlashAttribute("message", number + " の不合格の " + 処置.数量() + " 個を廃棄しました。");
        } catch (業務ルール違反 違反) {
            次の画面.addFlashAttribute("error", 違反.getMessage());
        }
        return "redirect:/dispositions";
    }

    @PostMapping("/production-lots/{number}/rework")
    String 手直しする(@PathVariable String number, @RequestParam String request, @RequestParam String reason,
            RedirectAttributes 次の画面) {
        try {
            不合格の処置 処置 = 処置の受付.手直しする(new ロット番号(number), 依頼(reason, request));
            次の画面.addFlashAttribute("message",
                    number + " の不合格の " + 処置.数量() + " 個を手直しに戻しました。現場の生産指示に出ます。");
        } catch (業務ルール違反 違反) {
            次の画面.addFlashAttribute("error", 違反.getMessage());
        }
        return "redirect:/dispositions";
    }

    private static 処置の依頼 依頼(String 理由, String 要求) {
        return new 処置の依頼(理由, new 確定要求ID(UUID.fromString(要求)));
    }
}
