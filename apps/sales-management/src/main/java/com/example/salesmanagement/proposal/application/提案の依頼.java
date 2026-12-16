package com.example.salesmanagement.proposal.application;

import com.example.salesmanagement.proposal.domain.反応の記録;
import com.example.salesmanagement.proposal.domain.提案の内容;
import com.example.salesmanagement.shared.顧客番号;
import java.util.UUID;

/** 提案を記録する依頼。端末が発行した記録要求 ID を持つ。 */
public record 提案の依頼(UUID 記録要求ID, 顧客番号 顧客, 提案の内容 内容, 反応の記録 最初の反応) {
}
