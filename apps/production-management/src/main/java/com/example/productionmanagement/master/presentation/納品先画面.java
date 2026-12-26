package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.application.顧客の変更;
import com.example.productionmanagement.master.application.顧客の照会;
import com.example.productionmanagement.master.domain.納品先;
import com.example.productionmanagement.master.domain.顧客;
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

/** マスタ管理の画面（S-15）の、納品先の登録と変更。 */
@Controller
@RequestMapping("/masters/customers/{code}/destinations")
public class 納品先画面 {

    private final 顧客の照会 照会;
    private final 顧客の変更 変更;

    public 納品先画面(顧客の照会 照会, 顧客の変更 変更) {
        this.照会 = 照会;
        this.変更 = 変更;
    }

    @GetMapping("/new")
    ModelAndView 登録の画面を表示する(@PathVariable String code) {
        顧客 顧客 = 顧客の変更画面.探す(照会, code);
        return 画面を作る(顧客, "", 納品先の入力.空(顧客.版()));
    }

    @PostMapping
    ModelAndView 登録する(@PathVariable String code, 納品先の入力 入力, RedirectAttributes 次の画面) {
        顧客 顧客 = 顧客の変更画面.探す(照会, code);
        try {
            変更.納品先を足す(顧客.コード(), 入力.内容(), 入力.version());
        } catch (登録済み 違反) {
            return 顧客の変更画面.断る(登録の画面を表示する(code), 違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 顧客の変更画面.断る(画面を作る(顧客, "", 入力), 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
        return 顧客へ戻る(code, 次の画面, "納品先を登録しました。");
    }

    @GetMapping("/{number}/edit")
    ModelAndView 変更の画面を表示する(@PathVariable String code, @PathVariable int number) {
        顧客 顧客 = 顧客の変更画面.探す(照会, code);
        return 画面を作る(顧客, String.valueOf(number), 納品先の入力.いまの値(探す(顧客, number), 顧客.版()));
    }

    @PostMapping("/{number}")
    ModelAndView 変更する(@PathVariable String code, @PathVariable int number, 納品先の入力 入力,
            RedirectAttributes 次の画面) {
        顧客 顧客 = 顧客の変更画面.探す(照会, code);
        int 番号 = 探す(顧客, number).番号();
        try {
            変更.納品先を変える(顧客.コード(), new 納品先(番号, 入力.内容()), 入力.version());
        } catch (登録済み 違反) {
            return 顧客の変更画面.断る(変更の画面を表示する(code, number), 違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 顧客の変更画面.断る(画面を作る(顧客, String.valueOf(number), 入力), 違反,
                    HttpStatus.UNPROCESSABLE_CONTENT);
        }
        return 顧客へ戻る(code, 次の画面, "納品先の内容を変えました。");
    }

    private static 納品先 探す(顧客 顧客, int 番号) {
        return 顧客.納品先().探す(番号).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private static ModelAndView 顧客へ戻る(String code, RedirectAttributes 次の画面, String 知らせ) {
        次の画面.addFlashAttribute("message", 知らせ).addAttribute("code", code);
        return new ModelAndView("redirect:/masters/customers/{code}/edit");
    }

    /** 新しい納品先では、番号を空にする。 */
    private static ModelAndView 画面を作る(顧客 顧客, String 番号, 納品先の入力 入力) {
        return new ModelAndView("master/destination-form")
                .addObject("customer", 顧客の表示の行.作る(顧客))
                .addObject("number", 番号)
                .addObject("destination", 入力);
    }
}
