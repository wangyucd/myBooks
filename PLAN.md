# myBooks 图书管理系统 - 实施计划

## 项目概述

**项目名称**: myBooks  
**项目类型**: 小型图书管理系统后台  
**架构**: 前后端分离  
**规模**: 100-1000本图书,10-100用户

## 技术栈

### 前端
- Vue 3 (Composition API)
- Element Plus (UI组件库)
- Vite (构建工具)
- Axios (HTTP客户端)
- Vue Router (路由管理)
- Pinia (状态管理)

### 后端
- Spring Boot 3.2.x
- MyBatis Plus 3.5.x
- MySQL 8.0
- Satoken (认证授权)
- JWT (令牌管理)

### 数据库
- MySQL 8.0 (本地安装)

### 图片存储
- 本地文件系统 (/uploads 目录)

## 项目目录结构

```
myBooks/
├── backend/                          # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/mybooks/
│   │   │   │   ├── MyBooksApplication.java
│   │   │   │   ├── config/           # 配置类
│   │   │   │   │   ├── SecurityConfig.java
│   │   │   │   │   ├── MyBatisPlusConfig.java
│   │   │   │   │   └── FileUploadConfig.java
│   │   │   │   ├── controller/       # 控制器
│   │   │   │   │   ├── UserController.java
│   │   │   │   │   ├── BookController.java
│   │   │   │   │   ├── BorrowController.java
│   │   │   │   │   ├── CategoryController.java
│   │   │   │   │   ├── CommentController.java
│   │   │   │   │   └── StatisticsController.java
│   │   │   │   ├── service/          # 服务层
│   │   │   │   │   ├── impl/
│   │   │   │   │   │   ├── UserServiceImpl.java
│   │   │   │   │   │   ├── BookServiceImpl.java
│   │   │   │   │   │   ├── BorrowServiceImpl.java
│   │   │   │   │   │   ├── CategoryServiceImpl.java
│   │   │   │   │   │   ├── CommentServiceImpl.java
│   │   │   │   │   │   └── StatisticsServiceImpl.java
│   │   │   │   │   ├── UserService.java
│   │   │   │   │   ├── BookService.java
│   │   │   │   │   ├── BorrowService.java
│   │   │   │   │   ├── CategoryService.java
│   │   │   │   │   ├── CommentService.java
│   │   │   │   │   └── StatisticsService.java
│   │   │   │   ├── mapper/           # 数据访问层
│   │   │   │   │   ├── UserMapper.java
│   │   │   │   │   ├── BookMapper.java
│   │   │   │   │   ├── BorrowMapper.java
│   │   │   │   │   ├── CategoryMapper.java
│   │   │   │   │   └── CommentMapper.java
│   │   │   │   ├── entity/           # 实体类
│   │   │   │   │   ├── User.java
│   │   │   │   │   ├── Book.java
│   │   │   │   │   ├── Borrow.java
│   │   │   │   │   ├── Category.java
│   │   │   │   │   └── Comment.java
│   │   │   │   ├── dto/              # 数据传输对象
│   │   │   │   │   ├── LoginRequest.java
│   │   │   │   │   ├── RegisterRequest.java
│   │   │   │   │   ├── BookQuery.java
│   │   │   │   │   └── BorrowQuery.java
│   │   │   │   ├── common/           # 公共类
│   │   │   │   │   ├── Result.java
│   │   │   │   │   ├── ResultCode.java
│   │   │   │   │   └── JwtUtil.java
│   │   │   │   └── exception/        # 异常处理
│   │   │   │       ├── GlobalExceptionHandler.java
│   │   │   │       └── BusinessException.java
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── mapper/           # MyBatis XML映射文件
│   │   │           ├── UserMapper.xml
│   │   │           ├── BookMapper.xml
│   │   │           ├── BorrowMapper.xml
│   │   │           ├── CategoryMapper.xml
│   │   │           └── CommentMapper.xml
│   │   └── test/
│   ├── pom.xml
│   └── uploads/                       # 文件上传目录
├── frontend/                         # 前端项目
│   ├── src/
│   │   ├── api/                      # API接口
│   │   │   ├── user.js
│   │   │   ├── book.js
│   │   │   ├── borrow.js
│   │   │   ├── category.js
│   │   │   ├── comment.js
│   │   │   └── statistics.js
│   │   ├── assets/                   # 静态资源
│   │   ├── components/               # 公共组件
│   │   │   ├── Layout.vue
│   │   │   ├── Header.vue
│   │   │   ├── Sidebar.vue
│   │   │   └── BookCard.vue
│   │   ├── router/                   # 路由配置
│   │   │   └── index.js
│   │   ├── stores/                   # Pinia状态管理
│   │   │   ├── user.js
│   │   │   └── book.js
│   │   ├── utils/                    # 工具函数
│   │   │   ├── request.js
│   │   │   └── auth.js
│   │   ├── views/                    # 页面组件
│   │   │   ├── Login.vue
│   │   │   ├── Register.vue
│   │   │   ├── Dashboard.vue
│   │   │   ├── BookList.vue
│   │   │   ├── BookDetail.vue
│   │   │   ├── BookForm.vue
│   │   │   ├── BorrowList.vue
│   │   │   ├── UserList.vue
│   │   │   ├── UserForm.vue
│   │   │   ├── CategoryList.vue
│   │   │   └── Statistics.vue
│   │   ├── App.vue
│   │   └── main.js
│   ├── public/
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
├── database/                         # 数据库脚本
│   └── init.sql
└── PLAN.md
```

