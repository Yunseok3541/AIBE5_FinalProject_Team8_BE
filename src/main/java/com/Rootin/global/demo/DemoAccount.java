package com.Rootin.global.demo;

import com.Rootin.domain.user.entity.User;

/**
 * 포트폴리오 시연용 체험 계정.
 *
 * 로그인 화면의 "체험 계정으로 바로 둘러보기" 버튼이 이 계정으로 로그인한다.
 * 여러 방문자가 함께 쓰므로, 계정 자체를 망가뜨리는 기능(탈퇴, 비밀번호 변경)은 막고
 * 매일 새벽 처음 상태로 되돌린다.
 */
public final class DemoAccount {

    public static final String EMAIL = "test@rootin.com";
    public static final String PASSWORD = "test1234";

    private DemoAccount() {
    }

    public static boolean isDemo(User user) {
        return user != null && EMAIL.equalsIgnoreCase(user.getEmail());
    }
}
