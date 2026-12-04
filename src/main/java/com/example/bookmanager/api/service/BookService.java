package com.example.bookmanager.api.service;

import com.example.bookmanager.api.domain.Book;
import com.example.bookmanager.api.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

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

    public Book create(Book book) {
        return bookRepository.save(book);
    }

    public Book update(Long id, Book request) {
        Book book = findById(id);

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

    public void delete(Long id) {
        Book book = findById(id);   // 없는 id면 예외
        bookRepository.delete(book);
    }
}