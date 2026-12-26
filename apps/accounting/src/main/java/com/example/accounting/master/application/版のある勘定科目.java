package com.example.accounting.master.application;

import com.example.accounting.master.domain.勘定科目;

/**
 * 版のある勘定科目。
 * 読んだときの版を持ち、ほかの人の更新を上書きしないようにする。
 */
public record 版のある勘定科目(勘定科目 科目, int 版) {
}
