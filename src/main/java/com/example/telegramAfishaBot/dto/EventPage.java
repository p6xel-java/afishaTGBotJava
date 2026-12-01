package com.example.telegramAfishaBot.dto;

import lombok.Value;

import java.util.List;

@Value
public class EventPage {

    List<EventResponseDto> events;

    int page;

    int totalPages;

    int totalEvents;

    public boolean hasPreviuos() {
        return page > 0;
    }

    public boolean hasNext() {
        return page + 1 <  totalPages;
    }
}
