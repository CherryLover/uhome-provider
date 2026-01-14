# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

UhomeProvider 是一个**公司内部开发辅助工具**，用于给其他 app 提供测试环境下的便捷配置管理。

作为一个 Android ContentProvider 应用，它管理和提供 AP（Access Point）、User 和 KV（Key-Value）配置数据，让测试人员和开发人员可以通过可视化界面快速切换不同的测试配置（如不同的 WiFi AP、测试账号、功能开关等），其他应用通过 ContentProvider 读取这些配置，无需硬编码或频繁修改代码。

应用使用 Jetpack Compose 构建 UI，通过 ContentProvider 向其他应用暴露配置数据。

**应用标识**:
- Package: `com.utec.utec.pro`
- ContentProvider Authority: `com.utec.utec.debug.provider`

**典型使用场景**:
- 测试人员切换不同的 WiFi 配置测试设备联网功能
- 开发人员切换不同的测试账号验证多用户场景
- 通过 KV 配置动态控制其他 app 的功能开关（如调试模式、Mock 数据等）
- 快速导入/导出配置集，在不同测试环境间共享配置

## 构建和开发命令

### 构建应用
```bash
./gradlew assembleDebug        # 构建 debug 版本
./gradlew assembleRelease      # 构建 release 版本（带签名）
./gradlew build                # 完整构建（包含所有变体）
```

### 运行测试
```bash
./gradlew test                 # 运行单元测试
./gradlew connectedAndroidTest # 运行 instrumentation 测试
```

### 安装和运行
```bash
./gradlew installDebug         # 安装 debug 版本到设备
./gradlew installRelease       # 安装 release 版本到设备
```

### 代码检查
```bash
./gradlew lint                 # 运行 lint 检查
./gradlew lintDebug            # 仅检查 debug 变体
```

### 清理
```bash
./gradlew clean                # 清理构建产物
```

### APK 命名规则
构建的 APK 文件名格式: `up-{variant}-{versionCode}-{versionName}-{branch}-{commitHash}-{datetime}.apk`

例如: `up-release-6-1.5-main-b46851f-2026-01-13_20:22:30.apk`

## 代码架构

### 整体架构模式
应用采用 MVVM 架构:
- **MainActivity**: 单一 Activity，负责导航和文件选择
- **MainViewModel**: 集中管理所有业务逻辑和数据状态
- **Screen 层**: Composable 函数，纯 UI 展示
- **DatabaseManager**: SQLite 数据库操作封装
- **ConfigProvider**: ContentProvider，对外暴露配置数据

### 目录结构
```
com.utec.utec.pro/
├── ui/
│   ├── MainActivity.kt           # 主 Activity，处理导航和文件操作
│   ├── MainViewModel.kt          # 核心 ViewModel，管理所有数据和业务逻辑
│   ├── ApUserConfig.kt          # AP/User 配置数据类
│   ├── composable/              # 可复用 UI 组件
│   │   ├── ApCard.kt
│   │   ├── KvList.kt
│   │   └── UserApList.kt
│   ├── screen/                  # 各功能页面
│   │   ├── MainScreen.kt       # 主页面
│   │   ├── ApScreen.kt         # AP 配置页面
│   │   ├── UserScreen.kt       # User 配置页面
│   │   ├── KvScreen.kt         # 本地 KV 配置页面
│   │   └── KvFetchScreen.kt    # 远程 KV 获取页面
│   └── theme/                   # Compose 主题配置
├── db/
│   ├── DatabaseHelper.kt        # SQLite 数据库创建和版本管理
│   ├── DatabaseManager.kt       # 数据库 CRUD 操作
│   ├── ConfigProvider.kt        # ContentProvider 实现
│   └── bean/                    # 数据实体类
│       ├── ApDo.kt             # AP 配置实体
│       ├── UserDo.kt           # User 配置实体
│       └── KvDo.kt             # KV 配置实体
├── tool/
│   ├── NetRepo.kt              # 网络请求（获取远程 KV 配置）
│   └── FileUtil.kt             # 文件操作（导入/导出配置）
└── arch/
    └── UiState.kt              # 通用 UI 状态包装类
```

