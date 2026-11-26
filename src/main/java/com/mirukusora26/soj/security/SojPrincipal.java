package com.mirukusora26.soj.security;

import com.mirukusora26.soj.entity.Users;
import lombok.Getter;
import org.springframework.security.core.userdetails.User;

import java.util.List;

@Getter
public final class SojPrincipal extends User {

    private final long userId;

    public SojPrincipal(Users user) {
        super(
                user.getName(),
                user.getPasswordHash(),
                user.isActive(),  // enabled
                true,             // accountNonExpired
                true,             // credentialsNonExpired
                true,             // accountNonLocked
                List.of()
        );
        this.userId = user.getId();
    }
}
