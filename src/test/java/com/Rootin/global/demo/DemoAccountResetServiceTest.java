package com.Rootin.global.demo;

import com.Rootin.global.config.seeder.TilSeeder;
import com.Rootin.global.config.seeder.UserPotSeeder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class DemoAccountResetServiceTest {

    @InjectMocks
    private DemoAccountResetService service;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private UserPotSeeder userPotSeeder;

    @Mock
    private TilSeeder tilSeeder;

    @Test
    @DisplayName("체험 계정이 있으면 그 계정 데이터만 순서대로 지운 뒤(users가 마지막) 다시 시드한다")
    void reset_wipesDemoUserThenReseeds() {
        given(jdbcTemplate.queryForList(anyString(), eq(Long.class), eq(DemoAccount.EMAIL))).willReturn(List.of(7L));
        given(userPotSeeder.seed()).willReturn(Optional.empty());

        service.reset();

        InOrder order = inOrder(jdbcTemplate, userPotSeeder);
        for (String sql : DemoAccountResetService.WIPE_STATEMENTS) {
            order.verify(jdbcTemplate).update(eq(sql), any(Object[].class));
        }
        order.verify(userPotSeeder).seed();
    }

    @Test
    @DisplayName("모든 삭제 문장은 체험 계정 id 하나로만 범위를 좁히고, 마지막은 users 삭제다")
    void wipeStatements_areScopedToOneUser() {
        List<String> statements = DemoAccountResetService.WIPE_STATEMENTS;
        assertThat(statements).allSatisfy(sql -> assertThat(sql).contains("?"));
        assertThat(statements.get(statements.size() - 1)).isEqualTo("DELETE FROM users WHERE id = ?");
    }

    @Test
    @DisplayName("체험 계정이 없으면 아무것도 지우지 않고 새로 시드만 한다")
    void reset_withoutDemoUser_onlySeeds() {
        given(jdbcTemplate.queryForList(anyString(), eq(Long.class), eq(DemoAccount.EMAIL))).willReturn(List.of());
        given(userPotSeeder.seed()).willReturn(Optional.empty());

        service.reset();

        verify(jdbcTemplate, never()).update(anyString(), any(Object[].class));
        verify(userPotSeeder).seed();
    }
}
