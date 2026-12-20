# 수심 (com.susim.fishing) — Play Store (targetSdk 36) Android 프로젝트

기존 `susim_v1.8` APK를 **원본 게임과 동일하게** 유지한 채, Play Store 제출용
`compileSdk 36 / targetSdk 36` Android 프로젝트로 다시 포장한 저장소입니다.
GitHub Actions에서 자동으로 **release `.aab`** 와 **테스트용 debug `.apk`** 를 빌드합니다.

## 원본과 동일한 항목

| 항목 | 값 |
|---|---|
| applicationId / package | `com.susim.fishing` |
| versionCode / versionName | `21` / `1.8` |
| 앱 이름(label) | `水深` |
| 실행 Activity | `com.fishing.sim.MainActivity` (원본과 동일한 클래스명) |
| 화면 방향 | `sensorLandscape` (screenOrientation=6, 센서에 따라 가로 좌우 회전) |
| configChanges | `keyboardHidden\|orientation\|screenLayout\|screenSize\|smallestScreenSize` (0xda0) |
| 테마 | `@android:style/Theme.NoTitleBar.Fullscreen` (0x01030007) |
| 권한 | `INTERNET`, `VIBRATE` |
| hardwareAccelerated | `true` |
| minSdk | `21` (유지) |
| compileSdk / targetSdk | `36` / `36` (Play Store 2026 요구사항) |

### 게임 파일 무결성 (원본 APK에서 바이트 단위 그대로 추출)

| 파일 | 크기 | SHA-256 |
|---|---|---|
| `app/src/main/assets/www/index.html` | 283,020 bytes | `f8ce81806653e04fb5aa1c13847cb751bdefd89c1c3fcc03bcba74a481182d13` |
| `app/src/main/res/mipmap/ic_launcher.png` | 33,856 bytes | `0e9869dcd5750dbe4fee9e55e12fac74aa47065fed0121138e51f2d5be01d694` |

빌드 워크플로가 매 실행마다 위 SHA-256을 검증합니다. 값이 다르면 빌드가 중단됩니다.

### MainActivity 동작 (원본 `classes.dex`에서 복원)

- `WebView` 생성 → `setJavaScriptEnabled(true)`, `setDomStorageEnabled(true)`,
  `setMediaPlaybackRequiresUserGesture(false)`
- `WebView.setBackgroundColor(0xFF0B1519)` (페이지 배경 `#0b1519`와 동일)
- `FLAG_KEEP_SCREEN_ON` (0x80)
- 몰입형 전체화면: 원본은 `setSystemUiVisibility(0x1706)`.
  Android 11(API 30)+ 에서는 같은 상태를 `WindowInsetsController`(시스템 바 숨김,
  스와이프로만 일시 표시) + `setDecorFitsSystemWindows(false)`로 적용합니다
  (Android 15/16의 edge-to-edge 강제 대응, API 21–29는 원본 플래그 그대로).
- JavaScript 브리지: `addJavascriptInterface(this, "AndroidVib")` → `AndroidVib.vib(ms)`
  → `Vibrator.vibrate(ms, AudioAttributes(USAGE_ALARM))`
- `loadUrl("file:///android_asset/www/index.html")`
- `onPause` / `onResume` → `WebView.onPause()` / `onResume()`
- `onWindowFocusChanged(true)` → 전체화면 플래그 재적용

## 빌드 결과물 받기

1. GitHub 저장소 **Actions** 탭 → 최신 초록색 실행 선택
2. 페이지 아래 **Artifacts** 에서 다운로드
   - `susim-release-aab` → `app-release.aab` (Play Console 업로드용)
   - `susim-debug-apk` → `app-debug.apk` (휴대폰에 설치해 테스트용)

Secrets가 설정되지 않은 상태에서는 `.aab`가 **서명되지 않은(unsigned)** 상태로 만들어집니다.
Play Console에 올리려면 아래의 업로드 키 등록을 먼저 하세요.

## Play Console 업로드용 서명 키 등록 (권장, 한 번만)

로컬 PC에서 업로드 키를 만듭니다 (Java 필요):

```bash
keytool -genkeypair -v -keystore upload-keystore.jks -alias upload \
  -keyalg RSA -keysize 2048 -validity 10000
```

만든 `upload-keystore.jks`를 base64로 인코딩:

```bash
# macOS / Linux
base64 -i upload-keystore.jks > upload-keystore.b64
# Windows PowerShell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("upload-keystore.jks")) > upload-keystore.b64
```

GitHub 저장소 → **Settings → Secrets and variables → Actions → New repository secret** 에 4개 등록:

| Secret 이름 | 값 |
|---|---|
| `KEYSTORE_BASE64` | `upload-keystore.b64` 파일 내용 전체 |
| `KEYSTORE_PASSWORD` | 키스토어 비밀번호 |
| `KEY_ALIAS` | `upload` (키 별칭) |
| `KEY_PASSWORD` | 키 비밀번호 |

등록 후 Actions를 다시 실행하면(`Run workflow` 또는 아무 커밋 push) 서명된 `app-release.aab`가 생성됩니다.
이 keystore 파일은 절대 저장소에 커밋하지 마세요 (`.gitignore`에도 포함되어 있음).

## Play Console 업로드 순서

1. Play Console → 새 앱 만들기 (앱 이름: `水深` 또는 `수심`, 기본 언어: 한국어)
2. **앱 서명(Play App Signing)** 사용 설정 — 업로드 키는 위에서 만든 keystore
3. **테스트 → 내부 테스트(Internal testing)** 트랙에서 `app-release.aab` 업로드
4. 스토어 등록정보 작성 (스크린샷, 설명 등)
5. 참고: 현재 아이콘은 `192×192` PNG 입니다. Play Console 스토어 등록정보용
   **512×512 고해상도 아이콘**은 별도로 요구되니, 기존 아이콘을 512×512로 확대/제작하여
   스토어 등록정보에 첨부하세요 (앱 내부 아이콘은 원본 그대로 유지됩니다).

## 로컬 빌드 (선택)

JDK 17 + Android SDK(platform 36, build-tools 36.0.0) 필요:

```bash
gradle bundleRelease assembleDebug
# 결과: app/build/outputs/bundle/release/app-release.aab
#       app/build/outputs/apk/debug/app-debug.apk
```
