package com.example.salesmanagement.stock.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 画面に出す期限の通知 1 件。どのロットが、いつ、どの状態になったか。既読は、いま操作している利用者にとっての既読。
 */
@ValueObject
public record 通知の行(long 通知ID, ロットの鍵 ロット, 保管場所 場所, 期限の状態 状態, LocalDate 通知日, 期限 期限, boolean 既読) {
}
