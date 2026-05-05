# 스마트 영양 성분 스캐너 (Smart Nutrition Facts Scanner)

식품 포장 뒷면 **영양 정보 표**를 카메라로 촬영하면, 온디바이스 OCR(ML Kit 한국어 인식)으로 텍스트를 읽고 **열량·당류·나트륨**을 추출한 뒤 **건강 점수(0~100)**를 산출하는 안드로이드 앱입니다.

## 요구 사항

- **JDK 17**
- **Android Studio** 권장 (Koala 이상)
- Android 기기 또는 에뮬레이터(API 26+), 카메라 권한

## 모듈 구조

| 모듈 | 역할 |
|------|------|
| `:app` | 애플리케이션 진입점, 테마 조합, Koin 초기화 |
| `:core:model` | 공유 데이터 모델(JVM) |
| `:core:analysis` | OCR 문자열 파싱 + 건강 점수 계산(JVM, 단위 테스트 포함) |
| `:core:designsystem` | Compose Material3 테마·색·타이포 |
| `:feature:scanner` | 카메라(CameraX), ML Kit OCR, 스캔 UI |

새 앱을 만들 때 `:core:*`·`:feature:*`를 조합하고 `:app`만 교체·확장하면 됩니다.

## 빌드

프로젝트 루트에서:

```bash
./gradlew :app:assembleDebug
```

Windows:

```gradlew.bat :app:assembleDebug
```

## 동작 요약

1. 사용자가 영양표가 보이도록 촬영 후 **표 분석하기** 선택  
2. ML Kit로 텍스트 인식 → `NutritionLabelParser`가 수치 추출  
3. `HealthScoreCalculator`가 임계값 기반으로 점수·등급(양호/보통/주의/개선 권장) 산출  

서버 LLM 없이 동작합니다. 원격 AI로 바꿀 경우 `:core:analysis`의 파이프라인만 교체·확장하면 됩니다.

## 문서

- 작업·역량 정리: [`skills.md`](skills.md)
- UI·토큰 스펙: [`design/DESIGN.md`](design/DESIGN.md)

## 라이선스

프로젝트 소유자 기준으로 설정하세요. (기본 커밋에는 라이선스 파일을 넣지 않았습니다.)
