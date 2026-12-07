package com.example.bookmanager.api.service;

import com.example.bookmanager.api.domain.Book;
import com.example.bookmanager.api.domain.User;
import com.example.bookmanager.api.repository.BookRepository;
import com.example.bookmanager.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    // ===== 미션 3: 조회 =====

    public List<Book> findAll(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return bookRepository.findAll();
        }
        return bookRepository
                .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(keyword, keyword);
    }

    public Book findById(Long id) {
        // 미션 5에서 BookNotFoundException으로 교체 예정
        return bookRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("도서를 찾을 수 없습니다. id=" + id));
    }

    // ===== 미션 4: 등록 / 부분 수정 / 삭제 =====

    public Book create(Book book, String email) {
        User user = userRepository
            .findByEmail(email)
            .orElseThrow(() -> new 
                ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."));
        book.setUser(user);
        return bookRepository.save(book);
    }

    public Book update(Long id, Book request, String email) {
        Book book = findById(id);
        checkOwner(book, email);

        if (request.getTitle() != null) {
            book.setTitle(request.getTitle());
        }
        if (request.getAuthor() != null) {
            book.setAuthor(request.getAuthor());
        }
        if (request.getContent() != null) {
            book.setContent(request.getContent());
        }
        return bookRepository.save(book);
    }

    public void delete(Long id, String email) {
        Book book = findById(id);   // 없는 id면 예외
        checkOwner(book, email);
        bookRepository.delete(book);
    }

    // 현재 로그인한 User가 Book의 작성자인지 체크하는 메서드
    private void checkOwner(Book book, String email) {
        if (book.getUser() == null || !book.getUser().getEmail().equals(email)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "작성자만 수정·삭제할 수 있습니다.");
        }
    }
}