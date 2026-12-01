package com.dorm.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dorm.common.BusinessException;
import com.dorm.common.CurrentUserService;
import com.dorm.common.PageQuery;
import com.dorm.common.R;
import com.dorm.common.RoleConst;
import com.dorm.entity.RepairOrder;
import com.dorm.entity.RepairWorker;
import com.dorm.entity.Student;
import com.dorm.mapper.RepairOrderMapper;
import com.dorm.mapper.RepairWorkerMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping("/api/repair")
public class RepairController {

    @Autowired
    private RepairOrderMapper orderMapper;
    @Autowired
    private RepairWorkerMapper workerMapper;
    @Autowired
    private CurrentUserService currentUserService;

    @GetMapping("/my")
    public R<Page<RepairOrder>> my(PageQuery query) {
        Student student = currentUserService.currentStudent();
        Page<RepairOrder> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<RepairOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RepairOrder::getStudentId, student.getId())
                .orderByDesc(RepairOrder::getCreateTime);
        return R.ok(orderMapper.selectPage(page, wrapper));
    }

    @GetMapping("/page")
    public R<Page<RepairOrder>> page(PageQuery query, @RequestParam(required = false) Integer status) {
        Page<RepairOrder> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<RepairOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null, RepairOrder::getStatus, status);
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like(RepairOrder::getOrderNo, query.getKeyword())
                    .or().like(RepairOrder::getFaultType, query.getKeyword()));
        }
        wrapper.orderByDesc(RepairOrder::getCreateTime);
        return R.ok(orderMapper.selectPage(page, wrapper));
    }

    @GetMapping("/{id}")
    public R<RepairOrder> getById(@PathVariable Long id) {
        return R.ok(orderMapper.selectById(id));
    }

    @PostMapping
    public R<Void> submit(@RequestBody RepairOrder order) {
        if (RoleConst.STUDENT.equals(currentUserService.currentRole())) {
            order.setStudentId(currentUserService.currentStudent().getId());
        }
        String orderNo = "R" + DateUtil.format(new Date(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(3);
        order.setOrderNo(orderNo);
        order.setStatus(0);
        orderMapper.insert(order);
        return R.ok();
    }

    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @PutMapping("/assign")
    public R<Void> assign(@RequestBody Map<String, Object> body) {
        Long id = Long.valueOf(body.get("id").toString());
        Long workerId = Long.valueOf(body.get("workerId").toString());
        RepairWorker worker = workerMapper.selectById(workerId);
        if (worker == null) {
            throw new BusinessException("维修人员不存在");
        }
        RepairOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("工单不存在");
        }
        order.setWorkerId(workerId);
        order.setWorkerName(worker.getName());
        order.setStatus(1);
        orderMapper.updateById(order);
        return R.ok();
    }

    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @PutMapping("/finish/{id}")
    public R<Void> finish(@PathVariable Long id) {
        RepairOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("工单不存在");
        }
        order.setStatus(2);
        order.setFinishTime(LocalDateTime.now());
        orderMapper.updateById(order);
        return R.ok();
    }

    @PutMapping("/evaluate")
    public R<Void> evaluate(@RequestBody Map<String, Object> body) {
        Long id = Long.valueOf(body.get("id").toString());
        RepairOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("工单不存在");
        }
        order.setScore(body.get("score") == null ? null : Integer.valueOf(body.get("score").toString()));
        order.setComment(body.get("comment") == null ? null : body.get("comment").toString());
        order.setStatus(3);
        orderMapper.updateById(order);
        return R.ok();
    }
}
