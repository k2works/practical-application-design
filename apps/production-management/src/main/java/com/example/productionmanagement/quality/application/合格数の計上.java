package com.example.productionmanagement.quality.application;

import com.example.productionmanagement.inventory.domain.在庫のロット;
import com.example.productionmanagement.inventory.domain.在庫の鍵;
import com.example.productionmanagement.inventory.domain.在庫引当;
import com.example.productionmanagement.inventory.domain.引き当てられる在庫;
import com.example.productionmanagement.inventory.domain.引当の希望;
import com.example.productionmanagement.inventory.domain.引当の希望一覧;
import com.example.productionmanagement.inventory.domain.引当先;
import com.example.productionmanagement.inventory.domain.引当契機;
import com.example.productionmanagement.inventory.domain.検査入庫;
import com.example.productionmanagement.inventory.domain.製品在庫;
import com.example.productionmanagement.inventory.domain.製品在庫リポジトリ;
import com.example.productionmanagement.planning.domain.対応受注明細;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.quality.domain.検査;
import com.example.productionmanagement.sales.domain.受注リポジトリ;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注残;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 検査に合格した数を製品在庫に載せ、ロットが応える受注明細に引き当てる。検査の登録と同じ処理の中で行う。 */
@Service
public class 合格数の計上 {

    private final 受注リポジトリ 受注の保管庫;
    private final 製品在庫リポジトリ 在庫の保管庫;
    private final 生産ロットリポジトリ ロットの保管庫;

    public 合格数の計上(受注リポジトリ 受注の保管庫, 製品在庫リポジトリ 在庫の保管庫, 生産ロットリポジトリ ロットの保管庫) {
        this.受注の保管庫 = 受注の保管庫;
        this.在庫の保管庫 = 在庫の保管庫;
        this.ロットの保管庫 = ロットの保管庫;
    }

    /** 受注明細、在庫の順に押さえる。同じ受注明細に応える別のロットの検査は、ここで待つ。ロットは、検査済にした後で呼ぶ。 */
    @Transactional
    public void 計上する(生産ロット ロット, 検査 検査, LocalDateTime 今) {
        受注残 明細 = new 受注残(ロット.対応().値().stream()
                .map(対応 -> 受注の保管庫.押さえて読む(対応.番号()).orElseThrow()).toList());
        if (検査.内容().数().合格() > 0) {
            入庫して引き当てる(ロット, 検査, 今, 明細);
        }
        明細.値().forEach(this::割り当てを反映する);
    }

    /** 納期の早い受注明細から、ロットの対応数量まで。ほかの在庫で足りている分は除く。 */
    private void 入庫して引き当てる(生産ロット ロット, 検査 検査, LocalDateTime 今, 受注残 明細) {
        在庫の鍵 鍵 = new 在庫の鍵(検査.製品(), new 在庫のロット(検査.ロット().値()));
        int 合格数 = 検査.内容().数().合格();
        製品在庫 計上後 = 在庫の保管庫.押さえて読む(鍵, 検査.検査日()).計上する(合格数);
        在庫の保管庫.入庫を記録する(new 検査入庫(鍵, 合格数, 検査.番号().値(), 今));
        new 引き当てられる在庫(List.of(計上後)).割り当てる(希望(ロット, 明細)).値().stream()
                .filter(割り当て -> 割り当て.数() > 0)
                .forEach(割り当て -> 在庫の保管庫.引当を記録する(new 在庫引当(割り当て, 引当契機.検査時自動,
                        検査.内容().要求().分ける(割り当て.先().受注番号() + "-" + 割り当て.先().行番号()), 今)));
    }

    private 引当の希望一覧 希望(生産ロット ロット, 受注残 明細) {
        Map<受注明細番号, Integer> 対応数量 = ロット.対応().値().stream()
                .collect(Collectors.toMap(対応受注明細::番号, 対応受注明細::対応数量));
        return new 引当の希望一覧(明細.値().stream().sorted(Comparator.comparing(受注明細::納期))
                .map(一つ -> new 引当の希望(引当先(一つ), Math.min(対応数量.get(一つ.番号()),
                        一つ.引当の残り(在庫の保管庫.引当数(引当先(一つ)))))).toList());
    }

    private void 割り当てを反映する(受注明細 明細) {
        受注明細 反映後 = 明細.割り当てを反映する(在庫の保管庫.引当数(引当先(明細)),
                ロットの保管庫.受注明細ごとの計画中の数().数(明細.番号()));
        if (!反映後.equals(明細)) {
            受注の保管庫.状態を保存する(反映後);
        }
    }

    private static 引当先 引当先(受注明細 明細) {
        return new 引当先(明細.番号().受注番号().値(), 明細.番号().行番号());
    }
}
