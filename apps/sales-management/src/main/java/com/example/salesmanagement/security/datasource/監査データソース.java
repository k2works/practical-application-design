package com.example.salesmanagement.security.datasource;

import com.example.salesmanagement.security.domain.監査対象の設定;
import com.example.salesmanagement.security.domain.監査記録;
import com.example.salesmanagement.security.domain.監査記録リポジトリ;
import com.example.salesmanagement.shared.監査操作;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

/**
 * 監査ログと監査対象設定のデータソース。
 */
@Repository
public class 監査データソース implements 監査記録リポジトリ {

    private final 監査Mapper mapper;

    public 監査データソース(監査Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void 記録する(監査記録 記録) {
        mapper.追記する(記録);
    }

    @Override
    public 監査対象の設定 監査対象の設定を読む() {
        return new 監査対象の設定(mapper.記録しない操作を読む().stream()
                .map(監査操作::valueOf)
                .collect(Collectors.toSet()));
    }
}
