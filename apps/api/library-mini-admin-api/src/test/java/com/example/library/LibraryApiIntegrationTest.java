package com.example.library;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LibraryApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.update("DELETE FROM loans");
        jdbcTemplate.update("DELETE FROM books");
    }

    @Test
    void shouldCreateBookSuccessfully() throws Exception {
        String payload = """
                {
                  "title": "Clean Code",
                  "author": "Robert C. Martin",
                  "totalQuantity": 2
                }
                """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("00000"))
                .andExpect(jsonPath("$.data.title").value("Clean Code"))
                .andExpect(jsonPath("$.data.availableQuantity").value(2));
    }

    @Test
    void shouldReturnValidationErrorWhenCreateBookInvalid() throws Exception {
        String payload = """
                {
                  "title": "",
                  "author": "",
                  "totalQuantity": 0
                }
                """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("A0002"));
    }

    @Test
    void shouldBorrowBookAndReturnOutOfStockOnSecondBorrow() throws Exception {
        long bookId = createBook("DDD", "Eric Evans", 1);

        String firstLoanPayload = """
                {
                  "bookId": %d,
                  "borrowerName": "Samson"
                }
                """.formatted(bookId);

        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstLoanPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("00000"))
                .andExpect(jsonPath("$.data.loanStatus").value("BORROWED"));

        String secondLoanPayload = """
                {
                  "bookId": %d,
                  "borrowerName": "Another User"
                }
                """.formatted(bookId);

        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(secondLoanPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("A0001"));
    }

    @Test
    void shouldReturnBookSuccessfully() throws Exception {
        long bookId = createBook("Designing Data-Intensive Applications", "Martin Kleppmann", 1);
        long loanId = createLoan(bookId, "Samson");

        mockMvc.perform(patch("/api/loans/{loanId}/return", loanId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("00000"))
                .andExpect(jsonPath("$.data.loanStatus").value("RETURNED"));

        String listBooksResponse = mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("00000"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode root = objectMapper.readTree(listBooksResponse);
        int availableQuantity = root.path("data").path("items").get(0).path("availableQuantity").asInt();
        assertThat(availableQuantity).isEqualTo(1);
    }

    @Test
    void shouldReturnInvalidLoanStateWhenReturnUnknownLoan() throws Exception {
        mockMvc.perform(patch("/api/loans/{loanId}/return", 999L)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("A0003"));
    }

    private long createBook(String title, String author, int totalQuantity) throws Exception {
        String payload = """
                {
                  "title": "%s",
                  "author": "%s",
                  "totalQuantity": %d
                }
                """.formatted(title, author, totalQuantity);

        String response = mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response).path("data").path("bookId").asLong();
    }

    private long createLoan(long bookId, String borrowerName) throws Exception {
        String payload = """
                {
                  "bookId": %d,
                  "borrowerName": "%s"
                }
                """.formatted(bookId, borrowerName);

        String response = mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response).path("data").path("loanId").asLong();
    }
}
