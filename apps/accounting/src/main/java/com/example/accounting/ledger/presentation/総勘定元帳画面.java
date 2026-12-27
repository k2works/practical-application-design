package com.example.accounting.ledger.presentation;

import com.example.accounting.journal.domain.内訳;
import com.example.accounting.ledger.application.元帳の選択肢の照会;
import com.example.accounting.ledger.application.総勘定元帳の照会;
import com.example.accounting.ledger.domain.元帳の条件;
import com.example.accounting.ledger.domain.照会する期間;
import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.製品コード;
import com.example.accounting.master.domain.集計区分;
import com.example.accounting.period.domain.会計期間の一覧;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.業務ルール違反;
import java.security.Principal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

/**
 * 総勘定元帳の画面（S-05）。
 */
@Controller
public class 総勘定元帳画面 {

    private final 総勘定元帳の照会 照会;
    private final 元帳の選択肢の照会 選択肢;
    private final Clock clock;

    public 総勘定元帳画面(総勘定元帳の照会 照会, 元帳の選択肢の照会 選択肢, Clock clock) {
        this.照会 = 照会;
        this.選択肢 = 選択肢;
        this.clock = clock;
    }

    @必要な操作(操作.試算表の照会)
    @GetMapping("/ledger")
    ModelAndView 表示する(元帳の入力 入力, Principal principal) {
        会計期間の一覧 一覧 = 照会.選べる期間();
        List<勘定科目> 科目 = 計上科目(選択肢);
        ModelAndView 画面 = new ModelAndView("ledger/general-ledger")
                .addObject("loginId", principal.getName())
                .addObject("months", 一覧.値().stream().map(月の選択肢::期間から作る).toList())
                .addObject("accounts", 名称の表(科目))
                .addObject("partners", 選択肢.すべての取引先().値().stream().collect(Collectors.toMap(
                        一つ -> 一つ.コード().値(), 一つ -> 一つ.名称().値(), (先, 後) -> 先, LinkedHashMap::new)))
                .addObject("products", 選択肢.すべての製品().値().stream().collect(Collectors.toMap(
                        一つ -> 一つ.コード().値(), 一つ -> 一つ.名称().値(), (先, 後) -> 先, LinkedHashMap::new)))
                .addObject("form", 入力);
        try {
            期間の指定.決める(一覧, 入力.from(), 入力.to(), LocalDate.now(clock))
                    .ifPresent(期間 -> 結果を足す(画面, 期間, 入力, 名称の表(科目)));
        } catch (業務ルール違反 e) {
            画面.addObject("error", e.getMessage()).setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        }
        return 画面;
    }

    private void 結果を足す(ModelAndView 画面, 照会する期間 期間, 元帳の入力 入力, Map<String, String> 科目の名称) {
        画面.addObject("from", 期間.範囲().開始日().toString()).addObject("to", 期間.範囲().終了日().toString());
        if (!入力.account().isEmpty()) {
            画面.addObject("ledger", 元帳の表示.元帳から作る(照会.照会する(期間, 条件(入力)), 科目の名称));
        }
    }

    static 元帳の条件 条件(元帳の入力 入力) {
        return new 元帳の条件(new 勘定科目コード(入力.account()), new 内訳(
                Optional.of(入力.partner()).filter(値 -> !値.isEmpty()).map(取引先コード::new),
                Optional.of(入力.product()).filter(値 -> !値.isEmpty()).map(製品コード::new)));
    }

    static List<勘定科目> 計上科目(元帳の選択肢の照会 選択肢) {
        return 選択肢.すべての科目().値().stream().filter(一つ -> 一つ.集計() == 集計区分.計上科目).toList();
    }

    static Map<String, String> 名称の表(List<勘定科目> 科目) {
        return 科目.stream().collect(Collectors.toMap(
                一つ -> 一つ.コード().値(), 一つ -> 一つ.名称().値(), (先, 後) -> 先, LinkedHashMap::new));
    }
}
