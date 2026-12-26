package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.application.工程の照会;
import com.example.productionmanagement.master.application.工程の登録;
import com.example.productionmanagement.master.domain.場所;
import com.example.productionmanagement.master.domain.場所一覧;
import com.example.productionmanagement.master.domain.工程;
import com.example.productionmanagement.master.domain.工程コード;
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

/** マスタ管理の画面（S-15）の、工程の一覧、登録、変更。 */
@Controller
@RequestMapping("/masters/processes")
public class 工程画面 {

    private static final String 一覧へ = "redirect:/masters/processes";

    private final 工程の照会 照会;
    private final 工程の登録 登録;

    public 工程画面(工程の照会 照会, 工程の登録 登録) {
        this.照会 = 照会;
        this.登録 = 登録;
    }

    @GetMapping
    ModelAndView 一覧を表示する() {
        場所一覧 場所 = 照会.工程を行う場所();
        return new ModelAndView("master/processes").addObject("processes",
                照会.すべての工程().値().stream().map(工程 -> 工程の表示の行.作る(工程, 場所)).toList());
    }

    @GetMapping("/new")
    ModelAndView 入力の画面を表示する() {
        return 画面を作る("", 工程の入力.最初の値);
    }

    @PostMapping
    ModelAndView 登録する(工程の入力 入力, RedirectAttributes 次の画面) {
        try {
            工程 工程 = 登録.登録する(入力.内容());
            次の画面.addFlashAttribute("message", 工程.コード().値() + " " + 工程.名称() + " を登録しました。");
            return new ModelAndView(一覧へ);
        } catch (業務ルール違反 違反) {
            return 断る(画面を作る("", 入力), 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
    }

    @GetMapping("/{code}/edit")
    ModelAndView 変更の画面を表示する(@PathVariable String code) {
        return 画面を作る(code, 工程の入力.いまの値(探す(code)));
    }

    /** ほかの人が先に変えていたときは、入力ではなく、いまの値を示す。 */
    @PostMapping("/{code}")
    ModelAndView 変更する(@PathVariable String code, 工程の入力 入力, RedirectAttributes 次の画面) {
        工程 工程 = 探す(code);
        try {
            登録.変更する(工程.コード(), 入力.内容(), 入力.version());
        } catch (登録済み 違反) {
            return 断る(変更の画面を表示する(code), 違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 断る(画面を作る(code, 入力), 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
        次の画面.addFlashAttribute("message", code + " の内容を変えました。");
        return new ModelAndView(一覧へ);
    }

    private 工程 探す(String code) {
        return 照会.すべての工程().探す(new 工程コード(code))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private static ModelAndView 断る(ModelAndView 画面, 業務ルール違反 違反, HttpStatus 応答) {
        画面.addObject("error", 違反.getMessage()).setStatus(応答);
        return 画面;
    }

    /** 新しい工程では、コードを空にする。 */
    private ModelAndView 画面を作る(String code, 工程の入力 入力) {
        return new ModelAndView("master/process-form")
                .addObject("code", code)
                .addObject("input", 入力)
                .addObject("places", 照会.工程を行う場所().値());
    }
}
