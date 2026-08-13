package com.atguigu.xiaozhi.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChatForm {

    @NotNull(message = "memoryId 不能为空")
    private Long memoryId;

    @NotBlank(message = "message 不能为空")
    private String message;
}
