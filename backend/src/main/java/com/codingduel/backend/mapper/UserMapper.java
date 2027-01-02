package com.codingduel.backend.mapper;

import com.codingduel.backend.dto.response.UserResponse;
import com.codingduel.backend.model.User;

import org.springframework.stereotype.Component;

/**
 * User (DB) -> UserResponse (API). Conversion sirf yahin hota hai, toh UserResponse mein
 * field badhe ya ghate, sirf ye file badlegi.
 */
@Component
public class UserMapper {
    // DTO -> ka kaam h transfer of info bs
    // Mapper ka kaam h actually mn bnana usko
    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCodeforcesHandle(),
                user.isHandleVerified(),
                user.getCreatedAt()
        );
    }
}
