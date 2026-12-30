package com.example.accounting.period.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 締めの操作。
 * だれが、いつ、どの操作をしたか。追記だけの値。
 */
@ValueObject
public record 締めの操作(締め操作 操作, String ログインID, LocalDateTime 操作日時) {
}
