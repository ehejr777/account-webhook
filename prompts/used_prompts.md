# AI 프롬프트 사용 내역 (실제 대화 기반)

본 과제(Account Change Webhook 처리 서버)를 구현하는 과정에서  
AI Assistant(ChatGPT)를 활용하여 구현 중 발생한 문제에 대해 질문하고,  
그에 대한 설명 및 해결 방향을 참고하였습니다.

아래는 과제 진행 중 **실제로 AI에게 질문한 내용들을 중심으로 정리한 목록**입니다.

---

## 1. Webhook 처리 서버 과제 요구사항 관련 질문

- “Account Change Webhook 처리 서버 과제에서 요구하는 필수 기능이 정확히 무엇인지 설명해달라”
- “Webhook 이벤트를 바로 처리하지 않고, 왜 반드시 DB에 먼저 저장해야 하는지 설명해달라”
- “이벤트를 RECEIVED → PROCESSING → DONE/FAILED 상태로 나누는 이유가 무엇인지 궁금하다”
- “중복 Webhook 요청이 들어올 수 있는 상황에서 어떤 방식으로 멱등성을 보장해야 하는가”

---

## 2. Webhook API 테스트 및 동작 확인 관련 질문

- “/webhooks/account-changes API를 Postman으로 테스트하려면 어떤 방식으로 요청을 보내야 하나”
- “X-Signature, X-Event-Id 헤더는 어떤 값으로 설정해야 하나”
- “요청을 보냈는데 401 또는 400 에러가 발생하는 이유가 무엇인가”
- “서명 검증에 실패했을 때 왜 바로 요청이 차단되는 구조인지”

---

## 3. X-Signature(HMAC) 생성 및 검증 관련 질문

- “Windows 환경에서 HMAC-SHA256 기반 X-Signature를 어떻게 생성할 수 있는가”
- “JSON payload를 파싱하지 않고, 문자열 그대로 HMAC으로 해싱해야 하는 이유가 무엇인가”
- “공백이나 개행 차이로 서명 검증이 실패하는 이유가 무엇인지”

---

## 4. getReader() already called 에러 관련 질문

- “Webhook Filter에서 request body를 읽은 뒤 Controller에서 @RequestBody로 다시 읽으려고 하면
  getReader() already called 에러가 발생하는 이유가 무엇인가”
- “Servlet Request Body는 왜 한 번만 읽을 수 있는 구조인지”
- “CachedBodyHttpServletRequest를 사용하는 이유와 동작 방식이 무엇인지”

---

## 5. WebhookSignatureFilter 및 Security 설정 관련 질문

- “WebhookSignatureFilter는 어떤 책임을 가져야 하는가”
- “SecurityFilterChain에 커스텀 Filter를 등록하는 올바른 방법은 무엇인가”
- “Filter 생성자 인자 오류 및 Bean 등록 문제가 발생하는 이유는 무엇인가”
- “Filter에서 서명 검증을 한 뒤 Controller로 body를 전달하려면 어떻게 설계해야 하는가”

---

## 6. 이벤트 처리 로직 구현 관련 질문

- “EventProcessService의 역할과 책임을 어떻게 나누는 것이 좋은가”
- “EMAIL_FORWARDING_CHANGED 이벤트는 어떤 방식으로 계정 정보를 수정해야 하는가”
- “ACCOUNT_DELETED와 APPLE_ACCOUNT_DELETED 이벤트 처리 방식에 차이가 필요한가”
- “동일한 eventId로 이벤트가 다시 들어왔을 때 실제로 멱등성이 유지되는 구조인지”

---

## 7. @Async 및 트랜잭션 처리 관련 질문

- “@Async로 실행되는 메서드에서 엔티티 변경이 실제로 DB에 반영되는지”
- “@Transactional이 없는 경우 DB 업데이트가 되지 않는 이유는 무엇인가”
- “비동기 처리와 트랜잭션 경계를 어떻게 가져가는 것이 적절한지”

---

## 8. 테스트 데이터 구성 관련 질문

- “account 테이블의 데이터는 테스트 시 직접 생성해야 하는지”
- “테스트 환경에서 account 및 inbox_event 데이터를 어떻게 초기화하는 것이 좋은지”
- “테스트 실행 시 DB에 데이터가 계속 쌓이는 문제를 어떻게 해결해야 하는지”

---