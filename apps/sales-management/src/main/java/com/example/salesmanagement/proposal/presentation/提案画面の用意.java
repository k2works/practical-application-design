package com.example.salesmanagement.proposal.presentation;

import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.proposal.application.顧客の提案履歴の照会;
import com.example.salesmanagement.proposal.domain.反応;
import com.example.salesmanagement.proposal.domain.提案の内容;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.顧客の販売の照会;
import com.example.salesmanagement.shared.顧客番号;
import java.time.Clock;
import java.time.LocalDate;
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
    private final 商品リポジトリ 商品一覧;
    private final 顧客の販売の照会 販売照会;
    private final Clock 時計;

    提案画面の用意(顧客の提案履歴の照会 履歴, 商品リポジトリ 商品一覧, 顧客の販売の照会 販売照会, Clock 時計) {
        this.履歴 = 履歴;
        this.商品一覧 = 商品一覧;
        this.販売照会 = 販売照会;
        this.時計 = 時計;
    }

    void 用意する(Model model, 提案の入力 入力) {
        model.addAttribute("form", 入力);
        model.addAttribute("hasCustomer", 顧客がある(入力.customer()));
        model.addAttribute("rowCount", 商品の欄の数);
        model.addAttribute("cookingMethods", 提案の内容.定型の調理法);
        model.addAttribute("reactions", Arrays.stream(反応.values()).map(Enum::name).toList());
        if (顧客がある(入力.customer())) {
            model.addAttribute("products", 選択肢());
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

    private List<商品の選択肢> 選択肢() {
        LocalDate 今日 = LocalDate.now(時計);
        return 商品一覧.店頭で販売できる商品を探す("", 今日).店頭の商品(今日)
                .map(商品 -> new 商品の選択肢(商品.商品コード().値(), 商品.名称()))
                .toList();
    }

    /** 商品の選択肢。値は商品コード。 */
    record 商品の選択肢(String code, String label) {
    }
}
