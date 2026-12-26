package com.example.productionmanagement.sales.application;

import com.example.productionmanagement.sales.domain.受注リポジトリ;
import com.example.productionmanagement.sales.domain.受注数量;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.納品指定日;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shared.監査の対象;
import com.example.productionmanagement.shared.監査の記録;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 受注明細の数量と納期を変え、取り消す（US-09）。変更の前後の値は、DB が変更履歴に残す。 */
@Service
public class 受注の変更 {

    private static final String 表 = "受注明細データ";

    private final 受注リポジトリ 保管庫;
    private final 監査の記録 監査;
    private final Clock 時計;

    public 受注の変更(受注リポジトリ 保管庫, 監査の記録 監査, Clock 時計) {
        this.保管庫 = 保管庫;
        this.監査 = 監査;
        this.時計 = 時計;
    }

    @Transactional
    public 受注明細 読む(受注明細番号 番号) {
        return 押さえる(番号);
    }

    /** 画面を開いたときの値を添える。先にほかの人が変えていれば断り、同じ内容の再送は何もしない。 */
    @Transactional
    public void 変える(受注明細番号 番号, 受注の値 開いたときの値, 受注の値 新しい値) {
        受注明細 明細 = 押さえる(番号);
        if (新しい値.同じ(明細)) {
            return;
        }
        if (!開いたときの値.同じ(明細)) {
            throw new 登録済み("先にほかの人が変えています。画面を開き直してください");
        }
        LocalDate 納期 = 新しい値.納期().equals(明細.納期()) ? 明細.納期()
                : new 納品指定日(新しい値.納期()).納期にする(LocalDate.now(時計));
        保管庫.変更を保存する(明細.変える(new 受注数量(新しい値.数量()), 納期, 保管庫.割り当て済みの数(番号)));
        監査.訂正した(new 監査の対象(表, 番号.表記()), "数量 %d から %d、納期 %s から %s".formatted(
                明細.数量().値(), 新しい値.数量(), 明細.納期(), 納期));
    }

    @Transactional
    public void 取り消す(受注明細番号 番号, boolean 計画済も取り消せる) {
        受注明細 明細 = 押さえる(番号);
        保管庫.変更を保存する(明細.取り消す(計画済も取り消せる, 保管庫.割り当て済みの数(番号)));
        監査.取り消した(new 監査の対象(表, 番号.表記()), "受注明細の取消");
    }

    private 受注明細 押さえる(受注明細番号 番号) {
        return 保管庫.押さえて読む(番号).orElseThrow(() -> new 業務ルール違反(番号.表記() + " の受注明細はありません"));
    }
}
