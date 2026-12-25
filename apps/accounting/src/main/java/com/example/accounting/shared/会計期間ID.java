package com.example.accounting.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 会計期間 ID。
 * 決算期と月度の組。
 */
@ValueObject
public record 会計期間ID(決算期 決算期, 月度 月度) {
}
