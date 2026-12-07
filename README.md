## 미션 1. ERD 작성 + API 정의서

### ERD 작성
![ERD 그림](image.png)

### API 정의서

#### 기본 정보
- 기본 URL: `http://localhost:8080`
- 데이터 형식: JSON (UTF-8)
- 날짜 형식: ISO 8601 (예: `2026-12-04T10:30:00`)
- CORS: `http://localhost:5173` 허용

#### 인증
- 인증 방식: JWT Bearer Token
- 헤더: `Authorization: Bearer {accessToken}`
- 조회(GET)는 로그인 없이 가능하다.
- 도서 등록·수정·삭제, 댓글, 좋아요/싫어요는 로그인이 필요하다.
- 도서·댓글의 수정·삭제는 작성자 본인만 가능하다.

#### 오류 처리
입력값 검증에 실패하면 `message`에 실패 메시지를 명시하며, 400 Bad Request의 경우 `errors`에 필드별 사유를 함께 전달한다.

```json
{
    "status": 400,
    "message": "입력값이 올바르지 않습니다.",
    "errors": {
        "title": "제목은 비워둘 수 없습니다."
    },
    "timestamp": "2026-12-04T10:30:00"
}
```

| 상태 코드 | 설명 |
| --- | --- |
| 400 Bad Request | 필수 값 누락, 공백 입력 등 검증 실패 |
| 401 Unauthorized | 토큰이 없거나 만료, 로그인 정보 불일치 |
| 403 Forbidden | 작성자가 아닌 사용자의 수정·삭제 |
| 404 Not Found | 도서·댓글을 찾을 수 없음 |
| 409 Conflict | 이미 가입된 이메일 |
| 500 Internal Server Error | 서버 내부 오류 |

#### 엔드포인트 요약

| No | 구분 | 기능 | Method | URL | 설명 | 로그인 추가 시 |
|----|------|------|--------|-----|------|----------------|
| 1 | 필수 | 책 | GET | `/books` | 도서 목록 조회 + 제목/저자 검색 | 불필요 |
| 2 | 필수 | 책 | GET | `/books/{id}` | 도서 상세 조회 | 불필요 |
| 3 | 필수 | 책 | POST | `/books` | 도서 등록 | 필요 |
| 4 | 필수 | 책, AI 표지 | PATCH | `/books/{id}` | 도서 수정 / AI 표지 저장 | 필요 (작성자) |
| 5 | 필수 | 책 | DELETE | `/books/{id}` | 도서 삭제 | 필요 (작성자) |
| 6 | 추가 | 댓글 | GET | `/books/{id}/comments` | 댓글 목록 조회 | 불필요 |
| 7 | 추가 | 댓글 | POST | `/books/{id}/comments` | 댓글 작성 | 필요 |
| 8 | 추가 | 댓글 | PATCH | `/comments/{commentId}` | 댓글 수정 | 필요 (작성자) |
| 9 | 추가 | 댓글 | DELETE | `/comments/{commentId}` | 댓글 삭제 | 필요 (작성자) |
| 10 | 추가 | 좋아요/싫어요 | PUT | `/books/{id}/reaction` | 좋아요 또는 싫어요 지정 | 필요 |
| 11 | 추가 | 좋아요/싫어요 | DELETE | `/books/{id}/reaction` | 내 반응 취소 | 필요 |
| 12 | 추가 | 로그인 | POST | `/auth/signup` | 회원가입 | - |
| 13 | 추가 | 로그인 | POST | `/auth/login` | 로그인 (토큰 발급) | - |
| 14 | 추가 | 로그인 | GET | `/auth/me` | 내 정보 조회 | 필요 |

  
## 미션 2. 프로젝트 초기 구성 + Domain 설계

### 프로젝트 구성

- Spring Boot 프로젝트를 생성하고 Gradle 기반으로 구성
- Domain–Repository–Service–Controller 계층별 기본 구조 작성
- Spring Data JPA를 사용해 엔티티와 DB 테이블 매핑
- Lombok의 `@Getter`, `@Setter`, `@NoArgsConstructor`로 기본 메서드와 생성자 구성

### Domain

| **엔티티** | **테이블** | **주요 데이터** |
| --- | --- | --- |
| `Book` | `books` | 제목, 저자, 내용, 표지 이미지, 등록 회원, 등록·수정 시각 |
| `User` | `users` | 이메일, 비밀번호 해시, 닉네임, 권한, 가입 시각 |
| `Comment` | `comments` | 댓글 내용, 대상 도서, 작성 회원, 등록·수정 시각 |
| `BookReaction` | `book_reactions` | 대상 도서, 반응한 회원, 좋아요·싫어요 유형, 등록 시각 |

### 엔티티별 구성

