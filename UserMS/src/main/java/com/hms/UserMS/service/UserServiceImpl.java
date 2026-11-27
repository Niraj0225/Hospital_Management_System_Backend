package com.hms.UserMS.service;

import com.hms.UserMS.clients.Profile;
import com.hms.UserMS.clients.ProfileClient;
import com.hms.UserMS.dto.MonthlyRoleCountDTO;
import com.hms.UserMS.dto.RegistrationCountsDTO;
import com.hms.UserMS.dto.Roles;
import com.hms.UserMS.dto.UserDTO;
import com.hms.UserMS.entity.User;
import com.hms.UserMS.exception.HmsException;
import com.hms.UserMS.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService{

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApiService apiService;
    private final ProfileClient profileClient;

    @Override
    public void registerUser(UserDTO userDTO) throws HmsException {
        Optional<User> user=userRepository.findByEmail(userDTO.getEmail());
        if (user.isPresent()){
            throw new HmsException("User Already Exists...");
        }
        userDTO.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        System.out.println("after password enter");
        Long profileID=null;
        if (userDTO.getRole().equals(Roles.DOCTOR)){
            profileID=profileClient.addDoctor(userDTO);
        }else if (userDTO.getRole().equals(Roles.PATIENT)){
            profileID=profileClient.addPatient(userDTO);
        }

        System.out.println("Profile id = "+ profileID);
        userDTO.setProfileId(profileID);
        userRepository.save(userDTO.toEntity());
    }

    @Override
    public UserDTO loginUser(UserDTO userDTO) throws HmsException {
        User user=userRepository.findByEmail(userDTO.getEmail()).orElseThrow(()-> new HmsException("User Not Found"));
        if (!passwordEncoder.matches(userDTO.getPassword(), user.getPassword())){
            throw new HmsException("Invalid Credentials...");
        }
        user.setPassword(null);
        return user.toDTO();
    }

    @Override
    public UserDTO getUserById(Long id) throws HmsException {
        return userRepository.findById(id).orElseThrow(()-> new HmsException("User Not Found")).toDTO();
    }

    @Override
    public UserDTO updateUser(UserDTO userDTO) {
        return null;
    }

    @Override
    public UserDTO getUser(String email) throws HmsException {
        return userRepository.findByEmail(email).orElseThrow(()->new HmsException("User not found")).toDTO();
    }

    @Override
    public Long getProfile(Long id) throws HmsException {
        User user=userRepository.findById(id).orElseThrow(()->new HmsException("User not found"));
        if (user.getRole().equals(Roles.DOCTOR)){
            return profileClient.getDoctor(user.getProfileId());
        }
        else if(user.getRole().equals(Roles.PATIENT)){
            return profileClient.getPatient(user.getProfileId());
        }
        throw new HmsException("Invalid user role");
    }

    @Override
    public RegistrationCountsDTO getMonthlyRegistrationCounts() {
        List<MonthlyRoleCountDTO> doctorCount=userRepository.countRegistrationsByRoleGroupedByMonth(Roles.DOCTOR);
        List<MonthlyRoleCountDTO> patientCount=userRepository.countRegistrationsByRoleGroupedByMonth(Roles.PATIENT);
        return new RegistrationCountsDTO(doctorCount, patientCount);
    }
}
