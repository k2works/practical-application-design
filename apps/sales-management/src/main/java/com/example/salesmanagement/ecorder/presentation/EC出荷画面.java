package com.example.salesmanagement.ecorder.presentation;

import com.example.salesmanagement.ecorder.application.EC出荷の照会;
import com.example.salesmanagement.ecorder.application.EC注文の一括引当;
import com.example.salesmanagement.ecorder.application.EC注文の引当;
import com.example.salesmanagement.ecorder.application.人が対応する注文の対応;
import com.example.salesmanagement.ecorder.application.人が対応する注文の照会;
import com.example.salesmanagement.ecorder.application.取り消された出荷指示の照会;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * S-25 EC 出荷（US-38）。顧客を結んだ注文を選んで一括で引き当て、引当済の注文に出荷を指示する。
 * 成功も誤りも PRG で、結果の文はフラッシュ属性で次の表示に渡す。
 */
@Controller
@RequestMapping("/ec-shipments")
public class EC出荷画面 {

    private static final String 戻り先 = "redirect:/ec-shipments";

    private final EC出荷の照会 照会;
    private final EC注文の一括引当 一括引当;
    private final EC注文の引当 引当;
    private final 人が対応する注文の照会 人が対応;
    private final 人が対応する注文の対応 対応;
    private final 取り消された出荷指示の照会 取り消された指示;

    public EC出荷画面(EC出荷の照会 照会, EC注文の一括引当 一括引当, EC注文の引当 引当, 人が対応する注文の照会 人が対応,
            人が対応する注文の対応 対応, 取り消された出荷指示の照会 取り消された指示) {
        this.取り消された指示 = 取り消された指示;
        this.照会 = 照会;
        this.一括引当 = 一括引当;
        this.引当 = 引当;
        this.人が対応 = 人が対応;
        this.対応 = 対応;
    }

    @GetMapping
    public String 開く(Model model) {
        model.addAttribute("lists", 照会.一覧());
        model.addAttribute("manual", 人が対応.一覧());
        model.addAttribute("cancelled", 取り消された指示.一覧());
        return "ecorder/ec-shipments";
    }

    @PostMapping("/allocate")
    public String 引き当てる(@RequestParam(name = "orders", required = false) List<String> 選んだ番号,
            RedirectAttributes 次の表示) {
        選んだ注文を引き当てる(選んだ番号, 次の表示);
        return 戻り先;
    }

    private void 選んだ注文を引き当てる(List<String> 選んだ番号, RedirectAttributes 次の表示) {
        if (選んだ番号 == null || 選んだ番号.isEmpty()) {
            次の表示.addFlashAttribute("error", "引き当てる注文を選んでください");
            return;
        }
        List<EC注文番号> 番号 = 選んだ番号.stream().map(EC注文番号::new).toList();
        次の表示.addFlashAttribute("results", 一括引当.引き当てる(番号).結果()
                .map(結果 -> 結果.番号().値() + "：" + 結果.結果()).toList());
    }

    @PostMapping("/{number}/instruct")
    public String 出荷を指示する(@PathVariable("number") String 番号, RedirectAttributes 次の表示) {
        try {
            引当.出荷を指示する(new EC注文番号(番号));
            次の表示.addFlashAttribute("message", "出荷を指示しました（" + 番号 + "）");
        } catch (業務ルール違反 違反) {
            次の表示.addFlashAttribute("error", 違反.getMessage());
        }
        return 戻り先;
    }

    @PostMapping("/{number}/handled")
    public String 対応済みにする(@PathVariable("number") String 番号, RedirectAttributes 次の表示) {
        try {
            対応.対応済みにする(new EC注文番号(番号));
            次の表示.addFlashAttribute("message", "対応済みにしました（" + 番号 + "）");
        } catch (業務ルール違反 違反) {
            次の表示.addFlashAttribute("error", 違反.getMessage());
        }
        return 戻り先;
    }
}