- `Book`
  - 도서 정보와 표지 이미지 관리
  - `user_id` 외래키로 도서를 등록한 회원 연결
  - 표지 정보는 별도 `BookCover` 엔티티로 분리하지 않고 도서에서 관리
- `User`
  - 로그인 및 작성자 식별에 필요한 회원 정보 관리
  - 이메일에 유니크 제약을 적용해 중복 저장 방지
  - 비밀번호 필드는 해시된 비밀번호를 저장하는 용도로 사용
- `Comment`
  - `book_id`, `user_id` 외래키로 대상 도서와 작성 회원 연결
  - 댓글 내용과 등록·수정 시각 관리
- `BookReaction`
  - `book_id`, `user_id` 외래키로 대상 도서와 반응한 회원 연결
  - 반응 유형은 `LIKE`, `DISLIKE`로 구분하고 `EnumType.STRING`으로 저장
  - `(book_id, user_id)` 조합에 유니크 제약을 적용해 회원당 도서별 반응을 하나로 제한

### 연관관계

| **관계** | **구조** | **외래키** |
| --- | --- | --- |
| 회원 → 도서 | 한 회원이 여러 도서를 등록 | `books.user_id` |
| 회원 → 댓글 | 한 회원이 여러 댓글을 작성 | `comments.user_id` |
| 도서 → 댓글 | 한 도서에 여러 댓글 등록 | `comments.book_id` |
| 회원 → 반응 | 한 회원이 여러 도서에 반응 | `book_reactions.user_id` |
| 도서 → 반응 | 한 도서에 여러 회원이 반응 | `book_reactions.book_id` |

- 도서·댓글·반응 엔티티에서 `@ManyToOne`과 `@JoinColumn`으로 연관관계 설정
- 연관된 엔티티 조회에는 지연 로딩(`FetchType.LAZY`) 적용

### 공통 필드 설정

| **설정** | **적용 내용** |
| --- | --- |
| 기본키 | `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`로 식별자 자동 생성 |
| 등록 시각 | `@CreationTimestamp`로 최초 저장 시 자동 기록 |
| 수정 시각 | `Book`, `Comment`에 `@UpdateTimestamp`를 적용해 수정 시 자동 갱신 |
| 날짜 타입 | `LocalDateTime` 사용 |

### 계층별 기본 구조 및 연동 준비

| **구분** | **파일** | **구성 내용** |
| --- | --- | --- |
| Repository | `BookRepository.java` | 도서 데이터 접근 인터페이스 작성 |
| Service | `BookService.java` | 도서 관리 로직의 기본 메서드 구조 작성 |
| Controller | `BookController.java` | 도서 API 요청·응답을 위한 기본 구조 작성 |
| CORS | `WebConfig.java` | 프론트엔드 요청 허용 설정 |
| 실행 환경 | `application.yml` 또는 `application.yaml` | 애플리케이션 환경 설정

  
## 미션 3. Repository + Service + GET 2종  

### Service

- `findAll(keyword)`
  - `keyword`가 없거나 공백이면 `bookRepository.findAll()`로 전체 목록 반환
  - `keyword`가 있으면 제목 또는 저자에 키워드가 포함된 도서를 대소문자 구분 없이 검색
- `findById(id)`
  - `bookRepository.findById(id)` 결과가 없으면 `NoSuchElementException` 발생
- `BookRepository`는 `@RequiredArgsConstructor`를 이용한 생성자 주입으로 받음

### API

| Method | URL | 설명 |
|--------|-----|------|
| GET | `/books` | 도서 전체 목록 조회 |
| GET | `/books?keyword={값}` | 제목/저자 키워드 검색 |
| GET | `/books/{id}` | 도서 상세 조회 |

### 테스트 데이터 및 H2 콘솔

- `application.yaml`에 `spring.jpa.defer-datasource-initialization: true`를 추가해, 테이블 생성 후 `data.sql`이 실행되도록 설정
- `src/main/resources/data.sql`로 앱 시작 시 사용자 1명, 도서 3권 자동 입력
- H2 콘솔 접속 정보

| 항목 | 값 |
|------|----|
| URL | `http://localhost:8080/h2-console` |
| JDBC URL | `jdbc:h2:mem:backdb` |
| User Name | `sa` |
| Password | `1234` |

### Repository CRUD 검증

`@DataJpaTest` 기반 `BookRepositoryTest`로 기본 CRUD 동작을 검증했다. (4건 모두 통과)

| 테스트 | 검증 내용 |
|--------|-----------|
| 저장_후_조회 | `save()` 후 id가 생성되고 `findById()`로 조회됨 |
| 키워드_검색 | 제목 또는 저자에 키워드가 포함된 도서만 대소문자 구분 없이 조회됨 |
| 수정 | 필드 변경 후 flush/clear 뒤 재조회 시 변경 값이 반영됨 |
| 삭제 | `deleteById()` 후 조회 결과가 비어 있음 |

