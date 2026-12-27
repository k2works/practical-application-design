package com.example.productionmanagement.production.application;

import java.time.LocalDateTime;

/** 登録する人の指定。作業日時は、後から入れるときだけで、ふだんは null。 */
public record 完了の受け付け方(boolean 超過を承知, LocalDateTime 作業日時) {
}
