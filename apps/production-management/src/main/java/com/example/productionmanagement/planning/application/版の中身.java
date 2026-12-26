package com.example.productionmanagement.planning.application;

import com.example.productionmanagement.planning.domain.計画差分;
import com.example.productionmanagement.planning.domain.ロット一覧;
import com.example.productionmanagement.planning.domain.計画の版;

/** 確定した版と、その版に載ったロット。 */
public record 版の中身(計画の版 版, 計画差分 差分, ロット一覧 ロット) {
}
