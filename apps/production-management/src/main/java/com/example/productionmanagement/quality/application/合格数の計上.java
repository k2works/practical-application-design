package com.example.productionmanagement.quality.application;

import com.example.productionmanagement.inventory.domain.在庫のロット;
import com.example.productionmanagement.inventory.domain.在庫の鍵;
import com.example.productionmanagement.inventory.domain.在庫引当;
import com.example.productionmanagement.inventory.domain.引当の割り当て;
import com.example.productionmanagement.inventory.domain.引当先;
import com.example.productionmanagement.inventory.domain.引当契機;
import com.example.productionmanagement.inventory.domain.検査入庫;
import com.example.productionmanagement.inventory.domain.製品在庫;
import com.example.productionmanagement.inventory.domain.製品在庫リポジトリ;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.quality.domain.検査;
import com.example.productionmanagement.sales.domain.受注リポジトリ;
import com.example.productionmanagement.sales.domain.受注明細;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 検査に合格した数を製品在庫に載せ、ロットが応える受注明細に引き当てる。検査の登録と同じ処理の中で行う。 */
@Service
public class 合格数の計上 {

    private final 受注リポジトリ 受注の保管庫;
    private final 製品在庫リポジトリ 在庫の保管庫;

    public 合格数の計上(受注リポジトリ 受注の保管庫, 製品在庫リポジトリ 在庫の保管庫) {
        this.受注の保管庫 = 受注の保管庫;
        this.在庫の保管庫 = 在庫の保管庫;
    }

    /** 受注明細、在庫の順に押さえる。同じ受注明細に応える別のロットの検査は、ここで待つ。 */
    @Transactional
    public void 計上する(生産ロット ロット, 検査 検査, LocalDateTime 今) {
        受注明細 明細 = 受注の保管庫.押さえて読む(ロット.対応().番号()).orElseThrow();
        在庫の鍵 鍵 = new 在庫の鍵(検査.製品(), new 在庫のロット(検査.ロット().値()));
        int 合格数 = 検査.内容().数().合格();
        製品在庫 計上後 = 在庫の保管庫.押さえて読む(鍵, 検査.検査日()).計上する(合格数);
        在庫の保管庫.入庫を記録する(new 検査入庫(鍵, 合格数, 検査.番号().値(), 今));

        引当先 先 = new 引当先(明細.番号().受注番号().値(), 明細.番号().行番号());
        int 引当済の数 = 在庫の保管庫.引当数(先);
        int 数 = Math.min(計上後.未引当数(), Math.min(ロット.対応().対応数量(), 明細.引当の残り(引当済の数)));
        if (数 > 0) {
            UUID 要求 = 検査.内容().要求().値();
            引当の割り当て 割り当て = new 引当の割り当て(計上後.引き当てる(数).鍵(), 先, 数);
            在庫の保管庫.引当を記録する(new 在庫引当(割り当て, 引当契機.検査時自動, 要求, 今));
            引当を反映する(明細, 引当済の数 + 数);
        }
    }

    private void 引当を反映する(受注明細 明細, int 引当数) {
        受注明細 反映後 = 明細.引当を反映する(引当数);
        if (!反映後.equals(明細)) {
            受注の保管庫.状態を保存する(反映後);
        }
    }
}
