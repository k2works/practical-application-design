package com.example.salesmanagement.security.datasource;

import java.time.LocalDateTime;

/**
 * 利用者マスタの連続失敗の列。
 */
public record 失敗の行(int 連続失敗回数, LocalDateTime ロック日時) {
}
