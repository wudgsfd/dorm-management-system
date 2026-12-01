package com.dorm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

@Data
@TableName("dorm_violation")
public class DormViolation {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long studentId;
    private String type;
    private Integer points;
    private String handleResult;
    private LocalDate recordDate;
    private String operator;
    @TableLogic
    private Integer deleted;
}
