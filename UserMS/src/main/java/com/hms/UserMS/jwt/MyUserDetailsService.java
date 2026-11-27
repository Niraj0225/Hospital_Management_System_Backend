package com.hms.UserMS.jwt;

import com.hms.UserMS.dto.UserDTO;
import com.hms.UserMS.exception.HmsException;
import com.hms.UserMS.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MyUserDetailsService implements UserDetailsService {

    private final UserService userService;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        try{
            UserDTO userDTO=userService.getUser(email);
            return new CustomUserDetails(userDTO.getId(), userDTO.getName(), userDTO.getEmail(), userDTO.getPassword(),
                    userDTO.getRole(), userDTO.getProfileId(),
                    List.of(new SimpleGrantedAuthority("ROLE_" + userDTO.getRole().name())));
        } catch (HmsException e) {
            throw new UsernameNotFoundException("User not found");
        }
    }

}
