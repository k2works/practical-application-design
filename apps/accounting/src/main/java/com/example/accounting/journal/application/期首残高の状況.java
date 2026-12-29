package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.期首残高リポジトリ;
import com.example.accounting.journal.domain.起票日;
import com.example.accounting.period.domain.会計期間;
import com.example.accounting.period.domain.会計期間リポジトリ;
import com.example.accounting.shared.業務ルール違反;
import java.util.Comparator;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 期首残高の状況。
 * 起票日になる最初の会計期間と、登録済みの仕訳。
 */
@Service
@Transactional(propagation = Propagation.MANDATORY)
public class 期首残高の状況 {

    private final 会計期間リポジトリ 期間の記録;
    private final 期首残高リポジトリ 期首の記録;

    public 期首残高の状況(会計期間リポジトリ 期間の記録, 期首残高リポジトリ 期首の記録) {
        this.期間の記録 = 期間の記録;
        this.期首の記録 = 期首の記録;
    }

    public Optional<会計期間> 最初の期間() {
        return 期間の記録.すべての期間().値().stream().min(Comparator.comparing(一つ -> 一つ.範囲().開始日()));
    }

    /** 同時の登録を 1 件ずつ進めるために、最初の期間を押さえて、その初日を返す。 */
    public 起票日 起票日を押さえる() {
        起票日 日付 = 最初の期間().map(一つ -> new 起票日(一つ.範囲().開始日()))
                .orElseThrow(() -> new 業務ルール違反("会計年度がありません。先に会計年度を作成してください。"));
        期間の記録.日付を含む期間を押さえる(日付.値());
        return 日付;
    }

    public Optional<仕訳ID> 有効な仕訳() {
        return 期首の記録.有効な仕訳();
    }

    public Optional<仕訳ID> 要求で探す(保存要求ID 要求) {
        return 期首の記録.要求で探す(要求);
    }

    public void 未登録を確かめる() {
        if (有効な仕訳().isPresent()) {
            throw new 業務ルール違反("期首残高は登録済みです。");
        }
    }
}
