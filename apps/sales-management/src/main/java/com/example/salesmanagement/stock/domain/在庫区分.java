package com.example.salesmanagement.stock.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 在庫区分。入荷で受け入れるのは原料、補充入庫（完成入庫）で作るのは製品。仕掛品は製造（Phase 3）で足す。
 */
@ValueObject
public enum 在庫区分 {
    原料, 製品
}
