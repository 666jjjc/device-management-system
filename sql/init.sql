-- =====================================================================
-- 设备管理系统 数据库初始化脚本
-- 数据库：MySQL 8.0+
-- 字符集：utf8mb4
-- 默认账号：admin / 123456（其余账号均可在用户管理中重置）
-- 执行方式：mysql -uroot -p < init.sql  或在 Navicat 中直接运行
-- =====================================================================

CREATE DATABASE IF NOT EXISTS device_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE device_management;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS sys_oper_log;
DROP TABLE IF EXISTS device_repair;
DROP TABLE IF EXISTS device;
DROP TABLE IF EXISTS device_category;
DROP TABLE IF EXISTS sys_role_permission;
DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_permission;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_dept;

SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- 1. 部门表（学院 / 专业 / 班级 三级树，数表结构）
-- ---------------------------------------------------------------------
CREATE TABLE sys_dept (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '部门ID',
    parent_id   BIGINT       NOT NULL DEFAULT 0 COMMENT '上级部门ID，0为顶级',
    ancestors   VARCHAR(255) NOT NULL DEFAULT '0' COMMENT '祖级链，如 0,1,101',
    dept_name   VARCHAR(64)  NOT NULL COMMENT '部门名称',
    dept_type   TINYINT      NOT NULL DEFAULT 3 COMMENT '1-学院 2-专业 3-班级',
    leader      VARCHAR(32)  DEFAULT NULL COMMENT '负责人',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    order_num   INT          NOT NULL DEFAULT 1 COMMENT '排序',
    status      TINYINT      NOT NULL DEFAULT 0 COMMENT '0-正常 1-停用',
    del_flag    TINYINT      NOT NULL DEFAULT 0 COMMENT '0-存在 1-删除',
    create_time DATETIME     DEFAULT NULL,
    update_time DATETIME     DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_dept_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表（学院/专业/班级）';

-- ---------------------------------------------------------------------
-- 2. 用户表
-- ---------------------------------------------------------------------
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    dept_id     BIGINT       DEFAULT NULL COMMENT '所属部门（班级/专业/学院）',
    username    VARCHAR(64)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(255) NOT NULL COMMENT 'BCrypt密码',
    nickname    VARCHAR(64)  NOT NULL COMMENT '姓名',
    avatar      VARCHAR(500) DEFAULT NULL COMMENT '头像（MinIO地址）',
    email       VARCHAR(100) DEFAULT NULL,
    phone       VARCHAR(20)  DEFAULT NULL,
    gender      TINYINT      NOT NULL DEFAULT 0 COMMENT '0-未知 1-男 2-女',
    status      TINYINT      NOT NULL DEFAULT 0 COMMENT '0-正常 1-停用',
    remark      VARCHAR(500) DEFAULT NULL,
    del_flag    TINYINT      NOT NULL DEFAULT 0,
    create_time DATETIME     DEFAULT NULL,
    update_time DATETIME     DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_user_dept (dept_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ---------------------------------------------------------------------
-- 3. 角色表
-- ---------------------------------------------------------------------
CREATE TABLE sys_role (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    role_name   VARCHAR(64)  NOT NULL COMMENT '角色名称',
    role_key    VARCHAR(64)  NOT NULL COMMENT '角色标识',
    data_scope  TINYINT      NOT NULL DEFAULT 4 COMMENT '1-全部 2-本部门及以下 3-本部门 4-仅本人',
    order_num   INT          NOT NULL DEFAULT 1,
    status      TINYINT      NOT NULL DEFAULT 0 COMMENT '0-正常 1-停用',
    remark      VARCHAR(500) DEFAULT NULL,
    del_flag    TINYINT      NOT NULL DEFAULT 0,
    create_time DATETIME     DEFAULT NULL,
    update_time DATETIME     DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_key (role_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ---------------------------------------------------------------------
-- 4. 权限表（模块 / 目录 / 按钮 三级）
-- ---------------------------------------------------------------------
CREATE TABLE sys_permission (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    parent_id   BIGINT       NOT NULL DEFAULT 0,
    perm_name   VARCHAR(64)  NOT NULL COMMENT '权限名称',
    perm_type   TINYINT      NOT NULL COMMENT '1-模块 2-目录 3-按钮',
    perms       VARCHAR(100) DEFAULT NULL COMMENT '权限标识，如 device:list:add',
    path        VARCHAR(200) DEFAULT NULL COMMENT '路由地址',
    component   VARCHAR(200) DEFAULT NULL COMMENT '前端组件路径',
    icon        VARCHAR(64)  DEFAULT NULL COMMENT '图标',
    order_num   INT          NOT NULL DEFAULT 1,
    visible     TINYINT      NOT NULL DEFAULT 0 COMMENT '0-显示 1-隐藏',
    status      TINYINT      NOT NULL DEFAULT 0 COMMENT '0-正常 1-停用',
    create_time DATETIME     DEFAULT NULL,
    update_time DATETIME     DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_perm_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表（模块/目录/按钮）';

-- ---------------------------------------------------------------------
-- 5. 用户-角色 多对多
-- ---------------------------------------------------------------------
CREATE TABLE sys_user_role (
    id      BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ---------------------------------------------------------------------
-- 6. 角色-权限 多对多
-- ---------------------------------------------------------------------
CREATE TABLE sys_role_permission (
    id            BIGINT NOT NULL AUTO_INCREMENT,
    role_id       BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_perm (role_id, permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- ---------------------------------------------------------------------
-- 7. 设备分类
-- ---------------------------------------------------------------------
CREATE TABLE device_category (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    parent_id     BIGINT       NOT NULL DEFAULT 0,
    category_name VARCHAR(64)  NOT NULL,
    order_num     INT          NOT NULL DEFAULT 1,
    remark        VARCHAR(255) DEFAULT NULL,
    create_time   DATETIME     DEFAULT NULL,
    update_time   DATETIME     DEFAULT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备分类表';

-- ---------------------------------------------------------------------
-- 8. 设备台账
-- ---------------------------------------------------------------------
CREATE TABLE device (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    device_code   VARCHAR(64)   NOT NULL COMMENT '设备编号',
    device_name   VARCHAR(100)  NOT NULL COMMENT '设备名称',
    category_id   BIGINT        DEFAULT NULL COMMENT '设备分类',
    dept_id       BIGINT        DEFAULT NULL COMMENT '归属班级部门',
    location_type TINYINT       NOT NULL DEFAULT 1 COMMENT '1-机房 2-教室 3-宿舍',
    room_name     VARCHAR(100)  DEFAULT NULL COMMENT '具体场所',
    brand         VARCHAR(64)   DEFAULT NULL,
    model         VARCHAR(100)  DEFAULT NULL,
    ip            VARCHAR(64)   DEFAULT NULL,
    mac           VARCHAR(64)   DEFAULT NULL,
    purchase_date DATE          DEFAULT NULL,
    price         DECIMAL(12,2) DEFAULT NULL,
    status        TINYINT       NOT NULL DEFAULT 1 COMMENT '1-在用 2-闲置 3-维修中 4-已报废',
    image_url     VARCHAR(500)  DEFAULT NULL COMMENT '设备图片（MinIO）',
    detail_html   MEDIUMTEXT    DEFAULT NULL COMMENT '设备详情（富文本）',
    remark        VARCHAR(500)  DEFAULT NULL,
    create_by     BIGINT        DEFAULT NULL COMMENT '创建人',
    del_flag      TINYINT       NOT NULL DEFAULT 0,
    create_time   DATETIME      DEFAULT NULL,
    update_time   DATETIME      DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_device_code (device_code),
    KEY idx_device_dept (dept_id),
    KEY idx_device_category (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备台账表';

-- ---------------------------------------------------------------------
-- 9. 维修工单
-- ---------------------------------------------------------------------
CREATE TABLE device_repair (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    device_id     BIGINT        NOT NULL,
    dept_id       BIGINT        DEFAULT NULL,
    fault_desc    VARCHAR(500)  NOT NULL COMMENT '故障描述',
    repair_status TINYINT       NOT NULL DEFAULT 0 COMMENT '0-待处理 1-维修中 2-已完成',
    reporter      VARCHAR(64)   DEFAULT NULL COMMENT '报修人',
    repairer      VARCHAR(64)   DEFAULT NULL COMMENT '维修人',
    repair_time   DATETIME      DEFAULT NULL,
    cost          DECIMAL(12,2) DEFAULT NULL,
    result        VARCHAR(500)  DEFAULT NULL COMMENT '维修结果',
    create_time   DATETIME      DEFAULT NULL,
    update_time   DATETIME      DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_repair_device (device_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备维修工单表';

-- ---------------------------------------------------------------------
-- 10. 操作日志
-- ---------------------------------------------------------------------
CREATE TABLE sys_oper_log (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    title          VARCHAR(100) DEFAULT NULL COMMENT '操作模块',
    method         VARCHAR(200) DEFAULT NULL COMMENT '方法',
    request_method VARCHAR(10)  DEFAULT NULL,
    oper_name      VARCHAR(64)  DEFAULT NULL,
    dept_name      VARCHAR(64)  DEFAULT NULL,
    oper_url       VARCHAR(255) DEFAULT NULL,
    oper_ip        VARCHAR(64)  DEFAULT NULL,
    status         TINYINT      NOT NULL DEFAULT 0 COMMENT '0-成功 1-失败',
    error_msg      VARCHAR(500) DEFAULT NULL,
    cost_time      BIGINT       DEFAULT NULL,
    oper_time      DATETIME     DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_log_time (oper_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';


-- =====================================================================
-- 初始化数据
-- =====================================================================

-- 部门：学院 -> 专业 -> 班级
INSERT INTO sys_dept (id, parent_id, ancestors, dept_name, dept_type, leader, phone, order_num, status, del_flag, create_time, update_time) VALUES
(1, 0, '0', '计算机学院', 1, '赵院长', '0951-2000001', 1, 0, 0, NOW(), NOW()),
(2, 0, '0', '电子信息学院', 1, '钱院长', '0951-2000002', 2, 0, 0, NOW(), NOW()),
(3, 0, '0', '机械工程学院', 1, '孙院长', '0951-2000003', 3, 0, 0, NOW(), NOW()),
(101, 1, '0,1', '计算机科学与技术', 2, '李主任', NULL, 1, 0, 0, NOW(), NOW()),
(102, 1, '0,1', '软件工程', 2, '周主任', NULL, 2, 0, 0, NOW(), NOW()),
(103, 1, '0,1', '大数据技术', 2, '吴主任', NULL, 3, 0, 0, NOW(), NOW()),
(104, 1, '0,1', '云计算技术', 2, '郑主任', NULL, 4, 0, 0, NOW(), NOW()),
(201, 2, '0,2', '电子信息工程', 2, '王主任', NULL, 1, 0, 0, NOW(), NOW()),
(202, 2, '0,2', '通信工程', 2, '冯主任', NULL, 2, 0, 0, NOW(), NOW()),
(301, 3, '0,3', '机械设计制造及其自动化', 2, '陈主任', NULL, 1, 0, 0, NOW(), NOW()),
(1101, 101, '0,1,101', '24级计算机科学与技术1班', 3, '王强', NULL, 1, 0, 0, NOW(), NOW()),
(1102, 101, '0,1,101', '25级计算机科学与技术2班', 3, '刘敏', NULL, 2, 0, 0, NOW(), NOW()),
(1103, 101, '0,1,101', '24级计算机科学与技术3班', 3, '赵磊', NULL, 3, 0, 0, NOW(), NOW()),
(1201, 102, '0,1,102', '25级软件工程3班', 3, '孙悦', NULL, 1, 0, 0, NOW(), NOW()),
(1202, 102, '0,1,102', '24级软件工程1班', 3, '周杰', NULL, 2, 0, 0, NOW(), NOW()),
(1301, 103, '0,1,103', '25级大数据技术2班', 3, '陈晨', NULL, 1, 0, 0, NOW(), NOW()),
(1302, 103, '0,1,103', '24级大数据技术1班', 3, '杨帆', NULL, 2, 0, 0, NOW(), NOW()),
(1401, 104, '0,1,104', '24级云计算技术6班', 3, '黄磊', NULL, 1, 0, 0, NOW(), NOW()),
(1402, 104, '0,1,104', '25级云计算技术1班', 3, '林娜', NULL, 2, 0, 0, NOW(), NOW()),
(2101, 201, '0,2,201', '24级电子信息工程1班', 3, '高翔', NULL, 1, 0, 0, NOW(), NOW()),
(2201, 202, '0,2,202', '25级通信工程2班', 3, '徐静', NULL, 1, 0, 0, NOW(), NOW()),
(3101, 301, '0,3,301', '24级机械设计制造1班', 3, '马超', NULL, 1, 0, 0, NOW(), NOW());

-- 角色
INSERT INTO sys_role (id, role_name, role_key, data_scope, order_num, status, remark, del_flag, create_time, update_time) VALUES
(1, '超级管理员', 'admin', 1, 1, 0, '拥有全部菜单与按钮权限，可管理所有部门数据', 0, NOW(), NOW()),
(2, '设备管理员', 'device_admin', 2, 2, 0, '负责全校设备台账、分类与维修工单管理', 0, NOW(), NOW()),
(3, '学院管理员', 'college_admin', 2, 3, 0, '管理本学院及下属专业、班级的设备', 0, NOW(), NOW()),
(4, '教师', 'teacher', 3, 4, 0, '查看本班级设备，可发起报修', 0, NOW(), NOW()),
(5, '学生', 'student', 3, 5, 0, '查看本班级设备，可使用 AI 助手', 0, NOW(), NOW());

-- 权限：模块 / 目录 / 按钮
INSERT INTO sys_permission (id, parent_id, perm_name, perm_type, perms, path, component, icon, order_num, visible, status, create_time, update_time) VALUES
-- 工作台
(1, 0, '工作台', 1, NULL, '/dashboard', NULL, 'Odometer', 1, 0, 0, NOW(), NOW()),
(2, 1, '数据看板', 2, 'dashboard:view', '/dashboard/index', 'dashboard/index', 'DataLine', 1, 0, 0, NOW(), NOW()),
(201, 2, '查看看板', 3, 'dashboard:view', NULL, NULL, NULL, 1, 0, 0, NOW(), NOW()),
-- 设备资产
(10, 0, '设备资产', 1, NULL, '/device', NULL, 'Monitor', 2, 0, 0, NOW(), NOW()),
(11, 10, '设备台账', 2, 'device:list:query', '/device/list', 'device/list/index', 'List', 1, 0, 0, NOW(), NOW()),
(111, 11, '设备查询', 3, 'device:list:query', NULL, NULL, NULL, 1, 0, 0, NOW(), NOW()),
(112, 11, '设备新增', 3, 'device:list:add', NULL, NULL, NULL, 2, 0, 0, NOW(), NOW()),
(113, 11, '设备修改', 3, 'device:list:edit', NULL, NULL, NULL, 3, 0, 0, NOW(), NOW()),
(114, 11, '设备删除', 3, 'device:list:delete', NULL, NULL, NULL, 4, 0, 0, NOW(), NOW()),
(115, 11, '设备详情', 3, 'device:list:detail', NULL, NULL, NULL, 5, 0, 0, NOW(), NOW()),
(116, 11, '设备导出', 3, 'device:list:export', NULL, NULL, NULL, 6, 0, 0, NOW(), NOW()),
(12, 10, '设备分类', 2, 'device:category:query', '/device/category', 'device/category/index', 'Files', 2, 0, 0, NOW(), NOW()),
(121, 12, '分类查询', 3, 'device:category:query', NULL, NULL, NULL, 1, 0, 0, NOW(), NOW()),
(122, 12, '分类新增', 3, 'device:category:add', NULL, NULL, NULL, 2, 0, 0, NOW(), NOW()),
(123, 12, '分类修改', 3, 'device:category:edit', NULL, NULL, NULL, 3, 0, 0, NOW(), NOW()),
(124, 12, '分类删除', 3, 'device:category:delete', NULL, NULL, NULL, 4, 0, 0, NOW(), NOW()),
(13, 10, '维修工单', 2, 'device:repair:query', '/device/repair', 'device/repair/index', 'Tools', 3, 0, 0, NOW(), NOW()),
(131, 13, '工单查询', 3, 'device:repair:query', NULL, NULL, NULL, 1, 0, 0, NOW(), NOW()),
(132, 13, '工单新增', 3, 'device:repair:add', NULL, NULL, NULL, 2, 0, 0, NOW(), NOW()),
(133, 13, '工单处理', 3, 'device:repair:edit', NULL, NULL, NULL, 3, 0, 0, NOW(), NOW()),
(134, 13, '工单删除', 3, 'device:repair:delete', NULL, NULL, NULL, 4, 0, 0, NOW(), NOW()),
-- 组织权限
(20, 0, '组织权限', 1, NULL, '/system', NULL, 'Setting', 3, 0, 0, NOW(), NOW()),
(21, 20, '组织架构', 2, 'system:dept:query', '/system/dept', 'system/dept/index', 'OfficeBuilding', 1, 0, 0, NOW(), NOW()),
(211, 21, '部门查询', 3, 'system:dept:query', NULL, NULL, NULL, 1, 0, 0, NOW(), NOW()),
(212, 21, '部门新增', 3, 'system:dept:add', NULL, NULL, NULL, 2, 0, 0, NOW(), NOW()),
(213, 21, '部门修改', 3, 'system:dept:edit', NULL, NULL, NULL, 3, 0, 0, NOW(), NOW()),
(214, 21, '部门删除', 3, 'system:dept:delete', NULL, NULL, NULL, 4, 0, 0, NOW(), NOW()),
(22, 20, '用户管理', 2, 'system:user:query', '/system/user', 'system/user/index', 'User', 2, 0, 0, NOW(), NOW()),
(221, 22, '用户查询', 3, 'system:user:query', NULL, NULL, NULL, 1, 0, 0, NOW(), NOW()),
(222, 22, '用户新增', 3, 'system:user:add', NULL, NULL, NULL, 2, 0, 0, NOW(), NOW()),
(223, 22, '用户修改', 3, 'system:user:edit', NULL, NULL, NULL, 3, 0, 0, NOW(), NOW()),
(224, 22, '用户删除', 3, 'system:user:delete', NULL, NULL, NULL, 4, 0, 0, NOW(), NOW()),
(225, 22, '重置密码', 3, 'system:user:reset', NULL, NULL, NULL, 5, 0, 0, NOW(), NOW()),
(23, 20, '角色管理', 2, 'system:role:query', '/system/role', 'system/role/index', 'Avatar', 3, 0, 0, NOW(), NOW()),
(231, 23, '角色查询', 3, 'system:role:query', NULL, NULL, NULL, 1, 0, 0, NOW(), NOW()),
(232, 23, '角色新增', 3, 'system:role:add', NULL, NULL, NULL, 2, 0, 0, NOW(), NOW()),
(233, 23, '角色修改', 3, 'system:role:edit', NULL, NULL, NULL, 3, 0, 0, NOW(), NOW()),
(234, 23, '角色删除', 3, 'system:role:delete', NULL, NULL, NULL, 4, 0, 0, NOW(), NOW()),
(24, 20, '菜单权限', 2, 'system:menu:query', '/system/menu', 'system/menu/index', 'Menu', 4, 0, 0, NOW(), NOW()),
(241, 24, '菜单查询', 3, 'system:menu:query', NULL, NULL, NULL, 1, 0, 0, NOW(), NOW()),
(242, 24, '菜单新增', 3, 'system:menu:add', NULL, NULL, NULL, 2, 0, 0, NOW(), NOW()),
(243, 24, '菜单修改', 3, 'system:menu:edit', NULL, NULL, NULL, 3, 0, 0, NOW(), NOW()),
(244, 24, '菜单删除', 3, 'system:menu:delete', NULL, NULL, NULL, 4, 0, 0, NOW(), NOW()),
-- AI 助手
(30, 0, 'AI 助手', 1, NULL, '/ai', NULL, 'MagicStick', 4, 0, 0, NOW(), NOW()),
(31, 30, '智能问答', 2, 'ai:chat:use', '/ai/chat', 'ai/chat/index', 'ChatDotRound', 1, 0, 0, NOW(), NOW()),
(311, 31, '发起对话', 3, 'ai:chat:use', NULL, NULL, NULL, 1, 0, 0, NOW(), NOW()),
-- 运维中心
(40, 0, '运维中心', 1, NULL, '/monitor', NULL, 'DataBoard', 5, 0, 0, NOW(), NOW()),
(41, 40, '操作日志', 2, 'monitor:log:query', '/monitor/log', 'monitor/log/index', 'Document', 1, 0, 0, NOW(), NOW()),
(411, 41, '日志查询', 3, 'monitor:log:query', NULL, NULL, NULL, 1, 0, 0, NOW(), NOW()),
(42, 40, '个人中心', 2, 'profile:view', '/profile', 'profile/index', 'UserFilled', 2, 0, 0, NOW(), NOW()),
(421, 42, '查看资料', 3, 'profile:view', NULL, NULL, NULL, 1, 0, 0, NOW(), NOW());

-- 用户（密码均为 123456，BCrypt 加密）
INSERT INTO sys_user (id, dept_id, username, password, nickname, avatar, email, phone, gender, status, remark, del_flag, create_time, update_time) VALUES
(1, 1, 'admin', '$2a$10$q/E5ixpjjrYS.QTI1VOxmO0NtENGdVk61tPNguwWLBl9/cXDbX416', '系统管理员', NULL, 'admin@example.com', '13800000001', 1, 0, '超级管理员', 0, NOW(), NOW()),
(2, 1, 'device', '$2a$10$q/E5ixpjjrYS.QTI1VOxmO0NtENGdVk61tPNguwWLBl9/cXDbX416', '张伟', NULL, 'zhangwei@example.com', '13800000002', 1, 0, '设备管理员', 0, NOW(), NOW()),
(3, 1, 'college', '$2a$10$q/E5ixpjjrYS.QTI1VOxmO0NtENGdVk61tPNguwWLBl9/cXDbX416', '李娜', NULL, 'lina@example.com', '13800000003', 2, 0, '计算机学院管理员', 0, NOW(), NOW()),
(4, 1101, 'teacher', '$2a$10$q/E5ixpjjrYS.QTI1VOxmO0NtENGdVk61tPNguwWLBl9/cXDbX416', '王强', NULL, 'wangqiang@example.com', '13800000004', 1, 0, '24级计科1班班主任', 0, NOW(), NOW()),
(5, 1101, 'student', '$2a$10$q/E5ixpjjrYS.QTI1VOxmO0NtENGdVk61tPNguwWLBl9/cXDbX416', '刘洋', NULL, 'liuyang@example.com', '13800000005', 1, 0, '24级计科1班学生', 0, NOW(), NOW()),
(6, 1201, 'student2', '$2a$10$q/E5ixpjjrYS.QTI1VOxmO0NtENGdVk61tPNguwWLBl9/cXDbX416', '陈晨', NULL, 'chenchen@example.com', '13800000006', 2, 0, '25级软件工程3班学生', 0, NOW(), NOW());

INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1), (2, 2), (3, 3), (4, 4), (5, 5), (6, 5);

-- 角色授权
-- 超级管理员：全部权限
INSERT INTO sys_role_permission (role_id, permission_id) SELECT 1, id FROM sys_permission;

-- 设备管理员：工作台 + 设备资产全部 + AI + 日志 + 个人中心
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(2,1),(2,2),(2,201),
(2,10),(2,11),(2,111),(2,112),(2,113),(2,114),(2,115),(2,116),
(2,12),(2,121),(2,122),(2,123),(2,124),
(2,13),(2,131),(2,132),(2,133),(2,134),
(2,30),(2,31),(2,311),
(2,40),(2,41),(2,411),(2,42),(2,421);

-- 学院管理员：看板 + 设备查询/修改/详情 + 分类查询 + 工单处理 + AI + 个人中心
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(3,1),(3,2),(3,201),
(3,10),(3,11),(3,111),(3,113),(3,115),
(3,12),(3,121),
(3,13),(3,131),(3,132),(3,133),
(3,30),(3,31),(3,311),
(3,42),(3,421);

-- 教师：看板 + 设备查询/详情 + 报修 + AI + 个人中心
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(4,1),(4,2),(4,201),
(4,10),(4,11),(4,111),(4,115),
(4,13),(4,131),(4,132),
(4,30),(4,31),(4,311),
(4,42),(4,421);

-- 学生：看板 + 设备查询/详情 + AI + 个人中心
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(5,1),(5,2),(5,201),
(5,10),(5,11),(5,111),(5,115),
(5,30),(5,31),(5,311),
(5,42),(5,421);

-- 设备分类
INSERT INTO device_category (id, parent_id, category_name, order_num, remark, create_time, update_time) VALUES
(1, 0, '计算机设备', 1, '台式机、笔记本、服务器等', NOW(), NOW()),
(11, 1, '台式计算机', 1, NULL, NOW(), NOW()),
(12, 1, '笔记本电脑', 2, NULL, NOW(), NOW()),
(13, 1, '服务器', 3, NULL, NOW(), NOW()),
(2, 0, '多媒体设备', 2, '教室多媒体', NOW(), NOW()),
(21, 2, '投影仪', 1, NULL, NOW(), NOW()),
(22, 2, '电子白板', 2, NULL, NOW(), NOW()),
(23, 2, '音响设备', 3, NULL, NOW(), NOW()),
(3, 0, '网络设备', 3, '机房与内部网络', NOW(), NOW()),
(31, 3, '交换机', 1, NULL, NOW(), NOW()),
(32, 3, '无线AP', 2, NULL, NOW(), NOW()),
(4, 0, '宿舍设备', 4, '学生宿舍公共设备', NOW(), NOW()),
(41, 4, '空调', 1, NULL, NOW(), NOW()),
(42, 4, '智能门锁', 2, NULL, NOW(), NOW()),
(43, 4, '洗衣机', 3, NULL, NOW(), NOW()),
(5, 0, '办公设备', 5, '打印复印设备', NOW(), NOW()),
(51, 5, '打印机', 1, NULL, NOW(), NOW());

-- 设备台账（覆盖机房、教室、宿舍三类场所）
INSERT INTO device (device_code, device_name, category_id, dept_id, location_type, room_name, brand, model, ip, mac, purchase_date, price, status, image_url, detail_html, remark, create_by, del_flag, create_time, update_time) VALUES
('SB-2024-0001','教学台式计算机','11',1101,1,'实训楼A305机房','联想','启天M450','192.168.10.11','00-1A-2B-3C-4D-01','2024-09-01',4200.00,1,NULL,'<h3>设备简介</h3><p>联想启天 M450 教学终端，配置 i5-12400 / 16G / 512G SSD，用于 24 级计科 1 班程序设计实训。</p><ul><li>安装 JDK21、IDEA、MySQL8 等开发环境</li><li>每周一、三、五 08:00-17:30 开放</li></ul>','机房主力机型',1,0,NOW(),NOW()),
('SB-2024-0002','教学台式计算机','11',1101,1,'实训楼A305机房','联想','启天M450','192.168.10.12','00-1A-2B-3C-4D-02','2024-09-01',4200.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0003','教学台式计算机','11',1101,1,'实训楼A305机房','联想','启天M450','192.168.10.13','00-1A-2B-3C-4D-03','2024-09-01',4200.00,3,NULL,'<h3>故障说明</h3><p>开机后显示器无信号，疑似显卡接触不良，已提交维修工单。</p>','报修中',1,0,NOW(),NOW()),
('SB-2024-0004','教室多媒体中控','22',1101,2,'教学楼B201教室','希沃','F86EC','192.168.11.21','00-1A-2B-3C-4D-04','2024-08-20',15800.00,1,NULL,NULL,'24级计科1班固定教室',1,0,NOW(),NOW()),
('SB-2024-0005','宿舍空调','41',1101,3,'6号宿舍楼412','格力','KFR-35GW','-','00-1A-2B-3C-4D-05','2023-07-10',2800.00,1,NULL,NULL,'学生宿舍',1,0,NOW(),NOW()),
('SB-2024-0006','智能门锁','42',1101,3,'6号宿舍楼412','德施曼','Q5','-','00-1A-2B-3C-4D-06','2024-03-15',1200.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0007','教学台式计算机','11',1102,1,'实训楼A306机房','惠普','ProDesk 400 G9','192.168.10.21','00-1A-2B-3C-4D-07','2024-09-01',4350.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0008','教学台式计算机','11',1102,1,'实训楼A306机房','惠普','ProDesk 400 G9','192.168.10.22','00-1A-2B-3C-4D-08','2024-09-01',4350.00,2,NULL,NULL,'备用机',1,0,NOW(),NOW()),
('SB-2024-0009','投影仪','21',1102,2,'教学楼B202教室','爱普生','CB-X50','-','00-1A-2B-3C-4D-09','2023-09-10',5200.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0010','宿舍空调','41',1102,3,'6号宿舍楼415','美的','KFR-35GW','-','00-1A-2B-3C-4D-10','2023-07-10',2650.00,3,NULL,NULL,'制冷效果差，已报修',1,0,NOW(),NOW()),
('SB-2024-0011','教学台式计算机','11',1103,1,'实训楼A307机房','联想','启天M450','192.168.10.31','00-1A-2B-3C-4D-11','2024-09-01',4200.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0012','服务器','13',1103,1,'实训楼A307机房','戴尔','PowerEdge R750','192.168.10.30','00-1A-2B-3C-4D-12','2024-06-01',68000.00,1,NULL,'<h3>服务器用途</h3><p>承载班级实训用的 MySQL / Redis / MinIO 服务，供学生练习部署。</p>','实训服务器',1,0,NOW(),NOW()),
('SB-2024-0013','无线AP','32',1103,2,'教学楼B203教室','华为','AP263','192.168.11.31','00-1A-2B-3C-4D-13','2024-05-12',900.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0014','教学台式计算机','11',1201,1,'实训楼C401机房','联想','ThinkCentre M720','192.168.20.11','00-1A-2B-3C-4D-14','2024-09-10',4500.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0015','教学台式计算机','11',1201,1,'实训楼C401机房','联想','ThinkCentre M720','192.168.20.12','00-1A-2B-3C-4D-15','2024-09-10',4500.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0016','笔记本电脑','12',1201,2,'教学楼C302教室','联想','小新Pro 16','-','00-1A-2B-3C-4D-16','2024-10-01',6200.00,1,NULL,NULL,'教师备课借用',1,0,NOW(),NOW()),
('SB-2024-0017','智能门锁','42',1201,3,'7号宿舍楼301','凯迪仕','K20','-','00-1A-2B-3C-4D-17','2024-03-15',1100.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0018','教学台式计算机','11',1202,1,'实训楼C402机房','惠普','ProDesk 400 G9','192.168.20.21','00-1A-2B-3C-4D-18','2024-09-10',4350.00,3,NULL,NULL,'主板故障待更换',1,0,NOW(),NOW()),
('SB-2024-0019','投影仪','21',1202,2,'教学楼C303教室','爱普生','CB-X50','-','00-1A-2B-3C-4D-19','2023-09-10',5200.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0020','洗衣机','43',1202,3,'7号宿舍楼305','海尔','EG100','-','00-1A-2B-3C-4D-20','2023-10-01',2100.00,2,NULL,NULL,'待移机',1,0,NOW(),NOW()),
('SB-2024-0021','教学台式计算机','11',1301,1,'实训楼D201机房','联想','启天M450','192.168.30.11','00-1A-2B-3C-4D-21','2024-09-15',4200.00,1,NULL,'<h3>大数据实训终端</h3><p>预装 Hadoop、Spark、Python3.13 环境，用于 25 级大数据 2 班实训。</p>','大数据实训',1,0,NOW(),NOW()),
('SB-2024-0022','教学台式计算机','11',1301,1,'实训楼D201机房','联想','启天M450','192.168.30.12','00-1A-2B-3C-4D-22','2024-09-15',4200.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0023','服务器','13',1301,1,'实训楼D201机房','浪潮','NF5280M6','192.168.30.10','00-1A-2B-3C-4D-23','2024-06-01',72000.00,1,NULL,NULL,'大数据集群节点',1,0,NOW(),NOW()),
('SB-2024-0024','电子白板','22',1301,2,'教学楼D301教室','希沃','F86EC','-','00-1A-2B-3C-4D-24','2024-08-20',15800.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0025','宿舍空调','41',1301,3,'8号宿舍楼201','格力','KFR-35GW','-','00-1A-2B-3C-4D-25','2023-07-10',2800.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0026','教学台式计算机','11',1302,1,'实训楼D202机房','联想','启天M450','192.168.30.21','00-1A-2B-3C-4D-26','2024-09-15',4200.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0027','交换机','31',1302,1,'实训楼D202机房','华为','S5735-L24T4S','192.168.30.1','00-1A-2B-3C-4D-27','2024-06-20',3600.00,1,NULL,NULL,'机房核心交换',1,0,NOW(),NOW()),
('SB-2024-0028','智能门锁','42',1302,3,'8号宿舍楼205','德施曼','Q5','-','00-1A-2B-3C-4D-28','2024-03-15',1200.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0029','教学台式计算机','11',1401,1,'实训楼E301机房','戴尔','OptiPlex 7010','192.168.40.11','00-1A-2B-3C-4D-29','2024-09-20',4600.00,1,NULL,'<h3>云计算实训终端</h3><p>预装 openEuler 虚拟机、Docker、Kubernetes 实验环境。</p>','云计算实训',1,0,NOW(),NOW()),
('SB-2024-0030','教学台式计算机','11',1401,1,'实训楼E301机房','戴尔','OptiPlex 7010','192.168.40.12','00-1A-2B-3C-4D-30','2024-09-20',4600.00,3,NULL,NULL,'蓝屏无法启动',1,0,NOW(),NOW()),
('SB-2024-0031','服务器','13',1401,1,'实训楼E301机房','华为','2288H V6','192.168.40.10','00-1A-2B-3C-4D-31','2024-06-01',86000.00,1,NULL,NULL,'云平台实验服务器',1,0,NOW(),NOW()),
('SB-2024-0032','投影仪','21',1401,2,'教学楼E201教室','爱普生','CB-X50','-','00-1A-2B-3C-4D-32','2023-09-10',5200.00,4,NULL,NULL,'灯泡老化已报废',1,0,NOW(),NOW()),
('SB-2024-0033','教学台式计算机','11',1402,1,'实训楼E302机房','戴尔','OptiPlex 7010','192.168.40.21','00-1A-2B-3C-4D-33','2024-09-20',4600.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0034','无线AP','32',1402,2,'教学楼E202教室','华为','AP263','192.168.41.21','00-1A-2B-3C-4D-34','2024-05-12',900.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0035','洗衣机','43',1402,3,'9号宿舍楼110','海尔','EG100','-','00-1A-2B-3C-4D-35','2023-10-01',2100.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0036','台式计算机','11',2101,1,'实训楼F101机房','联想','启天M450','192.168.50.11','00-1A-2B-3C-4D-36','2024-09-01',4200.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0037','电子白板','22',2101,2,'教学楼F201教室','希沃','F86EC','-','00-1A-2B-3C-4D-37','2024-08-20',15800.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0038','空调','41',2101,3,'10号宿舍楼302','美的','KFR-35GW','-','00-1A-2B-3C-4D-38','2023-07-10',2650.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0039','台式计算机','11',2201,1,'实训楼F102机房','惠普','ProDesk 400 G9','192.168.50.21','00-1A-2B-3C-4D-39','2024-09-01',4350.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0040','打印机','51',2201,2,'教学楼F202教室','惠普','LaserJet M17','-','00-1A-2B-3C-4D-40','2024-04-01',1500.00,1,NULL,NULL,NULL,1,0,NOW(),NOW()),
('SB-2024-0041','台式计算机','11',3101,1,'实训楼G101机房','联想','启天M450','192.168.60.11','00-1A-2B-3C-4D-41','2024-09-01',4200.00,2,NULL,NULL,'闲置待调配',1,0,NOW(),NOW()),
('SB-2024-0042','投影仪','21',3101,2,'教学楼G201教室','爱普生','CB-X50','-','00-1A-2B-3C-4D-42','2023-09-10',5200.00,1,NULL,NULL,NULL,1,0,NOW(),NOW());

-- 维修工单（含不同月份，供趋势图展示）
INSERT INTO device_repair (device_id, dept_id, fault_desc, repair_status, reporter, repairer, repair_time, cost, result, create_time, update_time) VALUES
(3, 1101, '开机后显示器无信号，疑似显卡接触不良', 1, '王强', '赵师傅', NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 2 DAY), NOW()),
(10, 1102, '空调制冷效果差，出风不凉', 1, '刘敏', '李师傅', NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 5 DAY), NOW()),
(18, 1202, '设备无法开机，主板电容鼓包', 1, '周杰', '赵师傅', NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 8 DAY), NOW()),
(30, 1401, '系统蓝屏，重启后无法进入桌面', 2, '黄磊', '李师傅', DATE_SUB(NOW(), INTERVAL 3 DAY), 380.00, '更换内存条后恢复正常', DATE_SUB(NOW(), INTERVAL 12 DAY), NOW()),
(32, 1401, '投影仪亮度严重下降，画面偏黄', 2, '黄磊', '赵师傅', DATE_SUB(NOW(), INTERVAL 20 DAY), 0.00, '灯泡老化，已按报废流程处理', DATE_SUB(NOW(), INTERVAL 25 DAY), NOW()),
(8, 1102, '键盘部分按键失灵', 2, '刘敏', '李师傅', DATE_SUB(NOW(), INTERVAL 40 DAY), 120.00, '更换键盘', DATE_SUB(NOW(), INTERVAL 45 DAY), NOW()),
(20, 1202, '洗衣机脱水时异响', 0, '孙悦', NULL, NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),
(41, 3101, '设备无法联网，网线接口松动', 0, '马超', NULL, NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 3 HOUR), NOW()),
(1, 1101, '系统运行缓慢，疑似硬盘老化', 2, '王强', '赵师傅', DATE_SUB(NOW(), INTERVAL 70 DAY), 450.00, '更换固态硬盘并重装系统', DATE_SUB(NOW(), INTERVAL 75 DAY), NOW()),
(26, 1302, '交换机端口指示灯异常', 1, '杨帆', '李师傅', NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 15 DAY), NOW());

-- 初始操作日志
INSERT INTO sys_oper_log (title, method, request_method, oper_name, dept_name, oper_url, oper_ip, status, error_msg, cost_time, oper_time) VALUES
('系统初始化','com.dms.device.DeviceManagementApplication.main','START','系统','信息中心','/','127.0.0.1',0,NULL,0,NOW());

SELECT '数据库初始化完成' AS result;
