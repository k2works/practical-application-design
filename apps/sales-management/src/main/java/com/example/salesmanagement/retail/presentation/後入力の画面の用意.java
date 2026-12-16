package com.example.salesmanagement.retail.presentation;

import com.example.salesmanagement.retail.application.店頭の商品の検索;
import com.example.salesmanagement.shared.顧客の氏名の照会;
import com.example.salesmanagement.shared.顧客番号;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * 後入力の画面に出す、商品の選択肢と、顧客番号を確かめるための氏名を用意する。
 * 氏名は表示するだけで、保存せず、ログや監査の備考にも書かない（IT7 Q11、IT8 Q19）。
 */
@Component
class 後入力の画面の用意 {

    private final 店頭の商品の検索 検索;
    private final 顧客の氏名の照会 氏名照会;
    private final Clock 時計;

    後入力の画面の用意(店頭の商品の検索 検索, 顧客の氏名の照会 氏名照会, Clock 時計) {
        this.検索 = 検索;
        this.氏名照会 = 氏名照会;
        this.時計 = 時計;
    }

    List<商品の選択肢> 選択肢() {
        LocalDate 今日 = LocalDate.now(時計);
        return 検索.探す("", "", 今日).店頭の商品(今日)
                .map(商品 -> new 商品の選択肢(
                        商品.商品コード().値(),
                        商品.名称() + "（" + 商品.販売単位().name() + "）"))
                .toList();
    }

    /** 顧客番号の氏名。空欄や、登録のない番号なら空。 */
    Optional<String> 氏名(String 顧客番号の入力) {
        if (顧客番号の入力 == null || 顧客番号の入力.isBlank()) {
            return Optional.empty();
        }
        return 氏名照会.氏名(new 顧客番号(顧客番号の入力.strip()));
    }

    /** 商品の選択肢。値は商品コード。 */
    public record 商品の選択肢(String code, String label) {
    }
}
