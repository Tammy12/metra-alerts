package com.example.metra_alerts.translator;

import com.example.metra_alerts.model.User;
import com.example.metra_alerts.dto.UserDto;
import org.springframework.stereotype.Service;

@Service
public class UserTranslator {
    public User dtoToEntity(UserDto dto) {
        return User.builder()
                .id(dto.getId())
                .email(dto.getEmail())
                .phoneNumber(dto.getPhoneNumber())
                .build();
    }

    public UserDto entityToDto(User entity) {
        return UserDto.builder()
                .id(entity.getId())
                .email(entity.getEmail())
                .phoneNumber(entity.getPhoneNumber())
                .build();
    }
}
