package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.master.domain.工程コード;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

/** ロットの工程。工順は 1 から数える。予定日、設備、段取順は Bolt 1-3-2 で足す。 */
@Entity
public record ロット工程(@Identity int 工順, 工程コード 工程コード) {
}
