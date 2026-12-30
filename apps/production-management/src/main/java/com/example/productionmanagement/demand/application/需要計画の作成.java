package com.example.productionmanagement.demand.application;

import com.example.productionmanagement.demand.domain.発注超過一覧;
import com.example.productionmanagement.demand.domain.確定の依頼;
import com.example.productionmanagement.demand.domain.確定の内容;
import com.example.productionmanagement.demand.domain.需要;
import com.example.productionmanagement.demand.domain.需要一覧;
import com.example.productionmanagement.demand.domain.需要計画リポジトリ;
import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 製品別・月別の需要計画を確定する（US-40、41）。 */
@Service
public class 需要計画の作成 {

    private final 需要計画リポジトリ 保管庫;
    private final 製品リポジトリ 製品の保管庫;
    private final Clock clock;

    public 需要計画の作成(需要計画リポジトリ 保管庫, 製品リポジトリ 製品の保管庫, Clock clock) {
        this.保管庫 = 保管庫;
        this.製品の保管庫 = 製品の保管庫;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public 需要一覧 需要() {
        return 保管庫.需要(今月());
    }

    @Transactional(readOnly = true)
    public 製品一覧 製品() {
        return 製品の保管庫.すべての製品();
    }

    @Transactional(readOnly = true)
    public 発注超過一覧 発注超過() {
        return 保管庫.発注超過(今月());
    }

    /** 画面を開いた後にほかの人が確定していたら、上書きしない。 */
    @Transactional
    public void 確定する(確定の依頼 依頼) {
        需要 対象 = 保管庫.需要(今月()).探す(依頼.製品(), 依頼.月()).orElseThrow(() -> new 業務ルール違反("需要を選び直してください"));
        if (対象.予測数() != 依頼.予測数()) {
            throw new 登録済み("画面を開いた後に販売予測が改訂されました。いまの内容を確かめてください");
        }
        需要 開いた需要 = new 需要(依頼.製品(), 依頼.月(), 対象.予測数(),
                new 確定の内容(対象.確定().数量(), 対象.確定().根拠予測数(), 依頼.版()));
        if (!保管庫.確定する(開いた需要, 依頼.数量())) {
            throw new 登録済み("ほかの人が先に確定しました。いまの内容を確かめてください");
        }
    }

    private LocalDate 今月() {
        return LocalDate.now(clock).withDayOfMonth(1);
    }
}
