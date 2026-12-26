package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.planning.application.残数の続行;
import com.example.productionmanagement.planning.application.ロットの分割;
import com.example.productionmanagement.planning.application.ロットの取消;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.対象週;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 生産計画の画面からの、ロットの取消と、一部完了の残りの扱い。 */
@Controller
public class ロットの取消画面 {

    private static final String 知らせ = "message";
    private static final String 誤り = "error";

    private final ロットの取消 取消;
    private final ロットの分割 分割;
    private final 残数の続行 続行;

    public ロットの取消画面(ロットの取消 取消, ロットの分割 分割, 残数の続行 続行) {
        this.取消 = 取消;
        this.分割 = 分割;
        this.続行 = 続行;
    }

    @PostMapping("/production-lots/{number}/cancel")
    String 取り消す(@PathVariable String number, @RequestParam int version, @RequestParam String week,
            RedirectAttributes 次の画面) {
        try {
            取消.取り消す(new ロット番号(number), version);
            次の画面.addFlashAttribute(知らせ, number + " を取り消しました。");
        } catch (業務ルール違反 違反) {
            次の画面.addFlashAttribute(誤り, 違反.getMessage());
        }
        return 戻り先(week);
    }

    @PostMapping("/production-lots/{number}/remainder-cancel")
    String 残りを取り消す(@PathVariable String number, @RequestParam int version, @RequestParam String week,
            RedirectAttributes 次の画面) {
        try {
            取消.残りを取り消す(new ロット番号(number), version);
            次の画面.addFlashAttribute(知らせ, number + " の残りを取り消しました。");
        } catch (業務ルール違反 違反) {
            次の画面.addFlashAttribute(誤り, 違反.getMessage());
        }
        return 戻り先(week);
    }

    @PostMapping("/production-lots/{number}/remainder-split")
    String 残りを分ける(@PathVariable String number, @RequestParam int version, @RequestParam String week,
            RedirectAttributes 次の画面) {
        try {
            ロット番号 分けた先 = 分割.残りを分ける(new ロット番号(number), version);
            次の画面.addFlashAttribute(知らせ,
                    number + " の残りを " + 分けた先.値() + " に分けました。予定を登録してください。");
        } catch (業務ルール違反 違反) {
            次の画面.addFlashAttribute(誤り, 違反.getMessage());
        }
        return 戻り先(week);
    }

    @PostMapping("/production-lots/{number}/remainder-continue")
    String 残りを続行する(@PathVariable String number, @RequestParam int version, @RequestParam String week,
            RedirectAttributes 次の画面) {
        try {
            続行.続行する(new ロット番号(number), version);
            次の画面.addFlashAttribute(知らせ, number + " の残りを続行します。現場で追加の完了を登録できます。");
        } catch (業務ルール違反 違反) {
            次の画面.addFlashAttribute(誤り, 違反.getMessage());
        }
        return 戻り先(week);
    }

    private static String 戻り先(String 週) {
        return "redirect:/production-plans/" + new 対象週(LocalDate.parse(週)).開始日();
    }
}
