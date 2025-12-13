package hu.pte.mik.vaddinlibraryproject.service;

import hu.pte.mik.vaddinlibraryproject.dto.AuthorDTO;
import hu.pte.mik.vaddinlibraryproject.entity.Author;
import hu.pte.mik.vaddinlibraryproject.mapper.AuthorMapper;
import hu.pte.mik.vaddinlibraryproject.repository.AuthorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final AuthorMapper authorMapper;

    @Transactional(readOnly = true)
    public List<AuthorDTO> listAllAuthors() {
        List<Author> authors = authorRepository.findAll();
        return authorMapper.toDTOList(authors);
    }

    @Transactional(readOnly = true)
    public AuthorDTO loadAuthor(Long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Author not found with id: " + id));
        return authorMapper.toDTO(author);
    }

    @Transactional
    public AuthorDTO create(AuthorDTO dto) {
        Author author = authorMapper.toEntity(dto);
        Author saved = authorRepository.save(author);
        return authorMapper.toDTO(saved);
    }

    @Transactional
    public AuthorDTO edit(Long id, AuthorDTO dto) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Author not found with id: " + id));

        author.setName(dto.name());
        author.setBiography(dto.biography());

        Author saved = authorRepository.save(author);
        return authorMapper.toDTO(saved);
    }

    @Transactional
    public void delete(Long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Author not found with id: " + id));
        authorRepository.delete(author);
    }
}
