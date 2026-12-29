package com.example.productionmanagement.material.presentation;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.工程一覧;
import com.example.productionmanagement.master.domain.標準工程;
import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.material.application.資材の照会;
import com.example.productionmanagement.material.application.資材構成の変更;
import com.example.productionmanagement.material.application.資材構成の照会;
import com.example.productionmanagement.material.domain.資材コード;
import com.example.productionmanagement.material.domain.資材一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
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

/** 製品の資材の構成の画面。 */
@Controller
@RequestMapping("/materials/structures")
public class 資材構成画面 {

    private final 資材の照会 資材の照会;
    private final 資材構成の照会 照会;
    private final 資材構成の変更 変更;

    public 資材構成画面(資材の照会 資材の照会, 資材構成の照会 照会, 資材構成の変更 変更) {
        this.資材の照会 = 資材の照会;
        this.照会 = 照会;
        this.変更 = 変更;
    }

    /** 製品を選ぶまでは、製品の選択だけを出す。 */
    @GetMapping
    ModelAndView 表示する(@RequestParam(defaultValue = "") String product) {
        if (product.isEmpty()) {
            return 選択の画面();
        }
        return 画面を作る(製品を探す(product), 構成の入力.空);
    }

    @PostMapping("/{code}")
    ModelAndView 足す(@PathVariable String code, 構成の入力 入力, RedirectAttributes 次の画面) {
        製品 製品 = 製品を探す(code);
        try {
            変更.足す(製品.コード(), 入力.行());
            return 開き直す(code, 次の画面, "資材を足しました。");
        } catch (業務ルール違反 違反) {
            ModelAndView 画面 = 画面を作る(製品, 入力).addObject("error", 違反.getMessage());
            画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
            return 画面;
        }
    }

    @PostMapping("/{code}/remove")
    ModelAndView 外す(@PathVariable String code, 構成の入力 入力, RedirectAttributes 次の画面) {
        変更.外す(製品を探す(code).コード(), new 工程コード(入力.process()), new 資材コード(入力.material()));
        return 開き直す(code, 次の画面, "資材を外しました。");
    }

    private static ModelAndView 開き直す(String code, RedirectAttributes 次の画面, String 知らせ) {
        次の画面.addFlashAttribute("message", 知らせ).addAttribute("product", code);
        return new ModelAndView("redirect:/materials/structures");
    }

    private 製品 製品を探す(String code) {
        return 照会.すべての製品().探す(new 製品コード(code))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private ModelAndView 選択の画面() {
        製品一覧 製品 = 照会.すべての製品();
        return new ModelAndView("material/structures").addObject("products", 製品.値());
    }

    private ModelAndView 画面を作る(製品 製品, 構成の入力 入力) {
        資材一覧 資材 = 資材の照会.すべての資材();
        工程一覧 工程 = 照会.すべての工程();
        標準工程 標準 = 照会.標準工程(製品.コード());
        List<構成の表示の行> 行 = 照会.構成(製品.コード()).行一覧().値().stream()
                .map(一つ -> 構成の表示の行.作る(一つ, 資材, 工程, 標準)).toList();
        return 選択の画面()
                .addObject("product", 製品)
                .addObject("input", 入力)
                .addObject("lines", 行)
                .addObject("processes", 標準.値().stream().map(工程::選ぶ).toList())
                .addObject("materials", 資材.値().stream().map(資材の表示の行::作る).toList());
    }
}
