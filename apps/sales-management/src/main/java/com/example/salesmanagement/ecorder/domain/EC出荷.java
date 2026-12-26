package com.example.salesmanagement.ecorder.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/** EC 注文の出荷の記録。配送業者が付けた配送番号と、決めた配送方法、出荷した日時。 */
@ValueObject
public record EC出荷(EC注文番号 注文, 配送方法 配送方法, 配送番号 配送番号, LocalDateTime 出荷日時) {
}
