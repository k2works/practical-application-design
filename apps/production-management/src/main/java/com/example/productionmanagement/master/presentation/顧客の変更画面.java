package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.application.顧客の変更;
import com.example.productionmanagement.master.application.顧客の照会;
import com.example.productionmanagement.master.domain.納品先;
import com.example.productionmanagement.master.domain.顧客;
import com.example.productionmanagement.master.domain.顧客コード;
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

/** マスタ管理の画面（S-15）の、顧客の発注条件の変更と、納品先の一覧。 */
@Controller
@RequestMapping("/masters/customers/{code}")
public class 顧客の変更画面 {

    private final 顧客の照会 照会;
    private final 顧客の変更 変更;

    public 顧客の変更画面(顧客の照会 照会, 顧客の変更 変更) {
        this.照会 = 照会;
        this.変更 = 変更;
    }

    @GetMapping("/edit")
    ModelAndView 表示する(@PathVariable String code) {
        顧客 顧客 = 探す(照会, code);
        return 画面を作る(顧客, 顧客の入力.いまの値(顧客));
    }

    /** ほかの人が先に変えていたときは、入力ではなく、いまの値を示す。 */
    @PostMapping
    ModelAndView 変更する(@PathVariable String code, 顧客の入力 入力, RedirectAttributes 次の画面) {
        顧客 顧客 = 探す(照会, code);
        try {
            変更.変更する(顧客.コード(), 入力.内容(), 入力.destination(), 入力.version());
        } catch (登録済み 違反) {
            return 断る(表示する(code), 違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 断る(画面を作る(顧客, 入力), 違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
        次の画面.addFlashAttribute("message", code + " の内容を変えました。");
        return new ModelAndView("redirect:/masters/customers");
    }

    static 顧客 探す(顧客の照会 照会, String コード) {
        return 照会.すべての顧客().探す(new 顧客コード(コード))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    static ModelAndView 断る(ModelAndView 画面, 業務ルール違反 違反, HttpStatus 応答) {
        画面.addObject("error", 違反.getMessage()).setStatus(応答);
        return 画面;
    }

    private static ModelAndView 画面を作る(顧客 顧客, 顧客の入力 入力) {
        return new ModelAndView("master/customer-edit")
                .addObject("customer", 顧客の表示の行.作る(顧客))
                .addObject("input", 入力)
                .addObject("destinations", 顧客.納品先().値().stream()
                        .map(納品先 -> 納品先の表示の行.作る(納品先, 顧客.既定の番号())).toList())
                .addAllObjects(顧客画面.選べる発注条件());
    }
}
