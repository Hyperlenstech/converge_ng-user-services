package com.convergeNG.user_service.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.convergeNG.user_service.DTO.RegisterUserDTO;
import com.convergeNG.user_service.mapper.UserMapper;
import com.convergeNG.user_service.models.Country;
import com.convergeNG.user_service.models.LocalGovt;
import com.convergeNG.user_service.models.State;
import com.convergeNG.user_service.models.User;
import com.convergeNG.user_service.repositories.CountryRepository;
import com.convergeNG.user_service.repositories.LocalGovtRepository;
import com.convergeNG.user_service.repositories.StateRepository;
import com.convergeNG.user_service.repositories.UserRepository;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private StateRepository stateRepository;

    @Autowired
    private LocalGovtRepository localGovtRepository;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User registerUser(RegisterUserDTO dto) {
        // FIXME: Handle profile image upload later
        try {
            if (userRepository.existsByEmail(dto.getEmail())) {
                // return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User already
                // exists");
                throw new IllegalArgumentException("User already exists");
            }

            // Convert DTO → Entity
            User user = userMapper.dtoToEntity(dto);

            if (dto.getCountryId() != null) {
                Country country = countryRepository.findById(dto.getCountryId())
                        .orElseThrow(() -> new IllegalArgumentException("Invalid country ID"));
                user.setCountry(country);
            }

            if (dto.getStateId() != null) {
                State state = stateRepository.findById(dto.getStateId())
                        .orElseThrow(() -> new IllegalArgumentException("Invalid state ID"));
                user.setState(state);
            }

            if (dto.getLocalGovtId() != null) {
                LocalGovt localGovt = localGovtRepository.findById(dto.getLocalGovtId())
                        .orElseThrow(() -> new IllegalArgumentException("Invalid local govt ID"));
                user.setLocal_govt(localGovt);
            }

            String encodedPassword = passwordEncoder.encode(dto.getPassword());
            user.setPassword(encodedPassword);

            return userRepository.save(user);
        } catch (Exception e) {
            // return
            // ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
            throw new RuntimeException("Internal server error: " + e.getMessage());
        }
    }

    public boolean checkPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

}
