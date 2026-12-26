package com.example.productionmanagement.quality.domain;

import com.example.productionmanagement.production.domain.工程実績;
import java.util.Optional;
import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.planning.domain.ロット工程;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.production.domain.工程実績一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 最後の工程まで済み、検査を待っているロット。数量は、最後の工程で完了した数。 */
@ValueObject
public record 検査待ち(ロット番号 ロット, 製品コード 製品, 工程コード 工程, int 数量) {

    public static 検査待ち 作る(生産ロット ロット, 工程実績一覧 実績) {
        ロット工程 最後の工程 = ロット.工程().値().getLast();
        Optional<工程実績> 対象 = 最後の工程.手直し数() > 0
                ? 実績.手直しの完了(ロット.番号(), 最後の工程.工順())
                : 実績.完了(ロット.番号(), 最後の工程.工順());
        int 数量 = 対象
                .map(完了 -> 完了.内容().加工数().値())
                .orElseThrow(() -> new 業務ルール違反("検査待ちのロットではありません"));
        return new 検査待ち(ロット.番号(), ロット.製品コード(), 最後の工程.工程コード(), 数量);
    }

    /** 検査の結果を受け付ける。不合格があれば、生産管理課の処置を待つ。 */
    public 検査 検査する(検査の内容 内容, 検査の証 証) {
        if (内容.数().合計() != 数量) {
            throw new 業務ルール違反("合格数と不合格数の合計を、検査待ちの " + 数量 + " 個に合わせてください");
        }
        return new 検査(証.番号(), ロット, 製品, 工程, 証.検査日(), 内容);
    }
}
