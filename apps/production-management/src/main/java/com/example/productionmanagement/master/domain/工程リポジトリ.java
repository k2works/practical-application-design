package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 工程リポジトリ。 */
@Repository
public interface 工程リポジトリ {

    /** 順序の順に並ぶ。 */
    工程一覧 すべての工程();

    場所一覧 工程を行う場所();

    工程コード 工程コードを採番する();

    void 登録する(工程 工程);

    /** 開いた後にほかの人が変えていたら、変えずに false を返す。 */
    boolean 内容を変える(工程コード コード, 工程の内容 内容, int 開いたときの版);
}
