# 权限控制系统说明文档

## 概述

本系统实现了基于RBAC（Role-Based Access Control）模型的完整权限控制系统，包含用户管理、角色管理、菜单管理和部门管理四个核心模块。

## 系统架构

### 1. 权限模型
- **用户（User）**：系统使用者
- **角色（Role）**：权限的集合
- **菜单（Menu）**：系统功能模块
- **部门（Dept）**：组织架构单元
- **权限（Permission）**：具体的操作权限

### 2. 关系模型
- 用户 ↔ 角色：多对多关系（sys_user_role）
- 角色 ↔ 菜单：多对多关系（sys_role_menu）
- 用户 ↔ 部门：多对一关系（sys_user.dept_id）

## 错误码体系

### 通用错误码
- `SUCCESS(200)` - 操作成功
- `FAILED(500)` - 操作失败
- `VALIDATE_FAILED(400)` - 参数校验失败
- `UNAUTHORIZED(401)` - 未授权或token已过期
- `FORBIDDEN(403)` - 无相关权限
- `NOT_FOUND(404)` - 资源不存在
- `HAS_RELATIONS(500)` - 存在关联数据,删除失败

### 用户管理错误码 (1000-1999)
- `USER_NOT_EXIST(1001)` - 用户不存在
- `USER_PASSWORD_ERROR(1002)` - 密码输入错误
- `USER_ACCOUNT_LOCKED(1003)` - 用户账号被锁定
- `USER_NOT_LOGIN(1004)` - 用户未登录
- `USER_ACCOUNT_EXISTS(1005)` - 用户名已存在
- `USER_ADD_FAILED(1006)` - 新增用户失败
- `USER_UPDATE_FAILED(1007)` - 更新用户失败
- `USER_DELETE_FAILED(1008)` - 删除用户失败
- `USER_RESET_PWD_FAILED(1009)` - 重置密码失败
- `USER_LOCK_FAILED(1010)` - 用户锁定操作失败
- `SUPER_ADMIN_PROTECTED(1011)` - 超级管理员受保护，不能执行此操作

### 角色管理错误码 (2000-2999)
- `ROLE_NOT_EXIST(2001)` - 角色不存在
- `ROLE_CODE_EXISTS(2002)` - 角色编码已存在
- `ROLE_ADD_FAILED(2003)` - 新增角色失败
- `ROLE_UPDATE_FAILED(2004)` - 更新角色失败
- `ROLE_DELETE_FAILED(2005)` - 删除角色失败
- `SUPER_ADMIN_ROLE_PROTECTED(2006)` - 超级管理员角色受保护，不能执行此操作

### 菜单管理错误码 (3000-3999)
- `MENU_NOT_EXIST(3001)` - 菜单不存在
- `MENU_CODE_EXISTS(3002)` - 菜单编码已存在
- `MENU_ADD_FAILED(3003)` - 新增菜单失败
- `MENU_UPDATE_FAILED(3004)` - 更新菜单失败
- `MENU_DELETE_FAILED(3005)` - 删除菜单失败
- `MENU_HAS_CHILDREN(3006)` - 菜单存在子菜单，不能删除
- `MENU_CIRCULAR_REFERENCE(3007)` - 菜单不能设置为自己的子菜单

### 部门管理错误码 (4000-4999)
- `DEPT_NOT_EXIST(4001)` - 部门不存在
- `DEPT_CODE_EXISTS(4002)` - 部门编码已存在
- `DEPT_ADD_FAILED(4003)` - 新增部门失败
- `DEPT_UPDATE_FAILED(4004)` - 更新部门失败
- `DEPT_DELETE_FAILED(4005)` - 删除部门失败
- `DEPT_HAS_CHILDREN(4006)` - 部门存在子部门，不能删除
- `DEPT_HAS_USERS(4007)` - 部门存在用户，不能删除
- `DEPT_CIRCULAR_REFERENCE(4008)` - 部门不能设置为自己的子部门
- `PARENT_DEPT_NOT_EXIST(4009)` - 父部门不存在

## 权限控制机制

