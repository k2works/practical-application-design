package com.example.accounting.period.domain;

import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.月度;
import com.example.accounting.shared.業務ルール違反;
import java.util.stream.Collectors;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 会計期間。
 * 月次の締めの単位。締めは期間ごとに行うので、会計年度とは別に持つ。
 */
@AggregateRoot
public record 会計期間(@Identity 会計期間ID 番号, 期間 範囲, 会計期間状態 状態) {

    public boolean 記帳できる() {
        return 状態 == 会計期間状態.記帳可;
    }

    public boolean 締めを申請できる(締めの条件 条件) {
        return 記帳できる() && 条件.満たす();
    }

    /** 会計年度の最後の月。 */
    public boolean 決算月である() {
        return 番号.月度().値() == 月度.一年の月数;
    }

    public boolean 締めを取り下げられる() {
        return 締めの申請中である();
    }

    public boolean 締めの申請中である() {
        return 状態 == 会計期間状態.締め申請中;
    }

    /** 申請した期間には、承認か差し戻しまで記帳できない。 */
    public 会計期間 締めを申請する(締めの条件 条件) {
        if (!記帳できる()) {
            throw new 業務ルール違反("記帳可の期間だけ、締めを申請できます。");
        }
        if (!条件.満たす()) {
            throw new 業務ルール違反(条件.満たさない理由().collect(Collectors.joining()));
        }
        return new 会計期間(番号, 範囲, 会計期間状態.締め申請中);
    }

    public 会計期間 締めを取り下げる() {
        if (!締めを取り下げられる()) {
            throw new 業務ルール違反("締め申請中の期間だけ、取り下げできます。");
        }
        return new 会計期間(番号, 範囲, 会計期間状態.記帳可);
    }

    /** 承認の時にも条件を確かめ直す。締めた期間は、記帳可に戻さない。 */
    public 会計期間 締めを承認する(締めの条件 条件) {
        申請中であることを確かめる();
        if (!条件.満たす()) {
            throw new 業務ルール違反(条件.満たさない理由().collect(Collectors.joining()));
        }
        return new 会計期間(番号, 範囲, 会計期間状態.締め済);
    }

    public 会計期間 締めを差し戻す() {
        申請中であることを確かめる();
        return new 会計期間(番号, 範囲, 会計期間状態.記帳可);
    }

    private void 申請中であることを確かめる() {
        if (!締めの申請中である()) {
            throw new 業務ルール違反("締め申請中の期間だけ、承認と差し戻しができます。");
        }
    }
}
