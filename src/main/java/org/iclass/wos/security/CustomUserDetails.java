package org.iclass.wos.security;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Collection;

@Getter
@ToString(exclude = "password")
@Builder
@AllArgsConstructor
public class CustomUserDetails implements UserDetails, CredentialsContainer {

    private final String username;
    private final String nickname;

    @JsonIgnore
    private String password;
    private final Collection<? extends GrantedAuthority> authorities;
    
    @Builder.Default
    private final boolean accountNonExpired = true;
    
    @Builder.Default
    private final boolean accountNonLocked = true;
    
    @Builder.Default
    private final boolean credentialsNonExpired = true;
    
    @Builder.Default
    private final boolean enabled = true;

    @Override
    public void eraseCredentials() {
        this.password = null;
    }
}