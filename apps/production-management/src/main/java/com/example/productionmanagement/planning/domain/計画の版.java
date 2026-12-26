package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDateTime;
import java.util.Optional;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 確定した週の計画。書き換えず、確定し直すと次の版になる。 */
@AggregateRoot
public record 計画の版(@Identity 版番号 番号, LocalDateTime 確定日時, String 確定者, 計画行一覧 行) {

    /** 対象週に予定のあるロットを、次の版として確定する。 */
    public static 計画の版 確定する(対象週 週, Optional<計画の版> 前の版, ロット一覧 ロット, 確定の証 証) {
        ロット一覧 週のロット = ロット.週のロット(週);
        if (週のロット.空()) {
            throw new 業務ルール違反("この週に予定のあるロットがありません");
        }
        ロット一覧 そろわないロット = 週のロット.予定がそろわない();
        if (!そろわないロット.空()) {
            throw new 業務ルール違反("予定日か設備が決まっていない工程があります: " + そろわないロット.番号の並び());
        }
        計画行一覧 行 = 週のロット.計画行(週);
        if (前の版.filter(版 -> 版.行().equals(行)).isPresent()) {
            throw new 業務ルール違反("前の版から変わっていません");
        }
        return new 計画の版(前の版.map(版 -> 版.番号().次()).orElseGet(() -> 版番号.最初(週)),
                証.日時(), 証.確定者(), 行);
    }
}
