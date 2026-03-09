package com.example.library.service;

import com.example.library.common.BusinessCodeEnum;
import com.example.library.common.BusinessException;
import com.example.library.common.TimeProvider;
import com.example.library.domain.BookEntity;
import com.example.library.dto.GetBooksItemDTO;
import com.example.library.dto.GetBooksListDataDTO;
import com.example.library.dto.GetBooksRequestDTO;
import com.example.library.dto.PostBooksDataDTO;
import com.example.library.dto.PostBooksRequestDTO;
import com.example.library.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public PostBooksDataDTO createBook(PostBooksRequestDTO postBooksRequestDTO) {
        String title = postBooksRequestDTO.getTitle().trim();
        String author = postBooksRequestDTO.getAuthor().trim();
        if (title.isEmpty() || author.isEmpty()) {
            throw new BusinessException(BusinessCodeEnum.VALIDATION_ERROR);
        }

        String currentTime = TimeProvider.nowIsoUtc();
        BookEntity bookEntity = bookRepository.createBook(title, author,
                postBooksRequestDTO.getTotalQuantity(), currentTime);

        PostBooksDataDTO postBooksDataDTO = new PostBooksDataDTO();
        postBooksDataDTO.setBookId(bookEntity.getId());
        postBooksDataDTO.setTitle(bookEntity.getTitle());
        postBooksDataDTO.setAuthor(bookEntity.getAuthor());
        postBooksDataDTO.setTotalQuantity(bookEntity.getTotalQuantity());
        postBooksDataDTO.setAvailableQuantity(bookEntity.getAvailableQuantity());
        postBooksDataDTO.setStatus(bookEntity.getStatus());
        postBooksDataDTO.setCreatedAt(bookEntity.getCreatedAt());
        return postBooksDataDTO;
    }

    public GetBooksListDataDTO listBooks(GetBooksRequestDTO getBooksRequestDTO) {
        int page = getBooksRequestDTO.getPage() == null ? 1 : getBooksRequestDTO.getPage();
        int pageSize = getBooksRequestDTO.getPageSize() == null ? 20 : getBooksRequestDTO.getPageSize();

        List<BookEntity> bookEntities = bookRepository.listBooks(getBooksRequestDTO.getKeyword(), page, pageSize);
        long totalItems = bookRepository.countBooks(getBooksRequestDTO.getKeyword());
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);

        List<GetBooksItemDTO> items = bookEntities.stream().map(bookEntity -> {
            GetBooksItemDTO getBooksItemDTO = new GetBooksItemDTO();
            getBooksItemDTO.setBookId(bookEntity.getId());
            getBooksItemDTO.setTitle(bookEntity.getTitle());
            getBooksItemDTO.setAuthor(bookEntity.getAuthor());
            getBooksItemDTO.setTotalQuantity(bookEntity.getTotalQuantity());
            getBooksItemDTO.setAvailableQuantity(bookEntity.getAvailableQuantity());
            getBooksItemDTO.setStatus(bookEntity.getStatus());
            getBooksItemDTO.setCreatedAt(bookEntity.getCreatedAt());
            getBooksItemDTO.setUpdatedAt(bookEntity.getUpdatedAt());
            return getBooksItemDTO;
        }).toList();

        GetBooksListDataDTO getBooksListDataDTO = new GetBooksListDataDTO();
        getBooksListDataDTO.setItems(items);
        getBooksListDataDTO.setPage(page);
        getBooksListDataDTO.setPageSize(pageSize);
        getBooksListDataDTO.setTotalItems(totalItems);
        getBooksListDataDTO.setTotalPages(totalPages);
        return getBooksListDataDTO;
    }
}
