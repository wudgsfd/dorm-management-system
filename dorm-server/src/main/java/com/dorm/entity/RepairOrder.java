package com.dorm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("repair_order")
public class RepairOrder {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long roomId;
    private Long studentId;
    private String faultType;
    private String description;
    private String images;
    private Integer urgency;
    /** 0待受理 1维修中 2已完成 3已评价 */
    private Integer status;
    private Long workerId;
    private String workerName;
    private Integer score;
    private String comment;
    private LocalDateTime createTime;
    private LocalDateTime finishTime;
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
