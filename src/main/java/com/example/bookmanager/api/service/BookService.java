package com.example.bookmanager.api.service;

import com.example.bookmanager.api.domain.Book;
import com.example.bookmanager.api.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {
    private final BookRepository bookRepository;

    public List<Book> findAll(String keyword) { throw new UnsupportedOperationException("TODO"); }
    public Book findById(Long id) { throw new UnsupportedOperationException("TODO"); }
    public Book create(Book book) { throw new UnsupportedOperationException("TODO"); }
    public Book update(Long id, Book book) { throw new UnsupportedOperationException("TODO"); }
    public void delete(Long id) { throw new UnsupportedOperationException("TODO"); }
}