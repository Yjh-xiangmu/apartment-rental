/*
 Navicat Premium Data Transfer

 Source Server         : yjh
 Source Server Type    : MySQL
 Source Server Version : 80026
 Source Host           : localhost:3306
 Source Schema         : apartment_rental

 Target Server Type    : MySQL
 Target Server Version : 80026
 File Encoding         : 65001

 Date: 29/01/2026 13:32:32
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for appointment
-- ----------------------------
DROP TABLE IF EXISTS `appointment`;
CREATE TABLE `appointment`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '租客ID',
  `house_id` bigint NOT NULL COMMENT '房源ID',
  `landlord_id` bigint NOT NULL COMMENT '房东ID',
  `appoint_time` datetime(0) NULL DEFAULT NULL COMMENT '预约看房时间',
  `message` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '留言信息',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态: 0-待确认, 1-已同意, 2-已拒绝, 3-已完成',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '预约看房表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of appointment
-- ----------------------------
INSERT INTO `appointment` VALUES (1, 2, 1, 3, '2026-01-01 02:00:00', '', 1, '2026-01-01 00:53:16');

-- ----------------------------
-- Table structure for favorite
-- ----------------------------
DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `house_id` bigint NOT NULL COMMENT '房源ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '收藏时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户收藏表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of favorite
-- ----------------------------
INSERT INTO `favorite` VALUES (9, 2, 5, '2026-01-13 23:56:23');

-- ----------------------------
-- Table structure for favorites
-- ----------------------------
DROP TABLE IF EXISTS `favorites`;
CREATE TABLE `favorites`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `house_id` bigint NOT NULL,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '我的收藏' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of favorites
-- ----------------------------

-- ----------------------------
-- Table structure for house
-- ----------------------------
DROP TABLE IF EXISTS `house`;
CREATE TABLE `house`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '房源ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '房源标题',
  `landlord_id` bigint NOT NULL COMMENT '房东ID (关联sys_user)',
  `region_id` bigint NOT NULL COMMENT '地区ID (关联sys_region)',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '详细地址',
  `rent_price` decimal(10, 2) NOT NULL COMMENT '租金(元/月)',
  `house_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '户型(如: 一室一厅)',
  `tags` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '标签(电梯,近地铁)',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '详细描述',
  `cover_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面图',
  `image_urls` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '轮播图列表(逗号分隔)',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态: 0-未发布, 1-已发布, 2-已出租, 3-下架',
  `is_recommend` tinyint NULL DEFAULT 0 COMMENT '是否推荐: 0-否, 1-是',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `certificate_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '房产证/经营资质图片',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '房源信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of house
-- ----------------------------
INSERT INTO `house` VALUES (1, '测试房源-豪华江景房', 3, 1, '滨江路88号', 5600.00, '3室2厅', '江景,近地铁,精装', '超级无敌大江景，拎包入住', 'https://cdn.pixabay.com/photo/2016/06/24/10/47/house-1477041_1280.jpg', NULL, 2, 1, '2025-12-31 23:46:18', NULL);
INSERT INTO `house` VALUES (2, '测试房源-温馨小公寓', 3, 1, '创业园区5号楼', 2200.00, '1室0厅', '独卫,采光好', '适合单身白领，楼下就是便利店', 'https://cdn.pixabay.com/photo/2014/11/21/17/17/house-540796_1280.jpg', NULL, 2, 1, '2025-12-31 23:46:18', NULL);
INSERT INTO `house` VALUES (3, '测试房源-地铁口两居', 3, 1, '幸福里小区', 3500.00, '2室1厅', '地铁口,家电全', '距离地铁站步行5分钟', 'https://cdn.pixabay.com/photo/2016/11/18/17/46/house-1836070_1280.jpg', NULL, 1, 1, '2025-12-31 23:46:18', NULL);
INSERT INTO `house` VALUES (5, '测试', 3, 1, '测试', 2000.00, '测试', '精装修', '测试', '/images/5d7d150d-4c29-4a9e-866e-a9e16cb81459.png', '/images/5d7d150d-4c29-4a9e-866e-a9e16cb81459.png,/images/888fa7ce-a0cc-4e89-80db-eadb3a0afe85.jfif', 1, 1, '2026-01-01 19:38:03', '/images/8a9c85b5-07a6-4d16-9a9a-6e3e4fa603ae.jfif');

-- ----------------------------
-- Table structure for notice
-- ----------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '公告标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '公告内容',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '发布时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统公告表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notice
-- ----------------------------
INSERT INTO `notice` VALUES (1, '系统上线通知', '欢迎使用温馨公寓租赁系统！', '2026-01-01 19:42:44');
INSERT INTO `notice` VALUES (2, '测试', '测试', '2026-01-01 19:57:03');

-- ----------------------------
-- Table structure for orders
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '订单号',
  `user_id` bigint NOT NULL COMMENT '租客ID',
  `house_id` bigint NOT NULL COMMENT '房源ID',
  `landlord_id` bigint NOT NULL COMMENT '房东ID',
  `amount` decimal(10, 2) NOT NULL COMMENT '成交金额',
  `status` int NULL DEFAULT 0,
  `contract_url` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `start_date` date NULL DEFAULT NULL COMMENT '起租日期',
  `end_date` date NULL DEFAULT NULL COMMENT '结束日期',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_no`(`order_no`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '租房订单表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of orders
-- ----------------------------
INSERT INTO `orders` VALUES (1, '1cef677de8f848c3a52f37b7d894e8e5', 2, 1, 3, 5600.00, 0, NULL, NULL, NULL, '2026-01-01 01:12:30');
INSERT INTO `orders` VALUES (2, '66131c78d0cc432187f5a220d5f21ea9', 2, 1, 3, 5600.00, 1, 'https://example.com/contract_demo.pdf', NULL, NULL, '2026-01-01 18:39:32');
INSERT INTO `orders` VALUES (3, '79298ac3c1b74b0187feb8c03c61602d', 3, 2, 3, 2200.00, 0, NULL, NULL, NULL, '2026-01-01 18:57:36');
INSERT INTO `orders` VALUES (4, '31F51B8D742340FF', 3, 2, 3, 2200.00, 0, NULL, NULL, NULL, '2026-01-01 19:28:58');
INSERT INTO `orders` VALUES (5, 'EB24015CEFB44753', 2, 2, 3, 2200.00, 1, '<div style=\'padding:40px; font-family: \"SimSun\", serif; line-height: 1.8; color: #333;\'><h1 style=\'text-align:center; font-size: 24px; margin-bottom: 30px;\'>房屋租赁电子合同</h1><div style=\'margin-bottom: 20px; border-bottom: 2px solid #333; padding-bottom: 20px;\'><p><strong>合同编号：</strong>EB24015CEFB44753</p><p><strong>签订日期：</strong>2026年01月01日</p></div><table style=\'width: 100%; margin-bottom: 20px; border-collapse: collapse;\'><tr><td style=\'padding: 8px 0;\'><strong>出租方 (甲方)：</strong></td><td>123456</td></tr><tr><td style=\'padding: 8px 0;\'><strong>承租方 (乙方)：</strong></td><td>111111111111111111</td></tr><tr><td style=\'padding: 8px 0;\'><strong>房屋地址：</strong></td><td>创业园区5号楼</td></tr></table><h3>第一条 租赁基本信息</h3><p>1. 租赁期限：自 <strong>2026年01月01日</strong> 起，至 <strong>2027-01-01</strong> 止。</p><p>2. 房屋租金：<strong>¥ 2200.00</strong> 元/月。</p><p>3. 支付方式：押一付一，乙方应于每月 1 日前支付当月租金。</p><h3>第二条 双方权利义务</h3><p>1. 甲方应保证房屋符合居住使用要求，设施完好。</p><p>2. 乙方应爱护房屋及设施，不得擅自改变房屋结构。</p><p>3. 禁止在房屋内进行违法活动，禁止扰民。</p><h3>第三条 违约责任</h3><p>任何一方违约，需向对方支付相当于一个月租金的违约金。</p><br/><br/><br/><div style=\'display:flex; justify-content:space-between; margin-top: 50px;\'><div style=\'text-align: center; width: 40%; border-top: 1px solid #ccc; padding-top: 10px;\'><p style=\'font-size: 18px; font-family: cursive; color: #d93025;\'>123456 (电子签章)</p><p>甲方签字</p></div><div style=\'text-align: center; width: 40%; border-top: 1px solid #ccc; padding-top: 10px;\'><p style=\'font-size: 18px; font-family: cursive; color: #d93025;\'>111111111111111111 (电子签章)</p><p>乙方签字</p></div></div><div style=\'text-align: center; margin-top: 50px; color: #999; font-size: 12px;\'>本合同由 温馨公寓系统 自动生成，具有法律效力</div></div>', '2026-01-01', '2027-01-01', '2026-01-01 19:29:28');
INSERT INTO `orders` VALUES (6, 'C0278ADC6BFC4AB6', 2, 5, 3, 2000.00, 0, NULL, NULL, NULL, '2026-01-01 20:56:28');

-- ----------------------------
-- Table structure for sys_message
-- ----------------------------
DROP TABLE IF EXISTS `sys_message`;
CREATE TABLE `sys_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `from_id` bigint NOT NULL COMMENT '发送者ID',
  `to_id` bigint NOT NULL COMMENT '接收者ID',
  `content` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '内容',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '站内信/聊天记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_message
-- ----------------------------
INSERT INTO `sys_message` VALUES (1, 1, 2, '你好，请问房子还在吗？', '2026-01-01 20:48:28');
INSERT INTO `sys_message` VALUES (2, 2, 1, '在的，随时可以看房。', '2026-01-01 20:48:28');
INSERT INTO `sys_message` VALUES (3, 2, 3, '你好', '2026-01-01 20:56:47');
INSERT INTO `sys_message` VALUES (4, 3, 2, '你好', '2026-01-01 20:57:04');

-- ----------------------------
-- Table structure for sys_notice
-- ----------------------------
DROP TABLE IF EXISTS `sys_notice`;
CREATE TABLE `sys_notice`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '内容',
  `admin_id` bigint NOT NULL COMMENT '发布人ID',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统公告表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_notice
-- ----------------------------

-- ----------------------------
-- Table structure for sys_region
-- ----------------------------
DROP TABLE IF EXISTS `sys_region`;
CREATE TABLE `sys_region`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '区域名称(如: 朝阳区)',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父级ID',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '地区表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_region
-- ----------------------------

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `gender` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '性别',
  `age` int NULL DEFAULT NULL COMMENT '年龄',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色: ADMIN-管理员, LANDLORD-房东, USER-普通用户',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像URL',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '注册时间',
  `status` int NULL DEFAULT 0 COMMENT '状态:0正常,1封禁',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', '123456', '系统管理员', NULL, NULL, NULL, 'ADMIN', NULL, '2025-12-31 23:18:43', 0);
INSERT INTO `sys_user` VALUES (2, 'user1', '123456', '111111111111111111', '11111111111', '男', 23, 'USER', 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png', '2025-12-31 23:40:30', 0);
INSERT INTO `sys_user` VALUES (3, '房东1', '123456', '123456', '123456', '男', 23, 'LANDLORD', 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png', '2026-01-01 01:04:57', 0);
INSERT INTO `sys_user` VALUES (4, 'yyy', '123456', 'yyy', '111111', NULL, NULL, 'USER', 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png', '2026-01-01 19:56:23', 0);

SET FOREIGN_KEY_CHECKS = 1;
