package com.example.accounting.journal.domain;

import com.example.accounting.period.domain.会計期間;
import com.example.accounting.shared.会計期間ID;
import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 起票日。
 * 取引の日付。属する会計期間を決める。
 */
@ValueObject
public record 起票日(LocalDate 値) {

    /** この日付を含む会計期間を受け取り、記帳できるときだけ、その番号を返す。 */
    public 会計期間ID 属する期間(Optional<会計期間> 期間) {
        会計期間 ある期間 = 期間.orElseThrow(() -> new 起票日の誤り(
                値 + " の会計期間がありません。起票日を直すか、会計年度を作成してください。"));
        if (!ある期間.記帳できる()) {
            throw new 起票日の誤り("%s の会計期間は「%s」です。記帳できる期間の日付を選んでください。"
                    .formatted(値, ある期間.状態()));
        }
        return ある期間.番号();
    }
}
