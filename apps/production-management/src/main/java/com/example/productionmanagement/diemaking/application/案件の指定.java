package com.example.productionmanagement.diemaking.application;

import com.example.productionmanagement.diemaking.domain.案件番号;

/** 操作する案件と、画面を開いたときの版。 */
public record 案件の指定(案件番号 番号, int 版) {
}
