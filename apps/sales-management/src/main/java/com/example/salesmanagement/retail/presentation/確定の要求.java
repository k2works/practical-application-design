package com.example.salesmanagement.retail.presentation;

import com.example.salesmanagement.retail.domain.下書き;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.List;
import java.util.UUID;

/**
 * 確定で受け取る内容。
 */
public record 確定の要求(UUID requestId, List<下書きの要求.行> lines) {

    public 確定の要求 {
        lines = lines == null ? List.of() : List.copyOf(lines);
        if (requestId == null) {
            throw new 業務ルール違反("確定要求 ID がありません");
        }
    }

    public 下書き 下書き() {
        return new 下書きの要求(lines).下書き();
    }
}
