package com.example.telegramAfishaBot.client;

import com.example.telegramAfishaBot.dto.EventResponseDto;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.util.List;

@HttpExchange("/api/v1")
public interface AfishaHttpClient {

    @GetExchange("/events")
    List<EventResponseDto> getAllEvents();

    @GetExchange("/events/{id}")
    EventResponseDto getEventById(@PathVariable("id") Long eventId);
}