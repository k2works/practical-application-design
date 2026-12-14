package com.example.salesmanagement.retail.domain;

import java.util.Optional;
import java.util.UUID;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 店頭販売の記録。
 */
@Repository
public interface 店頭販売リポジトリ {

    void 登録する(店頭販売 店頭販売);

    Optional<記録した販売> 探す(UUID 確定要求ID);
}
