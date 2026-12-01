package com.dorm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dorm.common.BusinessException;
import com.dorm.common.CurrentUserService;
import com.dorm.common.PageQuery;
import com.dorm.common.R;
import com.dorm.dto.CheckInDTO;
import com.dorm.entity.*;
import com.dorm.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/live")
public class LiveRecordController {

    @Autowired
    private StudentMapper studentMapper;
    @Autowired
    private DormBedMapper bedMapper;
    @Autowired
    private DormRoomMapper roomMapper;
    @Autowired
    private DormBuildingMapper buildingMapper;
    @Autowired
    private DormLiveRecordMapper recordMapper;
    @Autowired
    private CurrentUserService currentUserService;

    @GetMapping("/my")
    public R<Page<DormLiveRecord>> my(PageQuery query) {
        Student student = currentUserService.currentStudent();
        Page<DormLiveRecord> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<DormLiveRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DormLiveRecord::getStudentId, student.getId())
                .orderByDesc(DormLiveRecord::getId);
        Page<DormLiveRecord> result = recordMapper.selectPage(page, wrapper);
        result.getRecords().forEach(currentUserService::enrichRoomBed);
        return R.ok(result);
    }

    @GetMapping("/page")
    public R<Page<DormLiveRecord>> page(PageQuery query, @RequestParam(required = false) Long studentId,
                                        @RequestParam(required = false) Integer status) {
        Page<DormLiveRecord> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<DormLiveRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(studentId != null, DormLiveRecord::getStudentId, studentId);
        wrapper.eq(status != null, DormLiveRecord::getStatus, status);
        wrapper.orderByDesc(DormLiveRecord::getId);
        return R.ok(recordMapper.selectPage(page, wrapper));
    }

    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @PostMapping("/check-in")
    public R<Void> checkIn(@Valid @RequestBody CheckInDTO dto) {
        Student student = studentMapper.selectById(dto.getStudentId());
        if (student == null) {
            throw new BusinessException("学生不存在");
        }
        Long activeCount = recordMapper.selectCount(new LambdaQueryWrapper<DormLiveRecord>()
                .eq(DormLiveRecord::getStudentId, dto.getStudentId())
                .eq(DormLiveRecord::getStatus, 1));
        if (activeCount != null && activeCount > 0) {
            throw new BusinessException("该学生已有在住记录，不能重复入住");
        }
        DormBed bed = bedMapper.selectById(dto.getBedId());
        if (bed == null) {
            throw new BusinessException("床位不存在");
        }
        if (bed.getStatus() == null || bed.getStatus() != 0) {
            throw new BusinessException("该床位当前不可用");
        }
        DormRoom room = roomMapper.selectById(bed.getRoomId());
        if (room == null) {
            throw new BusinessException("房间不存在");
        }
        DormBuilding building = buildingMapper.selectById(room.getBuildingId());
        if (building != null && building.getGenderLimit() != null
                && !building.getGenderLimit().equals(student.getGender())) {
            throw new BusinessException("宿舍楼性别与学生性别不匹配，无法入住");
        }

        DormLiveRecord record = new DormLiveRecord();
        record.setStudentId(student.getId());
        record.setBedId(bed.getId());
        record.setRoomId(room.getId());
        record.setBuildingId(room.getBuildingId());
        record.setCheckInTime(LocalDateTime.now());
        record.setStatus(1);
        recordMapper.insert(record);

        bed.setStatus(1);
        bedMapper.updateById(bed);
        return R.ok();
    }

    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @PostMapping("/check-out/{recordId}")
    public R<Void> checkOut(@PathVariable Long recordId) {
        DormLiveRecord record = recordMapper.selectById(recordId);
        if (record == null || record.getStatus() == null || record.getStatus() != 1) {
            throw new BusinessException("在住记录不存在");
        }
        record.setStatus(2);
        record.setCheckOutTime(LocalDateTime.now());
        recordMapper.updateById(record);

        DormBed bed = bedMapper.selectById(record.getBedId());
        if (bed != null) {
            bed.setStatus(0);
            bedMapper.updateById(bed);
        }
        return R.ok();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        recordMapper.deleteById(id);
        return R.ok();
    }
}
