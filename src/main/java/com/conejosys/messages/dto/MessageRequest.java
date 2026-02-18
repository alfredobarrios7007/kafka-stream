package com.conejosys.messages.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload for sending a message")
public class MessageRequest {

    @Schema(description = "The message content to publish", example = "Hello, World!")
    private String message;
}
