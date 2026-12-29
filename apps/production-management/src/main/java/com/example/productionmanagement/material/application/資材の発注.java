package com.example.productionmanagement.material.application;

import com.example.productionmanagement.material.domain.発注の内容;
import com.example.productionmanagement.material.domain.発注の期日;
import com.example.productionmanagement.material.domain.発注番号;
import com.example.productionmanagement.material.domain.発注数量;
import com.example.productionmanagement.material.domain.資材発注;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.material.domain.資材;
import com.example.productionmanagement.material.domain.資材リポジトリ;
import com.example.productionmanagement.material.domain.資材発注リポジトリ;
import com.example.productionmanagement.material.domain.資材発注一覧;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 資材を計画発注し、入荷のない発注は取り消す（US-44）。 */
@Service
public class 資材の発注 {

    private final 資材発注リポジトリ 保管庫;
    private final 資材リポジトリ 資材の保管庫;
    private final Clock clock;

    public 資材の発注(資材発注リポジトリ 保管庫, 資材リポジトリ 資材の保管庫, Clock clock) {
        this.保管庫 = 保管庫;
        this.資材の保管庫 = 資材の保管庫;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public 資材発注一覧 すべての発注() {
        return 保管庫.すべての発注();
    }

    /** 同じ画面から 2 度届いたときは、空を返す。 */
    @Transactional
    public Optional<発注番号> 発注する(発注の依頼 依頼, 確定要求ID 要求) {
        資材 資材 = 資材の保管庫.すべての資材().選ぶ(依頼.資材());
        LocalDate 今日 = LocalDate.now(clock);
        LocalDate 納期 = 依頼.納期().orElseGet(() -> 今日.plusDays(資材.内容().調達().調達日数()));
        発注番号 番号 = 保管庫.発注番号を採番する(今日);
        boolean 登録した = 保管庫.登録する(番号, new 発注の内容(
                資材.コード(), 依頼.数量(), new 発注の期日(今日, 納期), 資材.内容().調達().仕入先名()), 要求);
        return Optional.of(番号).filter(一つ -> 登録した);
    }

    /** 版が変わっていれば断るので、同じ画面から 2 度届いても、入荷は 1 度だけ記録する。 */
    @Transactional
    public void 入荷する(発注番号 番号, 発注数量 入荷, int 開いたときの版) {
        資材発注 発注 = 保管庫.すべての発注().探す(番号)
                .orElseThrow(() -> new 業務ルール違反("発注を選び直してください"));
        資材発注 開いた発注 = new 資材発注(番号, 発注.内容(), 発注.進み(), 開いたときの版);
        if (!保管庫.入荷する(開いた発注, 入荷, 発注.入荷後の状態(入荷))) {
            throw new 登録済み("ほかの人が先に変えました。いまの内容を確かめてください");
        }
    }

    @Transactional
    public void 取り消す(発注番号 番号, int 開いたときの版) {
        if (!保管庫.取り消す(番号, 開いたときの版)) {
            throw new 登録済み("ほかの人が先に変えたか、入荷があります。いまの内容を確かめてください");
        }
    }
}
