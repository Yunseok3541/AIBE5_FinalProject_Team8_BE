package com.Rootin.global.demo;

import com.Rootin.global.config.seeder.TilSeeder;
import com.Rootin.global.config.seeder.UserPotSeeder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * 체험 계정을 처음 상태로 되돌린다.
 *
 * 1. 체험 계정 한 명의 데이터만 외래 키 순서대로 지운다 (다른 사용자 데이터는 건드리지 않는다).
 * 2. 앱 시작 때 쓰는 것과 같은 시더(UserPotSeeder → TilSeeder)로 다시 채운다.
 *
 * 한 트랜잭션이라, 다시 채우다 실패하면 삭제까지 모두 취소되어 체험 계정이 사라지지 않는다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DemoAccountResetService {

    /** 지우는 순서. 앞의 테이블이 뒤의 테이블을 참조한다. 모든 문장의 ? 는 체험 계정 user id. */
    static final List<String> WIPE_STATEMENTS = List.of(
            "DELETE FROM ai_result_til WHERE user_id = ?"
                    + " OR AIResult_id IN (SELECT id FROM ai_results WHERE user_id = ?)"
                    + " OR post_id IN (SELECT id FROM posts WHERE user_id = ?)",
            "DELETE FROM ai_results WHERE user_id = ?",
            "DELETE FROM til_tag WHERE til_id IN (SELECT id FROM posts WHERE user_id = ?)",
            "DELETE FROM til_images WHERE post_id IN (SELECT id FROM posts WHERE user_id = ?)",
            "DELETE FROM watering_log WHERE user_id = ?",
            "DELETE FROM til WHERE post_id IN (SELECT id FROM posts WHERE user_id = ?)",
            "DELETE FROM plant_item WHERE user_id = ?",
            "DELETE FROM plant_collection WHERE user_id = ?",
            "DELETE FROM pot WHERE user_id = ?",
            "DELETE FROM posts WHERE user_id = ?",
            "DELETE FROM point_log WHERE user_id = ?",
            "DELETE FROM refresh_tokens WHERE user_id = ?",
            "DELETE FROM til_templates WHERE user_id = ?",
            "DELETE FROM users WHERE id = ?"
    );

    private final JdbcTemplate jdbcTemplate;
    private final UserPotSeeder userPotSeeder;
    private final TilSeeder tilSeeder;

    @Transactional
    public void reset() {
        List<Long> ids = jdbcTemplate.queryForList(
                "SELECT id FROM users WHERE email = ?", Long.class, DemoAccount.EMAIL);

        for (Long userId : ids) {
            for (String sql : WIPE_STATEMENTS) {
                int placeholders = (int) sql.chars().filter(c -> c == '?').count();
                Object[] args = new Object[placeholders];
                Arrays.fill(args, userId);
                jdbcTemplate.update(sql, args);
            }
        }

        userPotSeeder.seed().ifPresent(tilSeeder::seed);
        log.info("[DemoAccountReset] 체험 계정 초기화 완료 (지운 계정 {}개 → 새로 시드)", ids.size());
    }
}
