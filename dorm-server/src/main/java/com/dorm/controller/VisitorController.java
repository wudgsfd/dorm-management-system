package com.dorm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dorm.common.PageQuery;
import com.dorm.common.R;
import com.dorm.entity.Visitor;
import com.dorm.mapper.VisitorMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/visitor")
public class VisitorController {

    @Autowired
    private VisitorMapper visitorMapper;

    @GetMapping("/page")
    public R<Page<Visitor>> page(PageQuery query, @RequestParam(required = false) Long studentId) {
        Page<Visitor> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<Visitor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(studentId != null, Visitor::getStudentId, studentId);
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like(Visitor::getVisitorName, query.getKeyword());
        }
        wrapper.orderByDesc(Visitor::getVisitTime);
        return R.ok(visitorMapper.selectPage(page, wrapper));
    }

    @GetMapping("/{id}")
    public R<Visitor> getById(@PathVariable Long id) {
        return R.ok(visitorMapper.selectById(id));
    }

    @PreAuthorize("!hasRole('STUDENT')")
    @PostMapping
    public R<Void> save(@RequestBody Visitor visitor) {
        visitorMapper.insert(visitor);
        return R.ok();
    }

    @PreAuthorize("!hasRole('STUDENT')")
    @PutMapping
    public R<Void> update(@RequestBody Visitor visitor) {
        visitorMapper.updateById(visitor);
        return R.ok();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        visitorMapper.deleteById(id);
        return R.ok();
    }
}
