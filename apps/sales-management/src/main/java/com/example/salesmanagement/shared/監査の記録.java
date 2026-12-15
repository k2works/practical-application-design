package com.example.salesmanagement.shared;

import com.example.salesmanagement.shared.annotation.livingdocument.MustSee;
import org.jmolecules.ddd.annotation.Service;

/**
 * 業務の操作を監査ログに残す窓口（US-25）。業務がコミットした後に記録し、記録の失敗は業務に伝えない。
 */
@MustSee(topic = MustSee.題材.監査, description = "業務のコンテキストが知るのはこの口だけ。記録の仕組みはセキュリティの側にある。")
@Service
@FunctionalInterface
public interface 監査の記録 {

    void 記録する(監査操作 操作, 記録の対象 対象, String 備考);
}
