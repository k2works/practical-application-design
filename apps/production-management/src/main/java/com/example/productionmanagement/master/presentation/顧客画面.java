package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.application.顧客の照会;
import com.example.productionmanagement.master.application.顧客の登録;
import com.example.productionmanagement.master.domain.発注方式;
import com.example.productionmanagement.master.domain.納品先;
import com.example.productionmanagement.master.domain.納期条件区分;
import com.example.productionmanagement.master.domain.顧客;
import com.example.productionmanagement.master.domain.顧客区分;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** マスタ管理の画面（S-15）の、顧客の一覧と登録。 */
@Controller
@RequestMapping("/masters/customers")
public class 顧客画面 {

    private final 顧客の照会 照会;
    private final 顧客の登録 登録;

    public 顧客画面(顧客の照会 照会, 顧客の登録 登録) {
        this.照会 = 照会;
        this.登録 = 登録;
    }

    @GetMapping
    ModelAndView 一覧を表示する() {
        return new ModelAndView("master/customers").addObject("customers",
                照会.すべての顧客().値().stream().map(顧客の表示の行::作る).toList());
    }

    @GetMapping("/new")
    ModelAndView 入力の画面を表示する() {
        return 入力の画面(顧客の入力.最初の値, 納品先の入力.空(0));
    }

    @PostMapping
    ModelAndView 登録する(顧客の入力 入力, 納品先の入力 納品先, RedirectAttributes 次の画面) {
        try {
            顧客 顧客 = 登録.登録する(入力.内容(), 納品先.内容());
            次の画面.addFlashAttribute("message", 顧客.コード().値() + " " + 顧客.名称() + " を登録しました。");
            return new ModelAndView("redirect:/masters/customers");
        } catch (業務ルール違反 違反) {
            ModelAndView 画面 = 入力の画面(入力, 納品先).addObject("error", 違反.getMessage());
            画面.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
            return 画面;
        }
    }

    private static ModelAndView 入力の画面(顧客の入力 入力, 納品先の入力 納品先) {
        return new ModelAndView("master/customer-new")
                .addObject("input", 入力)
                .addObject("destination", 納品先)
                .addAllObjects(選べる発注条件());
    }

    static Map<String, Object> 選べる発注条件() {
        return Map.of("categories", 顧客区分.values(), "orderMethods", 発注方式.values(),
                "deliveryTerms", 納期条件区分.values());
    }
}
