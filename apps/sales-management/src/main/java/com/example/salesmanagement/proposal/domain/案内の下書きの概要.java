package com.example.salesmanagement.proposal.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/** 下書きの一覧の 1 行。件名と、除外した件数だけ。氏名は持たない。 */
@ValueObject
public record 案内の下書きの概要(案内下書き番号 番号, String 件名, LocalDateTime 更新日時, int 除外件数) {
}
