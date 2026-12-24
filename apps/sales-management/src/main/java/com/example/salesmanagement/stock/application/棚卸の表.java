package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.stock.domain.帳簿の一覧;
import com.example.salesmanagement.stock.domain.棚卸;
import java.time.LocalDate;

/**
 * 数える表。棚卸と、今の帳簿と、今日（期限切れの判定に使う）、確定済みかどうか。
 */
public record 棚卸の表(棚卸 棚卸, 帳簿の一覧 帳簿, LocalDate 今日, boolean 確定済み) {
}
