package com.example.salesmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 紐づけ率を前の期間と比べられない理由（US-21）。どちらの期間でも率が出せないときは、今期を先に伝える。
 * 率が出せないのは、販売が 0 件のとき、または取消が販売を上回って分母が 0 以下のとき。
 */
@ValueObject
public enum 比べられない理由 {
    今期の率が出せない,
    前の期間の率が出せない
}
