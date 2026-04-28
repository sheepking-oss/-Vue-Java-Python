# 学生成长档案与综合评价平台

## 项目概述

这是一个面向学校的学生成长档案与综合评价平台，采用 Vue + Java + Python 技术栈开发。

### 技术架构

- **前端**：Vue 3 + Element Plus + Vue Router + Pinia + ECharts
- **后端**：Spring Boot 2.7 + MyBatis-Plus + Spring Security + JWT
- **NLP服务**：Flask + Jieba + SnowNLP + Gensim
- **数据库**：MySQL 8.0
- **缓存**：Redis

### 核心功能

#### 1. 成长材料管理
- 材料上传（支持多种文件格式）
- 材料分类管理
- 文本内容自动归类（Python NLP）
- 关键词自动提取

#### 2. 教师评语系统
- 多类型评语（学业、德育、行为、综合）
- 情感分析（正面/负面/中性）
- 关键词提取
- 公开发布机制

#### 3. 家长反馈模块
- 多种反馈类型（评论、疑问、建议、感谢）
- 情感分析
- 教师回复机制
- 反馈状态追踪

#### 4. 审核流程管理
- 多级审核（一级/二级/终审）
- 审核状态流转
- 审核意见记录
- 待审核提醒

#### 5. 学期归档
- 学期档案自动归档
- 档案锁定机制
- 归档统计
- 历史档案查询

#### 6. 综合评价维度
- 五育并举评价体系（德智体美劳）
- 多层级评价维度
- 自定义评价指标
- 权重配置

#### 7. 学生画像
- 多维度评分雷达图
- 各维度得分分布
- 综合评分计算
- 可视化展示

#### 8. 趋势分析
- 学期成绩趋势
- 各维度发展曲线
- 纵向对比分析
- 成长轨迹追踪

### 角色权限设计

| 角色 | 权限描述 |
|------|----------|
| 管理员(ADMIN) | 系统管理、用户管理、评价维度配置、全部权限 |
| 教师(TEACHER) | 录入评语、审核材料、查看学生档案、回复家长反馈 |
| 学生(STUDENT) | 提交成长材料、查看个人档案、查看评语 |
| 家长(PARENT) | 查看孩子档案、提交反馈、查看评语 |
| 审核员(AUDITOR) | 材料审核、审核记录管理 |

### 档案生命周期设计

```
草稿(DRAFT) → 已提交(SUBMITTED) → 审核中(UNDER_REVIEW)
     ↑                                          ↓
     └── 需修改(NEED_MODIFY) ←── 被拒绝(REJECTED)
                                                   
                              ↓
                         已通过(APPROVED)
                              ↓
                         已归档(ARCHIVED)
```

## 项目结构

```
Vue-Java-Python/
├── backend/                    # Java后端
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/school/portfolio/
│   │   │   │   ├── config/          # 配置类
│   │   │   │   ├── controller/      # 控制器
│   │   │   │   ├── entity/          # 实体类
│   │   │   │   ├── mapper/          # Mapper接口
│   │   │   │   ├── security/        # 安全配置
│   │   │   │   ├── service/         # 服务层
│   │   │   │   └── StudentPortfolioApplication.java
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── db/init.sql
│   └── pom.xml
├── frontend/                   # Vue前端
│   ├── public/
│   ├── src/
│   │   ├── api/                # API接口
│   │   ├── layout/             # 布局组件
│   │   ├── router/             # 路由配置
│   │   ├── store/              # 状态管理
│   │   ├── styles/             # 全局样式
│   │   ├── utils/              # 工具函数
│   │   ├── views/              # 页面组件
│   │   │   ├── dashboard/      # 首页仪表盘
│   │   │   ├── login/          # 登录页
│   │   │   ├── portfolio/      # 档案管理
│   │   │   ├── comment/        # 教师评语
│   │   │   ├── feedback/       # 家长反馈
│   │   │   ├── review/         # 审核管理
│   │   │   ├── evaluation/     # 综合评价
│   │   │   ├── archive/        # 学期归档
│   │   │   └── trend/          # 趋势分析
│   │   ├── App.vue
│   │   └── main.js
│   ├── package.json
│   └── vue.config.js
├── python-service/             # Python NLP服务
│   ├── app.py                  # Flask应用主文件
│   └── requirements.txt
└── README.md
```

## 快速开始

### 环境要求

- JDK 11+
- Node.js 16+
- Python 3.8+
- MySQL 8.0+
- Redis 6.0+

### 启动步骤

#### 1. 初始化数据库

```bash
# 登录MySQL并执行初始化脚本
mysql -u root -p < backend/src/main/resources/db/init.sql
```

#### 2. 启动后端服务

```bash
cd backend

# 修改数据库连接配置
# 编辑 src/main/resources/application.yml
# 修改 datasource.url/username/password

# 启动Spring Boot应用
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动

#### 3. 启动Python NLP服务

```bash
cd python-service

# 创建虚拟环境
python -m venv venv

# 激活虚拟环境
# Windows:
venv\Scripts\activate
# Linux/Mac:
source venv/bin/activate

