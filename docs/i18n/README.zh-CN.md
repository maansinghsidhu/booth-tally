# BoothTally — 手作市集收银POS与实时摊位回本追踪器

**离线记录每一笔销售，实时观察摊位费盈亏平衡。**

BoothTally 是一款专为在手机信号不佳的市集展位中工作的手作人、陶艺家、香薰蜡烛制作者、独立首饰设计师和农夫市集摊主量身定制的 Android 应用。

## 核心功能
- **单手触觉九宫格面板**: 高对比度触觉 SKU 点击矩阵，支持即时原子库存扣减与一键撤销。
- **实时摊位费盈亏平衡温度计**: 自定义 Compose `Canvas` 仪表盘，追踪从 `摊位费与差旅已回本` -> `商品成本已回本` -> `净利润区` 的各个里程碑。
- **100% 离线免费版**: 零强制登录、零广告、秒级冷启动、现金/刷卡/Venmo 支付分流、低库存徽标以及 CSV / 纯文本收摊结算导出。
- **Pro 高级版 (Google Play Billing v8)**:
  - **Gemini 2.5 Flash 补货与定价顾问**（分析 SKU 销售流转速度和可选的展位照片，附带离线确定性降级）。
  - **可选的 Google 登录与多助手设备云端同步**。
  - **会计师级赛季盈亏 PDF 与营业税报表**。
- **原生 Android 超能力**: Jetpack Glance 桌面/锁屏小组件与应用快捷方式。

## 构建与验证
GitHub Actions 上的云端 CI 会运行 `./gradlew spotlessCheck detekt lintDebug testDebugUnitTest` 和 KVM Maestro E2E 测试。
