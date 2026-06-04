# 스마트 영양 성분 스캐너 (Smart Nutrition Facts Scanner)

식품 포장 뒷면 **영양 정보 표**를 카메라로 촬영하면, 온디바이스 OCR(ML Kit **Latin + Korean**)으로 텍스트를 읽고 **열량·당류·나트륨**을 추출한 뒤 **건강 점수(0~100)**를 산출하는 안드로이드 앱입니다.

- **UI 언어**: 기기 언어가 한국어(`ko`)이면 한국어, 그 외에는 영어
- **성분표 인식**: 한국어·영어 영양표 패턴 지원 (`Nutrition Facts`, `열량`, `Sodium` 등)
- **서버 없음**: ML Kit OCR + 정규식 파서 + 규칙 기반 건강 점수 (온디바이스)

## 요구 사항

- **JDK 17**
- **Android Studio** 권장 (Koala 이상, Ladybug 2024.2.x 이상 권장)
- **Android SDK** (API 35, Build-Tools 최신)
- Android 기기 또는 에뮬레이터(API 26+), 카메라 권한

## Windows 개발 환경 준비

1. [Android Studio](https://developer.android.com/studio) 설치
2. **Settings → Languages & Frameworks → Android SDK**에서 다음을 설치
    - **Android SDK Platform 35**
    - **Android SDK Build-Tools** (최신)
    - **Android SDK Platform-Tools** (`adb` 포함)
    - (에뮬레이터 사용 시) **Android Emulator**, **Intel/AMD HAXM** 또는 **Windows Hypervisor Platform**
3. **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK**를 **JDK 17**로 설정
4. 저장소를 클론한 뒤 Android Studio에서 프로젝트 루트(`Smart_Nutrition_Facts_Scanner`)를 연다
5. 첫 Gradle Sync가 끝날 때까지 기다린다 (`local.properties`에 SDK 경로가 자동 생성됨)

터미널에서 JDK 버전 확인:

```powershell
java -version
```

## Windows에서 테스트하기

### 1) Android Studio에서 실행 (권장)

1. 상단 **Run Configuration**에서 `:app` 모듈 선택
2. 대상 기기 선택
    - **실제 폰**: USB 디버깅 활성화 후 연결 (아래 [실제 기기 연결](#실제-안드로이드-폰에서-테스트) 참고)
    - **에뮬레이터**: **Device Manager** → **Create Virtual Device** → API 26+ 이미지 생성 후 실행
3. **Run** (▶) 또는 `Shift+F10`

> **카메라·OCR 테스트**: 에뮬레이터는 웹캠/가상 장면으로 카메라를 흉내낼 수 있지만, ML Kit OCR과 CameraX 동작 확인은 **실제 기기**가 가장 정확합니다.

### 2) Gradle로 에뮬레이터/연결된 기기에 설치

기기가 `adb devices`에 보이는 상태에서:

```powershell
cd D:\dev\Smart_Nutrition_Facts_Scanner
.\gradlew.bat :app:installDebug
```

설치 후 기기에서 **스마트 영양 성분 스캐너** 앱을 실행합니다.

### 3) JVM 단위 테스트 (Windows, Android 기기 불필요)

파싱·점수 계산 로직(`:core:analysis`)은 PC에서 바로 실행할 수 있습니다.

```powershell
.\gradlew.bat :core:analysis:test
```

전체 테스트:

```powershell
.\gradlew.bat test
```

### 4) 에뮬레이터만으로 빠르게 확인할 때

1. Android Studio **Device Manager**에서 AVD 생성 (권장: Pixel 계열, API 34~35)
2. AVD **Extended controls** (⋯) → **Camera**에서 **Webcam** 또는 **Virtual scene** 설정
3. 앱 실행 후 카메라 권한 허용 → 영양표가 보이도록 촬영 → **표 분석하기**

## 실제 안드로이드 폰에서 테스트

### 실제 기기 연결

1. 폰에서 **설정 → 휴대전화 정보 → 빌드 번호** 7회 탭 → 개발자 옵션 활성화
2. **설정 → 개발자 옵션 → USB 디버깅** 켜기
3. USB로 PC에 연결하고 **파일 전송(MTP)** 모드 선택
4. PC PowerShell에서 연결 확인:

```powershell
adb devices
```

`device` 상태가 보이면 준비 완료입니다. `unauthorized`이면 폰 화면의 RSA 허용 팝업을 승인하세요.

### Debug APK 만들기 (개인 테스트용, 가장 간단)

서명 없이도 기기에 바로 설치할 수 있는 **디버그 APK**입니다.

```powershell
cd D:\dev\Smart_Nutrition_Facts_Scanner
.\gradlew.bat :app:assembleDebug
```

생성 위치:

```
app\build\outputs\apk\debug\app-debug.apk
```

#### 방법 A — USB로 바로 설치 (`adb`)

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

`-r`은 기존 앱이 있으면 덮어씁니다.

#### 방법 B — APK 파일만 전송해서 설치

1. `app-debug.apk`를 카카오톡·이메일·USB 파일 복사 등으로 폰에 옮깁니다
2. 폰에서 APK 탭 → **출처를 알 수 없는 앱** 설치 허용 (기기/브라우저마다 문구가 다름)
3. 설치 후 실행

> USB 디버깅 없이 배포·테스트할 때는 이 방법이 편합니다.

### Release APK 만들기 (배포·성능 확인용)

```powershell
.\gradlew.bat :app:assembleRelease
```

생성 위치:

```
app\build\outputs\apk\release\app-release-unsigned.apk
```

현재 프로젝트에는 **릴리스 서명 설정이 없습니다**. Play 스토어 배포 전에는 keystore로 서명해야 하며, 서명 전 unsigned APK는 일부 기기에서 설치가 거부될 수 있습니다. **폰에서 바로 테스트할 때는 `assembleDebug` APK를 사용하세요.**

릴리스 서명 예시 (keystore를 직접 만든 뒤 `app/build.gradle.kts`에 `signingConfigs` 추가):

```powershell
keytool -genkey -v -keystore snf-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias snf
```

### 실제 기기에서 확인할 항목

- [ ] 앱 최초 실행 시 **카메라 권한** 허용
- [ ] 식품 포장 **영양 정보 표**를 프레임 안에 맞춰 촬영
- [ ] **표 분석하기** / **Analyze label** 후 열량·당류·나트륨·건강 점수가 표시되는지 확인
- [ ] 성분표가 인식되지 않으면 **성분표를 찾지 못했습니다** / **Nutrition label not found** 메시지가 표시되는지 확인
- [ ] 기기 언어를 한국어·영어로 바꿔 UI·건강 점수 문구가 맞게 전환되는지 확인
- [ ] 조명이 어둡거나 글자가 흐릴 때 OCR 실패 메시지가 적절한지 확인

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

| 목적 | Windows 명령 |
|------|----------------|
| 디버그 APK (폰 테스트용) | `.\gradlew.bat :app:assembleDebug` |
| 연결된 기기에 바로 설치 | `.\gradlew.bat :app:installDebug` |
| 릴리스 APK (unsigned) | `.\gradlew.bat :app:assembleRelease` |
| JVM 단위 테스트 | `.\gradlew.bat :core:analysis:test` |

자세한 Windows 테스트·APK 설치 방법은 위 **[Windows에서 테스트하기](#windows에서-테스트하기)**, **[실제 안드로이드 폰에서 테스트](#실제-안드로이드-폰에서-테스트)** 섹션을 참고하세요.

## 동작 요약

1. 사용자가 영양표가 보이도록 촬영 후 **표 분석하기** / **Analyze label** 선택
2. ML Kit **Latin + Korean** OCR → 이미지 전처리·읽기 순서 정렬 → `NutritionLabelParser`가 수치 추출
3. `HealthScoreCalculator`가 임계값 기반으로 점수·등급 산출 (기기 언어에 맞는 문구)
4. 열량·당류·나트륨을 **하나도** 찾지 못하면 건강 점수 대신 **성분표를 찾지 못했습니다** 안내 표시

서버 LLM 없이 동작합니다. 원격 AI로 바꿀 경우 `:core:analysis`의 파이프라인만 교체·확장하면 됩니다.

## 작업 이력

| 날짜 | 내용 |
|------|------|
| 2026-05-05 | 초기 멀티모듈 골격(`app`, `core:model`, `core:analysis`, `core:designsystem`, `feature:scanner`). ML Kit 한국어 OCR, 정규식 파서, 건강 점수. README·디자인 문서·`skills.md` 추가. |
| 2026-06-02 | **Windows 개발·테스트 가이드** README 추가 (Android Studio 실행, `installDebug`, JVM 단위 테스트, Debug/Release APK 빌드·설치). |
| 2026-06-02 | **설정(햄버거) 드로어** 추가 — 촬영 사진 갤러리 저장 스위치 (`ScannerPreferences`, `GalleryPhotoSaver`, MediaStore). *(이후 제거됨)* |
| 2026-06-02 | **OCR·파서 인식률 개선** — `OcrImagePreprocessor`(해상도·대비), ML Kit bounding box 기준 읽기 순서 재정렬, `OcrTextNormalizer`(전각 숫자·OCR 오타 보정), `NutritionLabelParser` 다중 전략(키워드 인접 줄·2열 표·식염상당량 환산). CameraX `MAXIMIZE_QUALITY` 촬영. 단위 테스트 20+건. |
| 2026-06-02 | **성분표 미인식 UX** — 열량·당류·나트륨을 모두 찾지 못할 때 건강 점수 숫자 대신 「성분표를 찾지 못했습니다」 메시지 표시 (`ScanResult.isNutritionLabelFound`). |
| 2026-06-02 | **설정 UI 제거** — 햄버거 메뉴·갤러리 저장 기능·저장소 권한 삭제. |
| 2026-06-02 | **다국어 UI** — `values/`(영어, 기본), `values-ko/`(한국어). 기기 언어가 `ko`이면 한국어, 아니면 영어. `AppLanguage`, `HealthScoreCopy`로 건강 점수·요인 문구 현지화. |
| 2026-06-02 | **다국어 성분표 인식** — ML Kit **Latin + Korean** 동시 OCR(`OcrReadingOrder.merge`). 파서에 영어 패턴 추가(`Calories`, `Total Sugars`, `Sodium`, `Nutrition Facts`, `salt equivalent` 등). |

### 주요 파일 (최신)

| 영역 | 파일 |
|------|------|
| 스캔 UI | `feature/scanner/.../ScannerScreen.kt` |
| OCR | `feature/scanner/.../ocr/MlKitNutritionOcrEngine.kt`, `OcrImagePreprocessor.kt`, `OcrReadingOrder` |
| 파서 | `core/analysis/.../NutritionLabelParser.kt`, `OcrTextNormalizer.kt` |
| 건강 점수 | `core/analysis/.../HealthScoreCalculator.kt`, `HealthScoreCopy.kt` |
| 문자열 | `feature/scanner/src/main/res/values/strings.xml`, `values-ko/strings.xml` |
| 모델 | `core/model/.../ScanResult.kt`, `AppLanguage.kt` |

## 문서

- 작업·역량 정리: [`skills.md`](skills.md)
- UI·토큰 스펙: [`design/DESIGN.md`](design/DESIGN.md)

## 라이선스

프로젝트 소유자 기준으로 설정하세요. (기본 커밋에는 라이선스 파일을 넣지 않았습니다.)
