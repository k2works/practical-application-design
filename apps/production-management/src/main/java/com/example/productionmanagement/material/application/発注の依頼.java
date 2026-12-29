package com.example.productionmanagement.material.application;

import com.example.productionmanagement.material.domain.発注数量;
import com.example.productionmanagement.material.domain.資材コード;
import java.time.LocalDate;
import java.util.Optional;

/** 画面で入力した発注の依頼。納期がなければ、調達日数から決める。 */
public record 発注の依頼(資材コード 資材, 発注数量 数量, Optional<LocalDate> 納期) {
}
