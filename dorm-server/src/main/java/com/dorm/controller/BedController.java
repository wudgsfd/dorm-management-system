package com.dorm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dorm.common.PageQuery;
import com.dorm.common.R;
import com.dorm.entity.DormBed;
import com.dorm.mapper.DormBedMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bed")
public class BedController {

    @Autowired
    private DormBedMapper bedMapper;

    @GetMapping("/page")
    public R<Page<DormBed>> page(PageQuery query, @RequestParam(required = false) Long roomId) {
        Page<DormBed> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<DormBed> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(roomId != null, DormBed::getRoomId, roomId);
        wrapper.orderByAsc(DormBed::getBedNo);
        return R.ok(bedMapper.selectPage(page, wrapper));
    }

    @GetMapping("/list")
    public R<List<DormBed>> list(@RequestParam(required = false) Long roomId,
                                 @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<DormBed> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(roomId != null, DormBed::getRoomId, roomId);
        wrapper.eq(status != null, DormBed::getStatus, status);
        wrapper.orderByAsc(DormBed::getBedNo);
        return R.ok(bedMapper.selectList(wrapper));
    }

    @GetMapping("/{id}")
    public R<DormBed> getById(@PathVariable Long id) {
        return R.ok(bedMapper.selectById(id));
    }

    @PreAuthorize("!hasRole('STUDENT')")
    @PostMapping
    public R<Void> save(@RequestBody DormBed bed) {
        bedMapper.insert(bed);
        return R.ok();
    }

    @PreAuthorize("!hasRole('STUDENT')")
    @PutMapping
    public R<Void> update(@RequestBody DormBed bed) {
        bedMapper.updateById(bed);
        return R.ok();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        bedMapper.deleteById(id);
        return R.ok();
    }
}
