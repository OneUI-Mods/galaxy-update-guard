# Galaxy Update Guard

[![GitHub stars](https://img.shields.io/github/stars/OneUI-Mods/galaxy-update-guard?style=flat-square&color=e0a500)](https://github.com/OneUI-Mods/galaxy-update-guard/stargazers)
[![GitHub release downloads](https://img.shields.io/github/downloads/OneUI-Mods/galaxy-update-guard/total?style=flat-square&color=007ec6)](https://github.com/OneUI-Mods/galaxy-update-guard/releases)
[![GitHub release](https://img.shields.io/github/v/release/OneUI-Mods/galaxy-update-guard?style=flat-square&color=2da44e)](https://github.com/OneUI-Mods/galaxy-update-guard/releases/latest)

[日本語](../README.md) · [English](../README.en.md) · [**한국어**](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

Galaxy Update Guard는 루트 권한을 사용하여 Samsung Galaxy의 OS 업데이트 서비스를 일시 중지하고 중지 이전 상태로 복원할 수 있는 앱입니다. Google Play 시스템 업데이트와 앱 업데이트에는 영향을 주지 않습니다.

[OneUI Mods](https://github.com/OneUI-Mods) 앱이며, Samsung 공식 앱이 아닙니다.

## 지원 환경

- 설치하려면 Android 17(API 37) 이상이 필요합니다(`minSdk 37` / `targetSdk 37`).
- 업데이트 서비스를 중지할 수 있는 기기는 Android 17(API 37)을 실행하는 Samsung Galaxy로 제한됩니다. 대상 Samsung OS 업데이트 서비스 2개가 모두 시스템 앱으로 설치되어 있어야 합니다.
- 기기의 기본 사용자 계정에서 사용하세요. 서비스 중지 및 복원에는 **루트 권한**이 필요합니다. Xposed나 Vector는 필요하지 않습니다.

## 설치 및 사용 방법

1. [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) 또는 [Releases](https://github.com/OneUI-Mods/galaxy-update-guard/releases)에서 서명된 릴리스 APK를 설치합니다.
2. **OS 업데이트** 탭에서 **OS 업데이트 차단**을 켜고 루트 관리 앱에서 권한을 허용합니다. 앱은 각 서비스의 현재 상태를 저장한 뒤 업데이트 서비스를 중지합니다.
3. **상태 다시 확인**을 탭하여 두 서비스 모두 **사용 안 함**으로 표시되는지 확인합니다.
4. 차단을 해제하려면 **OS 업데이트 차단**을 끕니다. 저장해 둔 이전 상태로 복원되므로 다른 방법으로 이미 비활성화해 둔 서비스는 그대로 유지됩니다.

## 복원 시 주의 사항 및 제한 사항

> **앱을 삭제하거나 데이터를 지우기 전에 반드시 이전 상태로 복원하세요.** 일시적인 루트 권한이 만료되더라도 차단 상태는 유지되며, 해제하려면 다시 루트 권한이 필요합니다.

- 이전 버전에서 서비스 하나만 중지했던 경우 **이전 상태로 복원**을 탭하여 기록된 서비스를 복원할 수 있습니다.
- “복원이 완료되지 않았습니다”가 표시되면 루트 권한을 허용한 뒤 **OS 업데이트** 탭에서 **이전 상태로 복원**을 탭하여 다시 시도하세요.
- 이미 설치가 시작된 업데이트는 중단할 수 없습니다.
- 별도의 업데이트 서비스를 사용하는 통신사 모델, 관리 기기, USB 또는 리커버리를 통한 업데이트는 지원 대상이 아닙니다.

## 화면 및 설정

앱 전체에 Material 3가 적용되었으며, 기본 화면은 두 개의 탭으로 구성되어 있습니다.

- **OS 업데이트** 탭에서는 각 업데이트 서비스의 상태와 버전을 확인하고 안내에 따라 복원할 수 있습니다. 화면 복귀 시 자동 새로고침이 실행되어도 직전 작업 오류 메시지가 유지됩니다.
- **정보** 탭에서는 앱 내 언어 선택기를 통해 **시스템 설정** 또는 지원되는 10개 언어 중 원하는 언어를 고를 수 있습니다.
  - **Material You(Dynamic Color)**를 켜면 지원 기기에서 배경화면 색상에 맞춰 테마 색상이 변경됩니다. 끄거나 미지원 기기에서는 기본 블루 테마가 사용됩니다.
  - **오픈소스 라이선스**에서 앱 본체와 사용 라이브러리의 라이선스를 전체 화면으로 검색, 열람 및 복사할 수 있습니다.

## 지원 언어

다음 10개 언어를 지원합니다.

- 日本語 / English / 한국어 / 简体中文 / 繁體中文 / Русский / Português (Brasil) / Bahasa Indonesia / Türkçe / Español

**정보** 탭의 **앱 내 언어 선택기(10개 언어 + 시스템 설정)**뿐만 아니라 Android 13 이상 OS의 **설정 → 애플리케이션 → 앱 언어**에서도 표시 언어를 변경할 수 있습니다(`android:localeConfig` 지원).

## 개인정보 보호 및 안전성

- 인터넷에 연결하지 않으며 분석 데이터도 전송하지 않습니다. 상주 서비스나 주기적 폴링도 없습니다.
- 대상 업데이트 서비스의 활성화 여부만 변경하며 OS 본체, 업데이트 파일, 네트워크 설정은 변경하지 않습니다.

## 개발, 버그 제보 및 라이선스

릴리스 APK 용량을 줄이기 위해 R8 코드 축소와 미사용 리소스 제거를 적용하고, 지원 10개 로케일 번역만 포함합니다. Kotlin과 AndroidX로 작성되었으며 네이티브 라이브러리(`.so`)는 포함하지 않습니다.

- 빌드 및 검증 방법은 [개발자 가이드(일본어)](development.md)와 [빌드 환경](build-environment.md)을 참고하세요.
- 버그는 기기 모델명, OS·앱·업데이트 서비스 버전, 재현 절차와 함께 [Issues](https://github.com/OneUI-Mods/galaxy-update-guard/issues)에 제보해 주세요.
- 앱 본체는 [MIT 라이선스](../LICENSE)로 배포되며, 라이브러리 라이선스와 저작권 표시는 앱 내에서 확인할 수 있습니다.

## 개발 후원하기

이 프로젝트가 도움이 되었다면 [GitHub Sponsors](https://github.com/sponsors/ryuya0124)를 통해 개발을 후원해 주세요.

[![개발 후원하기](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
