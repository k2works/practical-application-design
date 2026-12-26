package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 顧客リポジトリ。変えるときは、必ず版を進める。 */
@Repository
public interface 顧客リポジトリ {

    顧客一覧 すべての顧客();

    顧客コード 顧客コードを採番する();

    void 登録する(顧客 顧客);

    /** 開いた後にほかの人が変えていたら、変えずに false を返す。 */
    boolean 内容を変える(顧客コード コード, 顧客の内容 内容, int 既定の番号, int 開いたときの版);

    /** 納品先や製品の対応を変える前に呼ぶ。開いた後にほかの人が変えていたら、false を返す。 */
    boolean 版を進める(顧客コード コード, int 開いたときの版);

    void 納品先を足す(顧客コード コード, 納品先 納品先);

    void 納品先を変える(顧客コード コード, 納品先 納品先);
}
