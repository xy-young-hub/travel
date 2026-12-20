# 高德地图路线规划 API 测试文档

## ✅ 已完成功能

### 1. 驾车路线规划
- **接口**: `GET /map/route/driving`
- **功能**: 根据起点和终点经纬度，返回驾车路线方案
- **特色**: 支持多种策略（躲避拥堵/最短距离/最快时间等）

### 2. 步行路线规划
- **接口**: `GET /map/route/walking`
- **功能**: 根据起点和终点经纬度，返回步行路线方案
- **限制**: 最大支持 100km

### 3. 骑行路线规划
- **接口**: `GET /map/route/bicycling`
- **功能**: 根据起点和终点经纬度，返回骑行路线方案
- **限制**: 最大支持 500km

---

## 📋 API 接口说明

### 1️⃣ 驾车路线规划

**请求示例**:
```bash
GET http://localhost:8080/map/route/driving?origin=116.481028,39.989643&destination=116.465302,40.004717&strategy=10
```

**参数说明**:
| 参数名 | 类型 | 必填 | 说明 | 示例 |
|--------|------|------|------|------|
| origin | String | 是 | 起点经纬度（经度,纬度） | `116.481028,39.989643` |
| destination | String | 是 | 终点经纬度（经度,纬度） | `116.465302,40.004717` |
| strategy | String | 否 | 路线策略（默认10） | 见下方策略表 |

**路线策略说明**:
| 策略值 | 说明 |
|--------|------|
| 0 | 速度优先 |
| 2 | 距离优先 |
| 10 | 默认（躲避拥堵+路程较短+时间较短）⭐推荐 |
| 12 | 躲避拥堵 |
| 13 | 不走高速 |
| 14 | 避免收费 |

**返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "distance": 12500,
    "duration": 1800,
    "origin": "116.481028,39.989643",
    "destination": "116.465302,40.004717",
    "taxiCost": 35.5,
    "steps": [
      {
        "instruction": "从起点向正北方向出发",
        "road": "京承高速",
        "distance": 500,
        "duration": 60,
        "orientation": "北",
        "action": "直行",
        "assistantAction": "",
        "polyline": "116.481028,39.989643;116.481500,39.990000"
      },
      {
        "instruction": "左转进入望京西路",
        "road": "望京西路",
        "distance": 1200,
        "duration": 180,
        "orientation": "西",
        "action": "左转",
        "assistantAction": "进入主路",
        "polyline": "116.481500,39.990000;116.470000,39.991000"
      }
    ]
  }
}
```

---

### 2️⃣ 步行路线规划

**请求示例**:
```bash
GET http://localhost:8080/map/route/walking?origin=116.434307,39.90909&destination=116.434446,39.90816
```

**参数说明**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| origin | String | 是 | 起点经纬度（经度,纬度） |
| destination | String | 是 | 终点经纬度（经度,纬度） |

**返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "distance": 350,
    "duration": 300,
    "origin": "116.434307,39.90909",
    "destination": "116.434446,39.90816",
    "steps": [
      {
        "instruction": "从起点出发，沿道路前行",
        "road": "长安街",
        "distance": 150,
        "duration": 120,
        "orientation": "东",
        "action": "直行",
        "polyline": "116.434307,39.90909;116.435000,39.90900"
      }
    ]
  }
}
```

---

### 3️⃣ 骑行路线规划

**请求示例**:
```bash
GET http://localhost:8080/map/route/bicycling?origin=116.481028,39.989643&destination=116.465302,40.004717
```

**参数说明**:
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| origin | String | 是 | 起点经纬度（经度,纬度） |
| destination | String | 是 | 终点经纬度（经度,纬度） |

**返回示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "distance": 8500,
    "duration": 2400,
    "origin": "116.481028,39.989643",
    "destination": "116.465302,40.004717",
    "steps": [
      {
        "instruction": "从起点出发，沿非机动车道行驶",
        "road": "北四环西路",
        "distance": 2000,
        "duration": 600,
        "orientation": "西",
        "action": "直行",
        "polyline": "116.481028,39.989643;116.470000,39.990000"
      }
    ]
  }
}
```

---

## 🧪 Postman/cURL 测试命令

### 测试驾车路线（默认策略）
```bash
curl -X GET "http://localhost:8080/map/route/driving?origin=116.481028,39.989643&destination=116.465302,40.004717"
```

### 测试驾车路线（躲避拥堵）
```bash
curl -X GET "http://localhost:8080/map/route/driving?origin=116.481028,39.989643&destination=116.465302,40.004717&strategy=12"
```

### 测试步行路线
```bash
curl -X GET "http://localhost:8080/map/route/walking?origin=116.434307,39.90909&destination=116.434446,39.90816"
```

### 测试骑行路线
```bash
curl -X GET "http://localhost:8080/map/route/bicycling?origin=116.481028,39.989643&destination=116.465302,40.004717"
```

---

## 📊 返回字段说明

### RouteDto（路线规划结果）
| 字段 | 类型 | 说明 |
|------|------|------|
| distance | Integer | 路线总距离（米） |
| duration | Integer | 预计耗时（秒） |
| origin | String | 起点坐标 |
| destination | String | 终点坐标 |
| taxiCost | Double | 打车费用（元，仅驾车返回） |
| steps | List<RouteStepDto> | 路线步骤列表 |

### RouteStepDto（路线步骤）
| 字段 | 类型 | 说明 |
|------|------|------|
| instruction | String | 导航指令（如"左转"、"直行"） |
| road | String | 道路名称 |
| distance | Integer | 此路段距离（米） |
| duration | Integer | 此路段预计耗时（秒） |
| orientation | String | 方向（东/南/西/北） |
| action | String | 主要动作（左转/右转/直行） |
| assistantAction | String | 辅助动作（进入主路/进入高速） |
| polyline | String | 路段坐标点串（用于绘制路线） |

---

## ⚠️ 注意事项

1. **经纬度格式**: 必须是 `经度,纬度` 格式，小数点不超过 6 位
2. **坐标系统**: 高德地图使用 GCJ-02 坐标系
3. **API 限制**: 
   - 驾车：无明确距离限制
   - 步行：最大 100km
   - 骑行：最大 500km
4. **QPS 限制**: 免费版有 QPS 限制，生产环境建议添加限流控制
5. **错误处理**: 如果返回错误，检查经纬度格式和 API Key 是否有效

---

## 🚀 快速验证

启动项目后，在浏览器访问：
```
http://localhost:8080/map/route/driving?origin=116.481028,39.989643&destination=116.465302,40.004717
```

如果返回 JSON 数据且 `code: 200`，说明功能正常！
