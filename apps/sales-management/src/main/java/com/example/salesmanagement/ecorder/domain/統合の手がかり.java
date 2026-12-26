package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.customer.domain.電話番号;
import java.util.Locale;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * EC 顧客を既存の顧客と照らす手がかり。電話番号とメールだけで、氏名は含めない（氏名の一致だけでは候補にしない。F5）。
 * 電話の正規化は customer の電話番号の値に任せ、メールは前後の空白を除いて英字の大小を揃える。個人情報なので、文字列表現に出さない。
 */
@ValueObject
public record 統合の手がかり(電話番号 電話の値, String メール) {

    public static 統合の手がかり から(EC顧客 顧客) {
        return new 統合の手がかり(顧客.電話番号().orElse(null), 顧客.メール().strip().toLowerCase(Locale.ROOT));
    }

    public Optional<電話番号> 電話() {
        return Optional.ofNullable(電話の値);
    }

    @Override
    public String toString() {
        return "統合の手がかり(個人情報は出さない)";
    }
}
