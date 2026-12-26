package com.example.productionmanagement.master.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Repository;

/** 設備リポジトリ。 */
@Repository
public interface 設備リポジトリ {

    設備一覧 すべての設備();

    /** 同じコードの設備があれば、登録せずに false を返す。 */
    boolean 登録する(設備 設備);

    /** 開いた後にほかの人が変えていたら、変えずに false を返す。属する工程は変えない。 */
    boolean 内容を変える(設備コード コード, 設備の内容 内容, int 開いたときの版);

    void 停止する(設備コード コード, LocalDate 停止日);

    void 再開する(設備コード コード);
}
