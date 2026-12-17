package com.example.salesmanagement.customer.domain;

import com.example.salesmanagement.shared.顧客番号;
import org.jmolecules.ddd.annotation.Repository;

/** ギフト送付先の保管庫。顧客ごとに、番号を付けて持つ。 */
@Repository
public interface ギフト送付先リポジトリ {

    /** 顧客のギフト送付先（無効なものを含む）。番号の順。 */
    ギフト送付先の集まり 顧客の送付先(顧客番号 顧客);

    /** 次の番号を付けて足す。有効な件数が上限なら足さず false。同時に足して番号が重なったときは、例外になる。 */
    boolean 足す(顧客番号 顧客, 宛名 宛名, 住所 住所, 電話番号 電話);

    /** 宛名・住所・電話番号を直す。その番号の有効な送付先がなければ false。 */
    boolean 直す(顧客番号 顧客, int 番号, ギフト送付先 内容);

    /** 無効にする。その番号の有効な送付先がなければ false。 */
    boolean 無効にする(顧客番号 顧客, int 番号);

    /** 無効にした送付先を戻す。その番号の無効な送付先がない、または有効な件数が上限なら false。 */
    boolean 戻す(顧客番号 顧客, int 番号);
}
