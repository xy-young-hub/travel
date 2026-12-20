# 用户模块 API 接口文档

## 基础信息
- **Base URL**: `http://localhost:8080/user`
- **Content-Type**: `application/json`

---

## 1. 用户注册

### 接口信息
- **URL**: `/user/register`
- **Method**: `POST`
- **描述**: 注册新用户

### 请求参数
```json
{
  "username": "testuser",
  "password": "123456",
  "confirmPassword": "123456"
}
```

### 响应示例

**成功**:
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

**失败 - 用户名已存在**:
```json
{
  "code": 500,
  "message": "用户名已存在",
  "data": null
}
```

**失败 - 密码不一致**:
```json
{
  "code": 500,
  "message": "两次密码输入不一致",
  "data": null
}
```

---

## 2. 根据ID获取用户

### 接口信息
- **URL**: `/user/{id}`
- **Method**: `GET`
- **描述**: 根据用户ID获取用户信息

### 路径参数
- `id`: 用户ID (Long)

### 请求示例
```
GET /user/1
```

### 响应示例

**成功**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "userId": 1,
    "username": "testuser",
    "createdAt": "2026-05-24T10:30:00",
    "updatedAt": "2026-05-24T10:30:00"
  }
}
```

**失败 - 用户不存在**:
```json
{
  "code": 500,
  "message": "用户不存在",
  "data": null
}
```

---

## 3. 根据用户名获取用户

### 接口信息
- **URL**: `/user/username/{username}`
- **Method**: `GET`
- **描述**: 根据用户名获取用户信息

### 路径参数
- `username`: 用户名 (String)

### 请求示例
```
GET /user/username/testuser
```

### 响应示例

**成功**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "userId": 1,
    "username": "testuser",
    "createdAt": "2026-05-24T10:30:00",
    "updatedAt": "2026-05-24T10:30:00"
  }
}
```

---

## 4. 获取所有用户列表

### 接口信息
- **URL**: `/user/list`
- **Method**: `GET`
- **描述**: 获取所有用户列表

### 请求示例
```
GET /user/list
```

### 响应示例

**成功**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "userId": 1,
      "username": "testuser1",
      "createdAt": "2026-05-24T10:30:00",
      "updatedAt": "2026-05-24T10:30:00"
    },
    {
      "userId": 2,
      "username": "testuser2",
      "createdAt": "2026-05-24T11:00:00",
      "updatedAt": "2026-05-24T11:00:00"
    }
  ]
}
```

---

## 5. 更新用户信息

### 接口信息
- **URL**: `/user/{id}`
- **Method**: `PUT`
- **描述**: 更新用户信息（用户名或密码）

### 路径参数
- `id`: 用户ID (Long)

### 请求参数
```json
{
  "username": "newusername",
  "password": "newpassword123"
}
```

**说明**: 
- `username` 和 `password` 都是可选的
- 只提供需要更新的字段
- 不传 `password` 则不修改密码

### 响应示例

**成功**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "userId": 1,
    "username": "newusername",
    "createdAt": "2026-05-24T10:30:00",
    "updatedAt": "2026-05-24T12:00:00"
  }
}
```

**失败 - 用户名已存在**:
```json
{
  "code": 500,
  "message": "用户名已存在",
  "data": null
}
```

---

## 6. 删除用户

### 接口信息
- **URL**: `/user/{id}`
- **Method**: `DELETE`
- **描述**: 删除指定用户

### 路径参数
- `id`: 用户ID (Long)

### 请求示例
```
DELETE /user/1
```

### 响应示例

**成功**:
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

**失败 - 用户不存在**:
```json
{
  "code": 500,
  "message": "用户不存在",
  "data": null
}
```

---

## 测试用例 (Postman/cURL)

### 1. 注册用户
```bash
curl -X POST http://localhost:8080/user/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "123456",
    "confirmPassword": "123456"
  }'
```

### 2. 获取用户信息
```bash
curl -X GET http://localhost:8080/user/1
```

### 3. 更新用户
```bash
curl -X PUT http://localhost:8080/user/1 \
  -H "Content-Type: application/json" \
  -d '{
    "username": "updateduser"
  }'
```

### 4. 删除用户
```bash
curl -X DELETE http://localhost:8080/user/1
```

---

## 注意事项

1. **密码加密**: 当前密码为明文存储，后续需要集成 BCrypt 加密
2. **权限控制**: 当前接口无权限验证，后续需要集成 Spring Security
3. **参数校验**: 建议后续引入 `@Valid` 注解进行参数校验
4. **分页查询**: 用户列表接口后续需要支持分页
5. **软删除**: 删除用户建议改为软删除（添加 `deleted` 字段）
