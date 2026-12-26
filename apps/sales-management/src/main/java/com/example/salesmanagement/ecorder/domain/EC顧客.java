package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Optional;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 注文に付いてくる EC の顧客。氏名・メール・電話は個人情報なので、文字列表現（ログ）に出さない。
 * 電話は無いことがある。案内の同意は、新規の顧客にするときの案内可否の元になる。
 */
@ValueObject
public record EC顧客(String 氏名, String メール, 電話番号 電話, boolean 案内の同意) {

    private static final Pattern メールの形 = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    private static final int 氏名の上限 = 100;
    private static final int メールの上限 = 254;

    public EC顧客 {
        if (氏名 == null || 氏名.isBlank()) {
            throw new 業務ルール違反("氏名がありません");
        }
        氏名 = 氏名.strip();
        if (氏名.length() > 氏名の上限) {
            throw new 業務ルール違反("氏名は、" + 氏名の上限 + " 文字までです");
        }
        メール = メール == null ? "" : メール.strip();
        if (メール.length() > メールの上限 || !メールの形.matcher(メール).matches()) {
            throw new 業務ルール違反("メールアドレスの形で入力してください");
        }
    }

    public static EC顧客 作る(String 氏名, String メール, String 電話, boolean 案内の同意) {
        電話番号 番号 = 電話 == null || 電話.isBlank() ? null : new 電話番号(電話);
        return new EC顧客(氏名, メール, 番号, 案内の同意);
    }

    public Optional<電話番号> 電話番号() {
        return Optional.ofNullable(電話);
    }

    @Override
    public String toString() {
        return "EC顧客(個人情報は出さない)";
    }
}
