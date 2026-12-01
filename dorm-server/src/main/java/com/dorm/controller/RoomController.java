package com.dorm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dorm.common.PageQuery;
import com.dorm.common.R;
import com.dorm.entity.DormRoom;
import com.dorm.mapper.DormRoomMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/room")
public class RoomController {

    @Autowired
    private DormRoomMapper roomMapper;

    @GetMapping("/page")
    public R<Page<DormRoom>> page(PageQuery query, @RequestParam(required = false) Long buildingId) {
        Page<DormRoom> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<DormRoom> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(buildingId != null, DormRoom::getBuildingId, buildingId);
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like(DormRoom::getRoomNo, query.getKeyword());
        }
        wrapper.orderByAsc(DormRoom::getFloor, DormRoom::getRoomNo);
        return R.ok(roomMapper.selectPage(page, wrapper));
    }

    @GetMapping("/list")
    public R<List<DormRoom>> list(@RequestParam(required = false) Long buildingId) {
        LambdaQueryWrapper<DormRoom> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(buildingId != null, DormRoom::getBuildingId, buildingId);
        wrapper.orderByAsc(DormRoom::getFloor, DormRoom::getRoomNo);
        return R.ok(roomMapper.selectList(wrapper));
    }

    @GetMapping("/{id}")
    public R<DormRoom> getById(@PathVariable Long id) {
        return R.ok(roomMapper.selectById(id));
    }

    @PreAuthorize("!hasRole('STUDENT')")
    @PostMapping
    public R<Void> save(@RequestBody DormRoom room) {
        roomMapper.insert(room);
        return R.ok();
    }

    @PreAuthorize("!hasRole('STUDENT')")
    @PutMapping
    public R<Void> update(@RequestBody DormRoom room) {
        roomMapper.updateById(room);
        return R.ok();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        roomMapper.deleteById(id);
        return R.ok();
    }
}
