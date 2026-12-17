package com.example.salesmanagement.proposal.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 宛名一覧（印刷用）の 1 行。氏名と、持っている連絡先（電話番号。無ければ空）。顧客マスタに住所の列がないため、
 * 郵便番号・住所は出さない（IT11 Q32）。保存せず、ログ・監査に書かない。
 */
@ValueObject
public record 宛名(String 氏名, String 電話番号) {
}
