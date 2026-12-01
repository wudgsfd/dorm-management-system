package com.dorm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

@Data
@TableName("dorm_hygiene")
public class DormHygiene {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long roomId;
    private LocalDate checkDate;
    private Integer score;
    private String checker;
    private String remark;
    private Integer civilized;
    @TableLogic
    private Integer deleted;
}
