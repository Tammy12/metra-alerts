package com.example.metra_alerts.translator;

import com.example.metra_alerts.model.User;
import com.example.metra_alerts.model.UserDto;
import org.springframework.stereotype.Service;

@Service
public class UserTranslator {
    public User DtoToEntity(UserDto dto) {
        return User.builder()
                .id(dto.getId())
                .phoneNumber(dto.getPhoneNumber())
                .build();
    }

    public UserDto EntityToDto(User entity) {
        return UserDto.builder()
                .id(entity.getId())
                .phoneNumber(entity.getPhoneNumber())
                .build();
    }
}
