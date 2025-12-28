# myBooks 图书管理系统

一个基于 Spring Boot + Vue 3 的图书管理系统。

## 技术栈

### 后端
- Spring Boot 3.2.x
- MyBatis Plus 3.5.x
- Spring Security + JWT
- MySQL 8.0

### 前端
- Vue 3
- Element Plus
- Vite
- Axios
- Pinia
- Vue Router

## 项目结构

```
myBooks/
├── backend/              # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/mybooks/
│   │   │   │   ├── config/      # 配置类
│   │   │   │   ├── controller/  # 控制器
│   │   │   │   ├── service/     # 服务层
│   │   │   │   ├── mapper/      # 数据访问层
│   │   │   │   ├── entity/      # 实体类
│   │   │   │   ├── dto/         # 数据传输对象
│   │   │   │   ├── common/      # 公共类
│   │   │   │   ├── exception/   # 异常处理
│   │   │   │   └── filter/      # 过滤器
│   │   │   └── resources/
│   │   │       └── application.yml
│   └── pom.xml
├── frontend/             # 前端项目
│   ├── src/
│   │   ├── api/         # API接口
│   │   ├── components/  # 公共组件
│   │   ├── router/      # 路由配置
│   │   ├── stores/      # Pinia状态管理
│   │   ├── utils/       # 工具函数
│   │   ├── views/       # 页面组件
│   │   ├── App.vue
│   │   └── main.js
│   ├── package.json
│   └── vite.config.js
├── database/             # 数据库脚本
│   └── init.sql
└── PLAN.md              # 项目实施计划
```

## 快速开始

### 1. 数据库初始化

确保已安装 MySQL 8.0,然后执行以下命令:

```bash
mysql -u root -p < database/init.sql
```

默认数据库配置:
- 数据库名: mybooks
- 用户名: root
- 密码: root

如需修改数据库配置,请编辑 `backend/src/main/resources/application.yml`

### 2. 启动后端

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动

默认管理员账号:
- 用户名: admin
- 密码: admin123

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端服务将在 http://localhost:3000 启动

## 已完成功能

### ✅ 阶段1: 项目初始化
- [x] 创建后端Spring Boot项目
- [x] 创建前端Vue 3项目
- [x] 创建数据库初始化脚本

### ✅ 阶段2: 用户认证模块
- [x] 实现用户实体类和Mapper
- [x] 实现Spring Security + JWT配置
- [x] 实现用户注册和登录接口
- [x] 实现前端登录和注册页面
- [x] 实现主布局和Dashboard页面

### 🚧 阶段3: 图书管理模块 (进行中)
- [x] 数据库表设计
- [ ] 实现图书CRUD功能
- [ ] 实现文件上传功能
- [ ] 实现前端图书管理页面

### ⏳ 阶段4-8: 待实现
- 借阅管理模块
- 分类和评论模块
- 统计分析模块
- 数据导入导出
- 测试和优化

## API接口文档

### 用户认证
- POST `/api/user/login` - 用户登录
- POST `/api/user/register` - 用户注册
- GET `/api/user/info` - 获取当前用户信息
- GET `/api/user/list` - 获取用户列表(管理员)
- PUT `/api/user/{id}/status` - 修改用户状态(管理员)
- PUT `/api/user/{id}/role` - 修改用户角色(管理员)

## 开发说明

### 后端开发
- 使用 MyBatis Plus 简化数据库操作
- 使用 Spring Security + JWT 进行认证授权
- 统一异常处理和响应格式
- 支持分页查询

### 前端开发
- 使用 Vue 3 Composition API
- 使用 Element Plus UI组件库
- 使用 Pinia 进行状态管理
- 使用 Axios 进行HTTP请求
- 路由守卫实现登录验证

## 注意事项

1. 首次运行前请确保MySQL已安装并启动
2. 数据库密码请根据实际情况修改 `application.yml`
3. 前端开发环境会自动配置代理到后端API
4. 上传的文件会保存在 `backend/uploads` 目录

## 许可证

MIT License