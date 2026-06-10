package com.toolbox.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class Base64Request {
    @NotBlank(message = "Text content is required")
    private String text;

    @NotBlank(message = "Action is required")
    private String action; // ENCODE, DECODE
}
