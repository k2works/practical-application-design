package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/**
 * マスタの変更前後の値を、変更履歴に残す窓口（US-02）。業務と同じトランザクションで記録する。
 * 変更履歴データはコンテキストをまたぐ表なので、業務のコンテキストが知るのはこの口だけ。
 */
@Service
@FunctionalInterface
public interface 変更履歴の記録 {

    /** 変更前後の値は JSON の文字列。追加なら変更前は null。 */
    void 記録する(記録の対象 対象, 変更の種類 種類, String 変更前, String 変更後);
}
