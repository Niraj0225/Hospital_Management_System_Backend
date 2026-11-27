package com.hms.UserMS.service;

import com.hms.UserMS.clients.Profile;
import com.hms.UserMS.dto.RegistrationCountsDTO;
import com.hms.UserMS.dto.UserDTO;
import com.hms.UserMS.exception.HmsException;

public interface UserService {

    public void registerUser(UserDTO userDTO) throws HmsException;
    public UserDTO loginUser(UserDTO userDTO) throws HmsException;
    public UserDTO getUserById(Long id) throws HmsException;
    public UserDTO updateUser(UserDTO userDTO);
    public UserDTO getUser(String email) throws HmsException;
    public Long getProfile(Long id) throws HmsException;
    public RegistrationCountsDTO getMonthlyRegistrationCounts();
}
