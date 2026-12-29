package com.example.productionmanagement.material.presentation;

import com.example.productionmanagement.material.application.資材の棚卸;
import com.example.productionmanagement.material.application.資材の照会;
import com.example.productionmanagement.material.domain.在庫一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shared.確定要求ID;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 資材の在庫と棚卸の画面（US-45）。 */
@Controller
@RequestMapping("/materials/stocks")
public class 資材在庫画面 {

    private final 資材の照会 資材の照会;
    private final 資材の棚卸 棚卸;

    public 資材在庫画面(資材の照会 資材の照会, 資材の棚卸 棚卸) {
        this.資材の照会 = 資材の照会;
        this.棚卸 = 棚卸;
    }

    @GetMapping
    ModelAndView 表示する() {
        在庫一覧 在庫 = 棚卸.在庫();
        return new ModelAndView("material/stocks").addObject("stocks", 資材の照会.すべての資材().値().stream()
                .map(資材 -> 資材在庫の表示の行.作る(資材, 在庫.数(資材.コード()), UUID.randomUUID().toString()))
                .toList());
    }

    @PostMapping("/{code}")
    ModelAndView 確定する(@PathVariable String code, 数え直しの入力 入力, RedirectAttributes 次の画面) {
        try {
            boolean 直した = 棚卸.確定する(入力.数え直し(code), 確定要求ID.読む(入力.requestId()));
            次の画面.addFlashAttribute("message", 直した ? code + " の在庫を直しました。" : code + " は差がありません。");
            return new ModelAndView("redirect:/materials/stocks");
        } catch (登録済み 違反) {
            return 断る(違反, HttpStatus.CONFLICT);
        } catch (業務ルール違反 違反) {
            return 断る(違反, HttpStatus.UNPROCESSABLE_CONTENT);
        }
    }

    private ModelAndView 断る(業務ルール違反 違反, HttpStatus 状態) {
        ModelAndView 画面 = 表示する().addObject("error", 違反.getMessage());
        画面.setStatus(状態);
        return 画面;
    }
}
