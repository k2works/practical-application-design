package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/** 案内を受け取る希望のある顧客。氏名は表示のためだけに渡し、保存せず、ログ・監査に書かない（IT7 Q11）。 */
@ValueObject
public record 案内可の顧客(顧客番号 顧客番号, String 氏名) {
}
