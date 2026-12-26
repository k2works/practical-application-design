package com.example.productionmanagement.sales.application;

import com.example.productionmanagement.sales.domain.取込の明細一覧;
import com.example.productionmanagement.sales.domain.取込の検証;

/** 取り込む前に、画面に示すこと。 */
public record 発注ファイルの確認(
        取込の検証 検証, boolean 取込済み, boolean 同じ発注日がある, 取込の明細一覧 新しい行, 取込の明細一覧 数量の違う行) {
}
