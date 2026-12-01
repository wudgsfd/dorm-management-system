-- =============================================================
-- 演示补充数据（在 dorm.sql 基础上执行一次即可，勿重复导入）
-- 覆盖：学生、住宿、报修、查寝、违纪、卫生、访客、费用、公告、维修人员
-- =============================================================
USE dorm;

-- ---------- 维修人员 ----------
INSERT INTO repair_worker (name, phone, skill, status) VALUES
  ('陈师傅', '13700000001', '水电维修', 1),
  ('林师傅', '13700000002', '家具维修', 1),
  ('黄师傅', '13700000003', '综合维修', 1);

-- ---------- 补充学生 ----------
INSERT INTO student (student_no, name, gender, college, major, class_name, phone, status) VALUES
  ('20230103', '周子豪', '男', '机械工程学院', '机械设计制造', '机设2301', '13900000005', '在读'),
  ('20230104', '徐浩然', '男', '机械工程学院', '材料成型', '机设2302', '13900000006', '在读'),
  ('20230105', '马铭泽', '男', '信息工程学院', '计算机科学与技术', '计科2301', '13900000007', '在读'),
  ('20230106', '朱奕辰', '男', '信息工程学院', '软件工程', '软件2302', '13900000008', '在读'),
  ('20230107', '胡家豪', '男', '机械工程学院', '车辆工程', '车辆2301', '13900000009', '在读'),
  ('20230108', '郭瑞霖', '男', '信息工程学院', '人工智能', '智能2301', '13900000010', '在读'),
  ('20230203', '高欣怡', '女', '信息工程学院', '软件工程', '软件2301', '13900000011', '在读'),
  ('20230204', '罗梦洁', '女', '经济管理学院', '工商管理', '工商2301', '13900000012', '在读'),
  ('20230205', '郑雅静', '女', '经济管理学院', '会计学', '会计2301', '13900000013', '在读'),
  ('20230206', '谢婉婷', '女', '机械工程学院', '工业设计', '工设2301', '13900000014', '在读');

-- ---------- 住宿记录（入住） ----------
INSERT INTO dorm_live_record (student_id, bed_id, room_id, building_id, check_in_time, status) VALUES
  ((SELECT id FROM student WHERE student_no='20230101'), (SELECT id FROM dorm_bed WHERE bed_no='101-1'), (SELECT id FROM dorm_room WHERE room_no='101'), 1, '2026-09-01 08:00:00', 1),
  ((SELECT id FROM student WHERE student_no='20230102'), (SELECT id FROM dorm_bed WHERE bed_no='101-2'), (SELECT id FROM dorm_room WHERE room_no='101'), 1, '2026-09-01 08:00:00', 1),
  ((SELECT id FROM student WHERE student_no='20230103'), (SELECT id FROM dorm_bed WHERE bed_no='101-3'), (SELECT id FROM dorm_room WHERE room_no='101'), 1, '2026-09-01 08:00:00', 1),
  ((SELECT id FROM student WHERE student_no='20230104'), (SELECT id FROM dorm_bed WHERE bed_no='101-4'), (SELECT id FROM dorm_room WHERE room_no='101'), 1, '2026-09-01 08:00:00', 1),
  ((SELECT id FROM student WHERE student_no='20230105'), (SELECT id FROM dorm_bed WHERE bed_no='102-1'), (SELECT id FROM dorm_room WHERE room_no='102'), 1, '2026-09-01 08:00:00', 1),
  ((SELECT id FROM student WHERE student_no='20230106'), (SELECT id FROM dorm_bed WHERE bed_no='102-2'), (SELECT id FROM dorm_room WHERE room_no='102'), 1, '2026-09-01 08:00:00', 1),
  ((SELECT id FROM student WHERE student_no='20230107'), (SELECT id FROM dorm_bed WHERE bed_no='102-3'), (SELECT id FROM dorm_room WHERE room_no='102'), 1, '2026-09-01 08:00:00', 1),
  ((SELECT id FROM student WHERE student_no='20230108'), (SELECT id FROM dorm_bed WHERE bed_no='102-4'), (SELECT id FROM dorm_room WHERE room_no='102'), 1, '2026-09-01 08:00:00', 1),
  ((SELECT id FROM student WHERE student_no='20230201'), (SELECT id FROM dorm_bed WHERE bed_no='201-1'), (SELECT id FROM dorm_room WHERE room_no='201'), 2, '2026-09-01 08:00:00', 1),
  ((SELECT id FROM student WHERE student_no='20230202'), (SELECT id FROM dorm_bed WHERE bed_no='201-2'), (SELECT id FROM dorm_room WHERE room_no='201'), 2, '2026-09-01 08:00:00', 1),
  ((SELECT id FROM student WHERE student_no='20230203'), (SELECT id FROM dorm_bed WHERE bed_no='201-3'), (SELECT id FROM dorm_room WHERE room_no='201'), 2, '2026-09-01 08:00:00', 1),
  ((SELECT id FROM student WHERE student_no='20230204'), (SELECT id FROM dorm_bed WHERE bed_no='201-4'), (SELECT id FROM dorm_room WHERE room_no='201'), 2, '2026-09-01 08:00:00', 1),
  ((SELECT id FROM student WHERE student_no='20230205'), (SELECT id FROM dorm_bed WHERE bed_no='202-1'), (SELECT id FROM dorm_room WHERE room_no='202'), 2, '2026-09-01 08:00:00', 1),
  ((SELECT id FROM student WHERE student_no='20230206'), (SELECT id FROM dorm_bed WHERE bed_no='202-2'), (SELECT id FROM dorm_room WHERE room_no='202'), 2, '2026-09-01 08:00:00', 1);

