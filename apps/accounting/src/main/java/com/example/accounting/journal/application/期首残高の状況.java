package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.期首残高リポジトリ;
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

    /** 同時の登録を 1 件ずつ進めるために、最初の期間を押さえて返す。 */
    public 会計期間 最初の期間を押さえる() {
        会計期間 最初 = 最初の期間()
                .orElseThrow(() -> new 業務ルール違反("会計年度がありません。先に会計年度を作成してください。"));
        期間の記録.日付を含む期間を押さえる(最初.範囲().開始日());
        return 最初;
    }

    public Optional<仕訳ID> 有効な仕訳() {
        return 期首の記録.有効な仕訳();
    }

    public Optional<仕訳ID> 要求で探す(保存要求ID 要求) {
        return 期首の記録.要求で探す(要求);
    }

    /** 打ち消す仕訳がなければ未登録であること、あればそれが今の期首残高であることを確かめる。 */
    public void 今の状況を確かめる(Optional<仕訳ID> 打ち消す仕訳) {
        Optional<仕訳ID> 今 = 有効な仕訳();
        if (打ち消す仕訳.isEmpty() && 今.isPresent()) {
            throw new 業務ルール違反("期首残高は登録済みです。");
        }
        if (打ち消す仕訳.isPresent() && !打ち消す仕訳.equals(今)) {
            throw new 業務ルール違反("期首残高は、ほかの操作で登録し直されています。画面を開き直してください。");
        }
    }
}
