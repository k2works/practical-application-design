package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/**
 * 業務の操作を監査ログに残す窓口（US-25）。業務がコミットした後に記録し、記録の失敗は業務に伝えない。
 */
@Service
@FunctionalInterface
public interface 監査の記録 {

    void 記録する(監査操作 操作, 記録の対象 対象, String 備考);
}
