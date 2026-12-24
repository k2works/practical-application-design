package com.example.salesmanagement.stock.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 引当の状態。履歴から導く（列には持たない）。
 */
@ValueObject
public enum 引当の状態 {
    引当済み, 出庫済, 取消
}
