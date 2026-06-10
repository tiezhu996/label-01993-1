# 在线工具平台 - 项目设计文档

## 1. 系统架构

```mermaid
flowchart TD
    subgraph Client["前端 (Vue2 + Element UI)"]
        A[用户浏览器] --> B[Vue Router]
        B --> C[工具列表页]
        B --> D[文本工具页]
        B --> E[文件转换页]
        B --> F[加解密工具页]
    end

    subgraph Proxy["Nginx 反向代理"]
        G[静态资源 + API 转发]
    end

    subgraph Server["后端 (Spring Boot 2 + JDK 8)"]
        H[Controller 层]
        H --> I[Service 层]
        I --> J[Mapper 层]
        J --> K[(MySQL 数据库)]
        I --> L[工具引擎]
        L --> L1[文本处理引擎]
        L --> L2[文件转换引擎]
        L --> L3[加解密引擎]
    end

    A -->|HTTP| G
    G -->|REST API| H
```

## 2. ER 图

```mermaid
erDiagram
    TOOL_CATEGORY {
        bigint id PK
        varchar name
        varchar icon
        int sort_order
        tinyint status
        datetime created_at
    }

    TOOL {
        bigint id PK
        bigint category_id FK
        varchar name
        varchar code
        varchar description
        varchar icon
        varchar route_path
        int sort_order
        tinyint status
        datetime created_at
    }

    TOOL_USAGE_LOG {
        bigint id PK
        bigint tool_id FK
        varchar tool_code
        varchar input_summary
        tinyint result_status
        varchar ip_address
        datetime created_at
    }

    TOOL_CATEGORY ||--o{ TOOL : contains
    TOOL ||--o{ TOOL_USAGE_LOG : generates
```

## 3. 接口清单

### ToolController - 工具接口
| 方法 | 路径 | 说明 |
|------|------|------|
| GET  | /api/tools | 获取工具列表(含分类) |
| GET  | /api/tools/categories | 获取工具分类列表 |

### TextToolController - 文本工具接口
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/tools/text/case-convert | 英文大小写转换 |
| POST | /api/tools/text/base64 | Base64 编解码 |
| POST | /api/tools/text/url-encode | URL 编解码 |
| POST | /api/tools/text/hash | 文本哈希计算 |

### FileToolController - 文件工具接口
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/tools/file/word-to-pdf | Word 转 PDF |
| GET  | /api/tools/file/download/{fileId} | 下载转换后的文件 |

### CryptoToolController - 加解密工具接口
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/tools/crypto/aes | AES 加解密 |
| POST | /api/tools/crypto/des | DES 加解密 |
| POST | /api/tools/crypto/md5 | MD5 摘要 |

### TestFileController - 测试文件接口
| 方法 | 路径 | 说明 |
|------|------|------|
| GET  | /api/test-file/sample.docx | 下载测试用 Word 文件 |

## 4. UI/UX 规范

### 配色方案 - 莫兰迪奶咖风
| 用途 | 色值 | 说明 |
|------|------|------|
| 主背景色 | #F8F5F2 | 温柔奶咖底色 |
| 卡片面板 | #FFFFFF | 纯白基底 |
| 主功能色 | #B99E8D | 莫兰迪奶咖 |
| 功能色(按钮强调) | #FF7A45 | 低饱和橙 |
| 成功色 | #52C41A | 清新绿 |
| 错误色 | #F5222D | 低饱和红 |
| 警示色 | #9B7B43 | 暖调警告 |
| 文本主色 | #3D3D3D | 柔和黑 |
| 文本次色 | #888888 | 中性灰 |
| 边框分割 | #E6E2DD | 极简分割 |

### 字体规范
- 主字体: -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", sans-serif
- 标题字号: 20px / 18px / 16px
- 正文字号: 14px
- 辅助字号: 12px

### 布局规范
- 左侧导航栏宽度: 200px
- 卡片圆角: 8px
- 间距基准: 8px / 16px / 24px
- 内容区最小留白: 24px
- 阴影: 0 2px 8px rgba(0,0,0,0.06)

### 交互规范
- 按钮 Hover: 明度 +10%~15%
- 按钮 Active: 明度 -20%~25%
- 消息提示: 顶部居中, 成功/普通 2-3s 自动关闭, 错误手动关闭
- 加载状态: 按钮 loading + 禁用
- 弹窗: 使用 Element UI Dialog, 禁止原生 alert/confirm
