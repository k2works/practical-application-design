package com.example.productionmanagement.planning.application;

import com.example.productionmanagement.planning.domain.受注明細の数え直し;
import com.example.productionmanagement.inventory.domain.引当先;
import com.example.productionmanagement.inventory.domain.製品在庫リポジトリ;
import com.example.productionmanagement.planning.domain.ロットの計画;
import com.example.productionmanagement.planning.domain.対応受注明細;
import com.example.productionmanagement.planning.domain.対応受注明細一覧;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.planning.domain.計画中の数一覧;
import com.example.productionmanagement.sales.domain.受注リポジトリ;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ロットで作る数を受注明細に充て、全量に足りれば計画済に進める。ロットの作成と同じ処理の中で行う。 */
@Service
public class 受注明細の計画 implements 受注明細の数え直し {

    private final 受注リポジトリ 受注の保管庫;
    private final 製品在庫リポジトリ 在庫の保管庫;
    private final 生産ロットリポジトリ ロットの保管庫;

    public 受注明細の計画(受注リポジトリ 受注の保管庫, 製品在庫リポジトリ 在庫の保管庫, 生産ロットリポジトリ ロットの保管庫) {
        this.受注の保管庫 = 受注の保管庫;
        this.在庫の保管庫 = 在庫の保管庫;
        this.ロットの保管庫 = ロットの保管庫;
    }

    /** 1 つの受注明細の、割り当て待ちの数をすべて作る。 */
    @Transactional
    public ロットの計画 残りを充てる(受注明細番号 番号) {
        受注明細 明細 = 押さえて読む(番号);
        計画中の数一覧 計画中 = ロットの保管庫.受注明細ごとの計画中の数();
        対応受注明細 対応 = new 対応受注明細(番号, 明細.割り当て待ちの数(引当数(番号), 計画中.数(番号)));
        明細に充てる(明細, 対応, 計画中);
        return new ロットの計画(明細.製品コード(), new 対応受注明細一覧(List.of(対応)), 0);
    }

    /** 受注明細を番号の順に押さえてから数えるので、2 人が同時に作っても、受注の数を超えない。 */
    @Transactional
    public void 充てる(ロットの計画 計画) {
        List<受注明細> 明細 = 計画.対応().値().stream().map(対応 -> 押さえて読む(対応.番号())).toList();
        if (明細.stream().anyMatch(一つ -> !一つ.製品コード().equals(計画.製品()))) {
            throw new 業務ルール違反("受注明細を選び直してください");
        }
        計画中の数一覧 計画中 = ロットの保管庫.受注明細ごとの計画中の数();
        for (int 位置 = 0; 位置 < 明細.size(); 位置++) {
            明細に充てる(明細.get(位置), 計画.対応().値().get(位置), 計画中);
        }
    }

    /** ロットを取り消したり縮めたりした後に、受注明細の状態を数え直す。番号の順に押さえる。 */
    @Override
    @Transactional
    public void 数え直す(対応受注明細一覧 対応) {
        List<受注明細> 明細 = 対応.値().stream().map(一つ -> 押さえて読む(一つ.番号())).toList();
        計画中の数一覧 計画中 = ロットの保管庫.受注明細ごとの計画中の数();
        明細.forEach(一つ -> {
            受注明細 数え直した = 一つ.割り当てを反映する(引当数(一つ.番号()), 計画中.数(一つ.番号()));
            if (!数え直した.equals(一つ)) {
                受注の保管庫.状態を保存する(数え直した);
            }
        });
    }

    private void 明細に充てる(受注明細 明細, 対応受注明細 対応, 計画中の数一覧 計画中) {
        int 引当数 = 引当数(明細.番号());
        int 計画中の数 = 計画中.数(明細.番号());
        対応.充てられることを確かめる(明細.割り当て待ちの数(引当数, 計画中の数));
        受注明細 充てた後 = 明細.割り当てを反映する(引当数, 計画中の数 + 対応.対応数量());
        if (!充てた後.equals(明細)) {
            受注の保管庫.状態を保存する(充てた後);
        }
    }

    private 受注明細 押さえて読む(受注明細番号 番号) {
        return 受注の保管庫.押さえて読む(番号).orElseThrow(() -> new 業務ルール違反("受注明細を選んでください"));
    }

    private int 引当数(受注明細番号 番号) {
        return 在庫の保管庫.引当数(new 引当先(番号.受注番号().値(), 番号.行番号()));
    }
}
