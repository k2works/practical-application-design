package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.取込の検証結果;
import com.example.accounting.journal.domain.取込番号;
import java.util.Optional;

/** 取り込みの結果。取り込めなければ番号はなく、理由が検証の結果にある。 */
public record 取込の結果(Optional<取込番号> 番号, 取込の検証結果 検証) {
}
