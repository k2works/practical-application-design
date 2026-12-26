package com.example.productionmanagement.planning.application;

import com.example.productionmanagement.inventory.domain.引当先;
import com.example.productionmanagement.inventory.domain.製品在庫リポジトリ;
import com.example.productionmanagement.planning.domain.計画する明細;
import com.example.productionmanagement.sales.domain.受注リポジトリ;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.shared.業務ルール違反;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 受注明細を計画済に進め、在庫を引き当てていない残りの数を求める。ロットの作成と同じ処理の中で行う。 */
@Service
public class 受注明細の計画 {

    private final 受注リポジトリ 受注の保管庫;
    private final 製品在庫リポジトリ 在庫の保管庫;

    public 受注明細の計画(受注リポジトリ 受注の保管庫, 製品在庫リポジトリ 在庫の保管庫) {
        this.受注の保管庫 = 受注の保管庫;
        this.在庫の保管庫 = 在庫の保管庫;
    }

    /** 受注明細を先に押さえるので、2 人が同時に作っても、後の人は計画済と分かる。 */
    @Transactional
    public 計画する明細 計画済にする(受注明細番号 番号) {
        受注明細 明細 = 受注の保管庫.押さえて読む(番号)
                .orElseThrow(() -> new 業務ルール違反("受注明細を選んでください"))
                .計画済にする();
        受注の保管庫.状態を保存する(明細);
        int 引当数 = 在庫の保管庫.引当数(new 引当先(番号.受注番号().値(), 番号.行番号()));
        return new 計画する明細(番号, 明細.製品コード(), 明細.引当の残り(引当数));
    }
}
