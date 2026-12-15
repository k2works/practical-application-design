package com.example.salesmanagement.security.domain;

import org.jmolecules.ddd.annotation.Repository;

/**
 * 監査ログの保管庫。記録は追記だけを行う。
 */
@Repository
public interface 監査記録リポジトリ {

    void 記録する(監査記録 記録);

    監査対象の設定 監査対象の設定を読む();
}