### 트러블슈팅

| 문제 | 원인 | 해결 |
|------|------|------|
| `키워드_검색` 테스트에서 `Expected size: 2 but was: 3` | `@DataJpaTest`도 `data.sql`을 실행하므로 시드 데이터(`Spring 입문`)가 검색 결과에 섞임 | 시드에 없는 키워드(`HIBERNATE`)로 테스트 데이터 변경 |
| `books.user_id` NOT NULL 제약으로 사용자 없이 저장 불가 | `Book.user`가 `optional = false` | `optional = false` 제거 |
| `@DataJpaTest`가 `@SpringBootConfiguration`을 찾지 못함 | 테스트 클래스가 `java` 루트 바로 아래 `repository` 패키지에 있었음 | `com.example.bookmanager.api.repository` 패키지로 이동 |

  
## 미션 4. 입력 검증 + 등록·부분 수정·삭제 + 프론트엔드 연동

### Domain 및 입력 검증

- `Book` 엔티티의 `title`, `content`에 `@NotBlank`를 적용해 빈 문자열과 공백 입력 방지
- POST 요청은 `BookRequest` DTO와 `@Valid`를 사용해 입력값 검증
- PATCH 요청은 전달된 `title`, `content`에 대해서만 공백 여부를 검사하고, 검증 실패 시 `400 Bad Request` 반환
- 프론트엔드는 제목·저자·내용을 `trim()`으로 검사해 필수 입력값 누락 시 안내 팝업 표시

### Service

- `create(book, email)`
  - 이메일로 로그인한 회원을 조회하고 도서의 작성자로 연결
  - `bookRepository.save()`로 도서를 저장하고 저장 결과 반환
- `update(id, request, email)`
  - 기존 도서를 조회하고 작성자 여부 확인
  - `title`, `author`, `content` 중 `null`이 아닌 필드만 수정
  - 전달되지 않은 필드는 기존 값을 유지하고 수정 결과 반환
- `delete(id, email)`
  - 기존 도서를 조회하고 작성자 여부 확인 후 삭제
- 등록·수정·삭제 메서드에 `@Transactional` 적용
- 도서가 없으면 `BookNotFoundException`, 작성자가 아니면 `403 Forbidden` 발생

### API

기본 주소는 `http://localhost:8080`이며, POST와 PATCH 요청 본문은 JSON으로 전송합니다.

| **Method** | **URL** | **설명** | **성공 응답** |
| --- | --- | --- | --- |
| POST | `/books` | 입력값 검증 후 도서 등록 | `201 Created`, 등록한 도서 |
| PATCH | `/books/{id}` | 전달된 항목만 부분 수정 | `200 OK`, 수정한 도서 |
| DELETE | `/books/{id}` | 도서 삭제 | `204 No Content`, 본문 없음 |

### 도서 등록/수정 화면 동작

`BookForm.jsx`에서 URL의 `id` 유무에 따라 등록과 수정 화면을 구분합니다.

- **등록**
  - 제목·저자·내용을 입력받아 `POST /books` 요청
  - 최초 표지는 `coverImageUrl: ""`로 전송
- **부분 수정**
  - `GET /books/{id}`로 기존 정보를 불러와 입력창에 표시
  - 원본 데이터와 비교해 변경된 필드만 PATCH 요청에 포함
  - 변경 사항이 없으면 요청하지 않고 안내 팝업 표시
- **공통 처리**
  - 저장 중 버튼 비활성화 및 중복 요청 방지
  - 성공 시 완료 팝업을 표시하고, 팝업을 닫으면 도서 목록으로 이동
  - 실패 시 오류 안내 팝업 표시
  - 화면 이동 시 진행 중인 조회 요청을 `AbortController`로 취소

### 도서 삭제 확인 및 처리

`BookDetail.jsx`에서 삭제 확인 팝업을 통해 도서를 삭제합니다.

- 삭제 버튼을 누르면 대상 도서 제목과 함께 확인 팝업 표시
- ‘예’를 선택한 경우에만 `DELETE /books/{id}` 요청
- 삭제 요청 중에는 팝업의 버튼을 비활성화
- 성공하면 팝업을 삭제 완료 화면으로 전환하고, 닫으면 목록으로 이동
- 실패하면 팝업 안에 오류 메시지 표시

### 연동 확인 항목

