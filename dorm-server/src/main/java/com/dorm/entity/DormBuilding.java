package com.dorm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("dorm_building")
public class DormBuilding {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String buildingNo;
    private String name;
    private Integer floors;
    private String genderLimit;
    private String manager;
    private String phone;
    private String remark;
    @TableLogic
    private Integer deleted;
}
