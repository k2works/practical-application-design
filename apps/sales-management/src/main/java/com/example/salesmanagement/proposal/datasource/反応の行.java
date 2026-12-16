package com.example.salesmanagement.proposal.datasource;

import java.time.LocalDateTime;

/** 反応の追記の 1 行。連番は、その提案の次の番号をデータベースで決める。 */
public record 反応の行(String 提案番号, String 反応, String メモ, LocalDateTime 反応日時) {
}
