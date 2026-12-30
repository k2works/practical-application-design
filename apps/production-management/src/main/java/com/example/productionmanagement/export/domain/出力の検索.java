package com.example.productionmanagement.export.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 出力するデータを読む。 */
@FunctionalInterface
@Repository
public interface 出力の検索 {

    /** 見出しを含まない行。 */
    CSVの表 読む(出力の依頼 依頼);
}
