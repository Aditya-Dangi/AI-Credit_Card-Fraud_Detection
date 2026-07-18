package com.bank.frauddetection.service.impl;

import com.bank.frauddetection.dto.response.CardResponse;
import com.bank.frauddetection.entity.User;
import com.bank.frauddetection.exception.UserNotFoundException;
import com.bank.frauddetection.repository.UserRepository;
import com.bank.frauddetection.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public User getCurrentUser(){
        String email =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getName();

        return userRepository
                .findByEmail(email)
                .orElseThrow( () ->
                        new UserNotFoundException(
                                "User not found"
                        ));
    }


}
