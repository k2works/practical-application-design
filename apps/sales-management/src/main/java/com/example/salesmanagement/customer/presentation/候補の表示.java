package com.example.salesmanagement.customer.presentation;

import com.example.salesmanagement.customer.domain.顧客;
import com.example.salesmanagement.customer.domain.顧客識別;

/** 候補の 1 行。電話番号は下 4 桁だけを出す。 */
public record 候補の表示(String 顧客番号, String 氏名, String 会員番号, String 電話の下四桁) {

    private static final int 下の桁数 = 4;
    private static final String 無し = "-";

    static 候補の表示 から(顧客 顧客) {
        顧客識別 識別 = 顧客.識別();
        return new 候補の表示(顧客.顧客番号().値(), 顧客.顧客名().値(), 会員番号の表示(識別), 電話番号の下四桁(識別));
    }

    private static String 会員番号の表示(顧客識別 識別) {
        if (識別.会員番号() == null) {
            return 無し;
        }
        return 識別.会員番号().値();
    }

    private static String 電話番号の下四桁(顧客識別 識別) {
        if (識別.電話番号() == null) {
            return 無し;
        }
        String 値 = 識別.電話番号().値();
        return 値.substring(値.length() - 下の桁数);
    }
}
