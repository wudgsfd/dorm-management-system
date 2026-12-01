package com.dorm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dorm.common.CurrentUserService;
import com.dorm.common.PageQuery;
import com.dorm.common.R;
import com.dorm.entity.DormViolation;
import com.dorm.entity.Student;
import com.dorm.mapper.DormViolationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/violation")
public class ViolationController {

    @Autowired
    private DormViolationMapper violationMapper;
    @Autowired
    private CurrentUserService currentUserService;

    @GetMapping("/my")
    public R<Page<DormViolation>> my(PageQuery query) {
        Student student = currentUserService.currentStudent();
        Page<DormViolation> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<DormViolation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DormViolation::getStudentId, student.getId())
                .orderByDesc(DormViolation::getRecordDate);
        return R.ok(violationMapper.selectPage(page, wrapper));
    }

    @GetMapping("/page")
    public R<Page<DormViolation>> page(PageQuery query, @RequestParam(required = false) Long studentId) {
        Page<DormViolation> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<DormViolation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(studentId != null, DormViolation::getStudentId, studentId);
        wrapper.orderByDesc(DormViolation::getRecordDate);
        return R.ok(violationMapper.selectPage(page, wrapper));
    }

    @GetMapping("/{id}")
    public R<DormViolation> getById(@PathVariable Long id) {
        return R.ok(violationMapper.selectById(id));
    }

    @PreAuthorize("!hasRole('STUDENT')")
    @PostMapping
    public R<Void> save(@RequestBody DormViolation violation) {
        violationMapper.insert(violation);
        return R.ok();
    }

    @PreAuthorize("!hasRole('STUDENT')")
    @PutMapping
    public R<Void> update(@RequestBody DormViolation violation) {
        violationMapper.updateById(violation);
        return R.ok();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        violationMapper.deleteById(id);
        return R.ok();
    }
}
