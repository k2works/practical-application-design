package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.期首残高の照会;
import com.example.accounting.journal.application.期首残高の画面の内容;
import com.example.accounting.journal.domain.仕訳明細;
import com.example.accounting.journal.domain.仕訳貸借明細;
import com.example.accounting.period.domain.会計期間;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import java.security.Principal;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 期首残高の画面（S-13）。
 */
@Controller
public class 期首残高画面 {

    private final 期首残高の照会 照会;

    期首残高画面(期首残高の照会 照会) {
        this.照会 = 照会;
    }

    @必要な操作(操作.仕訳の記帳)
    @GetMapping("/opening-balance")
    String 表示する(Principal principal, Model model) {
        期首残高の画面の内容 内容 = 照会.見る();
        model.addAttribute("loginId", principal.getName());
        List<仕訳貸借明細> 明細 = 内容.登録済み().stream()
                .flatMap(仕訳 -> 仕訳.内容().明細().値().stream())
                .flatMap(仕訳明細::貸借明細)
                .toList();
        model.addAttribute("openingDate",
                内容.最初の期間().map(期間 -> 期間.範囲().開始日().toString()).orElse(null));
        model.addAttribute("postable", 内容.最初の期間().filter(会計期間::記帳できる).isPresent());
        model.addAttribute("requested",
                内容.最初の期間().filter(会計期間::締めの申請中である).map(会計期間::番号).orElse(null));
        model.addAttribute("rows", 内容.科目().stream().map(科目 -> 期首残高の行の表示.科目から作る(科目, 明細)).toList());
        model.addAttribute("partners", 内容.取引先の一覧().stream().map(選択肢::取引先から作る).toList());
        model.addAttribute("registeredId", 内容.登録済み().map(仕訳 -> 仕訳.番号().値()).orElse(null));
        model.addAttribute("registeredNumber", 内容.登録済み().map(仕訳 -> 仕訳.通し番号().値()).orElse(null));
        return "journal/opening-balance";
    }
}
