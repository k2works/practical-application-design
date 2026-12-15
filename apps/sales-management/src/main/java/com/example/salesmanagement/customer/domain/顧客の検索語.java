package com.example.salesmanagement.customer.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 顧客を探す入力。1 つの欄から、電話番号の下 4 桁・全桁、会員番号、氏名のどれで探すかを決める（US-08）。
 * 数字だけ（ハイフンは除く）の 4 桁は電話番号の下 4 桁、10〜11 桁は電話番号の全桁とする。
 */
@ValueObject
public record 顧客の検索語(String 値) {

    private static final Pattern 数字だけ = Pattern.compile("[\\d\\s-]+");
    private static final Pattern 数字のみ = Pattern.compile("\\d+");
    private static final int 下の桁数 = 4;

    public 顧客の検索語 {
        String 入力 = 値 == null ? "" : 値.strip();
        if (入力.isEmpty()) {
            throw new 業務ルール違反("電話番号・会員番号・氏名のどれかを入力してください");
        }
        String 数字 = 入力.replaceAll("[\\s-]", "");
        値 = 数字だけ.matcher(入力).matches() && 電話番号らしい(数字) ? 数字 : 入力;
    }

    public 検索の種類 種類() {
        if (!数字のみ.matcher(値).matches() || !電話番号らしい(値)) {
            return 検索の種類.会員番号か氏名;
        }
        return 値.length() == 下の桁数 ? 検索の種類.電話番号の下4桁 : 検索の種類.電話番号;
    }

    private static boolean 電話番号らしい(String 数字) {
        return 数字.length() == 下の桁数 || 数字.length() == 10 || 数字.length() == 11;
    }
}
