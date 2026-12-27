# 개인정보 처리방침 — BoothTally

**시행일:** 2026년 12월 27일  
**개발자:** Northfield Software LTD (Maani Singh)  
**문의:** maanindersinghsidhu@gmail.com  
**주소:** 89 Queens Head Road, Birmingham, UK

## 1. 오프라인 우선 및 계정 강제 없음
BoothTally는 마켓 매출, SKU 재고, 부스비, CSV 내보내기를 100% 오프라인으로 기록할 수 있습니다. 핵심 기능을 사용하는 데 계정 생성이나 로그인이 강제되지 않습니다.

## 2. 기기 내 로컬 저장
마켓 이벤트, SKU 가격, 원가, 재고 수량, 탭 판매 로그는 기기 내 암호화된 Android Room 데이터베이스 및 DataStore 프리퍼런스에 안전하게 로컬 저장됩니다.

## 3. 선택적 클라우드 동기화 및 AI 어드바이저 (Pro)
- **선택적 Google 로그인 및 클라우드 Firestore 동기화**: 설정에서 Google로 명시적으로 로그인한 경우에만 활성화됩니다. 동기화된 부스 레코드는 인증된 사용자 ID를 기반으로 테넌트가 격리된 Cloud Firestore(`/users/{uid}/...`)에 저장됩니다.
- **Gemini 재입고 및 가격 어드바이저**: "마켓 성과 분석하기"를 탭할 때 권한 없는 Android 사진 선택기로 직접 선택한 부스 사진과 익명화된 SKU 성과 지표만 전송됩니다.
- **Google Play Billing**: 구독 및 평생 구매는 Google Play를 통해 안전하게 처리됩니다. BoothTally는 결제 카드 정보를 확인하거나 저장하지 않습니다.

## 4. 권한 및 광고
BoothTally에는 **광고**, **제3자 광고 트래커**, **민감한 런타임 권한 요청**(카메라, 연락처, 위치 액세스 등)이 전혀 없습니다.

## 5. 데이터 삭제 및 문의
앱 스토리지를 지워 로컬 데이터를 삭제하거나, 로그아웃하거나, `maanindersinghsidhu@gmail.com`으로 이메일을 보내 클라우드에 동기화된 레코드의 삭제를 언제든지 요청할 수 있습니다.
