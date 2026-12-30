package com.example.accounting.period.domain;

import java.time.LocalDateTime;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 締めの操作。
 * だれが、いつ、どの操作をしたか。理由は差し戻しだけが持つ。追記だけの値。
 */
@ValueObject
public record 締めの操作(締め操作 操作, String ログインID, LocalDateTime 操作日時, Optional<差し戻しの理由> 理由) {
}
