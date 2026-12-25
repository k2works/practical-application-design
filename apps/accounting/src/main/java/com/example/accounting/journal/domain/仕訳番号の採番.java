package com.example.accounting.journal.domain;

import com.example.accounting.shared.操作者;
import com.example.accounting.shared.決算期;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 仕訳番号の採番。
 * 確定と同じトランザクションで番号を進める。確定が失敗すれば番号も戻る。
 */
@Repository
@FunctionalInterface
public interface 仕訳番号の採番 {

    仕訳番号 次の番号(決算期 年度, 操作者 操作者);
}
