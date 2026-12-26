package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.master.domain.工程一覧;
import com.example.productionmanagement.master.domain.標準工程;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.設備一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 生産ロット。工程を順に進める、製造の単位。バージョンは、読んだ後に他の人が更新したことを見つけるために使う。 */
@AggregateRoot
public record 生産ロット(
        @Identity ロット番号 番号, LocalDate 作成日, 製品コード 製品コード, int 数量, 生産ロット状態 状態,
        対応受注明細一覧 対応, ロット工程一覧 工程, int バージョン) {

    /** 1 つの受注明細を分けた分も、いくつもの受注明細をまとめた分も、見込の分も、1 つのロットにできる。 */
    public static 生産ロット 作る(ロット番号 番号, LocalDate 作成日, ロットの計画 計画, 標準工程 標準工程) {
        if (!標準工程.決まっている()) {
            throw new 業務ルール違反("この製品には標準工程がないので、ロットを作れません");
        }
        return new 生産ロット(番号, 作成日, 計画.製品(), 計画.数量(), 生産ロット状態.計画,
                計画.対応(), ロット工程一覧.作る(標準工程), 1);
    }

    /** どの受注にも充てていない数。完成すると、未引当の在庫になる。 */
    public int 見込の数() {
        return 数量 - 対応.合計();
    }

    /** 予定が出荷期限を超えている。保存はできるが、警告にする。 */
    public boolean 納期を超える(出荷期限一覧 期限) {
        return 期限.最も早い(対応).filter(工程::超える).isPresent();
    }

    /** 工程ごとの予定を決める。確定した後の変更は、計画の差分を残す Bolt 24 で足す。 */
    public 生産ロット 予定する(int 読んだバージョン, ロットの予定 予定, 工程一覧 すべての工程, 設備一覧 設備) {
        最新であることを確かめる(読んだバージョン);
        if (状態 != 生産ロット状態.計画) {
            throw new 業務ルール違反("確定した計画に載ったロットの予定は、変えられません");
        }
        return new 生産ロット(番号, 作成日, 製品コード, 数量, 状態, 対応,
                工程.予定する(予定, すべての工程, 設備), バージョン);
    }

    public 生産ロット 指示済にする() {
        return 状態を変える(生産ロット状態.指示済);
    }

    /** 最初の着手で、仕掛にする。 */
    public 生産ロット 着手する() {
        if (状態 != 生産ロット状態.指示済 && 状態 != 生産ロット状態.仕掛) {
            throw new 業務ルール違反("このロットには、いま実績を登録できません");
        }
        return 状態を変える(生産ロット状態.仕掛);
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

    /** 取り消せるのは、まだ作り始めていないロットだけ。 */
    public 生産ロット 取り消す(int 読んだバージョン) {
        最新であることを確かめる(読んだバージョン);
        if (状態 != 生産ロット状態.計画 && 状態 != 生産ロット状態.指示済) {
            throw new 業務ルール違反("作り始めたロットは、取り消せません");
        }
        return 状態を変える(生産ロット状態.取消);
    }

    /** 作り終えた数までロットを縮める。足りない分は、受注の不足に戻る。 */
    public 生産ロット 残りを取り消す(int 読んだバージョン, int できた数) {
        最新であることを確かめる(読んだバージョン);
        if (状態 != 生産ロット状態.仕掛 && 状態 != 生産ロット状態.仕上完了) {
            throw new 業務ルール違反("このロットには、取り消せる残りがありません");
        }
        if (できた数 >= 数量) {
            throw new 業務ルール違反("このロットには、取り消せる残りがありません");
        }
        return new 生産ロット(番号, 作成日, 製品コード, できた数, 状態, 対応.収める(できた数), 工程, バージョン);
    }

    private void 最新であることを確かめる(int 読んだバージョン) {
        if (読んだバージョン != バージョン) {
            throw new 業務ルール違反("他の人が先に更新しました。画面を開き直して、最新の内容を確かめてください");
        }
    }

    private 生産ロット 状態を変える(生産ロット状態 次の状態) {
        return new 生産ロット(番号, 作成日, 製品コード, 数量, 次の状態, 対応, 工程, バージョン);
    }
}
