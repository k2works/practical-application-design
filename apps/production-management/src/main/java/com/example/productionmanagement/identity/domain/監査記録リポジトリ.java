package com.example.productionmanagement.identity.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 監査記録リポジトリ。 */
@Repository
// 照会のメソッドを後で足すため、関数としては使わない。
@SuppressWarnings("PMD.ImplicitFunctionalInterface")
public interface 監査記録リポジトリ {

    void 記録する(監査記録 記録);
}
