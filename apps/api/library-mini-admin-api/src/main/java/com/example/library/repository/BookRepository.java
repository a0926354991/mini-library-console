package com.example.library.repository;

import com.example.library.domain.BookEntity;
import com.example.library.domain.BookStatusEnum;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class BookRepository {

    private static final RowMapper<BookEntity> BOOK_ROW_MAPPER = (resultSet, rowNumber) -> {
        BookEntity bookEntity = new BookEntity();
        bookEntity.setId(resultSet.getLong("id"));
        bookEntity.setTitle(resultSet.getString("title"));
        bookEntity.setAuthor(resultSet.getString("author"));
        bookEntity.setTotalQuantity(resultSet.getInt("total_quantity"));
        bookEntity.setAvailableQuantity(resultSet.getInt("available_quantity"));
        bookEntity.setStatus(BookStatusEnum.valueOf(resultSet.getString("status")));
        bookEntity.setCreatedAt(resultSet.getString("created_at"));
        bookEntity.setUpdatedAt(resultSet.getString("updated_at"));
        return bookEntity;
    };

    private final JdbcTemplate jdbcTemplate;

    public BookRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public BookEntity createBook(String title, String author, int totalQuantity, String currentTime) {
        String insertSql = """
                INSERT INTO books (title, author, total_quantity, available_quantity, status, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement preparedStatement = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS);
            preparedStatement.setString(1, title);
            preparedStatement.setString(2, author);
            preparedStatement.setInt(3, totalQuantity);
            preparedStatement.setInt(4, totalQuantity);
            preparedStatement.setString(5, BookStatusEnum.AVAILABLE.name());
            preparedStatement.setString(6, currentTime);
            preparedStatement.setString(7, currentTime);
            return preparedStatement;
        }, keyHolder);

        Number key = keyHolder.getKey();
        long createdBookId = key == null ? 0L : key.longValue();
        return findById(createdBookId).orElseThrow();
    }

    public List<BookEntity> listBooks(String keyword, int page, int pageSize) {
        String keywordFilter = keyword == null ? "" : keyword.trim();
        boolean hasKeyword = !keywordFilter.isEmpty();
        int offset = (page - 1) * pageSize;
        if (hasKeyword) {
            String sql = """
                    SELECT id, title, author, total_quantity, available_quantity, status, created_at, updated_at
                    FROM books
                    WHERE lower(title) LIKE lower(?)
                    ORDER BY updated_at DESC, id DESC
                    LIMIT ? OFFSET ?
                    """;
            return jdbcTemplate.query(sql, BOOK_ROW_MAPPER, "%" + keywordFilter + "%", pageSize, offset);
        }

        String sql = """
                SELECT id, title, author, total_quantity, available_quantity, status, created_at, updated_at
                FROM books
                ORDER BY updated_at DESC, id DESC
                LIMIT ? OFFSET ?
                """;
        return jdbcTemplate.query(sql, BOOK_ROW_MAPPER, pageSize, offset);
    }

    public long countBooks(String keyword) {
        String keywordFilter = keyword == null ? "" : keyword.trim();
        boolean hasKeyword = !keywordFilter.isEmpty();
        if (hasKeyword) {
            String sql = "SELECT COUNT(1) FROM books WHERE lower(title) LIKE lower(?)";
            Long count = jdbcTemplate.queryForObject(sql, Long.class, "%" + keywordFilter + "%");
            return count == null ? 0L : count;
        }

        Long count = jdbcTemplate.queryForObject("SELECT COUNT(1) FROM books", Long.class);
        return count == null ? 0L : count;
    }

    public Optional<BookEntity> findById(Long bookId) {
        String sql = """
                SELECT id, title, author, total_quantity, available_quantity, status, created_at, updated_at
                FROM books WHERE id = ?
                """;
        List<BookEntity> bookEntities = jdbcTemplate.query(sql, BOOK_ROW_MAPPER, bookId);
        return bookEntities.stream().findFirst();
    }

    public int decrementAvailableQuantity(Long bookId, String currentTime) {
        String sql = """
                UPDATE books
                SET available_quantity = available_quantity - 1,
                    status = CASE WHEN available_quantity - 1 = 0 THEN 'BORROWED_OUT' ELSE 'AVAILABLE' END,
                    updated_at = ?
                WHERE id = ? AND available_quantity > 0
                """;
        return jdbcTemplate.update(sql, currentTime, bookId);
    }

    public int incrementAvailableQuantity(Long bookId, String currentTime) {
        String sql = """
                UPDATE books
                SET available_quantity = available_quantity + 1,
                    status = 'AVAILABLE',
                    updated_at = ?
                WHERE id = ?
                """;
        return jdbcTemplate.update(sql, currentTime, bookId);
    }
}
