-- ============================================================================
-- VForm 拖拽表单 + Lab 实验室模块 增量安装脚本
-- 适用场景：新机器导入代码后，初始化数据库（建表 + 菜单 + 角色授权）
-- 幂等：可重复执行，不影响已有数据
-- 执行后需重启后端或清理 Redis 缓存，菜单才会生效
-- ============================================================================
SET NAMES utf8mb4;

-- ==================== 1. 业务表结构 ====================
-- MySQL dump 10.13  Distrib 8.0.19, for Linux (x86_64)
--
-- Host: localhost    Database: jeecg-boot
-- ------------------------------------------------------
-- Server version	8.0.19

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `vform_design`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `vform_design` (
  `id` varchar(32) NOT NULL COMMENT '主键',
  `form_name` varchar(100) NOT NULL COMMENT '表单名称',
  `form_json` longtext COMMENT '表单设计JSON',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `del_flag` int DEFAULT '0' COMMENT '删除标志',
  `menu_id` varchar(32) DEFAULT NULL COMMENT '已发布的菜单ID（为空表示未发布）',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='VForm表单设计表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `vform_data`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `vform_data` (
  `id` varchar(32) NOT NULL COMMENT '主键',
  `design_id` varchar(32) NOT NULL COMMENT '表单设计ID',
  `form_data` longtext COMMENT '填报数据JSON',
  `create_by` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `del_flag` int DEFAULT '0' COMMENT '删除标志',
  PRIMARY KEY (`id`),
  KEY `idx_design_id` (`design_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='VForm填报数据表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `lab_sample`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `lab_sample` (
  `id` varchar(64) NOT NULL COMMENT '主键ID',
  `sample_code` varchar(50) DEFAULT NULL COMMENT '样品编号',
  `sample_name` varchar(100) DEFAULT NULL COMMENT '样品名称',
  `sample_type` varchar(50) DEFAULT NULL COMMENT '样品类型',
  `batch_no` varchar(50) DEFAULT NULL COMMENT '批次号',
  `specification` varchar(100) DEFAULT NULL COMMENT '规格型号',
  `quantity` int DEFAULT NULL COMMENT '数量',
  `unit` varchar(20) DEFAULT NULL COMMENT '单位',
  `source` varchar(100) DEFAULT NULL COMMENT '样品来源',
  `status` int DEFAULT '0' COMMENT '状态：0-待入库,1-在库,2-测试中,3-已出库,4-已报废',
  `storage_location` varchar(100) DEFAULT NULL COMMENT '存放位置',
  `custodian` varchar(50) DEFAULT NULL COMMENT '保管人',
  `test_item` varchar(200) DEFAULT NULL COMMENT '测试项目',
  `test_result` varchar(500) DEFAULT NULL COMMENT '测试结果',
  `test_operator` varchar(50) DEFAULT NULL COMMENT '测试人',
  `test_time` datetime DEFAULT NULL COMMENT '测试时间',
  `outbound_time` datetime DEFAULT NULL COMMENT '出库时间',
  `outbound_reason` varchar(200) DEFAULT NULL COMMENT '出库原因',
  `scrap_time` datetime DEFAULT NULL COMMENT '报废时间',
  `scrap_reason` varchar(200) DEFAULT NULL COMMENT '报废原因',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `del_flag` int DEFAULT '0' COMMENT '删除标志：0-正常,1-已删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='样品管理表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `lab_production_order`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `lab_production_order` (
  `id` varchar(64) NOT NULL COMMENT '主键ID',
  `order_no` varchar(50) DEFAULT NULL COMMENT '订单编号',
  `order_name` varchar(100) DEFAULT NULL COMMENT '订单名称',
  `product_name` varchar(100) DEFAULT NULL COMMENT '产品名称',
  `quantity` int DEFAULT NULL COMMENT '订单数量',
  `completed_quantity` int DEFAULT '0' COMMENT '已完成数量',
  `plan_start_date` datetime DEFAULT NULL COMMENT '计划开始日期',
  `plan_end_date` datetime DEFAULT NULL COMMENT '计划结束日期',
  `actual_start_date` datetime DEFAULT NULL COMMENT '实际开始日期',
  `actual_end_date` datetime DEFAULT NULL COMMENT '实际结束日期',
  `priority` int DEFAULT '1' COMMENT '优先级：1-普通,2-重要,3-紧急',
  `status` int DEFAULT '0' COMMENT '状态：0-待排产,1-生产中,2-已完成,3-已取消,4-异常',
  `process_flow` text COMMENT '工序流程JSON',
  `capacity_plan` decimal(10,2) DEFAULT NULL COMMENT '产能计划',
  `actual_capacity` decimal(10,2) DEFAULT NULL COMMENT '实际产能',
  `exception_desc` varchar(500) DEFAULT NULL COMMENT '异常描述',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `del_flag` int DEFAULT '0' COMMENT '删除标志',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='生产订单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `lab_work_order`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `lab_work_order` (
  `id` varchar(64) NOT NULL COMMENT '主键ID',
  `work_order_no` varchar(50) DEFAULT NULL COMMENT '工单编号',
  `order_id` varchar(64) DEFAULT NULL COMMENT '关联订单ID',
  `process_name` varchar(100) DEFAULT NULL COMMENT '工序名称',
  `process_seq` int DEFAULT NULL COMMENT '工序序号',
  `assigned_to` varchar(50) DEFAULT NULL COMMENT '负责人',
  `workstation` varchar(100) DEFAULT NULL COMMENT '工作站/设备',
  `plan_hours` decimal(8,2) DEFAULT NULL COMMENT '计划工时(小时)',
  `actual_hours` decimal(8,2) DEFAULT NULL COMMENT '实际工时(小时)',
  `plan_quantity` int DEFAULT NULL COMMENT '计划数量',
  `completed_quantity` int DEFAULT '0' COMMENT '完成数量',
  `defect_quantity` int DEFAULT '0' COMMENT '不良数量',
  `status` int DEFAULT '0' COMMENT '状态：0-待执行,1-执行中,2-已完成,3-异常暂停',
  `progress` int DEFAULT '0' COMMENT '进度百分比(0-100)',
  `exception_type` varchar(100) DEFAULT NULL COMMENT '异常类型',
  `exception_desc` varchar(500) DEFAULT NULL COMMENT '异常描述',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `del_flag` int DEFAULT '0' COMMENT '删除标志',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='工单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `lab_energy_record`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `lab_energy_record` (
  `id` varchar(32) NOT NULL COMMENT '主键ID',
  `device_id` varchar(32) DEFAULT NULL COMMENT '关联设备ID',
  `device_name` varchar(100) DEFAULT NULL COMMENT '设备名称',
  `energy_type` varchar(20) DEFAULT NULL COMMENT '能耗类型：electricity-电,water-水,gas-气,steam-蒸汽',
  `reading_value` decimal(18,4) DEFAULT NULL COMMENT '读数',
  `unit` varchar(20) DEFAULT NULL COMMENT '单位',
  `record_time` datetime DEFAULT NULL COMMENT '记录时间',
  `period_type` varchar(10) DEFAULT NULL COMMENT '统计周期：hour-小时,day-日,month-月',
  `cost` decimal(18,2) DEFAULT NULL COMMENT '费用(元)',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `del_flag` int DEFAULT '0' COMMENT '删除标志：0-正常,1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_record_time` (`record_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='能耗记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `lab_dashboard_config`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `lab_dashboard_config` (
  `id` varchar(32) NOT NULL COMMENT '主键ID',
  `dashboard_name` varchar(100) DEFAULT NULL COMMENT '看板名称',
  `dashboard_type` varchar(20) DEFAULT NULL COMMENT '看板类型：overview-总览,device-设备,sample-样品,energy-能耗,production-排产',
  `layout_config` longtext COMMENT '布局配置JSON',
  `widget_config` longtext COMMENT '组件配置JSON',
  `refresh_interval` int DEFAULT NULL COMMENT '刷新间隔(秒)',
  `is_public` int DEFAULT '0' COMMENT '是否公开：0-私有,1-公开',
  `sort_order` int DEFAULT '0' COMMENT '排序',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `del_flag` int DEFAULT '0' COMMENT '删除标志：0-正常,1-已删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='大屏看板配置表';
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-08-23 19:14:51
-- ==================== 2. 菜单数据 (sys_permission) ====================
-- MySQL dump 10.13  Distrib 8.0.19, for Linux (x86_64)
--
-- Host: localhost    Database: jeecg-boot
-- ------------------------------------------------------
-- Server version	8.0.19

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Dumping data for table `sys_permission`
--
-- WHERE:  id IN ('lab_menu_root','lab_dashboard','lab_sample','lab_production_order','lab_work_order','vform_menu_root','vform_list','vform_designer','vform_render','vform_data_page')

LOCK TABLES `sys_permission` WRITE;
/*!40000 ALTER TABLE `sys_permission` DISABLE KEYS */;
INSERT IGNORE INTO `sys_permission` (`id`, `parent_id`, `name`, `url`, `component`, `is_route`, `component_name`, `redirect`, `menu_type`, `perms`, `perms_type`, `sort_no`, `always_show`, `icon`, `is_leaf`, `keep_alive`, `hidden`, `hide_tab`, `description`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`, `rule_flag`, `status`, `internal_or_external`) VALUES ('lab_dashboard','lab_menu_root','可视化大屏','/lab/dashboard','lab/labDashboard/LabDashboard',1,'LabDashboard',NULL,1,NULL,'0',1.00,NULL,'ant-design:dashboard-outlined',1,1,0,NULL,NULL,'admin','2026-08-23 12:19:05',NULL,NULL,0,0,'1',NULL),('lab_menu_root',NULL,'实验室管理','/lab','layouts/default/index',1,NULL,NULL,0,NULL,'0',25.00,NULL,'ant-design:experiment-outlined',0,1,0,NULL,NULL,'admin','2026-08-23 12:19:05',NULL,NULL,0,0,'1',NULL),('lab_production_order','lab_menu_root','排产管理','/lab/productionOrder','lab/labProductionOrder/LabProductionOrderList',1,'LabProductionOrder',NULL,1,NULL,'0',3.00,NULL,'ant-design:schedule-outlined',1,1,0,NULL,NULL,'admin','2026-08-23 12:19:05',NULL,NULL,0,0,'1',NULL),('lab_sample','lab_menu_root','样品管理','/lab/sample','lab/labSample/LabSampleList',1,'LabSample',NULL,1,NULL,'0',2.00,NULL,'ant-design:box-plot-outlined',1,1,0,NULL,NULL,'admin','2026-08-23 12:19:05',NULL,NULL,0,0,'1',NULL),('lab_work_order','lab_menu_root','工单管理','/lab/workOrder','lab/labWorkOrder/LabWorkOrderList',1,'LabWorkOrder',NULL,1,NULL,'0',4.00,NULL,'ant-design:file-text-outlined',1,1,0,NULL,NULL,'admin','2026-08-23 12:19:05',NULL,NULL,0,0,'1',NULL),('vform_data_page','vform_menu_root','填报数据','/vform/data','vform/VformData',1,'VformData',NULL,1,NULL,'0',3.00,NULL,NULL,1,1,1,NULL,NULL,'admin','2026-08-23 14:09:06',NULL,NULL,0,0,'1',NULL),('vform_designer','vform_menu_root','拖拽设计器','/vform/designer','vform/FormDesigner',1,'FormDesigner',NULL,1,NULL,'0',1.00,NULL,'ant-design:layout-outlined',1,1,1,NULL,NULL,'admin','2026-08-23 13:02:06',NULL,NULL,0,0,'1',NULL),('vform_list','vform_menu_root','表单管理','/vform/list','vform/FormList',1,'FormList',NULL,1,NULL,'0',0.50,NULL,'ant-design:appstore-outlined',1,1,0,NULL,NULL,'admin','2026-08-23 14:09:06',NULL,NULL,0,0,'1',NULL),('vform_menu_root',NULL,'表单设计器','/vform','layouts/default/index',1,NULL,NULL,0,NULL,'0',28.00,NULL,'ant-design:form-outlined',0,1,0,NULL,NULL,'admin','2026-08-23 13:02:06',NULL,NULL,0,0,'1',NULL),('vform_render','vform_menu_root','表单渲染','/vform/render','vform/FormRender',1,'FormRender',NULL,1,NULL,'0',2.00,NULL,'ant-design:file-text-outlined',1,1,1,NULL,NULL,'admin','2026-08-23 13:02:06',NULL,NULL,0,0,'1',NULL);
/*!40000 ALTER TABLE `sys_permission` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-08-23 19:14:51
-- ==================== 3. 角色授权 (sys_role_permission) ====================
-- MySQL dump 10.13  Distrib 8.0.19, for Linux (x86_64)
--
-- Host: localhost    Database: jeecg-boot
-- ------------------------------------------------------
-- Server version	8.0.19

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Dumping data for table `sys_role_permission`
--
-- WHERE:  permission_id IN ('lab_menu_root','lab_dashboard','lab_sample','lab_production_order','lab_work_order','vform_menu_root','vform_list','vform_designer','vform_render','vform_data_page')

LOCK TABLES `sys_role_permission` WRITE;
/*!40000 ALTER TABLE `sys_role_permission` DISABLE KEYS */;
INSERT IGNORE INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`) VALUES ('de8572b39ea911f1bf2ce236bed0a2dd','f6817f48af4fb3af11b9e8bf182f618b','lab_dashboard',NULL,'2026-08-23 12:19:44','127.0.0.1'),('de8571c59ea911f1bf2ce236bed0a2dd','f6817f48af4fb3af11b9e8bf182f618b','lab_menu_root',NULL,'2026-08-23 12:19:44','127.0.0.1'),('de8574a79ea911f1bf2ce236bed0a2dd','f6817f48af4fb3af11b9e8bf182f618b','lab_production_order',NULL,'2026-08-23 12:19:44','127.0.0.1'),('de8573ac9ea911f1bf2ce236bed0a2dd','f6817f48af4fb3af11b9e8bf182f618b','lab_sample',NULL,'2026-08-23 12:19:44','127.0.0.1'),('de8575419ea911f1bf2ce236bed0a2dd','f6817f48af4fb3af11b9e8bf182f618b','lab_work_order',NULL,'2026-08-23 12:19:44','127.0.0.1'),('25ef47559eb911f1bf2ce236bed0a2dd','f6817f48af4fb3af11b9e8bf182f618b','vform_data_page',NULL,'2026-08-23 14:09:06','127.0.0.1'),('c9ee3dff9eaf11f1bf2ce236bed0a2dd','f6817f48af4fb3af11b9e8bf182f618b','vform_designer',NULL,'2026-08-23 13:02:06','127.0.0.1'),('25ef32d69eb911f1bf2ce236bed0a2dd','f6817f48af4fb3af11b9e8bf182f618b','vform_list',NULL,'2026-08-23 14:09:06','127.0.0.1'),('c9ee341d9eaf11f1bf2ce236bed0a2dd','f6817f48af4fb3af11b9e8bf182f618b','vform_menu_root',NULL,'2026-08-23 13:02:06','127.0.0.1'),('c9ee3fe49eaf11f1bf2ce236bed0a2dd','f6817f48af4fb3af11b9e8bf182f618b','vform_render',NULL,'2026-08-23 13:02:06','127.0.0.1');
/*!40000 ALTER TABLE `sys_role_permission` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-08-23 19:14:51
