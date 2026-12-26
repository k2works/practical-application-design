package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.master.domain.工程の基準;
import com.example.productionmanagement.master.domain.製品コード;

/** 工程表に入れる 1 つの工程。 */
public record 登録する工程(製品コード 製品コード, int 工順, 工程の基準 基準, String 操作者) {
}
