package com.example.salesmanagement.proposal.presentation;

import com.example.salesmanagement.proposal.application.顧客の提案履歴の照会;
import com.example.salesmanagement.proposal.domain.反応;
import com.example.salesmanagement.proposal.domain.提案の内容;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.顧客の氏名の照会;
import com.example.salesmanagement.shared.顧客の販売の照会;
import com.example.salesmanagement.shared.顧客番号;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

/** 提案記録の画面に出す選択肢と履歴を、画面の模型へ載せる。 */
@Component
class 提案画面の用意 {

    static final int 商品の欄の数 = 5;
    private static final int 履歴の件数 = 20;

    private final 顧客の提案履歴の照会 履歴;
    private final 提案の商品の選択肢 商品の選択肢;
    private final 顧客の販売の照会 販売照会;
    private final 顧客の氏名の照会 氏名照会;

    提案画面の用意(顧客の提案履歴の照会 履歴, 提案の商品の選択肢 商品の選択肢, 顧客の販売の照会 販売照会,
            顧客の氏名の照会 氏名照会) {
        this.履歴 = 履歴;
        this.商品の選択肢 = 商品の選択肢;
        this.販売照会 = 販売照会;
        this.氏名照会 = 氏名照会;
    }

    void 用意する(Model model, 提案の入力 入力) {
        model.addAttribute("form", 入力);
        model.addAttribute("hasCustomer", 顧客がある(入力.customer()));
        model.addAttribute("rowCount", 商品の欄の数);
        model.addAttribute("cookingMethods", 提案の内容.定型の調理法);
        model.addAttribute("reactions", Arrays.stream(反応.values()).map(Enum::name).toList());
        if (顧客がある(入力.customer())) {
            // 氏名は、この画面に表示するだけ。保存せず、ログや監査の備考にも書かない（IT7 Q11）。
            氏名照会.氏名(new 顧客番号(入力.customer())).ifPresent(氏名 -> model.addAttribute("customerName", 氏名));
            model.addAttribute("products", 商品の選択肢.選択肢());
            model.addAttribute("history", 履歴.照会する(new 顧客番号(入力.customer())).stream()
                    .limit(履歴の件数).map(提案の表示::から).toList());
        }
    }

    /** 販売を引き継いだときは、その顧客の販売の商品を、事前に選んだ状態にする。 */
    List<String> 販売の商品(String customer, String sale) {
        if (!顧客がある(customer) || sale == null || sale.isBlank()) {
            return List.of();
        }
        return 販売照会.販売の商品(sale, new 顧客番号(customer)).コード().stream()
                .map(商品コード::値).limit(商品の欄の数).toList();
    }

    private static boolean 顧客がある(String customer) {
        return customer != null && !customer.isBlank();
    }
}
