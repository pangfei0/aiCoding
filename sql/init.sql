CREATE DATABASE IF NOT EXISTS cloud_monitor DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE cloud_monitor;

-- System tables
CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(200) NOT NULL,
    nickname VARCHAR(50),
    email VARCHAR(100),
    phone VARCHAR(20),
    status TINYINT DEFAULT 1 COMMENT '0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '用户表';

CREATE TABLE sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    remark VARCHAR(200),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '角色表';

CREATE TABLE sys_user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    UNIQUE KEY uk_user_role (user_id, role_id)
) COMMENT '用户角色关联表';

CREATE TABLE sys_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id BIGINT DEFAULT 0,
    name VARCHAR(50) NOT NULL,
    path VARCHAR(200),
    component VARCHAR(200),
    icon VARCHAR(50),
    sort INT DEFAULT 0,
    type TINYINT DEFAULT 1 COMMENT '1-菜单 2-按钮',
    permission VARCHAR(100),
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '菜单表';

-- Resource tables
CREATE TABLE res_resource_pool (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    region VARCHAR(50),
    description VARCHAR(500),
    status TINYINT DEFAULT 1 COMMENT '0-停用 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '资源池表';

CREATE TABLE res_server (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pool_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    hostname VARCHAR(100),
    ip VARCHAR(50) NOT NULL,
    cpu_cores INT DEFAULT 0 COMMENT 'CPU核数',
    memory_gb DOUBLE DEFAULT 0 COMMENT '内存(GB)',
    storage_gb DOUBLE DEFAULT 0 COMMENT '本地存储(GB)',
    os VARCHAR(50),
    server_type VARCHAR(30) COMMENT 'physical/virtual',
    status VARCHAR(20) DEFAULT 'online' COMMENT 'online/offline/maintenance/decommissioned',
    tags VARCHAR(500),
    remark VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '服务器资源表';

-- Operations tables
CREATE TABLE ops_compute_allocation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pool_id BIGINT NOT NULL,
    cpu_total_cores INT DEFAULT 0,
    cpu_allocated_cores INT DEFAULT 0,
    memory_total_gb DOUBLE DEFAULT 0,
    memory_allocated_gb DOUBLE DEFAULT 0,
    snapshot_time DATETIME NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT '计算资源分配快照';

CREATE TABLE ops_storage_allocation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pool_id BIGINT NOT NULL,
    storage_type VARCHAR(20) COMMENT 'SSD/HDD',
    total_gb DOUBLE DEFAULT 0,
    used_gb DOUBLE DEFAULT 0,
    allocated_gb DOUBLE DEFAULT 0,
    snapshot_time DATETIME NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT '存储资源分配快照';

CREATE TABLE ops_instance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pool_id BIGINT NOT NULL,
    server_id BIGINT,
    instance_id VARCHAR(100) NOT NULL UNIQUE COMMENT '云电脑实例ID',
    instance_name VARCHAR(100),
    cpu_cores INT DEFAULT 0,
    memory_gb DOUBLE DEFAULT 0,
    system_disk_gb DOUBLE DEFAULT 0,
    data_disk_gb DOUBLE DEFAULT 0,
    os_type VARCHAR(50),
    status VARCHAR(20) DEFAULT 'stopped' COMMENT 'creating/running/stopped/stopping/starting/released',
    ip VARCHAR(50),
    user_name VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_pool_id (pool_id),
    INDEX idx_status (status)
) COMMENT '云电脑实例表';

CREATE TABLE ops_instance_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    instance_id BIGINT NOT NULL,
    from_status VARCHAR(20),
    to_status VARCHAR(20),
    operator VARCHAR(50),
    remark VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT '实例操作历史表';

-- Monitor tables
CREATE TABLE mon_crawler_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    metric_type VARCHAR(30) NOT NULL COMMENT 'compute/storage/instance',
    metric_key VARCHAR(50) NOT NULL COMMENT 'cpu_usage/memory_usage/storage_usage/iops_read/iops_write/latency_read/latency_write/throughput_read/throughput_write',
    target_type VARCHAR(20) COMMENT 'pool/server/instance',
    cron_expr VARCHAR(50) NOT NULL COMMENT 'cron表达式',
    enabled TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '指标采集配置表';

CREATE TABLE mon_crawler_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_id BIGINT NOT NULL,
    target_id BIGINT NOT NULL,
    status VARCHAR(10) COMMENT 'success/fail',
    message TEXT,
    metric_value DOUBLE,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT '采集日志表';

CREATE TABLE mon_metric_snapshot (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pool_id BIGINT,
    server_id BIGINT,
    instance_id BIGINT,
    metric_type VARCHAR(30) NOT NULL COMMENT 'compute/storage',
    metric_key VARCHAR(50) NOT NULL,
    metric_value DOUBLE NOT NULL,
    unit VARCHAR(20) COMMENT '%/GB/IOPS/ms/MB/s',
    snapshot_time DATETIME NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_snapshot (metric_type, metric_key, snapshot_time),
    INDEX idx_server_time (server_id, snapshot_time),
    INDEX idx_pool_time (pool_id, snapshot_time)
) COMMENT '指标快照表';

CREATE TABLE mon_alert_rule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    metric_type VARCHAR(30) NOT NULL,
    metric_key VARCHAR(50) NOT NULL,
    target_type VARCHAR(20) COMMENT 'pool/server/instance',
    target_id BIGINT COMMENT '0=全部',
    threshold DOUBLE NOT NULL,
    operator VARCHAR(5) DEFAULT '>' COMMENT '>/</>=/<=/==',
    duration_seconds INT DEFAULT 0 COMMENT '持续多少秒才触发',
    severity VARCHAR(10) DEFAULT 'warn' COMMENT 'critical/warn/info',
    notify_channels VARCHAR(200) COMMENT 'webhook URL',
    enabled TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '告警规则表';

CREATE TABLE mon_alert_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rule_id BIGINT NOT NULL,
    target_type VARCHAR(20),
    target_id BIGINT,
    metric_value DOUBLE,
    threshold DOUBLE,
    severity VARCHAR(10),
    status VARCHAR(20) DEFAULT 'firing' COMMENT 'firing/acknowledged/resolved',
    message TEXT,
    acknowledged_by VARCHAR(50),
    acknowledged_at DATETIME,
    resolved_at DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) COMMENT '告警记录表';