### 1. 认证机制
- 基于Sa-Token框架
- 支持JWT Token
- 支持记住我功能
- 自动登录状态检查

### 2. 授权机制
- 基于注解的权限控制（@SaCheckPermission）
- 动态权限获取
- 角色权限关联
- 细粒度权限控制

### 3. 数据权限
- 部门级数据权限
- 用户级数据权限
- 超级管理员特权
- 数据权限注解（@DataPermission）

## API接口

### 用户管理
```
POST   /api/system/user/list          # 分页查询用户
POST   /api/system/user               # 新增用户
PUT    /api/system/user               # 更新用户
DELETE /api/system/user/{userId}      # 删除用户
POST   /api/system/user/{userId}/assign        # 分配角色
POST   /api/system/user/{userId}/reset-password # 重置密码
POST   /api/system/user/{userId}/lock          # 锁定/解锁用户
GET    /api/system/user/{userId}      # 获取用户详情
```

### 角色管理
```
POST   /api/system/role/list          # 分页查询角色
GET    /api/system/role/all           # 获取所有角色
POST   /api/system/role               # 新增角色
PUT    /api/system/role               # 更新角色
DELETE /api/system/role/{roleId}      # 删除角色
POST   /api/system/role/{roleId}/assign        # 分配权限
GET    /api/system/role/{roleId}      # 获取角色详情
GET    /api/system/role/{roleId}/menus         # 获取角色已分配的菜单
```

### 菜单管理
```
GET    /api/system/menu/tree-all      # 获取所有菜单树
GET    /api/system/menu/current       # 获取当前用户菜单
POST   /api/system/menu/list          # 分页查询菜单
POST   /api/system/menu               # 新增菜单
PUT    /api/system/menu               # 更新菜单
DELETE /api/system/menu/{menuId}      # 删除菜单
GET    /api/system/menu/{menuId}      # 获取菜单详情
GET    /api/system/menu/parent/{parentId}      # 获取子菜单
```

### 部门管理
```
GET    /api/system/dept/tree          # 获取部门树
POST   /api/system/dept/list          # 分页查询部门
GET    /api/system/dept/all           # 获取所有部门
POST   /api/system/dept               # 新增部门
PUT    /api/system/dept               # 更新部门
DELETE /api/system/dept/{deptId}      # 删除部门
GET    /api/system/dept/{deptId}      # 获取部门详情
GET    /api/system/dept/parent/{parentId}      # 获取子部门
GET    /api/system/dept/{deptId}/users         # 获取部门下的用户
```

## 权限标识规范

### 权限命名规范
- 格式：`模块:资源:操作`
- 示例：`system:user:list`、`system:user:add`、`system:user:edit`、`system:user:delete`

### 常用权限标识
- `system:user:*` - 用户管理所有权限
- `system:role:*` - 角色管理所有权限
- `system:menu:*` - 菜单管理所有权限
- `system:dept:*` - 部门管理所有权限
- `*:*:*` - 超级管理员权限

## 安全特性

### 1. 密码安全
- 密码加密存储（SHA-256 + Salt）
- 密码强度验证
- 密码重置功能

### 2. 账户安全
- 账户锁定机制
- 登录失败处理
- 会话管理

### 3. 数据安全
- 超级管理员保护
- 数据关联检查
- 权限验证拦截

## 初始化数据

系统启动时会自动初始化以下数据：

### 1. 默认部门
- 总公司（根部门）
- 技术部
- 人事部

### 2. 默认菜单
- 系统管理（目录）
- 用户管理
- 角色管理
- 菜单管理
- 部门管理

### 3. 默认角色
- 超级管理员（admin）
- 普通用户（user）

### 4. 默认用户
- 超级管理员：admin / 123456

## 使用说明

### 1. 启动应用
```bash
# 启动应用后会自动初始化基础数据
mvn spring-boot:run
```

### 2. 登录系统
```bash
# 使用默认账户登录
POST /api/auth/login
{
  "account": "admin",
  "password": "123456"
}
```

