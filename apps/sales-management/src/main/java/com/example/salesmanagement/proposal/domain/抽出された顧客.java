package com.example.salesmanagement.proposal.domain;

import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 案内の対象として抽出された顧客。氏名は表示のためだけに持ち、保存せず、ログ・監査に書かない（IT7 Q11）。
 * 最終購入日と来店回数は、除外を判断する材料として、氏名と並べて見せる。
 */
@ValueObject
public record 抽出された顧客(顧客番号 顧客番号, String 氏名, LocalDate 最終購入日, int 来店回数) {
}
