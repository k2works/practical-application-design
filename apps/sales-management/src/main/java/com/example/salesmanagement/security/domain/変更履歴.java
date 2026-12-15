package com.example.salesmanagement.security.domain;

import com.example.salesmanagement.shared.変更の種類;
import com.example.salesmanagement.shared.記録の対象;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/** マスタの 1 件の変更。変更前後の値は JSON の文字列。 */
@ValueObject
public record 変更履歴(記録の対象 対象, 変更の種類 種類, LocalDateTime 日時, String 変更者, String 変更前, String 変更後) {
}
