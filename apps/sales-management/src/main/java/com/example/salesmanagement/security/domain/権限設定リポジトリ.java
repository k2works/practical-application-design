package com.example.salesmanagement.security.domain;

import org.jmolecules.ddd.annotation.Repository;

/**
 * 役割と操作の対応の保管庫。
 */
@Repository
@FunctionalInterface
public interface 権限設定リポジトリ {

    役割操作権限 役割操作権限を読む();
}
