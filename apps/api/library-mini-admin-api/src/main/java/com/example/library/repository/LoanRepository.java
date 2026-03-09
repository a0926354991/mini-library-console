package com.example.library.repository;

import com.example.library.domain.LoanEntity;
import com.example.library.domain.LoanStatusEnum;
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
public class LoanRepository {

    private static final RowMapper<LoanEntity> LOAN_ROW_MAPPER = (resultSet, rowNumber) -> {
        LoanEntity loanEntity = new LoanEntity();
        loanEntity.setId(resultSet.getLong("id"));
        loanEntity.setBookId(resultSet.getLong("book_id"));
        loanEntity.setBorrowerName(resultSet.getString("borrower_name"));
        loanEntity.setLoanStatus(LoanStatusEnum.valueOf(resultSet.getString("loan_status")));
        loanEntity.setBorrowedAt(resultSet.getString("borrowed_at"));
        loanEntity.setReturnedAt(resultSet.getString("returned_at"));
        loanEntity.setCreatedAt(resultSet.getString("created_at"));
        loanEntity.setUpdatedAt(resultSet.getString("updated_at"));
        return loanEntity;
    };

    private static final RowMapper<LoanEntity> LOAN_WITH_BOOK_ROW_MAPPER = (resultSet, rowNumber) -> {
        LoanEntity loanEntity = LOAN_ROW_MAPPER.mapRow(resultSet, rowNumber);
        loanEntity.setBookTitle(resultSet.getString("book_title"));
        return loanEntity;
    };

    private final JdbcTemplate jdbcTemplate;

    public LoanRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public LoanEntity createLoan(Long bookId, String borrowerName, String borrowedAt, String currentTime) {
        String insertSql = """
                INSERT INTO loans (book_id, borrower_name, loan_status, borrowed_at, returned_at, created_at, updated_at)
                VALUES (?, ?, 'BORROWED', ?, NULL, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement preparedStatement = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS);
            preparedStatement.setLong(1, bookId);
            preparedStatement.setString(2, borrowerName);
            preparedStatement.setString(3, borrowedAt);
            preparedStatement.setString(4, currentTime);
            preparedStatement.setString(5, currentTime);
            return preparedStatement;
        }, keyHolder);

        Number key = keyHolder.getKey();
        long createdLoanId = key == null ? 0L : key.longValue();
        return findById(createdLoanId).orElseThrow();
    }

    public Optional<LoanEntity> findById(Long loanId) {
        String sql = """
                SELECT id, book_id, borrower_name, loan_status, borrowed_at, returned_at, created_at, updated_at
                FROM loans
                WHERE id = ?
                """;
        List<LoanEntity> loanEntities = jdbcTemplate.query(sql, LOAN_ROW_MAPPER, loanId);
        return loanEntities.stream().findFirst();
    }

    public Optional<LoanEntity> findBorrowedById(Long loanId) {
        String sql = """
                SELECT id, book_id, borrower_name, loan_status, borrowed_at, returned_at, created_at, updated_at
                FROM loans
                WHERE id = ? AND loan_status = 'BORROWED'
                """;
        List<LoanEntity> loanEntities = jdbcTemplate.query(sql, LOAN_ROW_MAPPER, loanId);
        return loanEntities.stream().findFirst();
    }

    public int markReturned(Long loanId, String returnedAt, String currentTime) {
        String sql = """
                UPDATE loans
                SET loan_status = 'RETURNED', returned_at = ?, updated_at = ?
                WHERE id = ? AND loan_status = 'BORROWED'
                """;
        return jdbcTemplate.update(sql, returnedAt, currentTime, loanId);
    }

    public List<LoanEntity> listLoans(LoanStatusEnum loanStatusEnum, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        if (loanStatusEnum != null) {
            String sqlWithStatus = """
                    SELECT l.id, l.book_id, b.title AS book_title, l.borrower_name, l.loan_status, l.borrowed_at,
                           l.returned_at, l.created_at, l.updated_at
                    FROM loans l
                    JOIN books b ON b.id = l.book_id
                    WHERE l.loan_status = ?
                    ORDER BY l.borrowed_at DESC, l.id DESC
                    LIMIT ? OFFSET ?
                    """;
            return jdbcTemplate.query(sqlWithStatus, LOAN_WITH_BOOK_ROW_MAPPER, loanStatusEnum.name(), pageSize, offset);
        }

        String sql = """
                SELECT l.id, l.book_id, b.title AS book_title, l.borrower_name, l.loan_status, l.borrowed_at,
                       l.returned_at, l.created_at, l.updated_at
                FROM loans l
                JOIN books b ON b.id = l.book_id
                ORDER BY l.borrowed_at DESC, l.id DESC
                LIMIT ? OFFSET ?
                """;
        return jdbcTemplate.query(sql, LOAN_WITH_BOOK_ROW_MAPPER, pageSize, offset);
    }

    public long countLoans(LoanStatusEnum loanStatusEnum) {
        if (loanStatusEnum != null) {
            String sql = "SELECT COUNT(1) FROM loans WHERE loan_status = ?";
            Long count = jdbcTemplate.queryForObject(sql, Long.class, loanStatusEnum.name());
            return count == null ? 0L : count;
        }

        Long count = jdbcTemplate.queryForObject("SELECT COUNT(1) FROM loans", Long.class);
        return count == null ? 0L : count;
    }
}
