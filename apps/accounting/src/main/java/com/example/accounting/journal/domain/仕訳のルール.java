package com.example.accounting.journal.domain;

import org.jmolecules.ddd.annotation.Service;

/**
 * 仕訳のルール。
 * 確定してよいかを、1 つの観点で判定する。
 */
@Service
@FunctionalInterface
interface 仕訳のルール {

    判定結果 判定する(仕訳の内容 内容);
}
