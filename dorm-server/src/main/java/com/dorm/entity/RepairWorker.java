package com.dorm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("repair_worker")
public class RepairWorker {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String phone;
    private String skill;
    private Integer status;
    @TableLogic
    private Integer deleted;
}
