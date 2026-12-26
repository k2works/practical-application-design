package com.example.productionmanagement.master.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Repository;

/** 担当者リポジトリ。 */
@FunctionalInterface
@Repository
public interface 担当者リポジトリ {

    /** 基準日に選べる担当者。退職や異動で止めた人は含めない。 */
    担当者一覧 有効な担当者(LocalDate 基準日);
}
