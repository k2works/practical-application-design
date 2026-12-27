package com.example.productionmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/** 監視の出来事を残す窓口。利用者が入力した値は渡さない（NFR-S-22）。 */
@Service
@FunctionalInterface
public interface 監視の記録 {

    void 残す(監視の出来事 出来事);
}
