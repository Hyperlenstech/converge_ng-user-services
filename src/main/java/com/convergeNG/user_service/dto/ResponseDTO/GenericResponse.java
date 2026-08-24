package com.convergeNG.user_service.dto.ResponseDTO;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GenericResponse <T> {

    private boolean success;
    private String message;
    private T data;            // the payload (entity, DTO, list, etc.)
    private Instant timestamp;
    private Integer status;
}