## 数据库设计

### 1. 用户表 (sys_user)
```sql
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(加密)',
    real_name VARCHAR(50) COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色:ADMIN,USER',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0禁用,1启用',
    max_borrow INT NOT NULL DEFAULT 5 COMMENT '最大借阅数量',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_role (role)
) COMMENT '用户表';
```

### 2. 图书分类表 (sys_category)
```sql
CREATE TABLE sys_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    description VARCHAR(200) COMMENT '分类描述',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_name (name)
) COMMENT '图书分类表';
```

### 3. 图书表 (sys_book)
```sql
CREATE TABLE sys_book (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '图书ID',
    isbn VARCHAR(20) UNIQUE COMMENT 'ISBN编号',
    title VARCHAR(200) NOT NULL COMMENT '书名',
    author VARCHAR(100) NOT NULL COMMENT '作者',
    publisher VARCHAR(100) COMMENT '出版社',
    publish_date DATE COMMENT '出版日期',
    category_id BIGINT COMMENT '分类ID',
    price DECIMAL(10,2) COMMENT '价格',
    cover_image VARCHAR(255) COMMENT '封面图片路径',
    description TEXT COMMENT '图书描述',
    total_quantity INT NOT NULL DEFAULT 1 COMMENT '总数量',
    available_quantity INT NOT NULL DEFAULT 1 COMMENT '可借数量',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0下架,1上架',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (category_id) REFERENCES sys_category(id),
    INDEX idx_isbn (isbn),
    INDEX idx_title (title),
    INDEX idx_category (category_id),
    INDEX idx_status (status)
) COMMENT '图书表';
```

### 4. 借阅记录表 (sys_borrow)
```sql
CREATE TABLE sys_borrow (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '借阅ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    borrow_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '借阅日期',
    due_date DATETIME NOT NULL COMMENT '应还日期',
    return_date DATETIME COMMENT '实际归还日期',
    status VARCHAR(20) NOT NULL DEFAULT 'BORROWED' COMMENT '状态:BORROWED借阅中,RETURNED已归还,OVERDUE逾期',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    FOREIGN KEY (book_id) REFERENCES sys_book(id),
    INDEX idx_user (user_id),
    INDEX idx_book (book_id),
    INDEX idx_status (status),
    INDEX idx_due_date (due_date)
) COMMENT '借阅记录表';
```

### 5. 预约记录表 (sys_reservation)
```sql
CREATE TABLE sys_reservation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '预约ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    reserve_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '预约日期',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态:PENDING待处理,COMPLETED已完成,CANCELLED已取消',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    FOREIGN KEY (book_id) REFERENCES sys_book(id),
    INDEX idx_user (user_id),
    INDEX idx_book (book_id),
    INDEX idx_status (status)
) COMMENT '预约记录表';
```

### 6. 图书评论表 (sys_comment)
```sql
CREATE TABLE sys_comment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评论ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    rating INT NOT NULL COMMENT '评分(1-5)',
    content TEXT COMMENT '评论内容',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    FOREIGN KEY (book_id) REFERENCES sys_book(id),
    INDEX idx_user (user_id),
    INDEX idx_book (book_id),
    INDEX idx_rating (rating)
) COMMENT '图书评论表';
```

### 7. 系统配置表 (sys_config)
```sql
CREATE TABLE sys_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
    config_key VARCHAR(50) UNIQUE NOT NULL COMMENT '配置键',
    config_value VARCHAR(255) NOT NULL COMMENT '配置值',
    description VARCHAR(200) COMMENT '配置描述',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '系统配置表';
```

## 核心功能模块设计

### 后端模块

#### 1. 用户管理模块 (UserController)
- POST /api/user/register - 用户注册
- POST /api/user/login - 用户登录
- GET /api/user/info - 获取当前用户信息
- PUT /api/user/info - 更新用户信息
- GET /api/user/list - 获取用户列表(管理员)
- PUT /api/user/{id}/status - 修改用户状态(管理员)
- PUT /api/user/{id}/role - 修改用户角色(管理员)

#### 2. 图书管理模块 (BookController)
- GET /api/book/list - 获取图书列表
- GET /api/book/{id} - 获取图书详情
- POST /api/book - 添加图书(管理员)
- PUT /api/book/{id} - 更新图书(管理员)
- DELETE /api/book/{id} - 删除图书(管理员)
- POST /api/book/{id}/upload-cover - 上传封面(管理员)
- GET /api/book/search - 搜索图书

