package com.dorm.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class CheckInDTO {

    @NotNull(message = "学生不能为空")
    private Long studentId;

    @NotNull(message = "床位不能为空")
    private Long bedId;
}
