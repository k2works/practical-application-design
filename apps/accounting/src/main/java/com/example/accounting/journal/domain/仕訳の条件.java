package com.example.accounting.journal.domain;

import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 仕訳の条件。
 * 仕訳そのものの項目で絞る条件。摘要は部分一致で、空なら絞らない。
 */
@ValueObject
public record 仕訳の条件(Optional<仕訳の状態> 状態, Optional<仕訳区分> 区分, String 摘要) {
}
