package com.example.salesmanagement.shared;

import java.util.List;
import org.jmolecules.ddd.annotation.Service;

/**
 * 顧客が最後に来店した日（店頭販売を確定した日）の窓口。販売の記録は retail が持つので、
 * 顧客のコンテキストが知るのはこの口だけ（ADR-015）。候補の件数によらず 1 回の照会で取る。
 */
@Service
@FunctionalInterface
public interface 最終来店日の照会 {
    最終来店日の集まり 照会する(List<顧客番号> 顧客番号の一覧);
}
