package com.dorm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dorm.common.CurrentUserService;
import com.dorm.common.R;
import com.dorm.common.RoleConst;
import com.dorm.entity.*;
import com.dorm.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private StudentMapper studentMapper;
    @Autowired
    private DormBuildingMapper buildingMapper;
    @Autowired
    private DormRoomMapper roomMapper;
    @Autowired
    private DormBedMapper bedMapper;
    @Autowired
    private RepairOrderMapper repairMapper;
    @Autowired
    private NoticeMapper noticeMapper;
    @Autowired
    private DormViolationMapper violationMapper;
    @Autowired
    private DormInspectionMapper inspectionMapper;
    @Autowired
    private VisitorMapper visitorMapper;
    @Autowired
    private FeeRecordMapper feeMapper;
    @Autowired
    private DormLiveRecordMapper recordMapper;
    @Autowired
    private CurrentUserService currentUserService;

    @GetMapping("/stats")
    public R<Map<String, Object>> stats() {
        Map<String, Object> data = new HashMap<>();
        data.put("studentTotal", studentMapper.selectCount(null));
        data.put("buildingTotal", buildingMapper.selectCount(null));
        data.put("roomTotal", roomMapper.selectCount(null));
        data.put("bedTotal", bedMapper.selectCount(null));
        data.put("bedOccupied", bedMapper.selectCount(
                new LambdaQueryWrapper<DormBed>().eq(DormBed::getStatus, 1)));
        data.put("pendingRepair", repairMapper.selectCount(
                new LambdaQueryWrapper<RepairOrder>().in(RepairOrder::getStatus, 0, 1)));
        data.put("noticeTotal", noticeMapper.selectCount(null));
        return R.ok(data);
    }

    @GetMapping("/overview")
    public R<Map<String, Object>> overview() {
        if (RoleConst.STUDENT.equals(currentUserService.currentRole())) {
            return personal();
        }
        Map<String, Object> data = new HashMap<>();

        long bedOccupied = bedMapper.selectCount(new LambdaQueryWrapper<DormBed>().eq(DormBed::getStatus, 1));
        long bedFree = bedMapper.selectCount(new LambdaQueryWrapper<DormBed>().eq(DormBed::getStatus, 0));
        long bedRepair = bedMapper.selectCount(new LambdaQueryWrapper<DormBed>().eq(DormBed::getStatus, 2));
        long pendingRepair = repairMapper.selectCount(
                new LambdaQueryWrapper<RepairOrder>().in(RepairOrder::getStatus, 0, 1));
        long unpaidFee = feeMapper.selectCount(new LambdaQueryWrapper<FeeRecord>().eq(FeeRecord::getPayStatus, 0));

        Map<String, Object> stats = new HashMap<>();
        stats.put("studentTotal", studentMapper.selectCount(null));
        stats.put("buildingTotal", buildingMapper.selectCount(null));
        stats.put("roomTotal", roomMapper.selectCount(null));
        stats.put("bedTotal", bedMapper.selectCount(null));
        stats.put("bedOccupied", bedOccupied);
        stats.put("bedFree", bedFree);
        stats.put("bedRepair", bedRepair);
        stats.put("pendingRepair", pendingRepair);
        stats.put("unpaidFee", unpaidFee);
        stats.put("noticeTotal", noticeMapper.selectCount(null));
        stats.put("violationTotal", violationMapper.selectCount(null));
        stats.put("inspectionTotal", inspectionMapper.selectCount(null));
        stats.put("visitorTotal", visitorMapper.selectCount(null));
        data.put("stats", stats);

        // 床位状态饼图
        List<Map<String, Object>> bedStatusPie = new ArrayList<>();
        bedStatusPie.add(pieItem("空闲", bedFree));
        bedStatusPie.add(pieItem("已住", bedOccupied));
        bedStatusPie.add(pieItem("维修", bedRepair));
        data.put("bedStatusPie", bedStatusPie);

        // 各楼栋入住情况
        List<DormBuilding> buildings = buildingMapper.selectList(null);
        List<DormRoom> rooms = roomMapper.selectList(null);
        List<DormBed> beds = bedMapper.selectList(null);
        Map<Long, Long> roomBuilding = rooms.stream()
                .collect(Collectors.toMap(DormRoom::getId, DormRoom::getBuildingId));
        List<Map<String, Object>> buildingOccupancy = new ArrayList<>();
        for (DormBuilding building : buildings) {
            final Long buildingId = building.getId();
            long total = beds.stream()
                    .filter(x -> buildingId.equals(roomBuilding.get(x.getRoomId())))
                    .count();
            long occupied = beds.stream()
                    .filter(x -> buildingId.equals(roomBuilding.get(x.getRoomId()))
                            && x.getStatus() != null && x.getStatus() == 1)
                    .count();
            Map<String, Object> m = new HashMap<>();
            m.put("building", building.getName());
            m.put("total", total);
            m.put("occupied", occupied);
            buildingOccupancy.add(m);
        }
        data.put("buildingOccupancy", buildingOccupancy);

        // 报修状态分布
        List<RepairOrder> allRepairs = repairMapper.selectList(null);
        String[] statusNames = {"待受理", "维修中", "已完成", "已评价"};
        List<Map<String, Object>> repairStatusBar = new ArrayList<>();
        for (int i = 0; i < statusNames.length; i++) {
            final int status = i;
            long count = allRepairs.stream().filter(r -> r.getStatus() != null && r.getStatus() == status).count();
            repairStatusBar.add(pieItem(statusNames[i], count));
        }
        data.put("repairStatusBar", repairStatusBar);

        // 报修类型饼图
        Map<String, Long> typeGroup = allRepairs.stream()
                .collect(Collectors.groupingBy(RepairOrder::getFaultType, Collectors.counting()));
        List<Map<String, Object>> repairTypePie = new ArrayList<>();
        typeGroup.forEach((type, count) -> repairTypePie.add(pieItem(type, count)));
        data.put("repairTypePie", repairTypePie);

        // 近 7 天报修趋势
        LocalDate today = LocalDate.now();
        List<RepairOrder> recentRepairs = repairMapper.selectList(
                new LambdaQueryWrapper<RepairOrder>().ge(RepairOrder::getCreateTime, today.minusDays(6).atStartOfDay()));
        Map<LocalDate, Long> byDay = recentRepairs.stream()
                .filter(r -> r.getCreateTime() != null)
                .collect(Collectors.groupingBy(r -> r.getCreateTime().toLocalDate(), Collectors.counting()));
        List<Map<String, Object>> trend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            Map<String, Object> m = new HashMap<>();
            m.put("date", d.toString());
            m.put("count", byDay.getOrDefault(d, 0L));
            trend.add(m);
        }
        data.put("repairTrend", trend);

        // 最近报修 / 最近公告
        List<RepairOrder> recentRepairList = repairMapper.selectList(
                new LambdaQueryWrapper<RepairOrder>().orderByDesc(RepairOrder::getCreateTime).last("limit 5"));
        data.put("recentRepairs", recentRepairList);

        List<Notice> recentNoticeList = noticeMapper.selectList(
                new LambdaQueryWrapper<Notice>().orderByDesc(Notice::getPublishTime).last("limit 5"));
        data.put("recentNotices", recentNoticeList);

        return R.ok(data);
    }

    private R<Map<String, Object>> personal() {
        Student me = currentUserService.currentStudent();
        DormLiveRecord live = recordMapper.selectOne(new LambdaQueryWrapper<DormLiveRecord>()
                .eq(DormLiveRecord::getStudentId, me.getId())
                .eq(DormLiveRecord::getStatus, 1).last("limit 1"));
        currentUserService.enrichRoomBed(live);
        List<RepairOrder> myRepairs = repairMapper.selectList(new LambdaQueryWrapper<RepairOrder>()
                .eq(RepairOrder::getStudentId, me.getId())
                .orderByDesc(RepairOrder::getCreateTime).last("limit 5"));
        List<FeeRecord> myFees = live == null ? java.util.Collections.emptyList()
                : feeMapper.selectList(new LambdaQueryWrapper<FeeRecord>().eq(FeeRecord::getRoomId, live.getRoomId()));
        long unpaid = myFees.stream().filter(f -> f.getPayStatus() != null && f.getPayStatus() == 0).count();
        long myViolation = violationMapper.selectCount(
                new LambdaQueryWrapper<DormViolation>().eq(DormViolation::getStudentId, me.getId()));
        long myInspection = inspectionMapper.selectCount(
                new LambdaQueryWrapper<DormInspection>().eq(DormInspection::getStudentId, me.getId()));
        long myRepairPending = myRepairs.stream()
                .filter(r -> r.getStatus() != null && (r.getStatus() == 0 || r.getStatus() == 1)).count();
        List<Notice> notices = noticeMapper.selectList(
                new LambdaQueryWrapper<Notice>().orderByDesc(Notice::getPublishTime).last("limit 5"));

        Map<String, Object> data = new HashMap<>();
        data.put("scope", "PERSONAL");
        Map<String, Object> stats = new HashMap<>();
        stats.put("studentName", me.getName());
        stats.put("studentNo", me.getStudentNo());
        stats.put("className", me.getClassName());
        stats.put("hasDorm", live != null ? 1 : 0);
        stats.put("myRepairPending", myRepairPending);
        stats.put("unpaidFee", unpaid);
        stats.put("violationCount", myViolation);
        stats.put("inspectionCount", myInspection);
        data.put("stats", stats);
        data.put("myLive", live);
        data.put("recentRepairs", myRepairs);
        data.put("myFees", myFees);
        data.put("recentNotices", notices);
        return R.ok(data);
    }

    private Map<String, Object> pieItem(String name, Object value) {
        Map<String, Object> m = new HashMap<>();
        m.put("name", name);
        m.put("value", value);
        return m;
    }
}
