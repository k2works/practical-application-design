package com.example.accounting.journal.presentation;

import com.example.accounting.journal.domain.仕訳貸借明細;
import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.金額;
import java.util.List;

/**
 * 期首残高の行の表示。
 * 金額は、登録済みの残高。なければ空。
 */
public record 期首残高の行の表示(
        String code, String name, boolean partnerRequired, String debit, String credit,
        List<期首残高の内訳の表示> details) {

    public 期首残高の行の表示 {
        details = List.copyOf(details);
    }

    static 期首残高の行の表示 科目から作る(勘定科目 科目, List<仕訳貸借明細> 明細) {
        List<仕訳貸借明細> 自分の明細 = 明細.stream().filter(一件 -> 一件.科目().equals(科目.コード())).toList();
        return new 期首残高の行の表示(
                科目.コード().値(), 科目.名称().値(), 科目.取引先必須(),
                合計(自分の明細, 貸借区分.借方), 合計(自分の明細, 貸借区分.貸方),
                自分の明細.stream()
                        .flatMap(一件 -> 一件.内訳().取引先().stream()
                                .map(コード -> new 期首残高の内訳の表示(コード.値(), 文字(一件.金額().値()))))
                        .toList());
    }

    private static String 合計(List<仕訳貸借明細> 明細, 貸借区分 側) {
        金額 合計 = 金額.合計(明細.stream().filter(一件 -> 一件.側() == 側).map(一件 -> 一件.金額().値()));
        return 合計.ゼロである() ? "" : 文字(合計);
    }

    private static String 文字(金額 額) {
        return 額.値().toPlainString();
    }
}
