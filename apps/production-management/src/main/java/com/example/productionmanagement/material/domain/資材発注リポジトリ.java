package com.example.productionmanagement.material.domain;

import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Repository;

/** 資材発注リポジトリ。 */
@Repository
public interface 資材発注リポジトリ {

    発注番号 発注番号を採番する(LocalDate 発注日);

    /** 同じ画面から 2 度届いた発注は、何もせず false を返す。 */
    boolean 登録する(発注番号 番号, 発注の内容 内容, 確定要求ID 要求);

    資材発注一覧 すべての発注();

    /** 開いたときの版のままで、入荷のない発注なら取り消す。できなければ false を返す。 */
    boolean 取り消す(発注番号 番号, int 開いたときの版);

    /** 開いたときの版のままなら、入荷を記録して状態を進める。先に変えられていれば false を返す。 */
    boolean 入荷する(資材発注 発注, 発注数量 入荷, 発注の状態 次の状態);
}
