package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.下書き仕訳;

/**
 * 版のある下書き。
 * 読んだときの版を持ち、ほかの人の更新を上書きしないようにする。
 */
public record 版のある下書き(下書き仕訳 下書き, int 版) {
}
