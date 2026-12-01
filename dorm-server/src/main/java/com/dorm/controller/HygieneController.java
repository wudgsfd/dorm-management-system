package com.dorm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dorm.common.PageQuery;
import com.dorm.common.R;
import com.dorm.entity.DormHygiene;
import com.dorm.mapper.DormHygieneMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/hygiene")
public class HygieneController {

    @Autowired
    private DormHygieneMapper hygieneMapper;

    @GetMapping("/page")
    public R<Page<DormHygiene>> page(PageQuery query, @RequestParam(required = false) Long roomId) {
        Page<DormHygiene> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<DormHygiene> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(roomId != null, DormHygiene::getRoomId, roomId);
        wrapper.orderByDesc(DormHygiene::getCheckDate);
        return R.ok(hygieneMapper.selectPage(page, wrapper));
    }

    @GetMapping("/{id}")
    public R<DormHygiene> getById(@PathVariable Long id) {
        return R.ok(hygieneMapper.selectById(id));
    }

    @PreAuthorize("!hasRole('STUDENT')")
    @PostMapping
    public R<Void> save(@RequestBody DormHygiene hygiene) {
        hygieneMapper.insert(hygiene);
        return R.ok();
    }

    @PreAuthorize("!hasRole('STUDENT')")
    @PutMapping
    public R<Void> update(@RequestBody DormHygiene hygiene) {
        hygieneMapper.updateById(hygiene);
        return R.ok();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        hygieneMapper.deleteById(id);
        return R.ok();
    }
}
