-- =============================================================
-- 学生宿舍管理系统 数据库脚本（MySQL 8.0，utf8mb4）
-- 字符集：utf8mb4；排序：utf8mb4_general_ci
-- =============================================================
DROP DATABASE IF EXISTS dorm;
CREATE DATABASE dorm DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE dorm;

-- ----------------------------
-- 1. 用户 / 角色 / 菜单
-- ----------------------------
CREATE TABLE sys_user (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  username    VARCHAR(50)  NOT NULL COMMENT '登录账号',
  password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密密码',
  real_name   VARCHAR(50)  DEFAULT NULL COMMENT '姓名',
  phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  role_code   VARCHAR(30)  NOT NULL DEFAULT 'STUDENT' COMMENT '角色编码 ADMIN/MANAGER/COUNSELOR/STUDENT',
  status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 1启用 0停用',
  create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username)
) ENGINE = InnoDB COMMENT '系统用户表';

CREATE TABLE sys_role (
  id         BIGINT      NOT NULL AUTO_INCREMENT,
  role_name  VARCHAR(50) NOT NULL COMMENT '角色名称',
  role_code  VARCHAR(30) NOT NULL COMMENT '角色编码',
  remark     VARCHAR(200) DEFAULT NULL,
  deleted    TINYINT     NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_role_code (role_code)
) ENGINE = InnoDB COMMENT '角色表';

CREATE TABLE sys_menu (
  id          BIGINT      NOT NULL AUTO_INCREMENT,
  parent_id   BIGINT      NOT NULL DEFAULT 0 COMMENT '父菜单',
  menu_name   VARCHAR(50) NOT NULL,
  path        VARCHAR(100) DEFAULT NULL COMMENT '前端路由路径',
  component   VARCHAR(100) DEFAULT NULL COMMENT '前端组件路径',
  perms       VARCHAR(100) DEFAULT NULL COMMENT '权限标识',
  menu_type   CHAR(1)     NOT NULL DEFAULT 'M' COMMENT 'M目录 C菜单 B按钮',
  icon        VARCHAR(50)  DEFAULT NULL,
  sort        INT         NOT NULL DEFAULT 0,
  visible     TINYINT     NOT NULL DEFAULT 1,
  PRIMARY KEY (id)
) ENGINE = InnoDB COMMENT '菜单表';

CREATE TABLE sys_role_menu (
  role_id BIGINT NOT NULL,
  menu_id BIGINT NOT NULL,
  PRIMARY KEY (role_id, menu_id)
) ENGINE = InnoDB COMMENT '角色菜单关联表';

