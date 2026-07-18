package com.bank.frauddetection.service;

import com.bank.frauddetection.dto.request.CreateCardRequest;
import com.bank.frauddetection.dto.response.CardResponse;

import java.util.List;

public interface CardService {
    CardResponse createCard(CreateCardRequest request);
    List<CardResponse> getAllCards();
    CardResponse blockCard(Long id);
    CardResponse activateCard(Long id);
    CardResponse getCard(Long id);
    List<CardResponse> getMyCards();

}