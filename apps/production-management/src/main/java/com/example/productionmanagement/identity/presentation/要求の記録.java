package com.example.productionmanagement.identity.presentation;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** 要求ごとに番号を付けて、結果と所要時間を残す（NFR-O-04）。稼働の確認は残さない。 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
class 要求の記録 extends OncePerRequestFilter {

    private static final Logger LOG = LoggerFactory.getLogger(要求の記録.class);

    private static final String 番号の名前 = "requestId";

    @Override
    protected boolean shouldNotFilter(HttpServletRequest 要求) {
        return 要求.getRequestURI().startsWith("/actuator");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest 要求, HttpServletResponse 応答, FilterChain 次)
            throws ServletException, IOException {
        String 番号 = UUID.randomUUID().toString();
        long 始め = System.nanoTime();
        応答.setHeader("X-Request-Id", 番号);
        MDC.put(番号の名前, 番号);
        try {
            次.doFilter(要求, 応答);
            // クエリには業務の値が入りうるので、書かない。
            LOG.atInfo()
                    .addKeyValue("method", 要求.getMethod())
                    .addKeyValue("path", 要求.getRequestURI())
                    .addKeyValue("status", 応答.getStatus())
                    .addKeyValue("millis", TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - 始め))
                    .log("要求を処理しました");
        } finally {
            MDC.remove(番号の名前);
        }
    }
}