#### 3. 借阅管理模块 (BorrowController)
- POST /api/borrow/{bookId} - 借阅图书
- PUT /api/borrow/{id}/return - 归还图书
- GET /api/borrow/my-borrows - 我的借阅记录
- GET /api/borrow/list - 借阅记录列表(管理员)
- POST /api/reservation/{bookId} - 预约图书
- GET /api/reservation/my-reservations - 我的预约记录
- PUT /api/reservation/{id}/cancel - 取消预约

#### 4. 分类管理模块 (CategoryController)
- GET /api/category/list - 获取分类列表
- POST /api/category - 添加分类(管理员)
- PUT /api/category/{id} - 更新分类(管理员)
- DELETE /api/category/{id} - 删除分类(管理员)

#### 5. 评论管理模块 (CommentController)
- POST /api/comment - 添加评论
- GET /api/comment/book/{bookId} - 获取图书评论
- DELETE /api/comment/{id} - 删除评论(管理员)

#### 6. 统计分析模块 (StatisticsController)
- GET /api/statistics/overview - 统计概览
- GET /api/statistics/popular-books - 热门图书
- GET /api/statistics/borrow-ranking - 借阅排行
- GET /api/statistics/user-activity - 用户活跃度

### 前端模块

#### 1. 用户认证页面
- Login.vue - 登录页面
- Register.vue - 注册页面

#### 2. 主布局
- Layout.vue - 主布局组件
- Header.vue - 顶部导航
- Sidebar.vue - 侧边栏菜单

#### 3. 图书管理页面
- BookList.vue - 图书列表
- BookDetail.vue - 图书详情
- BookForm.vue - 图书表单(新增/编辑)

#### 4. 借阅管理页面
- BorrowList.vue - 借阅记录列表
- MyBorrows.vue - 我的借阅

#### 5. 用户管理页面
- UserList.vue - 用户列表
- UserForm.vue - 用户表单

#### 6. 分类管理页面
- CategoryList.vue - 分类列表

#### 7. 统计分析页面
- Statistics.vue - 统计分析

## 开发步骤

### 阶段1: 项目初始化
1. 创建后端Spring Boot项目
2. 创建前端Vue 3项目
3. 配置MySQL数据库
4. 初始化数据库表结构
5. 配置项目基础依赖

### 阶段2: 用户认证模块
1. 实现用户实体类和Mapper
2. 实现用户注册和登录接口
3. 集成Spring Security和JWT
4. 实现前端登录和注册页面
5. 实现路由守卫和权限控制

### 阶段3: 图书管理模块
1. 实现图书实体类和Mapper
2. 实现图书CRUD接口
3. 实现文件上传功能
4. 实现前端图书列表和详情页面
5. 实现图书表单页面

### 阶段4: 借阅管理模块
1. 实现借阅实体类和Mapper
2. 实现借阅和归还接口
3. 实现预约功能
4. 实现借阅数量限制和期限控制
5. 实现前端借阅管理页面

### 阶段5: 分类和评论模块
1. 实现分类管理功能
2. 实现评论和评分功能
3. 实现前端分类和评论页面

### 阶段6: 统计分析模块
1. 实现统计分析接口
2. 实现热门图书排行
3. 实现借阅统计
4. 实现前端统计分析页面

### 阶段7: 数据导入导出
1. 实现Excel导入功能
2. 实现Excel导出功能
3. 实现前端导入导出界面

### 阶段8: 测试和优化
1. 单元测试
2. 接口测试
3. 前端测试
4. 性能优化
5. 代码审查

## 关键技术点

### 后端
1. **satoken + JWT**: 实现无状态的认证授权
2. **MyBatis Plus**: 简化数据库操作,提供CRUD通用接口
3. **文件上传**: 使用MultipartFile处理图片上传
4. **数据校验**: 使用@Valid注解进行参数校验
5. **全局异常处理**: 统一处理异常,返回友好提示
6. **跨域配置**: 配置CORS支持前后端分离

### 前端
1. **Vue 3 Composition API**: 使用组合式API管理组件逻辑
2. **Element Plus**: 使用UI组件库快速构建界面
3. **Axios拦截器**: 统一处理请求和响应
4. **Pinia**: 管理全局状态(用户信息、图书列表等)
5. **路由守卫**: 实现登录验证和权限控制
6. **响应式设计**: 适配不同屏幕尺寸

## 业务规则

1. **借阅数量限制**: 普通用户最多同时借阅5本,管理员无限制
2. **借阅期限**: 默认30天,可配置
3. **逾期处理**: 逾期不罚款,但无法借阅新图书
4. **预约规则**: 每本书最多3人预约,按预约顺序分配
5. **图书状态**: 下架图书不可借阅
6. **用户状态**: 禁用用户无法登录和借阅

## 部署方案

### 后端部署
1. 打包: `mvn clean package`
2. 运行: `java -jar backend.jar`
3. 配置: application.yml中配置数据库连接

### 前端部署
1. 构建: `npm run build`
2. 使用Nginx部署静态文件
3. 配置反向代理到后端API

## 初始数据

### 默认管理员账号
- 用户名: admin
- 密码: admin123
- 角色: ADMIN

### 默认配置
- 借阅期限: 30天
- 最大借阅数量: 5本
- 预约等待人数: 3人
