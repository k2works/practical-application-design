package com.example.accounting.period.domain;

import com.example.accounting.shared.業務ルール違反;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 締めの条件。
 * 締めを申請する前に満たすこと。残っている下書きの件数、前の期間の状態、前の年度からの繰越の要否。
 * 繰越はまだ作っていないので、前の年度がある年度は締められない（IT6 の決めること 1）。
 * 期首残高がないまま最初の月を締めると、後から登録できないので、承知を求める（IT7 の決めること 3）。
 */
@ValueObject
public record 締めの条件(int 未確定の件数, Optional<会計期間状態> 前の期間の状態, boolean 繰越が要る,
        boolean 期首残高の承知が要る) {

    public static final String 期首残高がない知らせ = "期首残高が登録されていません。この月を締めると、期首残高は登録できなくなります。";

    public void 承知を確かめる(boolean 期首残高がないことを承知した) {
        if (期首残高の承知が要る && !期首残高がないことを承知した) {
            throw new 業務ルール違反(期首残高がない知らせ + "登録しないで締めるときは、確認の欄にチェックを入れてください。");
        }
    }

    public boolean 満たす() {
        return 満たさない理由().findAny().isEmpty();
    }

    public Stream<String> 満たさない理由() {
        List<String> 理由 = new ArrayList<>();
        if (未確定の件数 > 0) {
            理由.add("未確定の仕訳が %d 件あります。確定するか削除してください。".formatted(未確定の件数));
        }
        if (前の期間の状態.filter(状態 -> !状態.締め終えた()).isPresent()) {
            理由.add("前の期間が締め済ではありません。先に前の月を締めてください。");
        }
        if (繰越が要る) {
            理由.add("翌年度への繰越がまだないため、この年度の締めは申請できません。繰越ができるようになるまでお待ちください。");
        }
        return 理由.stream();
    }
}
