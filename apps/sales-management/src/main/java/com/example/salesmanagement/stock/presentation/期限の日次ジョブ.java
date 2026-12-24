package com.example.salesmanagement.stock.presentation;

import com.example.salesmanagement.stock.application.期限の確認;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * 期限の通知の日次ジョブ（US-35）。毎日 6 時（日本時間）に、期限の状態を調べて、状態が変わったロットを通知する。
 * 操作者がいないので、システムの利用者として動く。複数のタスクで動いても、一意制約で二重に通知しない。
 * 失敗はエラーのログに残し、次の日に流し直せる（冪等）。テストでは、自動起動を止める（sales.expiry-job.enabled=false）。
 */
@Component
@EnableScheduling
@ConditionalOnProperty(name = "sales.expiry-job.enabled", havingValue = "true", matchIfMissing = true)
public class 期限の日次ジョブ {

    private static final Logger LOG = LoggerFactory.getLogger(期限の日次ジョブ.class);
    private static final String システム = "system";

    private final 期限の確認 確認;

    public 期限の日次ジョブ(期限の確認 確認) {
        this.確認 = 確認;
    }

    @Scheduled(cron = "${sales.expiry-job.cron:0 0 6 * * *}", zone = "Asia/Tokyo")
    @SuppressWarnings("PMD.AvoidCatchingGenericException")
    public void 実行する() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(システム, "n/a", List.of()));
        try {
            int 通知した = 確認.今日の状態を調べて通知する();
            if (LOG.isInfoEnabled()) {
                LOG.info("期限の確認を終えました。通知したロット={}", 通知した);
            }
        } catch (RuntimeException 失敗) {
            if (LOG.isErrorEnabled()) {
                LOG.error("期限の確認に失敗しました。次の日に流し直せます", 失敗);
            }
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
