package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.application.工程の照会;
import com.example.productionmanagement.master.application.設備の変更;
import com.example.productionmanagement.master.application.設備の照会;
import com.example.productionmanagement.master.domain.設備;
import com.example.productionmanagement.master.domain.設備コード;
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

/** マスタ管理の画面（S-15）の、設備の変更と無効化。 */
@Controller
@RequestMapping("/masters/machines/{code}")
public class 設備の変更画面 {

    private final 設備の照会 照会;
    private final 工程の照会 工程の照会;
    private final 設備の変更 変更;

    public 設備の変更画面(設備の照会 照会, 工程の照会 工程の照会, 設備の変更 変更) {
        this.照会 = 照会;
        this.工程の照会 = 工程の照会;
        this.変更 = 変更;
    }

    @GetMapping("/edit")
    ModelAndView 表示する(@PathVariable String code) {
        設備 設備 = 探す(code);
        return 画面を作る(設備, 設備の入力.いまの値(設備));
    }

    /** ほかの人が先に変えていたときは、入力ではなく、いまの値を示す。 */
    @PostMapping
    ModelAndView 変更する(@PathVariable("code") String コード, 設備の入力 入力, RedirectAttributes 次の画面) {
        設備 設備 = 探す(コード);
        try {
            変更.変更する(設備.コード(), 入力.内容(設備.内容().工程()), 入力.version());
        } catch (登録済み 違反) {
            return 断る(表示する(コード), 違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 断る(画面を作る(設備, 入力), 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
        return 一覧へ戻る(次の画面, コード + " の内容を変えました。");
    }

    @PostMapping("/stop")
    ModelAndView 停止する(@PathVariable String code, RedirectAttributes 次の画面) {
        変更.停止する(探す(code).コード());
        return 一覧へ戻る(次の画面, code + " を無効にしました。新しいロットの工程では選べません。");
    }

    @PostMapping("/resume")
    ModelAndView 再開する(@PathVariable String code, RedirectAttributes 次の画面) {
        変更.再開する(探す(code).コード());
        return 一覧へ戻る(次の画面, code + " の利用を再開しました。");
    }

    private 設備 探す(String コード) {
        return 照会.すべての設備().探す(new 設備コード(コード))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private static ModelAndView 一覧へ戻る(RedirectAttributes 次の画面, String 知らせ) {
        次の画面.addFlashAttribute("message", 知らせ);
        return new ModelAndView("redirect:/masters/machines");
    }

    private static ModelAndView 断る(ModelAndView 画面, 業務ルール違反 違反, HttpStatus 応答) {
        画面.addObject("error", 違反.getMessage()).setStatus(応答);
        return 画面;
    }

    private ModelAndView 画面を作る(設備 設備, 設備の入力 入力) {
        return new ModelAndView("master/machine-edit")
                .addObject("machine", 設備の表示の行.作る(設備, 工程の照会.すべての工程()))
                .addObject("input", 入力);
    }
}
