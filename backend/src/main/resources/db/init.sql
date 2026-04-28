-- 创建数据库
CREATE DATABASE IF NOT EXISTS student_portfolio DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE student_portfolio;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像URL',
    role INT NOT NULL DEFAULT 3 COMMENT '角色: 1-管理员, 2-教师, 3-学生, 4-家长, 5-审核员',
    class_id BIGINT COMMENT '班级ID',
    grade_id BIGINT COMMENT '年级ID',
    status INT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除: 0-否, 1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_role (role),
    INDEX idx_class (class_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 学生表
CREATE TABLE IF NOT EXISTS student (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '学生ID',
    user_id BIGINT COMMENT '关联用户ID',
    student_no VARCHAR(30) NOT NULL UNIQUE COMMENT '学号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender INT COMMENT '性别: 1-男, 2-女',
    birthday DATE COMMENT '出生日期',
    id_card VARCHAR(20) COMMENT '身份证号',
    class_id BIGINT COMMENT '班级ID',
    grade_id BIGINT COMMENT '年级ID',
    address VARCHAR(255) COMMENT '家庭住址',
    parent_id BIGINT COMMENT '家长用户ID',
    emergency_contact VARCHAR(50) COMMENT '紧急联系人',
    emergency_phone VARCHAR(20) COMMENT '紧急联系电话',
    enrollment_date DATE COMMENT '入学日期',
    status INT NOT NULL DEFAULT 1 COMMENT '状态: 1-在读, 2-转学, 3-毕业',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除: 0-否, 1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user (user_id),
    INDEX idx_student_no (student_no),
    INDEX idx_class (class_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生表';

-- 成长档案表
CREATE TABLE IF NOT EXISTS portfolio (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '档案ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    title VARCHAR(200) NOT NULL COMMENT '档案标题',
    description TEXT COMMENT '档案描述',
    category INT NOT NULL DEFAULT 6 COMMENT '分类: 1-学业, 2-德育, 3-艺术, 4-体育, 5-社会实践, 6-其他',
    academic_year VARCHAR(20) COMMENT '学年',
    semester INT COMMENT '学期: 1-上学期, 2-下学期',
    status INT NOT NULL DEFAULT 0 COMMENT '状态: 0-草稿, 1-已提交, 2-审核中, 3-已通过, 4-已拒绝, 5-已归档',
    lifecycle INT NOT NULL DEFAULT 1 COMMENT '生命周期: 1-创建中, 2-提交中, 3-审核中, 4-已发布, 5-已归档',
    create_user_id BIGINT COMMENT '创建用户ID',
    update_user_id BIGINT COMMENT '更新用户ID',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除: 0-否, 1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_student (student_id),
    INDEX idx_status (status),
    INDEX idx_academic_year (academic_year),
    INDEX idx_semester (semester)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成长档案表';

-- 档案材料表
CREATE TABLE IF NOT EXISTS portfolio_material (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '材料ID',
    portfolio_id BIGINT NOT NULL COMMENT '档案ID',
    material_name VARCHAR(200) NOT NULL COMMENT '材料名称',
    material_type VARCHAR(50) COMMENT '材料类型',
    file_url VARCHAR(500) COMMENT '文件URL',
    file_size VARCHAR(20) COMMENT '文件大小',
    description TEXT COMMENT '材料描述',
    status INT NOT NULL DEFAULT 0 COMMENT '状态: 0-已上传, 1-已处理',
    text_content TEXT COMMENT '文本内容(用于NLP处理)',
    category_prediction VARCHAR(100) COMMENT '预测分类',
    keywords VARCHAR(500) COMMENT '关键词',
    upload_user_id BIGINT COMMENT '上传用户ID',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除: 0-否, 1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_portfolio (portfolio_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='档案材料表';

-- 审核记录表
CREATE TABLE IF NOT EXISTS review_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '审核记录ID',
    portfolio_id BIGINT NOT NULL COMMENT '档案ID',
    reviewer_id BIGINT COMMENT '审核人ID',
    reviewer_name VARCHAR(50) COMMENT '审核人姓名',
    review_level INT NOT NULL DEFAULT 1 COMMENT '审核级别: 1-一级审核, 2-二级审核, 3-终审',
    review_result INT NOT NULL DEFAULT 0 COMMENT '审核结果: 0-待审核, 1-通过, 2-拒绝, 3-需修改',
    review_comment TEXT COMMENT '审核意见',
    status INT NOT NULL DEFAULT 0 COMMENT '状态: 0-待处理, 1-已完成',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除: 0-否, 1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_portfolio (portfolio_id),
    INDEX idx_reviewer (reviewer_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核记录表';

-- 教师评语表
CREATE TABLE IF NOT EXISTS teacher_comment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评语ID',
    portfolio_id BIGINT COMMENT '关联档案ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    teacher_id BIGINT NOT NULL COMMENT '教师ID',
    teacher_name VARCHAR(50) COMMENT '教师姓名',
    comment_type VARCHAR(50) COMMENT '评语类型: academic-学业, moral-德育, behavior-行为, overall-综合',
    content TEXT NOT NULL COMMENT '评语内容',
    sentiment VARCHAR(20) COMMENT '情感倾向',
    keywords VARCHAR(500) COMMENT '关键词',
    category VARCHAR(50) COMMENT '分类',
    status INT NOT NULL DEFAULT 0 COMMENT '状态: 0-草稿, 1-已发布, 2-已归档',
    is_public TINYINT NOT NULL DEFAULT 1 COMMENT '是否公开: 0-否, 1-是',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除: 0-否, 1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_student (student_id),
    INDEX idx_teacher (teacher_id),
    INDEX idx_portfolio (portfolio_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师评语表';

-- 家长反馈表
CREATE TABLE IF NOT EXISTS parent_feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '反馈ID',
    portfolio_id BIGINT COMMENT '关联档案ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    parent_id BIGINT NOT NULL COMMENT '家长ID',
    parent_name VARCHAR(50) COMMENT '家长姓名',
    feedback_type VARCHAR(50) COMMENT '反馈类型: comment-评论, question-疑问, suggestion-建议, acknowledgment-感谢',
    content TEXT NOT NULL COMMENT '反馈内容',
    sentiment VARCHAR(20) COMMENT '情感倾向',
    keywords VARCHAR(500) COMMENT '关键词',
    reply_teacher_id BIGINT COMMENT '回复教师ID',
    reply_content TEXT COMMENT '回复内容',
    reply_time DATETIME COMMENT '回复时间',
    status INT NOT NULL DEFAULT 0 COMMENT '状态: 0-已提交, 1-已回复, 2-已解决',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除: 0-否, 1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_student (student_id),
    INDEX idx_parent (parent_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家长反馈表';

-- 学期归档表
CREATE TABLE IF NOT EXISTS semester_archive (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '归档ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    academic_year VARCHAR(20) NOT NULL COMMENT '学年',
    semester INT NOT NULL COMMENT '学期: 1-上学期, 2-下学期',
    archive_name VARCHAR(200) COMMENT '归档名称',
    archive_description TEXT COMMENT '归档描述',
    portfolio_count INT DEFAULT 0 COMMENT '档案数量',
    material_count INT DEFAULT 0 COMMENT '材料数量',
    comment_count INT DEFAULT 0 COMMENT '评语数量',
    feedback_count INT DEFAULT 0 COMMENT '反馈数量',
    archive_path VARCHAR(500) COMMENT '归档文件路径',
    create_user_id BIGINT COMMENT '创建用户ID',
    status INT NOT NULL DEFAULT 1 COMMENT '状态: 0-归档中, 1-已完成, 2-已锁定',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除: 0-否, 1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_student (student_id),
    INDEX idx_academic_year (academic_year),
    INDEX idx_semester (semester)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学期归档表';

-- 评价维度表
CREATE TABLE IF NOT EXISTS evaluation_dimension (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '维度ID',
    name VARCHAR(100) NOT NULL COMMENT '维度名称',
    code VARCHAR(50) NOT NULL COMMENT '维度代码',
    description TEXT COMMENT '维度描述',
    parent_id BIGINT DEFAULT 0 COMMENT '父维度ID',
    level INT NOT NULL DEFAULT 1 COMMENT '层级: 1-大类, 2-维度, 3-指标',
    sort INT DEFAULT 0 COMMENT '排序',
    weight INT DEFAULT 1 COMMENT '权重',
    indicators TEXT COMMENT '评价指标(JSON格式)',
    status INT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除: 0-否, 1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_parent (parent_id),
    INDEX idx_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价维度表';

-- 学生评价表
CREATE TABLE IF NOT EXISTS student_evaluation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评价ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    dimension_id BIGINT NOT NULL COMMENT '维度ID',
    dimension_code VARCHAR(50) COMMENT '维度代码',
    dimension_name VARCHAR(100) COMMENT '维度名称',
    score DECIMAL(5,2) COMMENT '得分',
    max_score DECIMAL(5,2) DEFAULT 100 COMMENT '满分',
    grade VARCHAR(20) COMMENT '等级',
    comment TEXT COMMENT '评价说明',
    academic_year VARCHAR(20) COMMENT '学年',
    semester INT COMMENT '学期',
    evaluator_id BIGINT COMMENT '评价人ID',
    evaluator_name VARCHAR(50) COMMENT '评价人姓名',
    status INT NOT NULL DEFAULT 0 COMMENT '状态: 0-草稿, 1-已提交, 2-已发布, 3-已归档',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除: 0-否, 1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_student (student_id),
    INDEX idx_dimension (dimension_id),
    INDEX idx_academic_year (academic_year),
    INDEX idx_semester (semester)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生评价表';

-- 初始化默认评价维度数据
INSERT INTO evaluation_dimension (name, code, description, parent_id, level, sort, weight, status) VALUES
('思想品德', 'moral', '思想品德与公民素养', 0, 1, 1, 20, 1),
('学业水平', 'intellectual', '学业成就与学习能力', 0, 1, 2, 25, 1),
('身心健康', 'physical', '身体健康与心理发展', 0, 1, 3, 20, 1),
('艺术素养', 'aesthetic', '艺术感受与审美能力', 0, 1, 4, 15, 1),
('社会实践', 'labor', '劳动与社会实践', 0, 1, 5, 20, 1);

-- 子维度
INSERT INTO evaluation_dimension (name, code, description, parent_id, level, sort, weight, status) VALUES
('爱国守法', 'moral_1', '爱国主义与法制观念', 1, 2, 1, 1, 1),
('诚实守信', 'moral_2', '诚信品质与行为规范', 1, 2, 2, 1, 1),
('团队协作', 'moral_3', '集体观念与合作精神', 1, 2, 3, 1, 1),

('学习态度', 'intellectual_1', '学习兴趣与主动性', 2, 2, 1, 1, 1),
('学业成绩', 'intellectual_2', '各学科成绩表现', 2, 2, 2, 1, 1),
('学习能力', 'intellectual_3', '自主学习与创新思维', 2, 2, 3, 1, 1),

('体能素质', 'physical_1', '身体素质与运动能力', 3, 2, 1, 1, 1),
('心理健康', 'physical_2', '心理素质与情绪管理', 3, 2, 2, 1, 1),
('生活习惯', 'physical_3', '健康生活与行为习惯', 3, 2, 3, 1, 1),

('艺术感知', 'aesthetic_1', '艺术鉴赏与审美能力', 4, 2, 1, 1, 1),
('艺术表现', 'aesthetic_2', '艺术创作与表现能力', 4, 2, 2, 1, 1),

('劳动意识', 'labor_1', '劳动观念与态度', 5, 2, 1, 1, 1),
('社会实践', 'labor_2', '社会实践活动参与', 5, 2, 2, 1, 1),
('创新能力', 'labor_3', '问题解决与创新实践', 5, 2, 3, 1, 1);

-- 初始化默认管理员用户 (密码: admin123)
INSERT INTO sys_user (username, password, real_name, phone, email, role, status, deleted) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5', '系统管理员', '13800000000', 'admin@school.com', 1, 1, 0);

-- 初始化示例教师用户 (密码: teacher123)
INSERT INTO sys_user (username, password, real_name, phone, email, role, status, deleted) VALUES
('teacher1', '$2a$10$examplePasswordHash12345678901234567890123456789012', '张老师', '13800000001', 'teacher1@school.com', 2, 1, 0);

-- 初始化示例学生用户 (密码: student123)
INSERT INTO sys_user (username, password, real_name, phone, email, role, status, deleted) VALUES
('student1', '$2a$10$examplePasswordHash12345678901234567890123456789012', '李小明', '13800000010', 'student1@school.com', 3, 1, 0);

-- 初始化示例学生
INSERT INTO student (user_id, student_no, name, gender, class_id, grade_id, status, deleted) VALUES
(3, 'S2024001', '李小明', 1, 1, 1, 1, 0);

-- ============================================
-- 增强的快照表设计 - 带锁定保护和完整性校验
-- ============================================

-- 归档快照主表 - 作为所有快照的根节点
CREATE TABLE IF NOT EXISTS archive_snapshot (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '快照ID',
    original_archive_id BIGINT NOT NULL COMMENT '原始归档ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    academic_year VARCHAR(20) COMMENT '学年',
    semester INT COMMENT '学期: 1-上学期, 2-下学期',
    snapshot_version VARCHAR(50) NOT NULL COMMENT '快照版本号 (v_yyyyMMddHHmmss)',
    snapshot_hash VARCHAR(64) COMMENT '快照完整性哈希 (SHA-256)',
    data_hash VARCHAR(64) COMMENT '数据聚合哈希',
    is_permanently_locked INT NOT NULL DEFAULT 0 COMMENT '永久锁定状态: 0-未锁定, 1-已锁定, 2-永久锁定(不可解锁)',
    lock_time DATETIME COMMENT '锁定时间',
    locked_by VARCHAR(50) COMMENT '锁定人',
    portfolio_count INT DEFAULT 0 COMMENT '档案数量',
    material_count INT DEFAULT 0 COMMENT '材料数量',
    comment_count INT DEFAULT 0 COMMENT '评语数量',
    feedback_count INT DEFAULT 0 COMMENT '反馈数量',
    review_count INT DEFAULT 0 COMMENT '审核记录数量',
    archive_name VARCHAR(200) COMMENT '归档名称',
    archive_description TEXT COMMENT '归档描述',
    remark TEXT COMMENT '备注',
    deleted INT NOT NULL DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_original_archive (original_archive_id),
    INDEX idx_student (student_id),
    INDEX idx_version (snapshot_version),
    INDEX idx_lock_status (is_permanently_locked),
    INDEX idx_academic_year (academic_year, semester)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='归档快照主表';

-- 档案快照表 - 带锁定保护和哈希校验
CREATE TABLE IF NOT EXISTS portfolio_snapshot (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '快照ID',
    archive_snapshot_id BIGINT NOT NULL COMMENT '归档快照ID',
    original_portfolio_id BIGINT NOT NULL COMMENT '原始档案ID',
    archive_id BIGINT COMMENT '归档ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    title VARCHAR(200) NOT NULL COMMENT '档案标题',
    description TEXT COMMENT '档案描述',
    category INT NOT NULL DEFAULT 6 COMMENT '分类: 1-学业, 2-德育, 3-艺术, 4-体育, 5-社会实践, 6-其他',
    academic_year VARCHAR(20) COMMENT '学年',
    semester INT COMMENT '学期: 1-上学期, 2-下学期',
    status INT NOT NULL DEFAULT 0 COMMENT '状态: 0-草稿, 1-已提交, 2-审核中, 3-已通过, 4-已拒绝, 5-已归档',
    lifecycle INT NOT NULL DEFAULT 1 COMMENT '生命周期: 1-创建中, 2-提交中, 3-审核中, 4-已发布, 5-已归档',
    create_user_id BIGINT COMMENT '创建用户ID',
    update_user_id BIGINT COMMENT '更新用户ID',
    snapshot_version VARCHAR(50) COMMENT '快照版本号',
    snapshot_hash VARCHAR(64) COMMENT '快照哈希 (SHA-256)',
    original_data_hash VARCHAR(64) COMMENT '原始数据哈希',
    is_permanently_locked INT NOT NULL DEFAULT 0 COMMENT '是否永久锁定: 0-否, 1-是',
    lock_time DATETIME COMMENT '锁定时间',
    original_data_json TEXT COMMENT '原始数据JSON备份',
    snapshot_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '快照创建时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_archive_snapshot (archive_snapshot_id),
    INDEX idx_original (original_portfolio_id),
    INDEX idx_archive (archive_id),
    INDEX idx_student (student_id),
    INDEX idx_version (snapshot_version),
    INDEX idx_lock_status (is_permanently_locked)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='档案快照表(带锁定保护)';

-- 材料快照表 - 带锁定保护和哈希校验
CREATE TABLE IF NOT EXISTS portfolio_material_snapshot (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '快照ID',
    archive_snapshot_id BIGINT NOT NULL COMMENT '归档快照ID',
    original_material_id BIGINT NOT NULL COMMENT '原始材料ID',
    portfolio_snapshot_id BIGINT COMMENT '档案快照ID',
    archive_id BIGINT COMMENT '归档ID',
    material_name VARCHAR(200) NOT NULL COMMENT '材料名称',
    material_type VARCHAR(50) COMMENT '材料类型',
    file_url VARCHAR(500) COMMENT '文件URL',
    file_size VARCHAR(20) COMMENT '文件大小',
    description TEXT COMMENT '材料描述',
    status INT NOT NULL DEFAULT 0 COMMENT '状态: 0-已上传, 1-已处理',
    text_content TEXT COMMENT '文本内容(用于NLP处理)',
    category_prediction VARCHAR(100) COMMENT '预测分类',
    keywords VARCHAR(500) COMMENT '关键词',
    upload_user_id BIGINT COMMENT '上传用户ID',
    snapshot_version VARCHAR(50) COMMENT '快照版本号',
    snapshot_hash VARCHAR(64) COMMENT '快照哈希 (SHA-256)',
    original_data_hash VARCHAR(64) COMMENT '原始数据哈希',
    is_permanently_locked INT NOT NULL DEFAULT 0 COMMENT '是否永久锁定: 0-否, 1-是',
    lock_time DATETIME COMMENT '锁定时间',
    original_data_json TEXT COMMENT '原始数据JSON备份',
    snapshot_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '快照创建时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_archive_snapshot (archive_snapshot_id),
    INDEX idx_original (original_material_id),
    INDEX idx_portfolio_snapshot (portfolio_snapshot_id),
    INDEX idx_archive (archive_id),
    INDEX idx_lock_status (is_permanently_locked)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='材料快照表(带锁定保护)';

-- 教师评语快照表 - 带锁定保护和哈希校验
CREATE TABLE IF NOT EXISTS teacher_comment_snapshot (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '快照ID',
    archive_snapshot_id BIGINT NOT NULL COMMENT '归档快照ID',
    original_comment_id BIGINT NOT NULL COMMENT '原始评语ID',
    portfolio_snapshot_id BIGINT COMMENT '档案快照ID',
    archive_id BIGINT COMMENT '归档ID',
    portfolio_id BIGINT COMMENT '关联档案ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    teacher_id BIGINT NOT NULL COMMENT '教师ID',
    teacher_name VARCHAR(50) COMMENT '教师姓名',
    comment_type VARCHAR(50) COMMENT '评语类型: academic-学业, moral-德育, behavior-行为, overall-综合',
    content TEXT NOT NULL COMMENT '评语内容',
    sentiment VARCHAR(20) COMMENT '情感倾向',
    keywords VARCHAR(500) COMMENT '关键词',
    category VARCHAR(50) COMMENT '分类',
    status INT NOT NULL DEFAULT 0 COMMENT '状态: 0-草稿, 1-已发布, 2-已归档',
    is_public TINYINT NOT NULL DEFAULT 1 COMMENT '是否公开: 0-否, 1-是',
    snapshot_version VARCHAR(50) COMMENT '快照版本号',
    snapshot_hash VARCHAR(64) COMMENT '快照哈希 (SHA-256)',
    original_data_hash VARCHAR(64) COMMENT '原始数据哈希',
    is_permanently_locked INT NOT NULL DEFAULT 0 COMMENT '是否永久锁定: 0-否, 1-是',
    lock_time DATETIME COMMENT '锁定时间',
    original_data_json TEXT COMMENT '原始数据JSON备份',
    snapshot_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '快照创建时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_archive_snapshot (archive_snapshot_id),
    INDEX idx_original (original_comment_id),
    INDEX idx_portfolio_snapshot (portfolio_snapshot_id),
    INDEX idx_archive (archive_id),
    INDEX idx_student (student_id),
    INDEX idx_lock_status (is_permanently_locked)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师评语快照表(带锁定保护)';

-- 家长反馈快照表 - 带锁定保护和哈希校验
CREATE TABLE IF NOT EXISTS parent_feedback_snapshot (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '快照ID',
    archive_snapshot_id BIGINT NOT NULL COMMENT '归档快照ID',
    original_feedback_id BIGINT NOT NULL COMMENT '原始反馈ID',
    archive_id BIGINT COMMENT '归档ID',
    portfolio_id BIGINT COMMENT '关联档案ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    parent_id BIGINT NOT NULL COMMENT '家长ID',
    parent_name VARCHAR(50) COMMENT '家长姓名',
    feedback_type VARCHAR(50) COMMENT '反馈类型: comment-评论, question-疑问, suggestion-建议, acknowledgment-感谢',
    content TEXT NOT NULL COMMENT '反馈内容',
    sentiment VARCHAR(20) COMMENT '情感倾向',
    keywords VARCHAR(500) COMMENT '关键词',
    reply_teacher_id BIGINT COMMENT '回复教师ID',
    reply_content TEXT COMMENT '回复内容',
    reply_time DATETIME COMMENT '回复时间',
    status INT NOT NULL DEFAULT 0 COMMENT '状态: 0-已提交, 1-已回复, 2-已解决',
    snapshot_version VARCHAR(50) COMMENT '快照版本号',
    snapshot_hash VARCHAR(64) COMMENT '快照哈希 (SHA-256)',
    original_data_hash VARCHAR(64) COMMENT '原始数据哈希',
    is_permanently_locked INT NOT NULL DEFAULT 0 COMMENT '是否永久锁定: 0-否, 1-是',
    lock_time DATETIME COMMENT '锁定时间',
    original_data_json TEXT COMMENT '原始数据JSON备份',
    snapshot_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '快照创建时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_archive_snapshot (archive_snapshot_id),
    INDEX idx_original (original_feedback_id),
    INDEX idx_archive (archive_id),
    INDEX idx_student (student_id),
    INDEX idx_lock_status (is_permanently_locked)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家长反馈快照表(带锁定保护)';

-- 审核记录快照表 - 带锁定保护和哈希校验
CREATE TABLE IF NOT EXISTS review_record_snapshot (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '快照ID',
    archive_snapshot_id BIGINT NOT NULL COMMENT '归档快照ID',
    original_review_id BIGINT NOT NULL COMMENT '原始审核ID',
    portfolio_snapshot_id BIGINT COMMENT '档案快照ID',
    archive_id BIGINT COMMENT '归档ID',
    portfolio_id BIGINT COMMENT '档案ID',
    reviewer_id BIGINT COMMENT '审核人ID',
    reviewer_name VARCHAR(50) COMMENT '审核人姓名',
    review_level INT NOT NULL DEFAULT 1 COMMENT '审核级别: 1-一级审核, 2-二级审核, 3-终审',
    review_result INT NOT NULL DEFAULT 0 COMMENT '审核结果: 0-待审核, 1-通过, 2-拒绝, 3-需修改',
    review_comment TEXT COMMENT '审核意见',
    status INT NOT NULL DEFAULT 0 COMMENT '状态: 0-待处理, 1-已完成',
    snapshot_version VARCHAR(50) COMMENT '快照版本号',
    snapshot_hash VARCHAR(64) COMMENT '快照哈希 (SHA-256)',
    original_data_hash VARCHAR(64) COMMENT '原始数据哈希',
    is_permanently_locked INT NOT NULL DEFAULT 0 COMMENT '是否永久锁定: 0-否, 1-是',
    lock_time DATETIME COMMENT '锁定时间',
    original_data_json TEXT COMMENT '原始数据JSON备份',
    snapshot_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '快照创建时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_archive_snapshot (archive_snapshot_id),
    INDEX idx_original (original_review_id),
    INDEX idx_portfolio_snapshot (portfolio_snapshot_id),
    INDEX idx_archive (archive_id),
    INDEX idx_lock_status (is_permanently_locked)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核记录快照表(带锁定保护)';
