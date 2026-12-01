package com.dorm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("dorm_bed")
public class DormBed {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long roomId;
    private String bedNo;
    /** 0空闲 1已住 2维修 */
    private Integer status;
    private String remark;
    @TableLogic
    private Integer deleted;
}
