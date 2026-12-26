package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.master.domain.工程コード;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

/** ロットの工程。工順は 1 から数える。 */
@Entity
public record ロット工程(@Identity int 工順, 工程コード 工程コード, 工程の予定 予定) {
}
