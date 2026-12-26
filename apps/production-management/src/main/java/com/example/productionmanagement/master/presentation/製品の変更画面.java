package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.application.製品の変更;
import com.example.productionmanagement.master.application.製品の照会;
import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** マスタ管理の画面（S-15）の、製品の変更と無効化。 */
@Controller
@RequestMapping("/masters/products/{code}")
public class 製品の変更画面 {

    private final 製品の照会 照会;
    private final 製品の変更 変更;

    public 製品の変更画面(製品の照会 照会, 製品の変更 変更) {
        this.照会 = 照会;
        this.変更 = 変更;
    }

    @GetMapping("/edit")
    ModelAndView 表示する(@PathVariable String code) {
        製品 製品 = 探す(code);
        return 画面を作る(製品, 製品の変更の入力.いまの値(製品));
    }

    /** ほかの人が先に変えていたときは、入力ではなく、いまの値を示す。 */
    @PostMapping
    ModelAndView 変更する(@PathVariable String code, 製品の変更の入力 入力, RedirectAttributes 次の画面) {
        製品 製品 = 探す(code);
        try {
            変更.変更する(製品.コード(), 入力.内容(製品.内容().区分()), 入力.version());
        } catch (登録済み 違反) {
            return 断る(表示する(code), 違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 断る(画面を作る(製品, 入力), 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
        return 一覧へ戻る(次の画面, code + " の内容を変えました。");
    }

    @PostMapping("/stop")
    ModelAndView 停止する(@PathVariable String code, RedirectAttributes 次の画面) {
        変更.停止する(探す(code).コード());
        return 一覧へ戻る(次の画面, code + " を無効にしました。");
    }

    @PostMapping("/resume")
    ModelAndView 再開する(@PathVariable String code, RedirectAttributes 次の画面) {
        変更.再開する(探す(code).コード());
        return 一覧へ戻る(次の画面, code + " の利用を再開しました。");
    }

    private 製品 探す(String code) {
        return 照会.製品を探す(new 製品コード(code))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private static ModelAndView 一覧へ戻る(RedirectAttributes 次の画面, String 知らせ) {
        次の画面.addFlashAttribute("message", 知らせ);
        return new ModelAndView("redirect:/masters/products");
    }

    private static ModelAndView 断る(ModelAndView 画面, 業務ルール違反 違反, HttpStatus 応答) {
        画面.addObject("error", 違反.getMessage()).setStatus(応答);
        return 画面;
    }

    private static ModelAndView 画面を作る(製品 製品, 製品の変更の入力 入力) {
        return new ModelAndView("master/product-edit")
                .addObject("product", 製品の表示.作る(製品))
                .addObject("input", 入力);
    }
}
