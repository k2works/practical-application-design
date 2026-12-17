package com.example.salesmanagement.proposal.domain;

import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 案内の対象として抽出された顧客。氏名と電話番号は表示のためだけに持ち、保存せず、ログ・監査に書かない（IT7 Q11）。
 * 最終購入日と来店回数は、除外を判断する材料として、氏名と並べて見せる。電話番号は、宛名一覧だけに出す。
 */
@ValueObject
public record 抽出された顧客(顧客番号 顧客番号, String 氏名, String 電話番号, LocalDate 最終購入日, int 来店回数) {

    /** 電話番号を持たない顧客。 */
    public 抽出された顧客(顧客番号 顧客番号, String 氏名, LocalDate 最終購入日, int 来店回数) {
        this(顧客番号, 氏名, null, 最終購入日, 来店回数);
    }
}
