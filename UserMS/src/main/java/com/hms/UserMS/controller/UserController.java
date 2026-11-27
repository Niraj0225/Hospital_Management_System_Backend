package com.hms.UserMS.controller;

import com.hms.UserMS.clients.Profile;
import com.hms.UserMS.dto.LoginDTO;
import com.hms.UserMS.dto.RegistrationCountsDTO;
import com.hms.UserMS.dto.ResponseDTO;
import com.hms.UserMS.dto.UserDTO;
import com.hms.UserMS.exception.HmsException;
import com.hms.UserMS.jwt.JwtUtil;
import com.hms.UserMS.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final UserService userService;
    private final UserDetailsService userDetailsService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<ResponseDTO> registerUser(@RequestBody @Valid UserDTO userDTO) throws HmsException {
        System.out.println("email ="+ userDTO.getEmail());
        System.out.println("name ="+ userDTO.getName());
        System.out.println("role ="+ userDTO.getRole());
        userService.registerUser(userDTO);
        return new ResponseEntity<>(new ResponseDTO("Account created."), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<String> loginUser(@RequestBody @Valid LoginDTO loginDTO) throws HmsException {
        try {
            System.out.println("1. Login request received");
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginDTO.getEmail(), loginDTO.getPassword()));

            System.out.println("2. Authentication successful");
            UserDetails userDetails = userDetailsService.loadUserByUsername(loginDTO.getEmail());
            System.out.println("3. UserDetails: " + userDetails.getUsername());
            String jwt = jwtUtil.generateToken(userDetails);
            System.out.println("4. JWT generated");

            return new ResponseEntity<>(jwt, HttpStatus.OK);
        } catch (AuthenticationException e) {
//            System.out.println("AUTH FAILED: " + e.getClass().getSimpleName() + " - " + e.getMessage());
            throw new HmsException("Invalid credentials");
        }

    }

    @GetMapping("/getProfile/{id}")
    public ResponseEntity<Long> getProfile(@PathVariable Long id) throws HmsException{
        return new ResponseEntity<>(userService.getProfile(id), HttpStatus.OK);
    }

   @GetMapping("/getRegistrationCounts")
   public ResponseEntity<RegistrationCountsDTO> getMonthlyRegistrationCounts(){
        return new ResponseEntity<>(userService.getMonthlyRegistrationCounts(),HttpStatus.OK);
   }

    @GetMapping("/test")
    public ResponseEntity<String> test(){
        return new ResponseEntity<>("Test", HttpStatus.OK);
    }

}