-- 同步占用床位状态
UPDATE dorm_bed SET status = 1 WHERE bed_no IN
  ('101-1','101-2','101-3','101-4','102-1','102-2','102-3','102-4',
   '201-1','201-2','201-3','201-4','202-1','202-2');

-- ---------- 报修工单 ----------
INSERT INTO repair_order (order_no, room_id, student_id, fault_type, description, urgency, status, worker_name, score, comment, create_time, finish_time) VALUES
  ('R20261125001', (SELECT id FROM dorm_room WHERE room_no='101'), (SELECT id FROM student WHERE student_no='20230101'), '水电', '卫生间水龙头漏水', 1, 1, '陈师傅', NULL, NULL, '2026-11-25 09:12:00', NULL),
  ('R20261126002', (SELECT id FROM dorm_room WHERE room_no='102'), (SELECT id FROM student WHERE student_no='20230105'), '家具', '书桌桌椅松动需要紧固', 0, 2, '林师傅', NULL, NULL, '2026-11-26 10:05:00', '2026-11-26 15:20:00'),
  ('R20261127003', (SELECT id FROM dorm_room WHERE room_no='201'), (SELECT id FROM student WHERE student_no='20230201'), '门锁', '房门锁芯卡顿难以打开', 0, 0, NULL, NULL, NULL, '2026-11-27 14:30:00', NULL),
  ('R20261127004', (SELECT id FROM dorm_room WHERE room_no='202'), (SELECT id FROM student WHERE student_no='20230205'), '网络', '宽带突然断网无法连接', 1, 1, '黄师傅', NULL, NULL, '2026-11-27 19:48:00', NULL),
  ('R20261128005', (SELECT id FROM dorm_room WHERE room_no='101'), (SELECT id FROM student WHERE student_no='20230103'), '卫浴', '宿舍下水道堵塞积水', 0, 2, '黄师傅', NULL, NULL, '2026-11-28 08:50:00', '2026-11-28 17:10:00'),
  ('R20261129006', (SELECT id FROM dorm_room WHERE room_no='102'), (SELECT id FROM student WHERE student_no='20230107'), '水电', '墙面插座无电', 1, 3, '陈师傅', 5, '处理及时，师傅很负责', '2026-11-29 11:20:00', '2026-11-29 16:00:00'),
  ('R20261129007', (SELECT id FROM dorm_room WHERE room_no='201'), (SELECT id FROM student WHERE student_no='20230203'), '家具', '衣柜柜门合页损坏', 0, 0, NULL, NULL, NULL, '2026-11-29 16:40:00', NULL),
  ('R20261130008', (SELECT id FROM dorm_room WHERE room_no='202'), (SELECT id FROM student WHERE student_no='20230206'), '门锁', '宿舍钥匙丢失需要换锁', 0, 2, '林师傅', NULL, NULL, '2026-11-30 09:10:00', '2026-11-30 11:30:00'),
  ('R20261201009', (SELECT id FROM dorm_room WHERE room_no='101'), (SELECT id FROM student WHERE student_no='20230104'), '网络', '宿舍 WiFi 信号弱', 0, 3, '黄师傅', 4, '速度还可以', '2026-12-01 08:30:00', '2026-12-01 10:15:00'),
  ('R20261201010', (SELECT id FROM dorm_room WHERE room_no='202'), (SELECT id FROM student WHERE student_no='20230202'), '水电', '日光灯灯管损坏不亮', 1, 3, '陈师傅', 5, '满意', '2026-12-01 13:25:00', '2026-12-01 15:00:00');

