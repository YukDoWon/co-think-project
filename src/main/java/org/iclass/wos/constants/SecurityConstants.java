package org.iclass.wos.constants;

/**
 * 보안 관련 상수를 관리하는 클래스
 */
public class SecurityConstants {
    
    /**
     * 계정 잠금 시간(분)
     */
    public static final int LOCK_DURATION_MINUTES = 30;
    
    /**
     * 최대 로그인 실패 허용 횟수
     */
    public static final int MAX_FAIL_COUNT = 5;
    
    /**
     * JWT 관련 상수
     */
    public static final String TOKEN_PREFIX = "Bearer ";
    public static final String ACCESS_TOKEN_COOKIE = "accessToken";
    public static final String REFRESH_TOKEN_COOKIE = "refreshToken";
    public static final String COOKIE_PATH = "/";
    public static final String COOKIE_SAME_SITE = "Lax";
    
    /**
     * 헤더 관련 상수
     */
    public static final String AUTHORIZATION_HEADER = "Authorization";
    
    /**
     * 역할 관련 상수
     */
    public static final String ROLE_PREFIX = "ROLE_";
    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";
    
    /**
     * 인증 상태 메시지
     */
    public static final String AUTH_FAILED_MESSAGE = "인증에 실패했습니다. 로그인이 필요합니다.";
    public static final String INVALID_CREDENTIALS_MESSAGE = "아이디 또는 비밀번호가 일치하지 않습니다.";
    public static final String ACCOUNT_LOCKED_MESSAGE = "계정이 잠금 상태입니다. %d분 후에 다시 시도하세요.";
    public static final String ACCOUNT_DISABLED_MESSAGE = "계정이 비활성화되었습니다. 관리자에게 문의해주세요.";
    public static final String ACCOUNT_EXPIRED_MESSAGE = "계정이 만료되었습니다. 관리자에게 문의해주세요.";
    public static final String CREDENTIALS_EXPIRED_MESSAGE = "비밀번호가 만료되었습니다. 비밀번호를 변경해주세요.";
    public static final String UNAUTHORIZED_MESSAGE = "접근하려면 로그인이 필요합니다.";
    public static final String ACCESS_DENIED_MESSAGE = "해당 기능에 접근할 권한이 없습니다.";
    
    /**
     * 로그인 실패 관련 메시지
     */
    public static final String LOGIN_ATTEMPT_EXCEEDED = "로그인 시도 횟수를 초과했습니다. 계정이 %d분 동안 잠금 상태로 전환됩니다.";
    public static final String REMAINING_ATTEMPTS = "아이디와 패스워드를 확인해주세요. 남은 시도 횟수: %d회";
}