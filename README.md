## 미션 3. Repository + Service + GET 2종  

### Service

- `findAll(keyword)`
  - `keyword`가 없거나 공백이면 `bookRepository.findAll()`로 전체 목록 반환
  - `keyword`가 있으면 제목 또는 저자에 키워드가 포함된 도서를 대소문자 구분 없이 검색
- `findById(id)`
  - `bookRepository.findById(id)` 결과가 없으면 `NoSuchElementException` 발생
- `BookRepository`는 `@RequiredArgsConstructor`를 이용한 생성자 주입으로 받음

  <br/>  

### API

| Method | URL | 설명 |
|--------|-----|------|
| GET | `/books` | 도서 전체 목록 조회 |
| GET | `/books?keyword={값}` | 제목/저자 키워드 검색 |
| GET | `/books/{id}` | 도서 상세 조회 |
  <br/>  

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
  <br/>  

### Repository CRUD 검증

`@DataJpaTest` 기반 `BookRepositoryTest`로 기본 CRUD 동작을 검증했다. (4건 모두 통과)

| 테스트 | 검증 내용 |
|--------|-----------|
| 저장_후_조회 | `save()` 후 id가 생성되고 `findById()`로 조회됨 |
| 키워드_검색 | 제목 또는 저자에 키워드가 포함된 도서만 대소문자 구분 없이 조회됨 |
| 수정 | 필드 변경 후 flush/clear 뒤 재조회 시 변경 값이 반영됨 |
| 삭제 | `deleteById()` 후 조회 결과가 비어 있음 |
  <br/>  

### 트러블슈팅

| 문제 | 원인 | 해결 |
|------|------|------|
| `키워드_검색` 테스트에서 `Expected size: 2 but was: 3` | `@DataJpaTest`도 `data.sql`을 실행하므로 시드 데이터(`Spring 입문`)가 검색 결과에 섞임 | 시드에 없는 키워드(`HIBERNATE`)로 테스트 데이터 변경 |
| `books.user_id` NOT NULL 제약으로 사용자 없이 저장 불가 | `Book.user`가 `optional = false` | `optional = false` 제거 |
| `@DataJpaTest`가 `@SpringBootConfiguration`을 찾지 못함 | 테스트 클래스가 `java` 루트 바로 아래 `repository` 패키지에 있었음 | `com.example.bookmanager.api.repository` 패키지로 이동 |
