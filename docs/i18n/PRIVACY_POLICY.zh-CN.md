# 隐私政策 — BoothTally

**生效日期:** 2026年12月27日  
**开发者:** Northfield Software LTD (Maani Singh)  
**联系邮箱:** maanindersinghsidhu@gmail.com  
**注册地址:** 89 Queens Head Road, Birmingham, UK

## 1. 离线优先与无强制账号
BoothTally 支持 100% 离线记录市集销售、SKU 库存、摊位费及导出 CSV。您无需注册账号或登录即可使用应用的核心功能。

## 2. 数据存储在您的本地设备
市集事件、SKU 价格、成本、库存量和点数销售日志均存储在您设备上经过加密的 Android Room 数据库及 DataStore 首选项中。

## 3. 可选的云端同步与 AI 顾问 (Pro)
- **可选的 Google 登录与云端 Firestore 同步**: 仅当您在设置中明确选择使用 Google 登录时才会激活。同步后的摊位记录将存储在基于您的认证用户 ID 进行租户隔离的 Cloud Firestore（`/users/{uid}/...`）中。
- **Gemini 补货与定价顾问**: 仅当您点击“分析市集业绩”时，才会发送经过去标识化的 SKU 绩效指标以及您通过零权限 Android 照片选择器主动选择的摊位照片。
- **Google Play Billing**: 订阅和买断购买由 Google Play 安全处理。BoothTally 无法查看或存储您的支付卡号信息。

## 4. 权限与广告
BoothTally 包含**零广告**、**零第三方广告追踪器**，且请求**零敏感运行时权限**（无需相机、通讯录或定位权限）。

## 5. 删除与联系方式
您可以通过清除应用本地存储、退出登录或发送邮件至 `maanindersinghsidhu@gmail.com` 随时请求删除云端同步的记录。
