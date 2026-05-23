package com.ServerCircuito.dto;

import lombok.Data;

@Data
public class UserHoursUpdateDto {
    private Long userId;
    private int hoursToAdd;
}
