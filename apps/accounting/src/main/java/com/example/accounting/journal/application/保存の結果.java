package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.下書き仕訳;

/**
 * 保存の結果。
 * 再送のときは、前に保存した下書きを返す。
 */
public record 保存の結果(下書き仕訳 下書き, int 版, boolean 新しく保存した) {
}
