package com.example.accounting.security.datasource;

import org.apache.ibatis.annotations.Mapper;

/**
 * 監査ログの SQL。
 */
@Mapper
public interface 監査ログMapper {

    /** 残した行の番号を、行に入れる。 */
    void 変更を足す(変更ログの行 行);

    void 監査を足す(監査ログの行 行);
}
