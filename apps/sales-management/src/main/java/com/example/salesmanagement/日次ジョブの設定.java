package com.example.salesmanagement;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 定期実行（{@code @Scheduled}）を有効にする。個々のジョブのクラスではなく、ここで 1 回だけ有効にする。
 * ジョブを無効にする設定（例：sales.expiry-job.enabled=false）が、ほかの定期実行を止めないようにするため。
 */
@Configuration
@EnableScheduling
class 日次ジョブの設定 {
}
