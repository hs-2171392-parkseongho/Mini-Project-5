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
