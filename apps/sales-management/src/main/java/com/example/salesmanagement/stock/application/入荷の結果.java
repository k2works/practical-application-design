package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.stock.domain.入荷;
import com.example.salesmanagement.stock.domain.在庫ロット;
import java.util.Optional;

/**
 * 入荷を記録した結果。不受領のときは、在庫ロットが無い。
 */
public record 入荷の結果(入荷 入荷, Optional<在庫ロット> 在庫ロット) {
}