# 安装依赖
pip install -r requirements.txt

# 启动服务
python app.py
```

NLP服务将在 `http://localhost:5000` 启动

#### 4. 启动前端服务

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run serve
```

前端服务将在 `http://localhost:3000` 启动

### 测试账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 管理员 |
| teacher1 | teacher123 | 教师 |
| student1 | student123 | 学生 |

## API文档

### 后端API (端口: 8080)

#### 认证相关
- `POST /api/auth/login` - 登录
- `POST /api/auth/register` - 注册
- `GET /api/auth/me` - 获取当前用户信息

#### 档案管理
- `GET /api/portfolio` - 分页查询档案列表
- `GET /api/portfolio/{id}` - 获取档案详情
- `POST /api/portfolio` - 创建档案
- `PUT /api/portfolio/{id}` - 更新档案
- `DELETE /api/portfolio/{id}` - 删除档案
- `PUT /api/portfolio/{id}/submit` - 提交档案
- `PUT /api/portfolio/{id}/review` - 审核档案
- `PUT /api/portfolio/{id}/archive` - 归档档案

#### 材料管理
- `POST /api/material/upload` - 上传材料
- `POST /api/material/{id}/process` - 处理材料文本

#### 评价维度
- `GET /api/evaluation/dimensions` - 获取评价维度
- `GET /api/evaluation/profile/{studentId}` - 获取学生画像
- `GET /api/evaluation/trend/{studentId}` - 获取趋势分析

### Python NLP API (端口: 5000)

#### 文本分类
```bash
POST /api/nlp/classify
Content-Type: application/json

{
    "text": "学生在数学竞赛中获得三等奖"
}

Response:
{
    "code": 200,
    "data": {
        "category": "academic",
        "category_name": "学业",
        "text_length": 15
    }
}
```

#### 关键词提取
```bash
POST /api/nlp/keywords
Content-Type: application/json

{
    "text": "学生在数学竞赛中获得三等奖，表现优秀",
    "topK": 5
}

Response:
{
    "code": 200,
    "data": {
        "keywords": ["数学竞赛", "三等奖", "表现优秀", "学生", "获得"],
        "count": 5
    }
}
```

#### 情感分析
```bash
POST /api/nlp/sentiment
Content-Type: application/json

{
    "text": "该生本学期进步明显，学习态度认真"
}

Response:
{
    "code": 200,
    "data": {
        "sentiment": "positive",
        "sentiment_name": "正面",
        "snownlp_sentiment": "positive",
        "keywords_sentiment": "positive"
    }
}
```

#### 完整分析
```bash
POST /api/nlp/analyze
Content-Type: application/json

{
    "text": "学生在数学竞赛中获得三等奖，表现优秀，值得表扬"
}

Response:
{
    "code": 200,
    "data": {
        "category": "academic",
        "category_name": "学业",
        "keywords": ["数学竞赛", "三等奖", "表现优秀", "学生", "获得"],
        "keywords_count": 5,
        "sentiment": "positive",
        "sentiment_name": "正面",
        "text_length": 22,
        "word_count": 10
    }
}
```

## 数据库设计

### 核心数据表

| 表名 | 说明 |
|------|------|
| sys_user | 用户表 |
| student | 学生表 |
| portfolio | 成长档案表 |
| portfolio_material | 档案材料表 |
| review_record | 审核记录表 |
| teacher_comment | 教师评语表 |
| parent_feedback | 家长反馈表 |
| semester_archive | 学期归档表 |
| evaluation_dimension | 评价维度表 |
| student_evaluation | 学生评价表 |

### 评价维度初始化

平台预置五育并举评价体系：

1. **思想品德 (moral)** - 权重 20%
   - 爱国守法
   - 诚实守信
   - 团队协作

2. **学业水平 (intellectual)** - 权重 25%
   - 学习态度
   - 学业成绩
   - 学习能力

3. **身心健康 (physical)** - 权重 20%
   - 体能素质
   - 心理健康
   - 生活习惯

4. **艺术素养 (aesthetic)** - 权重 15%
   - 艺术感知
   - 艺术表现

5. **社会实践 (labor)** - 权重 20%
   - 劳动意识
   - 社会实践
   - 创新能力

## 开发说明

### 前端开发

```bash
# 开发模式
npm run serve

# 构建生产版本
npm run build

# 代码检查
npm run lint
```

### 后端开发

```bash
# 编译打包
mvn clean package

# 运行测试
mvn test

# 跳过测试打包
mvn clean package -DskipTests
```

### Python服务开发

```bash
# 安装开发依赖
pip install -r requirements.txt

# 开发模式运行
python app.py

# 测试API
curl -X POST http://localhost:5000/api/nlp/health
```

## 注意事项

1. **安全性**：生产环境请修改默认密码和JWT密钥
2. **文件上传**：请确保上传目录有足够的磁盘空间
3. **Python依赖**：首次运行可能需要下载jieba分词词典
4. **跨域配置**：生产环境请配置正确的CORS策略
5. **数据库**：请确保MySQL配置了正确的字符集(utf8mb4)

## 许可证

MIT License
