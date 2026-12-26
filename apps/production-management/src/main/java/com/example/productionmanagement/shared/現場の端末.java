package com.example.productionmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/** いま使っている端末（US-39）。共用端末なら、直前に登録した担当者を、次の登録の既定にする。 */
@Service
public interface 現場の端末 {

    /** 入力された担当者がなければ、共用端末では直前の担当者を選んでおく。 */
    担当者の欄 担当者の欄(選べる人の一覧 人, String 入力);

    /** 登録できたときに呼ぶ。個人のログインでは、何も覚えない。 */
    void 担当者を覚える(String 担当者コード);
}
