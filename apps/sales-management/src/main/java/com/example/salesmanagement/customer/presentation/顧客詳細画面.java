package com.example.salesmanagement.customer.presentation;

import com.example.salesmanagement.customer.application.ギフト送付先の照会;
import com.example.salesmanagement.customer.application.顧客の詳細;
import com.example.salesmanagement.customer.application.顧客の詳細の照会;
import com.example.salesmanagement.shared.顧客番号;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

/** S-04 顧客の詳細。基本情報と、直近 10 件の購買履歴（US-09）。 */
@Controller
@RequestMapping("/customers")
public class 顧客詳細画面 {

    private static final String 無し = "-";

    private final 顧客の詳細の照会 照会;
    private final ギフト送付先の照会 送付先;

    public 顧客詳細画面(顧客の詳細の照会 照会, ギフト送付先の照会 送付先) {
        this.照会 = 照会;
        this.送付先 = 送付先;
    }

    @GetMapping("/{number}")
    public String 開く(@PathVariable String number, Model model) {
        顧客の詳細 詳細 = 照会.開く(new 顧客番号(number))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "顧客が見つかりません"));
        model.addAttribute("customerNumber", number);
        model.addAttribute("name", 詳細.顧客().顧客名().値());
        model.addAttribute("memberNumber", 会員番号(詳細));
        model.addAttribute("phone", 電話番号(詳細));
        model.addAttribute("history", 詳細.購買履歴());
        model.addAttribute("guidance", 詳細.顧客().案内().name());
        model.addAttribute("giftCount", 送付先.有効な件数(new 顧客番号(number)));
        model.addAttribute("first", 詳細.初回());
        model.addAttribute("proposals", 詳細.提案());
        return "customer/show";
    }

    private static String 会員番号(顧客の詳細 詳細) {
        return 詳細.顧客().識別().会員番号() == null ? 無し : 詳細.顧客().識別().会員番号().値();
    }

    private static String 電話番号(顧客の詳細 詳細) {
        return 詳細.顧客().識別().電話番号() == null ? 無し : 詳細.顧客().識別().電話番号().伏せた表示();
    }
}