### 数据流
1. **MainActivity** 初始化 `MainViewModel` 并在 `onResume()` 时触发 `fetchData()`
2. **MainViewModel** 通过 `DatabaseManager` 查询数据
3. 数据以 `StateFlow<UiState<T>>` 的形式暴露给 UI
4. **Screen** Composable 订阅 StateFlow 并根据状态渲染 UI
5. 用户操作通过 ViewModel 方法更新数据库，然后重新查询更新 UI

### 数据库设计
应用使用 SQLite 管理三张表:
- **TABLE_AP**: AP 配置（id, ssid, pwd, current）
- **TABLE_USER**: 用户配置（id, name, pwd, current）
- **TABLE_KV**: 键值对配置（key, value, type, desc, enable）

`current` 字段标记当前使用的配置（值为 1），同一类型只能有一个 current=1。

### ContentProvider 暴露
`ConfigProvider` 通过 URI 路径暴露数据:
- `content://com.utec.utec.debug.provider/ap` - 查询当前 AP 配置
- `content://com.utec.utec.debug.provider/user` - 查询当前 User 配置
- `content://com.utec.utec.debug.provider/kv?key=xxx` - 查询指定 KV 配置

**重要**: ContentProvider 只返回 `current=1` 或 `enable=1` 的记录。

### 导入导出功能
- **导出**: 生成 JSON 文件（包含 user 和 ap 数组），保存到 Downloads 目录
- **导入**: 通过 `ACTION_OPEN_DOCUMENT` 选择 JSON 文件，解析后清空数据库并导入

### 远程 KV 配置
应用可从远程服务器获取 KV 配置:
- URL: `https://py-service.flyooo.uk/uhome_provider/config`
- 仅显示本地不存在的配置项
- 用户可选择性导入到本地数据库

## 技术栈
- **Kotlin** + **Jetpack Compose** (UI)
- **Navigation Compose** (页面导航)
- **Coroutines + Flow** (异步和状态管理)
- **SQLite** (本地存储)
- **ContentProvider** (数据共享)
- **Gson** (JSON 解析)

## 签名配置
Release 版本使用本地签名文件:
- 签名文件: `app/sign`
- KeyAlias: `key0`
- KeyPassword: `3669Global@`
- StorePassword: `3669Global@`

**注意**: 签名密码明文存储在 `build.gradle.kts` 中，生产环境应使用环境变量或 keystore.properties 文件。

## 开发注意事项

### 修改数据库表结构
修改 `DatabaseHelper.kt` 中的表结构定义，并递增 `DATABASE_VERSION` 常量，然后在 `onUpgrade()` 中处理数据迁移逻辑。

### 添加新的配置类型
1. 在 `db/bean/` 创建新的 DO 类
2. 在 `DatabaseHelper` 添加表创建 SQL
3. 在 `DatabaseManager` 添加 CRUD 方法
4. 在 `MainViewModel` 添加对应的 StateFlow 和业务方法
5. 在 `ConfigProvider` 的 `query()` 方法中添加新的 URI 路径处理

### StateFlow 更新模式
所有数据更新遵循模式: **修改数据库 -> 重新查询 -> 更新 StateFlow**

```kotlin
fun updateData() {
  viewModelScope.launch {
    try {
      db.updateXxx(...)
      fetchAllXxx()  // 重新查询并更新 StateFlow
    } catch (e: Exception) {
      // 保持当前状态不变
    }
  }
}
```

### Current 状态管理
修改 current 状态时，必须先将所有其他记录的 current 设为 0，再将目标记录设为 1，确保唯一性。

### 测试 ContentProvider
使用 adb 命令测试:
```bash
adb shell content query --uri content://com.utec.utec.debug.provider/ap
adb shell content query --uri content://com.utec.utec.debug.provider/user
adb shell content query --uri content://com.utec.utec.debug.provider/kv --where "key='xxx'"
```
