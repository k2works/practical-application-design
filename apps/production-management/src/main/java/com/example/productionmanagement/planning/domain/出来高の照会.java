package com.example.productionmanagement.planning.domain;

import java.util.Optional;
import java.util.List;
import org.jmolecules.ddd.annotation.Repository;

/** 工程の実績から分かる出来高。実績を持つモジュールが実装する。 */
@Repository
public interface 出来高の照会 {

    出来高一覧 出来高(List<ロット番号> ロット);

    /** 残りを続行できる工順。後の工程が始まっていると、ない。 */
    Optional<Integer> 続行できる工順(生産ロット ロット);

    /** 完了を登録して、残りを続行していない工順。ロットをまとめて読む。 */
    完了工順一覧 終わった工順(List<ロット番号> ロット);
}