-- ---------- 查寝记录 ----------
INSERT INTO dorm_inspection (student_id, bed_id, inspect_date, result, inspector, remark) VALUES
  ((SELECT id FROM student WHERE student_no='20230101'), (SELECT id FROM dorm_bed WHERE bed_no='101-1'), '2026-11-28', '在寝', '张宿管', ''),
  ((SELECT id FROM student WHERE student_no='20230102'), (SELECT id FROM dorm_bed WHERE bed_no='101-2'), '2026-11-28', '在寝', '张宿管', ''),
  ((SELECT id FROM student WHERE student_no='20230103'), (SELECT id FROM dorm_bed WHERE bed_no='101-3'), '2026-11-28', '晚归', '张宿管', '23:40 回寝'),
  ((SELECT id FROM student WHERE student_no='20230201'), (SELECT id FROM dorm_bed WHERE bed_no='201-1'), '2026-11-28', '在寝', '李宿管', ''),
  ((SELECT id FROM student WHERE student_no='20230105'), (SELECT id FROM dorm_bed WHERE bed_no='102-1'), '2026-11-29', '在寝', '张宿管', ''),
  ((SELECT id FROM student WHERE student_no='20230106'), (SELECT id FROM dorm_bed WHERE bed_no='102-2'), '2026-11-29', '夜不归宿', '张宿管', '未归，已联系辅导员'),
  ((SELECT id FROM student WHERE student_no='20230203'), (SELECT id FROM dorm_bed WHERE bed_no='201-3'), '2026-11-29', '请假', '李宿管', '病假已报备'),
  ((SELECT id FROM student WHERE student_no='20230107'), (SELECT id FROM dorm_bed WHERE bed_no='102-3'), '2026-11-30', '在寝', '张宿管', ''),
  ((SELECT id FROM student WHERE student_no='20230205'), (SELECT id FROM dorm_bed WHERE bed_no='202-1'), '2026-11-30', '晚归', '李宿管', '23:55 回寝'),
  ((SELECT id FROM student WHERE student_no='20230108'), (SELECT id FROM dorm_bed WHERE bed_no='102-4'), '2026-12-01', '在寝', '张宿管', '');

-- ---------- 违纪记录 ----------
INSERT INTO dorm_violation (student_id, type, points, handle_result, record_date, operator) VALUES
  ((SELECT id FROM student WHERE student_no='20230103'), '违规电器', 5, '没收电热锅，谈话教育', '2026-11-28', '张宿管'),
  ((SELECT id FROM student WHERE student_no='20230106'), '夜不归宿', 4, '书面检讨，通报班级', '2026-11-29', '张宿管'),
  ((SELECT id FROM student WHERE student_no='20230107'), '室内喧哗', 2, '口头警告', '2026-11-25', '张宿管'),
  ((SELECT id FROM student WHERE student_no='20230205'), '晚归', 2, '登记提醒', '2026-11-30', '李宿管'),
  ((SELECT id FROM student WHERE student_no='20230102'), '卫生不达标', 3, '责令当日整改', '2026-11-27', '张宿管'),
  ((SELECT id FROM student WHERE student_no='20230202'), '违规电器', 5, '没收卷发棒，谈话教育', '2026-11-29', '李宿管');

