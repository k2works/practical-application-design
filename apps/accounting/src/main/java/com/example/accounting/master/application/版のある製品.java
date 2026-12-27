package com.example.accounting.master.application;

import com.example.accounting.master.domain.製品;

/**
 * 版のある製品。
 * 読んだときの版を持ち、ほかの人の更新を上書きしないようにする。
 */
public record 版のある製品(製品 製品, int 版) {
}
