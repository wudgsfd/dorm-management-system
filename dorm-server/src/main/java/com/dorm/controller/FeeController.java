package com.dorm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dorm.common.CurrentUserService;
import com.dorm.common.PageQuery;
import com.dorm.common.R;
import com.dorm.entity.DormLiveRecord;
import com.dorm.entity.FeeRecord;
import com.dorm.entity.Student;
import com.dorm.mapper.DormLiveRecordMapper;
import com.dorm.mapper.FeeRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fee")
public class FeeController {

    @Autowired
    private FeeRecordMapper feeMapper;
    @Autowired
    private DormLiveRecordMapper recordMapper;
    @Autowired
    private CurrentUserService currentUserService;

    @GetMapping("/my")
    public R<List<FeeRecord>> my() {
        Student student = currentUserService.currentStudent();
        DormLiveRecord live = recordMapper.selectOne(new LambdaQueryWrapper<DormLiveRecord>()
                .eq(DormLiveRecord::getStudentId, student.getId())
                .eq(DormLiveRecord::getStatus, 1).last("limit 1"));
        if (live == null) {
            return R.ok(java.util.Collections.emptyList());
        }
        List<FeeRecord> fees = feeMapper.selectList(new LambdaQueryWrapper<FeeRecord>()
                .eq(FeeRecord::getRoomId, live.getRoomId())
                .orderByDesc(FeeRecord::getPeriod));
        return R.ok(fees);
    }

    @GetMapping("/page")
    public R<Page<FeeRecord>> page(PageQuery query, @RequestParam(required = false) Long roomId,
                                   @RequestParam(required = false) String feeType,
                                   @RequestParam(required = false) Integer payStatus) {
        Page<FeeRecord> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<FeeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(roomId != null, FeeRecord::getRoomId, roomId);
        wrapper.eq(StringUtils.hasText(feeType), FeeRecord::getFeeType, feeType);
        wrapper.eq(payStatus != null, FeeRecord::getPayStatus, payStatus);
        wrapper.orderByDesc(FeeRecord::getPeriod);
        return R.ok(feeMapper.selectPage(page, wrapper));
    }

    @GetMapping("/{id}")
    public R<FeeRecord> getById(@PathVariable Long id) {
        return R.ok(feeMapper.selectById(id));
    }

    @PreAuthorize("!hasRole('STUDENT')")
    @PostMapping
    public R<Void> save(@RequestBody FeeRecord fee) {
        feeMapper.insert(fee);
        return R.ok();
    }

    @PreAuthorize("!hasRole('STUDENT')")
    @PutMapping
    public R<Void> update(@RequestBody FeeRecord fee) {
        feeMapper.updateById(fee);
        return R.ok();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        feeMapper.deleteById(id);
        return R.ok();
    }
}
