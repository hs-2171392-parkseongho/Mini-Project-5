package com.example.bookmanager.api.service;

import com.example.bookmanager.api.domain.Book;
import com.example.bookmanager.api.domain.Comment;
import com.example.bookmanager.api.domain.User;
import com.example.bookmanager.api.dto.CommentResponse;
import com.example.bookmanager.api.repository.BookRepository;
import com.example.bookmanager.api.repository.CommentRepository;
import com.example.bookmanager.api.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CommentService {

    private final BookRepository bookRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;

    public CommentService(
            BookRepository bookRepository,
            CommentRepository commentRepository,
            UserRepository userRepository
    ) {
        this.bookRepository = bookRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CommentResponse create(Long bookId, String writerEmail, String content) {
        User writer = userRepository.findByEmail(writerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "로그인 정보를 확인할 수 없습니다."));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "해당 도서를 찾을 수 없습니다."));

        Comment comment = new Comment();
        comment.setBook(book);
        comment.setUser(writer);
        comment.setContent(content);

        Comment saved = commentRepository.saveAndFlush(comment);
        return new CommentResponse(
                saved.getId(),
                saved.getContent(),
                new CommentResponse.Writer(writer.getId(), writer.getNickname()),
                saved.getCreatedAt());
    }
}
