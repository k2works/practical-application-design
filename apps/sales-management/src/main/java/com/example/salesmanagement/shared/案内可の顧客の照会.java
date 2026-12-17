package com.example.salesmanagement.shared;

import java.util.List;
import org.jmolecules.ddd.annotation.Service;

/**
 * 案内可の顧客の窓口。案内可否と氏名は customer が持つので、案内の抽出（proposal）が知るのはこの口だけ（ADR-017）。
 * 案内可の判定は、この口の 1 か所だけにする。
 */
@Service
@FunctionalInterface
public interface 案内可の顧客の照会 {

    /** 候補のうち、案内可の顧客だけ。候補に無い顧客、案内不可の顧客、存在しない番号は含まない。顧客番号の順。 */
    案内可の顧客の集まり 絞る(List<顧客番号> 候補);
}
