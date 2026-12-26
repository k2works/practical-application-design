package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.master.domain.工程一覧;
import com.example.productionmanagement.master.domain.標準工程;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.設備一覧;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 生産ロット。工程を順に進める、製造の単位。バージョンは、読んだ後に他の人が更新したことを見つけるために使う。 */
@AggregateRoot
public record 生産ロット(
        @Identity ロット番号 番号, LocalDate 作成日, 製品コード 製品コード, int 数量, 生産ロット状態 状態,
        対応受注明細 対応, ロット工程一覧 工程, int バージョン) {

    /** 1 つの受注明細の全量を作るロット。 */
    public static 生産ロット 作る(ロット番号 番号, LocalDate 作成日, 受注明細 明細, 標準工程 標準工程) {
        if (!標準工程.決まっている()) {
            throw new 業務ルール違反("この製品には標準工程がないので、ロットを作れません");
        }
        int 数量 = 明細.数量().値();
        return new 生産ロット(番号, 作成日, 明細.製品コード(), 数量, 生産ロット状態.計画,
                new 対応受注明細(明細.番号(), 数量), ロット工程一覧.作る(標準工程), 1);
    }

    /** 工程ごとの予定を決める。確定した後の変更は、計画の差分を残す Bolt 24 で足す。 */
    public 生産ロット 予定する(int 読んだバージョン, ロットの予定 予定, 工程一覧 すべての工程, 設備一覧 設備) {
        if (読んだバージョン != バージョン) {
            throw new 業務ルール違反("他の人が先に更新しました。画面を開き直して、最新の内容を確かめてください");
        }
        if (状態 != 生産ロット状態.計画) {
            throw new 業務ルール違反("確定した計画に載ったロットの予定は、変えられません");
        }
        return new 生産ロット(番号, 作成日, 製品コード, 数量, 状態, 対応,
                工程.予定する(予定, すべての工程, 設備), バージョン);
    }

    public 生産ロット 指示済にする() {
        return 状態を変える(生産ロット状態.指示済);
    }

    /** 工程の完了を状態に映す。最後の工程が終わると仕上完了、それまでは仕掛にする。 */
    public 生産ロット 工程を終える(int 工順) {
        if (状態 != 生産ロット状態.指示済 && 状態 != 生産ロット状態.仕掛) {
            throw new 業務ルール違反("このロットには、いま実績を登録できません");
        }
        return 状態を変える(工程.最後である(工順) ? 生産ロット状態.仕上完了 : 生産ロット状態.仕掛);
    }

    /** 検査の結果をすべて受け付けた。不合格を残す処置待ちは Bolt 14 で足す。 */
    public 生産ロット 検査を終える() {
        if (状態 == 生産ロット状態.検査済) {
            throw new 登録済み("このロットの検査は、すでに登録されています");
        }
        if (状態 != 生産ロット状態.仕上完了) {
            throw new 業務ルール違反("検査待ちのロットではありません");
        }
        return 状態を変える(生産ロット状態.検査済);
    }

    private 生産ロット 状態を変える(生産ロット状態 次の状態) {
        return new 生産ロット(番号, 作成日, 製品コード, 数量, 次の状態, 対応, 工程, バージョン);
    }
}
