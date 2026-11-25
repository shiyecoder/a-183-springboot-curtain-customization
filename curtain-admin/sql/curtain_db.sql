-- =====================================================
-- 基于SpringBoot的窗帘定制化与管理系统 数据库脚本
-- 数据库名: curtain_db
-- =====================================================

-- 创建数据库
SET NAMES utf8mb4;
SET CHARACTER_SET_CLIENT = utf8mb4;
SET CHARACTER_SET_RESULTS = utf8mb4;
CREATE DATABASE IF NOT EXISTS curtain_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE curtain_db;

-- =====================================================
-- 1. 用户表
-- =====================================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) DEFAULT '' COMMENT '昵称',
    phone VARCHAR(20) DEFAULT '' COMMENT '手机号',
    email VARCHAR(100) DEFAULT '' COMMENT '邮箱',
    avatar VARCHAR(255) DEFAULT '' COMMENT '头像路径',
    gender TINYINT DEFAULT 0 COMMENT '性别(0未知 1男 2女)',
    balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '账户余额',
    pay_password VARCHAR(100) DEFAULT '' COMMENT '支付密码(MD5加密)',
    status TINYINT DEFAULT 1 COMMENT '状态(0禁用 1启用)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- =====================================================
-- 2. 角色表
-- =====================================================
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_key VARCHAR(50) NOT NULL COMMENT '角色标识',
    description VARCHAR(255) DEFAULT '' COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态(0禁用 1启用)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_key (role_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- =====================================================
-- 3. 菜单表
-- =====================================================
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID(0为顶级)',
    path VARCHAR(200) DEFAULT '' COMMENT '路由路径',
    component VARCHAR(200) DEFAULT '' COMMENT '组件路径',
    icon VARCHAR(100) DEFAULT '' COMMENT '图标',
    sort_order INT DEFAULT 0 COMMENT '排序',
    menu_type CHAR(1) DEFAULT 'M' COMMENT '类型(M目录 C菜单 F按钮)',
    visible TINYINT DEFAULT 1 COMMENT '是否可见(0隐藏 1显示)',
    status TINYINT DEFAULT 1 COMMENT '状态(0禁用 1启用)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- =====================================================
-- 4. 用户角色关联表
-- =====================================================
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- =====================================================
-- 5. 角色菜单关联表
-- =====================================================
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_menu (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- =====================================================
-- 6. 窗帘分类表
-- =====================================================
DROP TABLE IF EXISTS curtain_category;
CREATE TABLE curtain_category (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    name VARCHAR(100) NOT NULL COMMENT '分类名称',
    description TEXT COMMENT '描述',
    image VARCHAR(255) DEFAULT '' COMMENT '分类图片',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态(0禁用 1启用)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='窗帘分类表';

-- =====================================================
-- 7. 面料材质表
-- =====================================================
DROP TABLE IF EXISTS fabric_material;
CREATE TABLE fabric_material (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '材质ID',
    name VARCHAR(100) NOT NULL COMMENT '材质名称',
    description TEXT COMMENT '描述',
    price_per_meter DECIMAL(10,2) DEFAULT 0.00 COMMENT '每米价格',
    color VARCHAR(50) DEFAULT '' COMMENT '颜色',
    texture VARCHAR(100) DEFAULT '' COMMENT '质地',
    stock_quantity INT DEFAULT 0 COMMENT '库存数量(米)',
    status TINYINT DEFAULT 1 COMMENT '状态(0禁用 1启用)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面料材质表';

-- =====================================================
-- 8. 窗帘产品表
-- =====================================================
DROP TABLE IF EXISTS curtain_product;
CREATE TABLE curtain_product (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '产品ID',
    name VARCHAR(200) NOT NULL COMMENT '产品名称',
    category_id BIGINT DEFAULT NULL COMMENT '分类ID',
    material_id BIGINT DEFAULT NULL COMMENT '默认材质ID',
    description TEXT COMMENT '产品描述',
    image VARCHAR(255) DEFAULT '' COMMENT '产品图片',
    base_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '基础价格',
    min_width DECIMAL(8,2) DEFAULT 0.50 COMMENT '最小宽度(米)',
    max_width DECIMAL(8,2) DEFAULT 5.00 COMMENT '最大宽度(米)',
    min_height DECIMAL(8,2) DEFAULT 0.50 COMMENT '最小高度(米)',
    max_height DECIMAL(8,2) DEFAULT 4.00 COMMENT '最大高度(米)',
    style VARCHAR(100) DEFAULT '' COMMENT '风格',
    status TINYINT DEFAULT 1 COMMENT '状态(0下架 1上架)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_category (category_id),
    KEY idx_material (material_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='窗帘产品表';

-- =====================================================
-- 9. 窗帘订单表
-- =====================================================
DROP TABLE IF EXISTS curtain_order;
CREATE TABLE curtain_order (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL COMMENT '订单编号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT DEFAULT NULL COMMENT '产品ID',
    material_id BIGINT DEFAULT NULL COMMENT '材质ID',
    width DECIMAL(8,2) DEFAULT 0.00 COMMENT '定制宽度(米)',
    height DECIMAL(8,2) DEFAULT 0.00 COMMENT '定制高度(米)',
    quantity INT DEFAULT 1 COMMENT '数量',
    unit_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价',
    total_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '总价',
    status TINYINT DEFAULT 0 COMMENT '状态(0待支付 1已支付待确认 2已确认 3生产中 4已完成 5已取消 6已拒绝)',
    payment_status TINYINT DEFAULT 0 COMMENT '支付状态(0未支付 1已支付 2已退款)',
    payment_time DATETIME DEFAULT NULL COMMENT '支付时间',
    refund_time DATETIME DEFAULT NULL COMMENT '退款时间',
    remark TEXT COMMENT '备注',
    address VARCHAR(500) DEFAULT '' COMMENT '收货地址',
    contact_name VARCHAR(50) DEFAULT '' COMMENT '联系人',
    contact_phone VARCHAR(20) DEFAULT '' COMMENT '联系电话',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user (user_id),
    KEY idx_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='窗帘订单表';

-- =====================================================
-- 10. 生产任务表
-- =====================================================
DROP TABLE IF EXISTS production_task;
CREATE TABLE production_task (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '任务ID',
    task_no VARCHAR(50) NOT NULL COMMENT '任务编号',
    order_id BIGINT NOT NULL COMMENT '关联订单ID',
    status TINYINT DEFAULT 0 COMMENT '状态(0待生产 1生产中 2已完成 3已暂停)',
    assigned_to VARCHAR(100) DEFAULT '' COMMENT '负责人',
    start_time DATETIME DEFAULT NULL COMMENT '开始时间',
    end_time DATETIME DEFAULT NULL COMMENT '完成时间',
    quality_status TINYINT DEFAULT 0 COMMENT '质检状态(0未检查 1合格 2不合格)',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_task_no (task_no),
    KEY idx_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生产任务表';

-- =====================================================
-- 11. 钱包流水表
-- =====================================================
DROP TABLE IF EXISTS wallet_record;
CREATE TABLE wallet_record (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '流水ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    change_type TINYINT NOT NULL COMMENT '变动类型(1充值 2支付 3退款)',
    amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '变动金额',
    balance_after DECIMAL(10,2) DEFAULT 0.00 COMMENT '变动后余额',
    related_order_no VARCHAR(50) DEFAULT '' COMMENT '关联订单号',
    remark VARCHAR(255) DEFAULT '' COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_wallet_user (user_id),
    KEY idx_wallet_type (change_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='钱包流水表';

-- =====================================================
-- 11. 库存表
-- =====================================================
DROP TABLE IF EXISTS inventory;
CREATE TABLE inventory (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '库存ID',
    item_name VARCHAR(200) NOT NULL COMMENT '物品名称',
    item_type TINYINT DEFAULT 1 COMMENT '类型(1原材料 2成品)',
    category VARCHAR(100) DEFAULT '' COMMENT '分类',
    quantity INT DEFAULT 0 COMMENT '当前库存',
    unit VARCHAR(20) DEFAULT NULL COMMENT '单位',
    min_stock INT DEFAULT 0 COMMENT '最低库存预警值',
    warehouse_location VARCHAR(100) DEFAULT '' COMMENT '仓库位置',
    status TINYINT DEFAULT 1 COMMENT '状态(0禁用 1正常)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- =====================================================
-- 12. 系统公告表
-- =====================================================
DROP TABLE IF EXISTS announcement;
CREATE TABLE announcement (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    title VARCHAR(200) NOT NULL COMMENT '公告标题',
    content TEXT COMMENT '公告内容',
    publisher_id BIGINT DEFAULT NULL COMMENT '发布人ID',
    status TINYINT DEFAULT 0 COMMENT '状态(0草稿 1已发布)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统公告表';

-- =====================================================
-- 初始数据 - 角色
-- =====================================================
INSERT INTO sys_role (id, role_name, role_key, description, status, create_time) VALUES
(1, '管理员', 'admin', '系统管理员，拥有所有权限', 1, '2025-06-15 09:00:00'),
(2, '客户', 'customer', '普通客户，可浏览产品并下单', 1, '2025-06-15 09:00:00');

-- =====================================================
-- 初始数据 - 菜单
-- =====================================================
INSERT INTO sys_menu (id, menu_name, parent_id, path, component, icon, sort_order, menu_type, visible, status, create_time) VALUES
-- 顶级菜单
(1, '首页', 0, '/dashboard', 'dashboard/index', 'HomeFilled', 1, 'C', 1, 1, '2025-06-15 09:00:00'),
(2, '窗帘管理', 0, '/curtain', '', 'Grid', 2, 'M', 1, 1, '2025-06-15 09:00:00'),
(3, '订单管理', 0, '/order', 'order/index', 'Document', 3, 'C', 1, 1, '2025-06-15 09:00:00'),
(4, '生产管理', 0, '/production', 'production/index', 'SetUp', 4, 'C', 1, 1, '2025-06-15 09:00:00'),
(5, '库存管理', 0, '/inventory', 'inventory/index', 'Box', 5, 'C', 1, 1, '2025-06-15 09:00:00'),
(6, '系统公告', 0, '/announcement', 'announcement/index', 'Bell', 6, 'C', 1, 1, '2025-06-15 09:00:00'),
(7, '系统管理', 0, '/system', '', 'Setting', 7, 'M', 1, 1, '2025-06-15 09:00:00'),
-- 窗帘管理子菜单
(8, '窗帘分类', 2, '/curtain/category', 'curtain/category/index', '', 1, 'C', 1, 1, '2025-06-15 09:00:00'),
(9, '窗帘产品', 2, '/curtain/product', 'curtain/product/index', '', 2, 'C', 1, 1, '2025-06-15 09:00:00'),
(10, '面料材质', 2, '/curtain/material', 'curtain/material/index', '', 3, 'C', 1, 1, '2025-06-15 09:00:00'),
-- 系统管理子菜单
(11, '用户管理', 7, '/system/user', 'system/user/index', '', 1, 'C', 1, 1, '2025-06-15 09:00:00'),
(12, '角色管理', 7, '/system/role', 'system/role/index', '', 2, 'C', 1, 1, '2025-06-15 09:00:00'),
(13, '菜单管理', 7, '/system/menu', 'system/menu/index', '', 3, 'C', 0, 1, '2025-06-15 09:00:00');

-- =====================================================
-- 初始数据 - 管理员角色拥有所有菜单权限
-- =====================================================
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7),
(1, 8), (1, 9), (1, 10), (1, 11), (1, 12), (1, 13);

-- 客户角色拥有部分菜单权限
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2, 1), (2, 2), (2, 3), (2, 6),
(2, 8), (2, 9), (2, 10);

-- =====================================================
-- 初始数据 - 用户（密码均为123456的MD5: e10adc3949ba59abbe56e057f20f883e）
-- =====================================================
INSERT INTO sys_user (id, username, password, nickname, phone, email, gender, status, create_time) VALUES
(1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', '13800000001', 'admin@curtain.com', 1, 1, '2025-06-15 10:30:00'),
(2, 'zhangsan', 'e10adc3949ba59abbe56e057f20f883e', '张三', '13800000002', 'zhangsan@qq.com', 1, 1, '2025-07-20 14:20:00'),
(3, 'lisi', 'e10adc3949ba59abbe56e057f20f883e', '李四', '13800000003', 'lisi@qq.com', 2, 1, '2025-08-05 09:15:00'),
(4, 'wangwu', 'e10adc3949ba59abbe56e057f20f883e', '王五', '13800000004', 'wangwu@qq.com', 1, 1, '2025-09-12 16:45:00'),
(5, 'zhaoliu', 'e10adc3949ba59abbe56e057f20f883e', '赵六', '13800000005', 'zhaoliu@qq.com', 2, 1, '2025-10-08 11:30:00'),
(6, 'sunqi', 'e10adc3949ba59abbe56e057f20f883e', '孙七', '13800000006', 'sunqi@qq.com', 1, 1, '2025-11-22 08:50:00'),
(7, 'zhouba', 'e10adc3949ba59abbe56e057f20f883e', '周八', '13800000007', 'zhouba@qq.com', 1, 1, '2025-12-15 13:10:00'),
(8, 'wujiu', 'e10adc3949ba59abbe56e057f20f883e', '吴九', '13800000008', 'wujiu@qq.com', 2, 1, '2026-01-10 10:00:00'),
(9, 'zhengshi', 'e10adc3949ba59abbe56e057f20f883e', '郑十', '13800000009', 'zhengshi@qq.com', 1, 1, '2026-02-18 15:30:00'),
(10, 'customer1', 'e10adc3949ba59abbe56e057f20f883e', '刘小明', '13900000001', 'liuxm@qq.com', 1, 1, '2026-03-05 09:20:00');

-- 用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1), (2, 2), (3, 2), (4, 2), (5, 2), (6, 2), (7, 2), (8, 2), (9, 2), (10, 2);

-- =====================================================
-- 初始数据 - 窗帘分类
-- =====================================================
INSERT INTO curtain_category (id, name, description, sort_order, status, create_time) VALUES
(1, '卷帘', '卷帘是一种通过卷轴收放的窗帘，适合办公室和现代风格家庭', 1, 1, '2025-07-10 10:00:00'),
(2, '百叶帘', '由水平或垂直叶片组成，可调节光线角度', 2, 1, '2025-07-15 14:30:00'),
(3, '罗马帘', '一种折叠式窗帘，层次分明，造型优雅', 3, 1, '2025-08-01 09:00:00'),
(4, '布艺窗帘', '传统布艺窗帘，材质丰富，花色多样', 4, 1, '2025-08-20 11:00:00'),
(5, '遮光帘', '采用遮光面料，有效阻隔光线，适合卧室使用', 5, 1, '2025-09-05 15:00:00'),
(6, '纱帘', '轻薄透明的窗帘，营造柔和光线，增加空间层次感', 6, 1, '2025-09-28 10:30:00'),
(7, '电动窗帘', '搭载电机驱动系统，支持遥控和智能家居联动', 7, 1, '2025-10-15 16:00:00'),
(8, '隔热帘', '具有良好隔热性能，节能环保，适合朝阳房间', 8, 1, '2025-11-02 13:00:00');

-- =====================================================
-- 初始数据 - 面料材质
-- =====================================================
INSERT INTO fabric_material (id, name, description, price_per_meter, color, texture, stock_quantity, status, create_time) VALUES
(1, '纯棉面料', '100%纯棉，柔软透气，适合卧室和儿童房', 45.00, '米白色', '棉', 500, 1, '2025-07-12 10:00:00'),
(2, '涤纶面料', '耐磨耐用，不易褪色，性价比高', 28.00, '灰色', '涤纶', 800, 1, '2025-07-18 14:00:00'),
(3, '亚麻面料', '天然亚麻，质感粗犷，适合北欧和日式风格', 65.00, '原木色', '亚麻', 350, 1, '2025-08-05 09:30:00'),
(4, '丝绒面料', '华丽质感，垂感极佳，适合欧式和现代奢华风格', 120.00, '深蓝色', '丝绒', 200, 1, '2025-08-22 11:30:00'),
(5, '雪纺面料', '轻盈飘逸，透光性好，适合做纱帘', 35.00, '白色', '雪纺', 600, 1, '2025-09-10 15:00:00'),
(6, '遮光布', '三层编织工艺，遮光率达99%以上', 55.00, '深灰色', '遮光布', 450, 1, '2025-09-28 10:00:00'),
(7, '提花面料', '精美提花工艺，图案立体感强', 88.00, '金色', '提花', 300, 1, '2025-10-15 13:30:00'),
(8, '竹纤维面料', '天然竹纤维，环保抗菌，吸湿透气', 72.00, '竹绿色', '竹纤维', 250, 1, '2025-11-08 16:00:00'),
(9, '真丝面料', '100%桑蚕丝，光泽柔和，高端奢华', 198.00, '香槟色', '真丝', 100, 1, '2025-12-01 09:00:00'),
(10, '混纺面料', '棉涤混纺，兼具舒适和耐用', 38.00, '浅蓝色', '混纺', 700, 1, '2026-01-05 14:00:00');

-- =====================================================
-- 初始数据 - 窗帘产品
-- =====================================================
INSERT INTO curtain_product (id, name, category_id, material_id, description, base_price, min_width, max_width, min_height, max_height, style, status, create_time) VALUES
(1, '简约现代卷帘', 1, 2, '简洁现代风格卷帘，适合办公和家庭使用，操作方便', 128.00, 0.50, 3.00, 0.50, 3.00, '现代简约', 1, '2025-08-10 10:00:00'),
(2, '铝合金百叶帘', 2, NULL, '铝合金材质百叶帘，耐用防潮，适合厨房和卫生间', 168.00, 0.50, 2.50, 0.50, 2.50, '现代简约', 1, '2025-08-25 14:30:00'),
(3, '欧式罗马帘', 3, 4, '欧式古典罗马帘，层层叠叠，优雅大方', 298.00, 0.80, 3.50, 1.00, 3.50, '欧式古典', 1, '2025-09-05 09:00:00'),
(4, '北欧风亚麻窗帘', 4, 3, '北欧简约风亚麻窗帘，自然质朴，营造温馨氛围', 218.00, 1.00, 5.00, 1.50, 4.00, '北欧简约', 1, '2025-09-20 11:30:00'),
(5, '高档遮光窗帘', 5, 6, '三层遮光窗帘，隔热隔音，保障睡眠质量', 258.00, 1.00, 4.00, 1.50, 3.50, '现代简约', 1, '2025-10-08 15:00:00'),
(6, '浪漫白纱帘', 6, 5, '轻盈浪漫白纱帘，透光性好，增加空间美感', 98.00, 1.00, 5.00, 1.50, 4.00, '浪漫温馨', 1, '2025-10-22 10:30:00'),
(7, '智能电动窗帘', 7, 2, '支持APP控制和语音控制，可定时开合', 688.00, 1.00, 5.00, 1.50, 4.00, '智能科技', 1, '2025-11-10 16:00:00'),
(8, '中式提花窗帘', 4, 7, '中式传统提花纹样，大气典雅', 358.00, 1.00, 4.00, 1.50, 3.50, '中式传统', 1, '2025-11-28 13:00:00'),
(9, '儿童卡通窗帘', 4, 1, '可爱卡通图案，纯棉面料，安全环保', 188.00, 1.00, 3.00, 1.50, 3.00, '儿童卡通', 1, '2025-12-15 09:30:00'),
(10, '隔热节能卷帘', 8, NULL, '高效隔热材质，降低空调能耗，节能环保', 228.00, 0.50, 3.00, 0.50, 3.00, '现代简约', 1, '2026-01-10 14:00:00'),
(11, '真丝奢华窗帘', 4, 9, '100%真丝面料，极致奢华体验', 888.00, 1.00, 4.00, 1.50, 4.00, '现代奢华', 1, '2026-02-05 11:00:00'),
(12, '竹纤维环保帘', 4, 8, '天然竹纤维面料，绿色环保，清新自然', 178.00, 1.00, 4.00, 1.50, 3.50, '自然环保', 1, '2026-02-28 15:30:00');

-- =====================================================
-- 初始数据 - 窗帘订单
-- =====================================================
INSERT INTO curtain_order (id, order_no, user_id, product_id, material_id, width, height, quantity, unit_price, total_price, status, remark, address, contact_name, contact_phone, create_time) VALUES
(1, 'ORD202509001', 2, 1, 2, 2.00, 2.50, 2, 128.00, 256.00, 3, '希望颜色深一点', '广西桂林市七星区朝阳路10号', '张三', '13800000002', '2025-09-15 10:20:00'),
(2, 'ORD202509002', 3, 4, 3, 3.00, 2.80, 1, 218.00, 218.00, 3, '需要加厚款', '广西桂林市象山区中山路22号', '李四', '13800000003', '2025-09-28 14:30:00'),
(3, 'ORD202510001', 4, 5, 6, 2.50, 2.50, 3, 258.00, 774.00, 3, '卧室用，要求完全遮光', '广西桂林市秀峰区解放路55号', '王五', '13800000004', '2025-10-12 09:00:00'),
(4, 'ORD202510002', 5, 3, 4, 2.00, 3.00, 1, 298.00, 298.00, 2, '快点发货', '广西桂林市叠彩区北极路8号', '赵六', '13800000005', '2025-10-30 16:50:00'),
(5, 'ORD202511001', 2, 7, 2, 4.00, 2.80, 2, 688.00, 1376.00, 2, '需要配遥控器两个', '广西桂林市七星区朝阳路10号', '张三', '13800000002', '2025-11-08 11:15:00'),
(6, 'ORD202511002', 6, 6, 5, 3.50, 2.50, 4, 98.00, 392.00, 3, '客厅用的纱帘', '广西桂林市雁山区雁山街12号', '孙七', '13800000006', '2025-11-22 08:30:00'),
(7, 'ORD202512001', 7, 8, 7, 2.80, 2.60, 2, 358.00, 716.00, 1, '书房用', '广西桂林市临桂区金水路33号', '周八', '13800000007', '2025-12-10 13:40:00'),
(8, 'ORD202512002', 3, 9, 1, 2.00, 2.00, 2, 188.00, 376.00, 3, '儿童房，要环保的', '广西桂林市象山区中山路22号', '李四', '13800000003', '2025-12-25 10:00:00'),
(9, 'ORD202601001', 8, 11, 9, 3.00, 3.00, 1, 888.00, 888.00, 1, '主卧用，要最好的', '广西桂林市七星区骖鸾路18号', '吴九', '13800000008', '2026-01-15 15:20:00'),
(10, 'ORD202601002', 9, 10, NULL, 1.50, 2.00, 5, 228.00, 1140.00, 0, '办公室统一采购', '广西桂林市秀峰区中隐路66号', '郑十', '13800000009', '2026-01-28 09:30:00'),
(11, 'ORD202602001', 4, 2, NULL, 1.00, 1.50, 3, 168.00, 504.00, 0, '厨房和卫生间用', '广西桂林市秀峰区解放路55号', '王五', '13800000004', '2026-02-10 14:00:00'),
(12, 'ORD202602002', 10, 12, 8, 2.50, 2.50, 2, 178.00, 356.00, 4, '取消，不需要了', '广西桂林市叠彩区虞山路20号', '刘小明', '13900000001', '2026-02-22 11:10:00'),
(13, 'ORD202603001', 5, 4, 3, 3.50, 2.80, 2, 218.00, 436.00, 0, '换新窗帘', '广西桂林市叠彩区北极路8号', '赵六', '13800000005', '2026-03-08 10:00:00'),
(14, 'ORD202603002', 6, 1, 2, 1.80, 2.00, 4, 128.00, 512.00, 1, '公司用', '广西桂林市雁山区雁山街12号', '孙七', '13800000006', '2026-03-20 16:30:00'),
(15, 'ORD202604001', 2, 5, 6, 3.00, 2.50, 2, 258.00, 516.00, 0, '新房装修', '广西桂林市七星区朝阳路10号', '张三', '13800000002', '2026-04-05 09:45:00');

-- =====================================================
-- 初始数据 - 生产任务
-- =====================================================
INSERT INTO production_task (id, task_no, order_id, status, assigned_to, start_time, end_time, quality_status, remark, create_time) VALUES
(1, 'TSK202509001', 1, 2, '李师傅', '2025-09-16 08:00:00', '2025-09-20 17:00:00', 1, '生产顺利完成', '2025-09-15 17:00:00'),
(2, 'TSK202509002', 2, 2, '王师傅', '2025-09-29 08:00:00', '2025-10-05 17:00:00', 1, '面料加厚处理', '2025-09-28 17:00:00'),
(3, 'TSK202510001', 3, 2, '张师傅', '2025-10-13 08:00:00', '2025-10-20 17:00:00', 1, '遮光效果ok', '2025-10-12 17:00:00'),
(4, 'TSK202510002', 4, 1, '李师傅', '2025-11-01 08:00:00', NULL, 0, '正在裁剪面料', '2025-10-31 17:00:00'),
(5, 'TSK202511001', 5, 1, '陈师傅', '2025-11-10 08:00:00', NULL, 0, '电机安装中', '2025-11-09 17:00:00'),
(6, 'TSK202511002', 6, 2, '王师傅', '2025-11-23 08:00:00', '2025-11-28 17:00:00', 1, '纱帘生产完成', '2025-11-22 17:00:00'),
(7, 'TSK202512001', 7, 0, '', NULL, NULL, 0, '等待排产', '2025-12-10 17:00:00'),
(8, 'TSK202512002', 8, 2, '张师傅', '2025-12-26 08:00:00', '2025-12-30 17:00:00', 1, '儿童房窗帘完成', '2025-12-25 17:00:00'),
(9, 'TSK202601001', 9, 0, '', NULL, NULL, 0, '等待确认后排产', '2026-01-16 09:00:00'),
(10, 'TSK202603001', 14, 0, '', NULL, NULL, 0, '等待排产', '2026-03-21 09:00:00');

-- =====================================================
-- 初始数据 - 库存
-- =====================================================
INSERT INTO inventory (id, item_name, item_type, category, quantity, unit, min_stock, warehouse_location, status, create_time) VALUES
(1, '纯棉面料', 1, '面料', 500, '米', 100, 'A区-01货架', 1, '2025-07-20 10:00:00'),
(2, '涤纶面料', 1, '面料', 800, '米', 150, 'A区-02货架', 1, '2025-07-25 14:00:00'),
(3, '亚麻面料', 1, '面料', 350, '米', 80, 'A区-03货架', 1, '2025-08-10 09:30:00'),
(4, '丝绒面料', 1, '面料', 200, '米', 50, 'A区-04货架', 1, '2025-08-28 11:00:00'),
(5, '雪纺面料', 1, '面料', 600, '米', 100, 'A区-05货架', 1, '2025-09-15 15:00:00'),
(6, '遮光布面料', 1, '面料', 450, '米', 100, 'B区-01货架', 1, '2025-10-02 10:30:00'),
(7, '提花面料', 1, '面料', 300, '米', 60, 'B区-02货架', 1, '2025-10-20 13:00:00'),
(8, '竹纤维面料', 1, '面料', 250, '米', 50, 'B区-03货架', 1, '2025-11-10 16:00:00'),
(9, '卷帘配件套装', 1, '配件', 200, '套', 50, 'C区-01货架', 1, '2025-11-25 09:00:00'),
(10, '百叶帘叶片', 1, '配件', 1000, '片', 200, 'C区-02货架', 1, '2025-12-05 14:00:00'),
(11, '窗帘轨道', 1, '配件', 300, '根', 80, 'C区-03货架', 1, '2025-12-20 10:00:00'),
(12, '电动窗帘马达', 1, '配件', 50, '个', 20, 'C区-04货架', 1, '2026-01-08 13:30:00'),
(13, '简约卷帘成品', 2, '成品', 30, '个', 10, 'D区-01货架', 1, '2026-01-20 15:00:00'),
(14, '遮光窗帘成品', 2, '成品', 25, '个', 10, 'D区-02货架', 1, '2026-02-05 09:00:00'),
(15, '北欧亚麻窗帘成品', 2, '成品', 15, '个', 5, 'D区-03货架', 1, '2026-02-18 11:00:00'),
(16, '窗帘挂钩', 1, '配件', 45, '包', 100, 'C区-05货架', 1, '2026-03-01 14:00:00');

-- =====================================================
-- 初始数据 - 系统公告
-- =====================================================
INSERT INTO announcement (id, title, content, publisher_id, status, create_time) VALUES
(1, '系统上线通知', '尊敬的用户您好，基于SpringBoot的窗帘定制化与管理系统已正式上线运行，欢迎使用！如有任何问题请联系管理员。', 1, 1, '2025-08-01 09:00:00'),
(2, '国庆节放假通知', '国庆节期间（10月1日-10月7日）暂停生产，订单正常接收，节后统一安排生产。', 1, 1, '2025-09-25 10:00:00'),
(3, '新品上架 - 智能电动窗帘', '我们新推出了智能电动窗帘产品，支持APP控制和语音控制，欢迎选购！', 1, 1, '2025-11-10 14:00:00'),
(4, '春节放假通知', '春节期间（1月28日-2月4日）暂停生产和发货，2月5日恢复正常运营。', 1, 1, '2026-01-20 09:00:00'),
(5, '面料促销活动', '即日起至3月31日，亚麻面料和纯棉面料9折优惠，欢迎下单！', 1, 1, '2026-03-01 10:00:00'),
(6, '系统维护通知', '系统将于4月12日凌晨2:00-6:00进行维护升级，届时系统暂停服务，请提前做好安排。', 1, 0, '2026-04-08 15:00:00'),
(7, '新增竹纤维环保窗帘', '响应绿色环保理念，我们新增了竹纤维环保系列窗帘产品，天然抗菌，绿色健康。', 1, 1, '2026-03-15 11:30:00');
