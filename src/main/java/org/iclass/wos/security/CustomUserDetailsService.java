package org.iclass.wos.security;

import org.iclass.wos.constants.SecurityConstants;
import org.iclass.wos.dto.LoginFailureDto;
import org.iclass.wos.dto.UserAccountDto;
import org.iclass.wos.mapper.LoginSecurityMapper;
import org.iclass.wos.mapper.UserAccountMapper;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    
    private final UserAccountMapper userAccountMapper;
    private final LoginSecurityMapper loginSecurityMapper;
    
    // 계정 잠금 해제 시간 
    private static final int LOCK_MINUTES = SecurityConstants.LOCK_DURATION_MINUTES;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAccountDto user = userAccountMapper.findById(username);
        
        if (user == null) {
            log.warn("사용자를 찾을 수 없음: {}", username);
            throw new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + username);
        }
        
        // 1. 계정 활성화 상태 확인 (USERS 테이블의 status 필드)
        boolean enabled = "Y".equals(user.getStatus());
        
        // 2. 계정 잠금 상태 확인 (LOGIN_FAILURE 테이블)
        boolean accountNonLocked = true;
        LoginFailureDto failure = loginSecurityMapper.getLoginFailure(username);
        
        if (failure != null && failure.isLocked()) {
            // 잠금 시간이 지났는지 확인
            if (failure.getLockTime() != null) {
                long elapsedMinutes = ChronoUnit.MINUTES.between(failure.getLockTime(), LocalDateTime.now());
                // 잠금 시간이 아직 지나지 않았으면 계정은 잠긴 상태
                accountNonLocked = elapsedMinutes >= LOCK_MINUTES;
                
                // 자동 잠금 해제 로직 (선택적으로 포함 가능)
                if (accountNonLocked && failure.isLocked()) {
                    log.info("계정 잠금 자동 해제: 사용자 ID={}, 경과 시간={}분", username, elapsedMinutes);
                    // 여기서 잠금 해제 처리 로직 호출 가능 (선택 사항)
                }
            } else {
                accountNonLocked = false;
            }
        }
        
        // 3 & 4. 현재 시스템에서 명시적으로 관리되지 않는 상태들
        // 필요 시 DB 스키마 확장 가능
        boolean accountNonExpired = true;  // 계정 만료 여부
        boolean credentialsNonExpired = true;  // 자격 증명(비밀번호) 만료 여부
        
        log.debug("사용자 인증 상태 로드: id={}, enabled={}, accountNonLocked={}", 
                 username, enabled, accountNonLocked);
        
        // 롬복 빌더 패턴 적용
        return CustomUserDetails.builder()
        .username(user.getId())
        .nickname(user.getNickname())
        .password(user.getPassword())
        .authorities(Collections.singletonList(new SimpleGrantedAuthority(SecurityConstants.ROLE_PREFIX + user.getRole())))
        .enabled(enabled)
        .accountNonExpired(accountNonExpired)
        .accountNonLocked(accountNonLocked)
        .credentialsNonExpired(credentialsNonExpired)
        .build();
    }
}