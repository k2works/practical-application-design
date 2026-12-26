package com.example.productionmanagement.planning.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/** いつ、誰が確定したか。 */
@ValueObject
public record 確定の証(LocalDateTime 日時, String 確定者) {
}