### 3. 权限验证
```java
// 在Controller方法上添加权限注解
@SaCheckPermission("system:user:list")
public Result<PageResult<SysUserDO>> listUsers(@RequestBody PageQuery<SysUserDO> query) {
    return Result.success(userService.listUsers(query));
}
```

### 4. 数据权限
```java
// 在Service方法上添加数据权限注解
@DataPermission(deptField = "deptId")
public PageResult<SysUserDO> listUsers(PageQuery<SysUserDO> query) {
    // 方法实现
}
```

## 注意事项

1. **超级管理员保护**：超级管理员用户和角色受保护，不能删除或修改
2. **数据关联**：删除数据前会检查关联关系，防止数据不一致
3. **权限验证**：所有敏感操作都需要相应的权限验证
4. **错误处理**：使用统一的错误码体系，便于前端处理
5. **事务管理**：涉及多表操作的方法都使用了事务管理

## 扩展说明

### 1. 添加新的权限模块
1. 在`ResultCode`中添加相应的错误码
2. 在`PermissionConstants`中添加权限常量
3. 在`SaTokenConfig`中添加权限拦截规则
4. 创建相应的Controller、Service、Mapper

### 2. 自定义数据权限
1. 实现数据权限策略接口
2. 在`PermissionUtil`中实现具体的权限判断逻辑
3. 使用`@DataPermission`注解标记需要数据权限控制的方法

### 3. 权限缓存优化
1. 配置Redis缓存
2. 实现权限缓存策略
3. 添加缓存更新机制 

---

## 1. 启动你的 Java 后端服务

确保你的 Spring Boot 后端（如 wms 项目）已经启动，并能通过接口（如 http://localhost:8080）正常访问。

---

## 2. 启动 soybean-admin 前端项目

假设你已经在 soybean-admin 目录下，执行：

```bash
pnpm install   # 或 yarn install / npm install
pnpm dev       # 或 yarn dev / npm run dev
```

默认会在 http://localhost:3100 启动前端。

---

## 3. 配置前端 API 地址

soybean-admin 的接口地址默认是 mock 或 /api，需要改成你后端实际地址。

### 方式一：本地开发代理（推荐）

1. 找到 `vite.config.ts` 文件，修改 `proxy` 配置：

```ts
// vite.config.ts
export default defineConfig({
  // ... 其他配置
  server: {
    proxy: {
      // 代理 /api 到你的后端
      '/api': {
        target: 'http://localhost:8080', // 你的后端地址
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '')
      }
    }
  }
});
```

2. 前端 axios 请求统一以 `/api` 开头即可自动代理到后端。

---

### 方式二：直接配置后端地址

如果你不想用代理，可以在 soybean-admin 的接口请求工具里直接改 baseURL。

1. 找到 `src/service/request/index.ts` 或相关 axios 实例配置文件。
2. 修改 baseURL：

```ts
<code_block_to_apply_changes_from>
```

---

## 4. 对接口字段做适配

- soybean-admin 默认接口返回格式、字段名可能和你的后端不完全一致。
- 你可以在前端的 `src/service` 目录下适配接口返回结构，比如统一处理 code、msg、data 字段。
- 如果后端返回格式为：
  ```json
  {
    "code": 0,
    "msg": "success",
    "data": { ... }
  }
  ```
  可以在 axios 响应拦截器里做统一处理。

---

## 5. 登录/权限/字典等接口对接

- 登录接口：前端登录表单提交时，调用你后端的登录接口，获取 token 并存储（localStorage/cookie）。
- 权限、菜单、字典等接口：前端页面加载时，调用后端接口获取数据并渲染。

---

## 6. 跨域问题

- 如果出现 CORS 跨域问题，需在 Spring Boot 后端配置允许前端域名的跨域请求（可用 @CrossOrigin 或全局 CORS 配置）。

---

## 7. 参考文档

- [soybean-admin 官方文档](https://docs.soybean.pro/)
- [antdv 官方文档](https://www.antdv.com/components/overview/)

---

如果你有具体接口、字段、适配、跨域等问题，可以把你的接口返回示例或报错信息发给我，我帮你详细对接和适配！ 