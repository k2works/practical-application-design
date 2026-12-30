package com.example.productionmanagement.demand.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Repository;

/** 能力計画の材料を、生産ロットと標準工程から読む。 */
@Repository
@FunctionalInterface
public interface 能力の材料の照会 {

    能力の材料 読む(LocalDate 今週, LocalDate 今月);
}
