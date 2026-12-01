package com.example.telegramAfishaBot.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventResponseDto {

    private Long id;

    private String externalId;

    private String title;

    private String description;

    private String venue;

    private BigDecimal price;

    private LocalDateTime startDateTime;


}
