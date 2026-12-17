package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 案内を受け取る希望のある顧客。氏名と電話番号は表示のためだけに渡し、保存せず、ログ・監査に書かない（IT7 Q11）。
 * 電話番号は、宛名一覧（印刷用）のために持つ。顧客が電話番号を登録していないときは、null。
 */
@ValueObject
public record 案内可の顧客(顧客番号 顧客番号, String 氏名, String 電話番号) {

    /** 電話番号を渡さない顧客。 */
    public 案内可の顧客(顧客番号 顧客番号, String 氏名) {
        this(顧客番号, 氏名, null);
    }
}
