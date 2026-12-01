package com.dorm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("dorm_live_record")
public class DormLiveRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long studentId;
    private Long bedId;
    private Long roomId;
    private Long buildingId;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    /** 1在住 2已退宿 3已调宿 */
    private Integer status;
    private String remark;
    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String roomNo;
    @TableField(exist = false)
    private String bedNo;
}
