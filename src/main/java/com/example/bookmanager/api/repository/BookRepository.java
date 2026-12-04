package com.example.bookmanager.api.repository;

import com.example.bookmanager.api.domain.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByTitleContainingIgnoreCase(String keyword);

    List<Book> findByAuthorContainingIgnoreCase(String keyword);

    List<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(
            String titleKeyword, String authorKeyword);
}
