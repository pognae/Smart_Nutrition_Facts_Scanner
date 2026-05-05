# 프로젝트 스킬 · 작업 이력

이 파일은 **에이전트/개발자가 반복적으로 참고할 프로젝트 컨벤션**과 **주요 변경 이력**을 남깁니다.

## 기술 스택

- Kotlin 2.x, Jetpack Compose, Material 3  
- 멀티모듈: JVM(`core:model`, `core:analysis`) + Android 라이브러리(`designsystem`, `feature`)  
- DI: **Koin** (`nutritionScannerModule`)  
- 카메라: **CameraX**  
- OCR: **ML Kit Text Recognition (Korean)** — 온디바이스 인식  

## 확장 가이드

- **새 화면/기능**: `:feature:<이름>` 모듈 추가 → `settings.gradle.kts`에 `include` → `:app`에서 의존성 연결.  
- **분석 로직 변경**: `:core:analysis`의 `NutritionAnalysisPipeline` / `HealthScoreCalculator` 교체 또는 서버 호출로 대체.  
- **OCR 교체**: `:feature:scanner`의 `NutritionOcrEngine` 구현체 추가 후 Koin 바인딩 변경.  
- **테마 변경**: `:core:designsystem`의 `SnfColors`, `SmartNutritionTheme`.  

## 변경 이력

| 날짜 | 내용 |
|------|------|
| 2026-05-05 | 초기 멀티모듈 골격 생성(`app`, `core:model`, `core:analysis`, `core:designsystem`, `feature:scanner`). ML Kit 한국어 OCR + 정규식 파서 + 건강 점수. README·디자인 문서·본 파일 추가. Gradle Wrapper 8.9 연동. |