-- ---------- 卫生检查 ----------
INSERT INTO dorm_hygiene (room_id, check_date, score, checker, remark, civilized) VALUES
  ((SELECT id FROM dorm_room WHERE room_no='101'), '2026-11-28', 92, '张宿管', '桌面整洁', 1),
  ((SELECT id FROM dorm_room WHERE room_no='102'), '2026-11-28', 85, '张宿管', '地面有杂物', 0),
  ((SELECT id FROM dorm_room WHERE room_no='201'), '2026-11-28', 95, '李宿管', '内务优秀', 1),
  ((SELECT id FROM dorm_room WHERE room_no='202'), '2026-11-28', 78, '李宿管', '物品堆放较多', 0),
  ((SELECT id FROM dorm_room WHERE room_no='101'), '2026-11-30', 90, '张宿管', '保持良好', 1),
  ((SELECT id FROM dorm_room WHERE room_no='102'), '2026-11-30', 88, '张宿管', '已整改', 0),
  ((SELECT id FROM dorm_room WHERE room_no='201'), '2026-11-30', 96, '李宿管', '文明宿舍', 1),
  ((SELECT id FROM dorm_room WHERE room_no='202'), '2026-11-30', 76, '李宿管', '需继续整理', 0);

-- ---------- 访客登记 ----------
INSERT INTO visitor (visitor_name, visitor_phone, student_id, visit_time, leave_time, reason, operator) VALUES
  ('王家长', '13600000001', (SELECT id FROM student WHERE student_no='20230101'), '2026-11-28 10:20:00', '2026-11-28 11:40:00', '家长送衣物', '张宿管'),
  ('李同学', '13600000002', (SELECT id FROM student WHERE student_no='20230105'), '2026-11-29 15:10:00', '2026-11-29 16:00:00', '同学探望', '张宿管'),
  ('赵家长', '13600000003', (SELECT id FROM student WHERE student_no='20230201'), '2026-11-29 09:30:00', '2026-11-29 10:50:00', '家长送生活费', '李宿管'),
  ('孙同学', '13600000004', (SELECT id FROM student WHERE student_no='20230203'), '2026-11-30 14:00:00', '2026-11-30 15:20:00', '取送资料', '李宿管'),
  ('周家长', '13600000005', (SELECT id FROM student WHERE student_no='20230107'), '2026-12-01 11:00:00', '2026-12-01 12:10:00', '家长探望', '张宿管'),
  ('吴同学', '13600000006', (SELECT id FROM student WHERE student_no='20230205'), '2026-12-01 16:30:00', NULL, '朋友来访', '李宿管');

-- ---------- 费用记录 ----------
INSERT INTO fee_record (room_id, fee_type, period, amount, pay_status, pay_time, remark) VALUES
  ((SELECT id FROM dorm_room WHERE room_no='101'), '水费', '2026-11', 35.00, 1, '2026-11-25 09:00:00', ''),
  ((SELECT id FROM dorm_room WHERE room_no='101'), '电费', '2026-11', 86.50, 1, '2026-11-25 09:05:00', ''),
  ((SELECT id FROM dorm_room WHERE room_no='102'), '水费', '2026-11', 32.00, 0, NULL, '待缴费'),
  ((SELECT id FROM dorm_room WHERE room_no='102'), '电费', '2026-11', 78.00, 0, NULL, '待缴费'),
  ((SELECT id FROM dorm_room WHERE room_no='201'), '水费', '2026-11', 30.00, 1, '2026-11-26 10:00:00', ''),
  ((SELECT id FROM dorm_room WHERE room_no='201'), '电费', '2026-11', 69.80, 1, '2026-11-26 10:10:00', ''),
  ((SELECT id FROM dorm_room WHERE room_no='202'), '水费', '2026-11', 33.50, 0, NULL, '待缴费'),
  ((SELECT id FROM dorm_room WHERE room_no='202'), '电费', '2026-11', 92.00, 0, NULL, '待缴费');

-- ---------- 补充公告 ----------
INSERT INTO notice (title, content, target_type, publisher, status) VALUES
  ('关于开展冬季宿舍安全大检查的通知', '12月5日下午将逐寝检查违规电器、私拉电线等安全隐患，请各宿舍提前自查整改。', 'ALL', '系统管理员', 1),
  ('宿舍门禁时间调整提醒', '自12月1日起，宿舍楼门禁时间为 23:00，晚归同学请配合登记。', 'ALL', '系统管理员', 1),
  ('文明宿舍评选结果公示', '经卫生检查与日常表现综合评定，101、201 宿舍获评本月“文明宿舍”，予以公示。', 'ALL', '系统管理员', 1),
  ('关于寒假宿舍安排的预通知', '寒假留宿同学请于12月20日前向辅导员提交留宿申请，具体安排另行通知。', 'ALL', '系统管理员', 1);
