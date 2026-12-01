package com.dorm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dorm.common.R;
import com.dorm.entity.RepairWorker;
import com.dorm.mapper.RepairWorkerMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/worker")
public class RepairWorkerController {

    @Autowired
    private RepairWorkerMapper workerMapper;

    @GetMapping("/list")
    public R<List<RepairWorker>> list() {
        LambdaQueryWrapper<RepairWorker> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RepairWorker::getStatus, 1);
        return R.ok(workerMapper.selectList(wrapper));
    }

    @PreAuthorize("!hasRole('STUDENT')")
    @PostMapping
    public R<Void> save(@RequestBody RepairWorker worker) {
        workerMapper.insert(worker);
        return R.ok();
    }

    @PreAuthorize("!hasRole('STUDENT')")
    @PutMapping
    public R<Void> update(@RequestBody RepairWorker worker) {
        workerMapper.updateById(worker);
        return R.ok();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        workerMapper.deleteById(id);
        return R.ok();
    }
}
