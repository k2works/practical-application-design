package com.example.salesmanagement.stock.datasource;
import java.time.LocalDate;

/**
 * 引当候補の 1 行。ロット番号・期限・残数（入出庫履歴から導いた数）。
 */
public record 引当候補の行(String ロット番号, LocalDate 期限, int 残数) {
}
