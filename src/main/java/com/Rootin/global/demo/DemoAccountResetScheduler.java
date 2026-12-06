package com.Rootin.global.demo;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 매일 새벽 체험 계정을 처음 상태로 되돌린다 (기본 04:30, 한국 시간).
 *
 * 여러 방문자가 같은 계정으로 화분을 지우거나 이름을 바꿔도, 다음 날에는 깨끗한 상태로 시작한다.
 * demo.reset.cron 으로 시간을 바꿀 수 있고, demo.reset.on-startup=true 면 앱 시작 직후에도 한 번 실행한다.
 */
@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class DemoAccountResetScheduler {

    private final DemoAccountResetService resetService;

    @Value("${demo.reset.on-startup:false}")
    private boolean resetOnStartup;

    @Scheduled(cron = "${demo.reset.cron:0 30 4 * * *}", zone = "Asia/Seoul")
    public void resetDaily() {
        runSafely();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void resetOnStartupIfEnabled() {
        if (resetOnStartup) {
            runSafely();
        }
    }

    private void runSafely() {
        try {
            resetService.reset();
        } catch (RuntimeException e) {
            // 실패하면 트랜잭션이 되돌려져 체험 계정은 이전 상태 그대로 남는다.
            log.error("[DemoAccountReset] 체험 계정 초기화 실패 — 이전 상태 유지", e);
        }
    }
}
