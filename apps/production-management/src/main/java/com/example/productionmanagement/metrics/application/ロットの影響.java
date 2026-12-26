package com.example.productionmanagement.metrics.application;

import com.example.productionmanagement.metrics.domain.仕上見込み;
import com.example.productionmanagement.metrics.domain.工程の進捗一覧;
import com.example.productionmanagement.metrics.domain.影響する受注明細一覧;

/** 遅れたロットが、どの受注と工程に響くか。 */
public record ロットの影響(工程の進捗一覧 工程, 影響する受注明細一覧 受注, 仕上見込み 見込み) {
}