CREATE TABLE sys_log (
  id          BIGINT      NOT NULL AUTO_INCREMENT,
  username    VARCHAR(50) DEFAULT NULL,
  operation   VARCHAR(100) DEFAULT NULL COMMENT '操作描述',
  method      VARCHAR(200) DEFAULT NULL,
  params      TEXT,
  ip          VARCHAR(50)  DEFAULT NULL,
  cost_time   BIGINT      DEFAULT 0 COMMENT '耗时 ms',
  create_time DATETIME    DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE = InnoDB COMMENT '操作日志表';

-- ----------------------------
-- 2. 学生 / 楼栋 / 房间 / 床位
-- ----------------------------
CREATE TABLE student (
  id         BIGINT      NOT NULL AUTO_INCREMENT,
  student_no VARCHAR(20) NOT NULL COMMENT '学号',
  name       VARCHAR(50) NOT NULL COMMENT '姓名',
  gender     CHAR(1)     NOT NULL COMMENT '男/女',
  college    VARCHAR(50) DEFAULT NULL COMMENT '学院',
  major      VARCHAR(50) DEFAULT NULL COMMENT '专业',
  class_name VARCHAR(50) DEFAULT NULL COMMENT '班级',
  phone      VARCHAR(20) DEFAULT NULL,
  id_card    VARCHAR(20) DEFAULT NULL,
  status     VARCHAR(20) NOT NULL DEFAULT '在读' COMMENT '在读/休学/毕业/退学',
  remark     VARCHAR(255) DEFAULT NULL,
  create_time DATETIME   DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME   DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted    TINYINT     NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_student_no (student_no)
) ENGINE = InnoDB COMMENT '学生档案表';

CREATE TABLE dorm_building (
  id           BIGINT      NOT NULL AUTO_INCREMENT,
  building_no  VARCHAR(20) NOT NULL COMMENT '楼栋编号',
  name         VARCHAR(50) NOT NULL COMMENT '楼栋名称',
  floors       INT         NOT NULL DEFAULT 6 COMMENT '楼层数',
  gender_limit CHAR(1)     NOT NULL COMMENT '性别限制 男/女',
  manager      VARCHAR(50) DEFAULT NULL COMMENT '宿管员',
  phone        VARCHAR(20) DEFAULT NULL,
  remark       VARCHAR(255) DEFAULT NULL,
  deleted      TINYINT     NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_building_no (building_no)
) ENGINE = InnoDB COMMENT '楼栋表';

CREATE TABLE dorm_room (
  id         BIGINT      NOT NULL AUTO_INCREMENT,
  building_id BIGINT      NOT NULL COMMENT '所属楼栋',
  room_no    VARCHAR(20) NOT NULL COMMENT '房间号',
  floor      INT         NOT NULL COMMENT '楼层',
  room_type  VARCHAR(20) DEFAULT '四人间' COMMENT '房型 二人间/四人间/六人间',
  bed_count  INT         NOT NULL DEFAULT 4 COMMENT '床位数',
  status     TINYINT     NOT NULL DEFAULT 1 COMMENT '1可用 0停用',
  remark     VARCHAR(255) DEFAULT NULL,
  deleted    TINYINT     NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_building (building_id)
) ENGINE = InnoDB COMMENT '房间表';

CREATE TABLE dorm_bed (
  id      BIGINT      NOT NULL AUTO_INCREMENT,
  room_id BIGINT      NOT NULL,
  bed_no  VARCHAR(20) NOT NULL COMMENT '床位号',
  status  TINYINT     NOT NULL DEFAULT 0 COMMENT '0空闲 1已住 2维修',
  remark  VARCHAR(255) DEFAULT NULL,
  deleted TINYINT     NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_room (room_id)
) ENGINE = InnoDB COMMENT '床位表';

CREATE TABLE dorm_live_record (
  id            BIGINT      NOT NULL AUTO_INCREMENT,
  student_id    BIGINT      NOT NULL,
  bed_id        BIGINT      NOT NULL,
  room_id       BIGINT      NOT NULL,
  building_id   BIGINT      NOT NULL,
  check_in_time DATETIME    DEFAULT NULL COMMENT '入住时间',
  check_out_time DATETIME   DEFAULT NULL COMMENT '退宿时间',
  status        TINYINT    NOT NULL DEFAULT 1 COMMENT '1在住 2已退宿 3已调宿',
  remark        VARCHAR(255) DEFAULT NULL,
  deleted       TINYINT    NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_student (student_id)
) ENGINE = InnoDB COMMENT '住宿记录表';

-- ----------------------------
-- 3. 日常事务
-- ----------------------------
CREATE TABLE dorm_inspection (
  id           BIGINT      NOT NULL AUTO_INCREMENT,
  student_id   BIGINT      NOT NULL,
  bed_id       BIGINT      DEFAULT NULL,
  inspect_date DATE        NOT NULL COMMENT '查寝日期',
  result       VARCHAR(20) NOT NULL COMMENT '在寝/晚归/夜不归宿/请假',
  inspector    VARCHAR(50) DEFAULT NULL COMMENT '检查人',
  remark       VARCHAR(255) DEFAULT NULL,
  deleted      TINYINT     NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
) ENGINE = InnoDB COMMENT '查寝记录表';

CREATE TABLE dorm_violation (
  id            BIGINT      NOT NULL AUTO_INCREMENT,
  student_id    BIGINT      NOT NULL,
  type          VARCHAR(50) NOT NULL COMMENT '违纪类型',
  points        INT         NOT NULL DEFAULT 0 COMMENT '扣分',
  handle_result VARCHAR(255) DEFAULT NULL,
  record_date   DATE        NOT NULL,
  operator      VARCHAR(50) DEFAULT NULL,
  deleted       TINYINT     NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
) ENGINE = InnoDB COMMENT '违纪记录表';

CREATE TABLE dorm_hygiene (
  id        BIGINT      NOT NULL AUTO_INCREMENT,
  room_id   BIGINT      NOT NULL,
  check_date DATE       NOT NULL,
  score     INT         NOT NULL DEFAULT 0 COMMENT '卫生评分',
  checker   VARCHAR(50) DEFAULT NULL,
  remark    VARCHAR(255) DEFAULT NULL,
  civilized TINYINT     NOT NULL DEFAULT 0 COMMENT '是否文明宿舍 1是 0否',
  deleted   TINYINT     NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
) ENGINE = InnoDB COMMENT '卫生检查表';

CREATE TABLE visitor (
  id           BIGINT      NOT NULL AUTO_INCREMENT,
  visitor_name VARCHAR(50) NOT NULL COMMENT '来访人',
  visitor_phone VARCHAR(20) DEFAULT NULL,
  student_id   BIGINT      NOT NULL,
  visit_time   DATETIME    NOT NULL,
  leave_time   DATETIME    DEFAULT NULL,
  reason       VARCHAR(255) DEFAULT NULL,
  operator     VARCHAR(50) DEFAULT NULL,
  deleted      TINYINT     NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
) ENGINE = InnoDB COMMENT '访客登记表';

-- ----------------------------
-- 4. 报修 / 费用 / 公告
-- ----------------------------
CREATE TABLE repair_worker (
  id     BIGINT      NOT NULL AUTO_INCREMENT,
  name   VARCHAR(50) NOT NULL,
  phone  VARCHAR(20) DEFAULT NULL,
  skill  VARCHAR(50) DEFAULT NULL COMMENT '擅长工种',
  status TINYINT     NOT NULL DEFAULT 1,
  deleted TINYINT    NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
) ENGINE = InnoDB COMMENT '维修人员表';

CREATE TABLE repair_order (
  id          BIGINT      NOT NULL AUTO_INCREMENT,
  order_no    VARCHAR(30) NOT NULL COMMENT '工单编号',
  room_id     BIGINT      NOT NULL,
  student_id  BIGINT      DEFAULT NULL,
  fault_type  VARCHAR(50) NOT NULL COMMENT '故障类型',
  description VARCHAR(500) DEFAULT NULL,
  images      TEXT COMMENT '图片 JSON 数组',
  urgency     TINYINT     NOT NULL DEFAULT 0 COMMENT '0普通 1紧急',
  status      TINYINT     NOT NULL DEFAULT 0 COMMENT '0待受理 1维修中 2已完成 3已评价',
  worker_id   BIGINT      DEFAULT NULL,
  worker_name VARCHAR(50) DEFAULT NULL,
  score       INT         DEFAULT NULL,
  comment     VARCHAR(255) DEFAULT NULL,
  create_time DATETIME    DEFAULT CURRENT_TIMESTAMP,
  finish_time DATETIME    DEFAULT NULL,
  update_time DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted     TINYINT     NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_no (order_no)
) ENGINE = InnoDB COMMENT '报修工单表';

CREATE TABLE fee_record (
  id         BIGINT      NOT NULL AUTO_INCREMENT,
  room_id    BIGINT      NOT NULL,
  fee_type   VARCHAR(10) NOT NULL COMMENT '水费/电费',
  period     VARCHAR(7)  NOT NULL COMMENT '账期 YYYY-MM',
  amount     DECIMAL(10,2) NOT NULL DEFAULT 0,
  pay_status TINYINT     NOT NULL DEFAULT 0 COMMENT '0未缴 1已缴',
  pay_time   DATETIME    DEFAULT NULL,
  remark     VARCHAR(255) DEFAULT NULL,
  deleted    TINYINT     NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_room (room_id)
) ENGINE = InnoDB COMMENT '费用记录表';

CREATE TABLE notice (
  id          BIGINT      NOT NULL AUTO_INCREMENT,
  title       VARCHAR(100) NOT NULL,
  content     TEXT,
  target_type VARCHAR(10) NOT NULL DEFAULT 'ALL' COMMENT 'ALL全院 BUILDING楼栋',
  target_id   BIGINT      DEFAULT NULL,
  top_flag    TINYINT     NOT NULL DEFAULT 0 COMMENT '置顶 1是 0否',
  publisher   VARCHAR(50) DEFAULT NULL,
  publish_time DATETIME   DEFAULT CURRENT_TIMESTAMP,
  status      TINYINT     NOT NULL DEFAULT 1 COMMENT '1发布 0草稿',
  deleted     TINYINT     NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
) ENGINE = InnoDB COMMENT '公告表';

-- ----------------------------
-- 初始化数据
-- ----------------------------
INSERT INTO sys_role (role_name, role_code, remark) VALUES
  ('超级管理员', 'ADMIN', '全部权限'),
  ('宿管员',     'MANAGER', '楼栋日常管理'),
  ('辅导员',     'COUNSELOR', '学生事务'),
  ('学生',       'STUDENT', '本人信息与报修');

-- 默认账号 admin / 123456（BCrypt），如登录失败请用 BCryptPasswordEncoder 重新生成
INSERT INTO sys_user (username, password, real_name, phone, role_code, status) VALUES
  ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', '13800000000', 'ADMIN', 1),
  ('manager1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张宿管', '13800000001', 'MANAGER', 1);

INSERT INTO dorm_building (building_no, name, floors, gender_limit, manager, phone) VALUES
  ('A01', '1号男生宿舍楼', 6, '男', '张宿管', '13800000001'),
  ('B01', '1号女生宿舍楼', 6, '女', '李宿管', '13800000002');

INSERT INTO dorm_room (building_id, room_no, floor, room_type, bed_count) VALUES
  (1, '101', 1, '四人间', 4),
  (1, '102', 1, '四人间', 4),
  (2, '201', 1, '四人间', 4),
  (2, '202', 1, '四人间', 4);

INSERT INTO dorm_bed (room_id, bed_no) VALUES
  (1, '101-1'), (1, '101-2'), (1, '101-3'), (1, '101-4'),
  (2, '102-1'), (2, '102-2'), (2, '102-3'), (2, '102-4'),
  (3, '201-1'), (3, '201-2'), (3, '201-3'), (3, '201-4'),
  (4, '202-1'), (4, '202-2'), (4, '202-3'), (4, '202-4');

INSERT INTO student (student_no, name, gender, college, major, class_name, phone, status) VALUES
  ('20230101', '林泽宇', '男', '机械工程学院', '机械设计制造', '机设2301', '13900000001', '在读'),
  ('20230102', '黄俊杰', '男', '机械工程学院', '机械设计制造', '机设2301', '13900000002', '在读'),
  ('20230201', '沈雨桐', '女', '信息工程学院', '软件工程', '软件2301', '13900000003', '在读'),
  ('20230202', '何思琪', '女', '信息工程学院', '软件工程', '软件2301', '13900000004', '在读');

INSERT INTO notice (title, content, target_type, publisher) VALUES
  ('关于冬季宿舍安全检查的通知', '本周五下午进行冬季宿舍安全检查，请各宿舍提前整理，严禁使用大功率电器。', 'ALL', '系统管理员');
