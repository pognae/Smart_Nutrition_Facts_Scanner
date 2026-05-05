# 디자인 시스템 — 스마트 영양 성분 스캐너

구현 위치: `:core:designsystem` (`com.smartnutrition.core.designsystem.theme`).

## 브랜드 컬러

| 토큰 | HEX | 용도 |
|------|-----|------|
| `SnfColors.Seed` | `#0E7C7B` | Primary (청록, 건강·신뢰) |
| `SnfColors.SeedLight` | `#4AAFAE` | Secondary / 강조 보조 |
| `SnfColors.Surface` | `#F6FAF9` | 라이트 배경 |
| `SnfColors.SurfaceVariant` | `#E8F2F1` | 카드·컨테이너 |
| `SnfColors.Outline` | `#6B8584` | 테두리·보조 텍스트 |

## 점수 시각화

| 구간 | 색상 | 의미 |
|------|------|------|
| ≥ 80 | `#2E7D32` (`ScoreHigh`) | 양호 |
| 50 ~ 79 | `#F9A825` (`ScoreMid`) | 보통 / 주의 경계 |
| < 50 | `#C62828` (`ScoreLow`) | 개선 권장 |

## 타이포그래피

- **SansSerif** 계열, Material 3 `Typography` 확장(`SnfTypography`).  
- 큰 수치(건강 점수): `headlineLarge` 스타일 계열 사용.  
- 본문·설명: `bodyLarge`, 보조: `labelLarge`.  

## 레이아웃 원칙

- **스캔 화면**: 전체 화면 카뮬 프리뷰 + 하단 고정 액션 바(반투명 서피스).  
- **결과**: 모달 다이얼로그 + 스크롤 가능한 본문(긴 OCR 요인 목록 대비).  
- **Edge-to-edge**: `MainActivity`에서 `enableEdgeToEdge()` 적용.  

## 에셋

- 런처: `app/src/main/res/drawable/ic_app_launcher.xml` (벡터). 교체 시 동일 리소스 이름 또는 매니페스트 참조 갱신.  

## 다크 모드

`SmartNutritionTheme(darkTheme = …)`에서 `darkColorScheme` 분기. 시스템 설정 연동 기본.