-- Init data
INSERT INTO sys_user (username, password, nickname, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '管理员', 1);
-- password: admin123 (BCrypt)

INSERT INTO sys_role (name, code) VALUES ('超级管理员', 'ADMIN'), ('普通用户', 'USER');

INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

INSERT INTO sys_menu (id, parent_id, name, path, component, icon, sort, type, status) VALUES
(1, 0, '工作台', '/dashboard', 'dashboard/index', 'Monitor', 1, 1, 1),
(10, 0, '资源管理', '/resource', NULL, 'Server', 10, 1, 1),
(11, 10, '资源池管理', '/resource/pool', 'resource/pool/index', 'Menu', 1, 1, 1),
(12, 10, '服务器管理', '/resource/server', 'resource/server/index', 'Menu', 2, 1, 1),
(20, 0, '资源运营', '/operation', NULL, 'DataAnalysis', 20, 1, 1),
(21, 20, '计算资源运营', '/operation/compute', 'operation/compute/index', 'Cpu', 1, 1, 1),
(22, 20, '存储资源运营', '/operation/storage', 'operation/storage/index', 'FolderOpened', 2, 1, 1),
(23, 20, '云电脑实例运营', '/operation/instance', 'operation/instance/index', 'Monitor', 3, 1, 1),
(30, 0, '资源监控', '/monitor', NULL, 'Warning', 30, 1, 1),
(31, 30, '监控大屏', '/monitor/dashboard', 'monitor/dashboard/index', 'TrendCharts', 1, 1, 1),
(32, 30, '告警规则', '/monitor/alert-rule', 'monitor/alert-rule/index', 'Bell', 2, 1, 1),
(33, 30, '告警记录', '/monitor/alert-record', 'monitor/alert-record/index', 'List', 3, 1, 1),
(40, 0, '系统管理', '/system', NULL, 'Setting', 40, 1, 1),
(41, 40, '用户管理', '/system/user', 'system/user/index', 'User', 1, 1, 1);
