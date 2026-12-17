package com.example.salesmanagement.proposal.datasource;

import java.time.LocalDateTime;

/** 下書きの一覧の 1 行。 */
public record 案内下書きの概要の行(String 番号, String 件名, LocalDateTime 更新日時, int 除外件数) {
}
