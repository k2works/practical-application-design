package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.application.仕訳の確定;
import com.example.accounting.journal.application.保存の結果;
import com.example.accounting.journal.application.期首残高の指示;
import com.example.accounting.journal.application.期首残高の登録;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.仕訳明細;
import com.example.accounting.journal.domain.仕訳明細の集まり;
import com.example.accounting.journal.domain.仕訳貸借明細;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.内訳;
import com.example.accounting.journal.domain.摘要;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.journal.domain.行番号;
import com.example.accounting.journal.domain.起票日;
import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.税区分コード;
import com.example.accounting.shared.仕訳金額;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.金額;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * デモの記帳。
 * 利用者が画面から入力するのと同じ処理で、期首残高と仕訳を登録する。
 */
@Component
@Profile("demo")
class デモの記帳 {

    private final 下書きの保存 保存;
    private final 仕訳の確定 確定;
    private final 期首残高の登録 期首の登録;

    デモの記帳(下書きの保存 保存, 仕訳の確定 確定, 期首残高の登録 期首の登録) {
        this.保存 = 保存;
        this.確定 = 確定;
        this.期首の登録 = 期首の登録;
    }

    void 期首残高を登録する(List<デモの業務データ.行> 行の一覧, 操作者 操作者) {
        期首の登録.登録する(new 期首残高の指示(
                new 保存要求ID("demo-opening"), 明細の集まり(行の一覧), List.of(), Optional.empty()), 操作者);
    }

    /** 要求 ID は、取引の通し番号から作る。同じ番号で再び登録しても、1 件のままにする。 */
    void 記帳する(int 通し番号, デモの業務データ.取引 取引, 操作者 操作者) {
        仕訳の内容 内容 = new 仕訳の内容(new 起票日(取引.日付()), new 摘要(取引.摘要()), 明細の集まり(取引.行()));
        保存の結果 保存した = 保存.保存する(new 保存要求ID("demo-save-" + 通し番号), 内容, 操作者);
        確定.確定する(保存した.下書き().番号(), 保存した.版(), new 確定要求ID("demo-confirm-" + 通し番号), 操作者);
    }

    private static 仕訳明細の集まり 明細の集まり(List<デモの業務データ.行> 行の一覧) {
        return new 仕訳明細の集まり(IntStream.range(0, 行の一覧.size())
                .mapToObj(番号 -> 明細にする(番号 + 1, 行の一覧.get(番号)))
                .toList());
    }

    private static 仕訳明細 明細にする(int 行番号, デモの業務データ.行 行) {
        return 仕訳明細.片側(new 行番号(行番号), new 仕訳貸借明細(
                行.側(), new 勘定科目コード(行.科目のコード()), new 仕訳金額(金額.円(行.円())), new 税区分コード(行.税区分()),
                new 内訳(Optional.of(行.取引先()).filter(コード -> !コード.isEmpty()).map(取引先コード::new), Optional.empty())));
    }
}
