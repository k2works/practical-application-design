package com.example.salesmanagement.shared;

import java.util.Optional;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.Service;

/**
 * 顧客の窓口（US-37）。顧客の登録と照会は customer が持つので、EC 注文が知るのはこの口だけ。
 * 登録は、顧客の登録と同じ規則（同じ電話番号の顧客がいれば断る）で行う。
 */
@Service
public interface 顧客の窓口 {

    /** その番号の顧客が、いるか。 */
    boolean 実在する(顧客番号 顧客);

    /** 電話番号が同じ顧客の番号。重複の候補を探すのに使う。 */
    Stream<顧客番号> 電話で探す(String 電話番号);

    /** 画面に出す見え方。電話番号は一部を伏せる。顧客がいなければ空。 */
    Optional<顧客の表示> 表示(顧客番号 顧客);

    /** 顧客を登録して、顧客番号を返す。案内を希望しなければ、案内は不可。規則に合わなければ、理由つきで断る。 */
    顧客番号 登録する(String 氏名, String 電話番号, boolean 案内を希望);
}
