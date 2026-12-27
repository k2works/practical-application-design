package com.example.accounting.master.application;

import com.example.accounting.master.domain.取引先;

/**
 * 版のある取引先。
 * 読んだときの版を持ち、ほかの人の更新を上書きしないようにする。
 */
public record 版のある取引先(取引先 相手, int 版) {
}
