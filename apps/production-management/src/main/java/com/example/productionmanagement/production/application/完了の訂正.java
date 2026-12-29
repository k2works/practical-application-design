package com.example.productionmanagement.production.application;

import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.production.domain.実績の訂正;
import com.example.productionmanagement.production.domain.工程実績;
import com.example.productionmanagement.production.domain.工程実績一覧;
import com.example.productionmanagement.production.domain.訂正の依頼;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 登録した完了の数を直す。ロットを先に押さえるので、実績の登録や検査と重ならない。 */
@Service
public class 完了の訂正 {

    private final 生産ロットリポジトリ ロットの保管庫;
    private final 訂正の記録 記録;
    private final 現場の選択肢の照会 選択肢の照会;
    private final Clock 時計;

    public 完了の訂正(生産ロットリポジトリ ロットの保管庫, 訂正の記録 記録, 現場の選択肢の照会 選択肢の照会, Clock 時計) {
        this.ロットの保管庫 = ロットの保管庫;
        this.記録 = 記録;
        this.選択肢の照会 = 選択肢の照会;
        this.時計 = 時計;
    }

    @Transactional
    public 工程実績 訂正する(ロット番号 番号, 訂正の依頼 依頼) {
        生産ロット ロット = ロットの保管庫.押さえて読む(番号)
                .orElseThrow(() -> new 業務ルール違反("ロットを選び直してください"));
        Optional<工程実績> 一度目 = 記録.要求の実績(依頼.内容().要求());
        if (一度目.isPresent()) {
            return 一度目.filter(実績 -> 実績.同じ登録である(番号, 依頼.工順(), 依頼.内容())).orElseThrow(登録済み::違う内容);
        }
        return 直して残す(ロット, 依頼);
    }

    private 工程実績 直して残す(生産ロット ロット, 訂正の依頼 依頼) {
        LocalDateTime 今 = LocalDateTime.now(時計);
        選択肢の照会.選択肢(今.toLocalDate()).担当者().選ぶ(依頼.内容().担当者());
        依頼.内容().段取時間を確かめる(段取のある設備で行う(ロット, 依頼.工順(), 今));
        工程実績一覧 現行 = 記録.現行の実績(ロット.番号());
        実績の訂正 訂正 = new 実績の訂正(現行, 記録.履歴(ロット.番号(), 依頼.工順()));
        工程実績 実績 = 訂正.訂正する(ロット, 依頼, 記録.番号を採番する(今), 今);
        工程実績 残した実績 = 記録.残す(実績, 依頼.元(), 訂正.訂正前の数(ロット, 依頼), 今);
        // 良品が 0 個で止まっていた工程に数が入ったら、ロットを先へ進める。
        if (!現行.良品がある(ロット.番号(), 依頼.工順())) {
            ロットの保管庫.状態を保存する(ロット.工程を終える(依頼.工順(), true));
        }
        return 残した実績;
    }

    private boolean 段取のある設備で行う(生産ロット ロット, int 工順, LocalDateTime 今) {
        return ロット.工程().選ぶ(工順)
                .map(工程 -> 選択肢の照会.選択肢(今.toLocalDate()).設備().選ぶ(工程.予定().設備()).内容().段取あり())
                .orElse(false);
    }
}
