package com.example.salesmanagement.testsupport;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.springframework.security.core.context.SecurityContextHolder;

/** 同じ処理を、同時に始めて競わせる。呼び出し側と同じ利用者で動かし、成功した数を返す。 */
public final class 同時に実行する {

    private 同時に実行する() {
    }

    /** 処理が例外なく終わった数。例外は失敗として数える。 */
    public static long 成功した数(int 本数, Runnable 処理) throws InterruptedException {
        return 本数 - 失敗(本数, 処理).size();
    }

    /**
     * 処理が例外なく終わった数。業務ルール違反（利用者に直せる失敗）は、想定どおりの失敗として数える。
     * それ以外の例外（制約違反の素通し、デッドロックなど）が出たら、テストを失敗させる。
     */
    public static long 業務上の失敗だけを許して成功した数(int 本数, Runnable 処理) throws InterruptedException {
        List<Throwable> 失敗 = 失敗(本数, 処理);
        失敗.stream()
                .filter(原因 -> !(原因 instanceof 業務ルール違反))
                .findFirst()
                .ifPresent(原因 -> {
                    throw new AssertionError("業務ルール違反以外の失敗が出ました", 原因);
                });
        return 本数 - 失敗.size();
    }

    private static List<Throwable> 失敗(int 本数, Runnable 処理) throws InterruptedException {
        var 認証 = SecurityContextHolder.getContext().getAuthentication();
        var 揃う = new CyclicBarrier(本数);
        Callable<Boolean> 仕事 = () -> {
            SecurityContextHolder.getContext().setAuthentication(認証);
            try {
                揃う.await();
                処理.run();
                return true;
            } finally {
                SecurityContextHolder.clearContext();
            }
        };
        List<Throwable> 失敗 = new ArrayList<>();
        try (var 実行者 = Executors.newFixedThreadPool(本数)) {
            for (Future<Boolean> 結果 : 実行者.invokeAll(Collections.nCopies(本数, 仕事))) {
                失敗の原因(結果).ifPresent(失敗::add);
            }
        }
        return 失敗;
    }

    private static java.util.Optional<Throwable> 失敗の原因(Future<Boolean> 結果) {
        try {
            結果.get();
            return java.util.Optional.empty();
        } catch (ExecutionException 失敗) {
            return java.util.Optional.of(失敗.getCause());
        } catch (InterruptedException 中断) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(中断);
        }
    }
}
