package hu.pte.mik.vaddinlibraryproject.service;

import hu.pte.mik.vaddinlibraryproject.dto.BookDTO;
import hu.pte.mik.vaddinlibraryproject.entity.Author;
import hu.pte.mik.vaddinlibraryproject.entity.Book;
import hu.pte.mik.vaddinlibraryproject.entity.Category;
import hu.pte.mik.vaddinlibraryproject.mapper.BookMapper;
import hu.pte.mik.vaddinlibraryproject.repository.AuthorRepository;
import hu.pte.mik.vaddinlibraryproject.repository.BookRepository;
import hu.pte.mik.vaddinlibraryproject.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;
    private final CategoryRepository categoryRepository;
    private final AuthorRepository authorRepository;

    @Transactional(readOnly = true)
    public List<BookDTO> listAllBooks() {
        List<Book> books = bookRepository.findAll();
        return bookMapper.toDTOList(books);
    }

    @Transactional(readOnly = true)
    public BookDTO loadBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found with id: " + id));
        return bookMapper.toDTO(book);
    }

    @Transactional
    public BookDTO create(BookDTO dto) {
        Book book = new Book();
        book.setTitle(dto.title());
        book.setIsbn(dto.isbn());
        book.setPublishYear(dto.publishYear());
        book.setTotalCopies(dto.totalCopies());

        if (dto.category() != null && dto.category().id() != null) {
            Category category = categoryRepository.findById(dto.category().id())
                    .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + dto.category().id()));
            book.setCategory(category);
        }

        if (dto.authors() != null && !dto.authors().isEmpty()) {
            List<Author> authors = dto.authors().stream()
                    .map(authorDTO -> authorRepository.findById(authorDTO.id())
                            .orElseThrow(() -> new IllegalArgumentException("Author not found with id: " + authorDTO.id())))
                    .collect(Collectors.toList());
            book.setAuthors(authors);
        }

        Book saved = bookRepository.save(book);
        return bookMapper.toDTO(saved);
    }

    @Transactional
    public BookDTO edit(Long id, BookDTO dto) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found with id: " + id));

        book.setTitle(dto.title());
        book.setIsbn(dto.isbn());
        book.setPublishYear(dto.publishYear());
        book.setTotalCopies(dto.totalCopies());

        if (dto.category() != null && dto.category().id() != null) {
            Category category = categoryRepository.findById(dto.category().id())
                    .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + dto.category().id()));
            book.setCategory(category);
        }

        if (book.getAuthors() != null) {
            book.getAuthors().clear();
        }

        if (dto.authors() != null && !dto.authors().isEmpty()) {
            List<Author> authors = dto.authors().stream()
                    .map(authorDTO -> authorRepository.findById(authorDTO.id())
                            .orElseThrow(() -> new IllegalArgumentException("Author not found with id: " + authorDTO.id())))
                    .collect(Collectors.toList());
            book.setAuthors(authors);
        }

        Book saved = bookRepository.save(book);
        return bookMapper.toDTO(saved);
    }

    @Transactional
    public void delete(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found with id: " + id));
        bookRepository.delete(book);
    }

    @Transactional
    public void deleteAuthor(Long bookId, Long authorId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found with id: " + bookId));

        if (book.getAuthors() != null) {
            boolean removed = book.getAuthors().removeIf(author -> author.getId().equals(authorId));
            if (!removed) {
                throw new IllegalArgumentException("Author not found with id: " + authorId);
            }
            bookRepository.save(book);
        } else {
            throw new IllegalArgumentException("Author not found with id: " + authorId);
        }
    }
}