| **기능** | **Postman 확인 내용** | **React 화면 확인 내용** |
| --- | --- | --- |
| 등록 | 정상 입력 시 `201` 및 도서 반환 | 등록 완료 팝업과 목록 반영 |
| 입력 검증 | 제목·내용 공백 입력 시 `400` | 필수값 누락 시 안내 팝업 및 요청 차단 |
| 부분 수정 | 전달한 필드만 변경되고 나머지는 유지 | 기존 값 표시 및 변경 항목 저장 |
| 삭제 | 정상 삭제 시 `204`, 응답 본문 없음 | 삭제 확인·완료 팝업 및 목록 이동 |
| 작성자 확인 | 다른 회원의 수정·삭제 요청 시 `403` | 실패 안내 표시 |

  
## 미션 5+6. 예외 처리 및 트랜잭션 적용

### 사용자 정의 예외

- `BookNotFoundException`
  - `RuntimeException`을 상속하는 도서 조회 전용 예외 클래스
  - 예외 메시지: `해당 도서를 찾을 수 없습니다.`
- `findById(id)`
  - `bookRepository.findById(id)` 결과가 없으면 `BookNotFoundException` 발생
  - 수정·삭제에서도 기존 도서 조회에 같은 메서드를 사용해 예외 처리 통일

```java
public Book findById(Long id) {
    return bookRepository.findById(id)
            .orElseThrow(BookNotFoundException::new);
}
```

### 트랜잭션

| **대상 메서드** | **설정** | **적용 목적** |
| --- | --- | --- |
| `findAll(keyword)`, `findById(id)` | `@Transactional(readOnly = true)` | 조회 작업을 읽기 전용 트랜잭션으로 처리 |
| `create(...)`, `update(...)`, `delete(...)` | `@Transactional` | 등록·수정·삭제 작업을 하나의 트랜잭션으로 처리 |

- Service 계층에 트랜잭션 경계를 설정
- 데이터 변경 작업 중 처리되지 않은 런타임 예외가 발생하면 해당 트랜잭션을 롤백

### 공통 예외 처리

`GlobalExceptionHandler`에 `@RestControllerAdvice`를 적용해 컨트롤러에서 발생한 예외를 공통 JSON 형식으로 반환합니다.

| **예외** | **응답 상태** | **처리 내용** |
| --- | --- | --- |
| `BookNotFoundException` | `404 Not Found` | 존재하지 않는 도서 안내 |
| `MethodArgumentNotValidException` | `400 Bad Request` | 입력 검증 실패 및 필드별 오류 반환 |
| `ResponseStatusException` | 예외에 지정된 상태 코드 | 상태 코드와 사유를 공통 응답 형식으로 반환 |
| `HttpMessageNotReadableException` | `400 Bad Request` | JSON 파싱·역직렬화 실패 처리 |
| `MethodArgumentTypeMismatchException` | `400 Bad Request` | 요청 파라미터 등의 타입 변환 실패 처리 |

### 오류 응답

공통 응답에는 `status`, `message`, `timestamp`를 포함합니다.

```json
{
  "status": 404,
  "message": "해당 도서를 찾을 수 없습니다.",
  "timestamp": "2026-12-07T10:30:00"
}
```

입력 검증 실패 시 `errors`에 필드별 오류 메시지를 추가합니다. 같은 필드에서 여러 오류가 발생하면 수집된 첫 메시지를 사용합니다.

```json
{
  "status": 400,
  "message": "입력값이 올바르지 않습니다.",
  "timestamp": "2026-12-07T10:30:00",
  "errors": {
    "title": "제목은 비워둘 수 없습니다.",
    "content": "내용은 비워둘 수 없습니다."
  }
}
```

### 댓글 예외 처리 통합

- `CommentController`에 개별 `@ExceptionHandler`를 두지 않고 공통 핸들러에서 처리
- 댓글 요청 DTO에 `@NotBlank`, `@Size(max = 500)` 적용
- `@Valid` 검증 실패 시 공통 핸들러가 `400`과 `errors.content` 반환
- 로그인 정보가 없으면 `ResponseStatusException`을 발생시켜 `401`과 `로그인이 필요합니다.` 메시지 반환

### Postman 및 React 확인 항목

| **상황** | **Postman 확인 내용** | **React 화면 확인 내용** |
| --- | --- | --- |
| 존재하지 않는 도서 조회 | `404` 및 공통 오류 JSON | 도서를 찾을 수 없다는 안내 |
| 제목·내용이 공백인 도서 등록 | `400` 및 필드별 오류 | 필수값 입력 안내 및 요청 차단 |
| 공백 또는 500자 초과 댓글 | 인증된 요청에서 `400`, `errors.content` | 댓글 길이 제한 및 오류 안내 |
| 비로그인 댓글 작성 | `401` | 로그인 안내 및 로그인 화면 이동 |
| 잘못된 JSON 또는 ID 타입 | `400` 및 공통 오류 JSON | 요청 실패 안내 |

프론트엔드가 입력을 먼저 차단하는 경우에는 Postman으로 잘못된 값을 직접 전송해 서버 검증을 확인합니다.
