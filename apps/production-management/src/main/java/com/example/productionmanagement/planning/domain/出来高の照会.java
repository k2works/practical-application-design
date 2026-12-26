package com.example.productionmanagement.planning.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.Repository;

/** 工程の実績から分かる出来高。実績を持つモジュールが実装する。 */
@Repository
@FunctionalInterface
public interface 出来高の照会 {

    出来高一覧 出来高(List<ロット番号> ロット);
}
