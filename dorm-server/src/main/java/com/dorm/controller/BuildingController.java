package com.dorm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dorm.common.PageQuery;
import com.dorm.common.R;
import com.dorm.entity.DormBuilding;
import com.dorm.mapper.DormBuildingMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/building")
public class BuildingController {

    @Autowired
    private DormBuildingMapper buildingMapper;

    @GetMapping("/page")
    public R<Page<DormBuilding>> page(PageQuery query) {
        Page<DormBuilding> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<DormBuilding> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like(DormBuilding::getBuildingNo, query.getKeyword())
                    .or().like(DormBuilding::getName, query.getKeyword()));
        }
        wrapper.orderByAsc(DormBuilding::getId);
        return R.ok(buildingMapper.selectPage(page, wrapper));
    }

    @GetMapping("/list")
    public R<List<DormBuilding>> list() {
        return R.ok(buildingMapper.selectList(new LambdaQueryWrapper<DormBuilding>().orderByAsc(DormBuilding::getId)));
    }

    @GetMapping("/{id}")
    public R<DormBuilding> getById(@PathVariable Long id) {
        return R.ok(buildingMapper.selectById(id));
    }

    @PreAuthorize("!hasRole('STUDENT')")
    @PostMapping
    public R<Void> save(@RequestBody DormBuilding building) {
        buildingMapper.insert(building);
        return R.ok();
    }

    @PreAuthorize("!hasRole('STUDENT')")
    @PutMapping
    public R<Void> update(@RequestBody DormBuilding building) {
        buildingMapper.updateById(building);
        return R.ok();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        buildingMapper.deleteById(id);
        return R.ok();
    }
}
