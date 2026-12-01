package com.dorm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dorm.common.CurrentUserService;
import com.dorm.common.PageQuery;
import com.dorm.common.R;
import com.dorm.entity.DormInspection;
import com.dorm.entity.Student;
import com.dorm.mapper.DormInspectionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inspection")
public class InspectionController {

    @Autowired
    private DormInspectionMapper inspectionMapper;
    @Autowired
    private CurrentUserService currentUserService;

    @GetMapping("/my")
    public R<Page<DormInspection>> my(PageQuery query) {
        Student student = currentUserService.currentStudent();
        Page<DormInspection> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<DormInspection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DormInspection::getStudentId, student.getId())
                .orderByDesc(DormInspection::getInspectDate);
        return R.ok(inspectionMapper.selectPage(page, wrapper));
    }

    @GetMapping("/page")
    public R<Page<DormInspection>> page(PageQuery query, @RequestParam(required = false) Long studentId,
                                        @RequestParam(required = false) String result) {
        Page<DormInspection> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<DormInspection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(studentId != null, DormInspection::getStudentId, studentId);
        wrapper.eq(StringUtils.hasText(result), DormInspection::getResult, result);
        wrapper.orderByDesc(DormInspection::getInspectDate);
        return R.ok(inspectionMapper.selectPage(page, wrapper));
    }

    @GetMapping("/{id}")
    public R<DormInspection> getById(@PathVariable Long id) {
        return R.ok(inspectionMapper.selectById(id));
    }

    @PreAuthorize("!hasRole('STUDENT')")
    @PostMapping
    public R<Void> save(@RequestBody DormInspection inspection) {
        inspectionMapper.insert(inspection);
        return R.ok();
    }

    @PreAuthorize("!hasRole('STUDENT')")
    @PutMapping
    public R<Void> update(@RequestBody DormInspection inspection) {
        inspectionMapper.updateById(inspection);
        return R.ok();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        inspectionMapper.deleteById(id);
        return R.ok();
    }
}
