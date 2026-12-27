package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.顧客番号;
import org.jmolecules.ddd.annotation.Repository;

/** 名寄せの保管庫。追記だけで、いまの統合先は、注文ごとの最後の行から導く。 */
@Repository
public interface 名寄せリポジトリ {

    名寄せの履歴 履歴(EC注文番号 注文);

    void 追記する(名寄せの行 行);

    /** その顧客に、いま統合している注文（注文ごとの最後の行が、その顧客への統合。解除したものは含まない）。新しい統合の順。 */
    EC注文番号の一覧 統合している注文(顧客番号 顧客);

    /** そのメールの EC 顧客を、いま統合している顧客（解除したものは含まない）。メールは、大小を区別しない。顧客番号の順。 */
    顧客番号の一覧 メールが一致する統合済みの顧客(String メール);
}
