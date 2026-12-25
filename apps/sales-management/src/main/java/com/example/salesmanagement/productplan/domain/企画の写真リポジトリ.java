package com.example.salesmanagement.productplan.domain;

import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 試作の写真の保管庫。追記だけで、1 つの試作に 1 枚まで。写真は、直前に記録した試作に添える。
 */
@Repository
public interface 企画の写真リポジトリ {

    /** 直前に記録した試作の写真として残す。試作の記録と同じ取引の中で使う。 */
    void 写真を残す(企画番号 番号, 試作の写真 写真);

    /** 試作の連番（企画の中で、記録の古い順に 1 から）の写真。 */
    Optional<試作の写真> 写真を探す(企画番号 番号, int 試作の連番);

    写真のある試作の一覧 写真のある試作(企画番号 番号);
}
