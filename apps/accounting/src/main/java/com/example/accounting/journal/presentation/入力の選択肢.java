package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.仕訳に使う科目の照会;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

/**
 * 入力の選択肢。
 * 仕訳の明細を入力する画面で選べる、科目、取引先、製品、税区分。
 */
@Component
public class 入力の選択肢 {

    private final 仕訳に使う科目の照会 照会;

    入力の選択肢(仕訳に使う科目の照会 照会) {
        this.照会 = 照会;
    }

    void 載せる(Model model) {
        model.addAttribute("accounts", 照会.選べる科目().値().stream().map(科目の選択肢::科目から作る).toList());
        model.addAttribute("partners", 照会.選べる取引先().値().stream().map(選択肢::取引先から作る).toList());
        model.addAttribute("products", 照会.選べる製品().値().stream().map(製品の選択肢::製品から作る).toList());
        model.addAttribute("taxCategories", 照会.選べる税区分().値().stream().map(選択肢::税区分から作る).toList());
    }
}
