package com.example.bookmanager.api.repository;

import com.example.bookmanager.api.domain.Book;
import com.example.bookmanager.api.domain.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest; // Boot 4 패키지. 안 맞으면 IDE 자동 import 사용

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class BookRepositoryTest {

    @Autowired BookRepository bookRepository;
    @Autowired EntityManager em;

    User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setEmail("t@t.com");
        user.setPassword("pw");
        user.setNickname("tester");
        em.persist(user);
    }

    private Book newBook(String title, String author) {
        Book b = new Book();
        b.setUser(user);
        b.setTitle(title);
        b.setAuthor(author);
        b.setContent("내용");
        return b;
    }

    @Test
    void 저장_후_조회() {
        Book saved = bookRepository.save(newBook("Spring", "김"));

        assertThat(saved.getId()).isNotNull();
        assertThat(bookRepository.findById(saved.getId())).isPresent();
    }

    @Test
    void 키워드_검색() {
        bookRepository.save(newBook("Hibernate Guide", "김"));
        bookRepository.save(newBook("React", "hibernate팬"));
        bookRepository.save(newBook("Java", "이"));

        assertThat(bookRepository
                .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase("HIBERNATE", "HIBERNATE"))
                .hasSize(2);
    }

    @Test
    void 수정() {
        Book saved = bookRepository.save(newBook("old", "김"));
        saved.setTitle("new");
        em.flush();
        em.clear();

        assertThat(bookRepository.findById(saved.getId()).get().getTitle()).isEqualTo("new");
    }

    @Test
    void 삭제() {
        Book saved = bookRepository.save(newBook("x", "김"));
        bookRepository.deleteById(saved.getId());

        assertThat(bookRepository.findById(saved.getId())).isEmpty();
    }
}
