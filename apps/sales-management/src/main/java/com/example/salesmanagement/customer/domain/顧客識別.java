package com.example.salesmanagement.customer.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 顧客を見分ける手がかり。電話番号か会員番号の少なくとも一方がある（US-07）。
 * 電話番号は家族で同じ番号を使うため、一意にしない。同じ電話番号の顧客は、候補として人に示す。
 */
@ValueObject
public record 顧客識別(電話番号 電話番号, 会員番号 会員番号) {

    public 顧客識別 {
        if (電話番号 == null && 会員番号 == null) {
            throw new 業務ルール違反("電話番号か会員番号のどちらかを入力してください");
        }
    }

    /**
     * 同じ識別の候補がいても、別人として登録できるか。会員番号が同じなら登録できない。
     * 電話番号が同じだけなら、新しい会員番号を識別キーにしたときだけ登録できる（UC-01 の 3a）。
     */
    public boolean 別人として登録できる(顧客の一覧 候補) {
        if (会員番号 != null && 候補.会員番号が同じ顧客がいる(会員番号)) {
            return false;
        }
        return 会員番号 != null || 候補.空である();
    }
}
