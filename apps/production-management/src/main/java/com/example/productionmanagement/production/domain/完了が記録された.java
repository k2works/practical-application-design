package com.example.productionmanagement.production.domain;

import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 工程の完了が記録された。訂正のときは、直した元の実績番号を持つ。 */
@ValueObject
public record 完了が記録された(実績番号 実績, Optional<実績番号> 訂正元) {
}
