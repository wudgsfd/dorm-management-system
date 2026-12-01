package com.dorm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("fee_record")
public class FeeRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long roomId;
    private String feeType;
    private String period;
    private BigDecimal amount;
    private Integer payStatus;
    private LocalDateTime payTime;
    private String remark;
    @TableLogic
    private Integer deleted;
}
