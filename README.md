Account Change Webhook 처리 서버
=================================

외부 시스템(Apple / 파트너 등)에서 전달되는 계정 변경 Webhook 이벤트를 수신하여
이벤트를 안전하게 저장(Inbox 패턴)하고,
비동기로 처리한 뒤 처리 결과 및 계정 상태를 조회할 수 있는 서버입니다.

--------------------------------------------------
기술 스택
--------------------------------------------------
- Language: Kotlin (JDK 17)
- Framework: Spring Boot 3.x
- Database: SQLite
- ORM: Spring Data JPA (Hibernate)
- Build Tool: Gradle
- Async 처리: Spring @Async
- 보안: HMAC-SHA256 Webhook Signature 검증

--------------------------------------------------
프로젝트 구조 개요
--------------------------------------------------
- application
    - 비즈니스 로직 및 이벤트 처리 서비스
- controller
    - Webhook 수신 API, 조회 API
- domain
    - Account, InboxEvent 엔티티 및 Enum
- infrastructure
    - JPA Repository
- util
    - Payload 파서, HMAC 검증 로직
- filter
    - Webhook Signature 검증 필터
- converter
    - AttributeConverter
- config
    - Webhook 전용 Security 설정
- resources
  - SQLite3 초기화 코드
  -  schema.sql 파일확인

--------------------------------------------------

--------------------------------------------------
--------------------------------------------------
prompts 패키지에 used_prompts.md 파일에 AI사용 정리
--------------------------------------------------

--------------------------------------------------
프로젝트 실행 방법
--------------------------------------------------
1. 프로젝트 루트에서 아래 명령 실행
   ./gradlew bootRun
2. 서버 기동 확인
    - 기본 포트: 8080

--------------------------------------------------
프로젝트 테스트 실행 방법
--------------------------------------------------
1. 프로젝트 루트에서 HmacVerifierTest 테스트시 아래 명령 실행 (다른 테스트도 --tests 명령어 뒤에 패키지경로만 붙여주시면 됩니다.)
   .\gradlew clean test --tests "com.example.accountwebhook.signature.HmacVerifierTest"


--------------------------------------------------
주요 API 요약 (com.example.accountwebhook.controller 패키지)
--------------------------------------------------

[Webhook 수신]
POST /webhooks/account-changes

Headers:
- X-Signature: HMAC-SHA256 서명값
- X-Event-Id : event-id값

Body 예시:
{
"eventType": "EMAIL_FORWARDING_CHANGED",
"accountKey": "user_123",
"email": "new@email.com"
}

동작:
- Webhook 서명 검증
- InboxEvent 테이블에 이벤트 저장
- 비동기 처리 

--------------------------------------------------

[이벤트 처리 결과 조회]
GET /inbox/events/{eventId}

응답:
- eventId
- eventType
- status (RECEIVED / PROCESSING / DONE / FAILED)
- errorMessage
- createdAt
- updatedAt

--------------------------------------------------

[계정상태 조회]
GET /accounts/{accountKey}

응답:
- accountKey
- status

--------------------------------------------------
특징 요약
--------------------------------------------------
- event_id 기반 중복 처리 방지 (Idempotent)
- 비동기 처리로 Webhook 응답 지연 최소화
- 상태 기반 재처리 및 장애 추적 가능
--------------------------------------------------
