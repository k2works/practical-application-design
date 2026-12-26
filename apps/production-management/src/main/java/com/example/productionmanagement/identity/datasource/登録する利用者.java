package com.example.productionmanagement.identity.datasource;

/** 利用者マスタに書く値。変更のときは、共用端末とハッシュを使わない。 */
public record 登録する利用者(
        String loginId, String name, String department, boolean shared, String hash, String operator) {
}
