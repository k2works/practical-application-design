package com.example.accounting.journal.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 取り込めない理由。行は、ファイルの中の行の番号。ファイル全体の理由は 0。 */
@ValueObject
public record 取込の誤り(int 行, String 理由) {
}
