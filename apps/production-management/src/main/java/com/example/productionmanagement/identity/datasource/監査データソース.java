package com.example.productionmanagement.identity.datasource;

import com.example.productionmanagement.identity.domain.監査記録;
import com.example.productionmanagement.identity.domain.監査記録リポジトリ;
import org.springframework.stereotype.Repository;

/** 監査ログのデータソース。 */
@Repository
public class 監査データソース implements 監査記録リポジトリ {

    private final 監査Mapper mapper;

    public 監査データソース(監査Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void 記録する(監査記録 記録) {
        mapper.記録する(記録);
    }
}
