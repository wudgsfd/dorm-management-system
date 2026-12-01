package com.dorm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("visitor")
public class Visitor {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String visitorName;
    private String visitorPhone;
    private Long studentId;
    private LocalDateTime visitTime;
    private LocalDateTime leaveTime;
    private String reason;
    private String operator;
    @TableLogic
    private Integer deleted;
}
