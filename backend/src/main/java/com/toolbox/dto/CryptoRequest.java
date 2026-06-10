package com.toolbox.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class CryptoRequest {
    @NotBlank(message = "Text content is required")
    private String text;

    @NotBlank(message = "Key is required")
    private String key;

    @NotBlank(message = "Action is required")
    private String action; // ENCRYPT, DECRYPT
}
