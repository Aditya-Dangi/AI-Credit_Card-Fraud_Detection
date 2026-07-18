package com.bank.frauddetection.service;


import com.bank.frauddetection.dto.response.CardResponse;
import com.bank.frauddetection.entity.User;

import java.util.List;

public interface UserService {

    User getCurrentUser();
}