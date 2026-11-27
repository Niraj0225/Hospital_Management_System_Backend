package com.hms.UserMS.jwt;

import com.hms.UserMS.dto.Roles;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomUserDetails implements UserDetails {

    private Long id;
    private String name;
    private String email;
    private String password;
    private Roles role;
    private Long profileId;
    private Collection<? extends GrantedAuthority> authorities;

    @Override
    public String getUsername(){
        return email;
    }
}
