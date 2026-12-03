# SHANNTI

카메라 하나로 시작하는 AI 홈트레이닝. 영상 분석으로 운동 자세를 실시간으로 교정하고, 직접 만든 에어마우스로 유산소 게임을 즐기는 안드로이드 앱입니다.

[APK 다운로드 (Releases)](https://github.com/Sumiran-lee/shannti/releases/latest) · Android 8.0 이상 · 가로 화면 전용

> **논문 게재** — 「영상 분석 기반 운동 자세 교정 및 유산소 게임 애플리케이션」, 한국정보통신학회논문지 제28권 제11호, pp.1369–1378, 2024.11.<br>
> 정수민, **이승은**, 이채민, 유지연, 형재희, 강지헌 · [DBpia](https://www.dbpia.co.kr/journal/articleDetail?nodeId=NODE11990079) · [DOI 10.6109/jkiice.2024.28.11.1369](https://doi.org/10.6109/jkiice.2024.28.11.1369)

<p align="center">
  <img src="screenshots/01.png" width="100%">
  <img src="screenshots/02_v2.png" width="100%">
  <img src="screenshots/03_v2.png" width="100%">
  <img src="screenshots/04_v2.png" width="100%">
</p>

## 주요 기능

- **AI 자세 교정** — MediaPipe Pose로 33개 신체 랜드마크를 실시간 추적하고, 관절 각도를 기준 자세와 비교해 스쿼트 · 런지 · 플랭크 · 밸런스 자세를 판정
- **자세 분석 리포트** — 부위별로 올바른 자세인지, 어디를 고쳐야 하는지 문구로 안내
- **얼굴 로그인** — ML Kit로 얼굴을 검출하고 MobileFaceNet(TensorFlow Lite) 임베딩을 비교해 비밀번호 없이 로그인. 얼굴 정보와 로그인 정보는 기기 안에만 암호화해 저장
- **에어마우스 유산소 게임** — 자이로 · 가속도 센서(MPU-6050)로 만든 컨트롤러를 블루투스(HC-06)로 연결해 플레이. 게임 중 스쿼트 · 런지 미션 연계
- **기록 · 랭킹** — 운동 시간과 소모 칼로리를 날짜별로 기록하고 통계 차트로 확인, 게임 점수 랭킹

## 기술 스택

- Java, Android SDK (CameraX, Material Components)
- MediaPipe Pose, ML Kit Face Detection, TensorFlow Lite (MobileFaceNet)
- Firebase Authentication, Realtime Database
- MPAndroidChart
- Arduino, MPU-6050, HC-06 (Bluetooth SPP)

## 실행하기

Firebase 설정 파일은 저장소에 포함되어 있지 않습니다.

1. Firebase 프로젝트에 Android 앱(`com.gnupr.postureteacher`)을 등록하고 `google-services.json`을 `app/`에 넣습니다.
2. Firebase 콘솔에서 이메일/비밀번호 로그인과 Realtime Database를 켭니다.
3. Android Studio에서 열어 실제 기기로 실행합니다. 카메라를 사용하므로 에뮬레이터에서는 동작하지 않습니다.

## 참고

자세 분석 부분은 [Posture-Teacher](https://github.com/jukrap/archived-Posture-Teacher)를 바탕으로 확장했습니다.
