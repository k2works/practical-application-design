package com.example.productionmanagement.identity.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.Set;
import org.jmolecules.ddd.annotation.ValueObject;

/** ログインの画面に入力してある利用者。変えると、ほかの人がログインできなくなる。デモ環境と手元の環境だけにある。 */
@ValueObject
public record 変えられない利用者(Set<ログインID> 値) {

    public 変えられない利用者 {
        値 = Set.copyOf(値);
    }

    public void 確かめる(ログインID 対象) {
        if (値.contains(対象)) {
            throw new 業務ルール違反("この環境では、ログインの画面に入力してある利用者を変えられません");
        }
    }
}
