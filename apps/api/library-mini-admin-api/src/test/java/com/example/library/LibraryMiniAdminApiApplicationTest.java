package com.example.library;

import com.example.library.service.LibraryService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LibraryMiniAdminApiApplicationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private LibraryService libraryService;

    @BeforeEach
    void resetState() {
        libraryService.clearAll();
    }

    @Test
    void shouldCreateListBorrowAndReturnBook() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "title": "Clean Code",
                      "author": "Robert C. Martin",
                      "totalCopies": 3
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("00000"))
            .andExpect(jsonPath("$.data.book.availableCopies").value(3))
            .andReturn();

        JsonNode createResponse = objectMapper.readTree(createResult.getResponse().getContentAsString());
        String bookId = createResponse.path("data").path("book").path("bookId").asText();

        MvcResult borrowResult = mockMvc.perform(post("/api/books/{bookId}/borrow-records", bookId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "borrowerName": "Samson"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("00000"))
            .andExpect(jsonPath("$.data.book.availableCopies").value(2))
            .andExpect(jsonPath("$.data.book.borrowerName").value("Samson"))
            .andReturn();

        JsonNode borrowResponse = objectMapper.readTree(borrowResult.getResponse().getContentAsString());
        String recordId = borrowResponse.path("data").path("borrowRecord").path("recordId").asText();

        mockMvc.perform(get("/api/books"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("00000"))
            .andExpect(jsonPath("$.data.books[0].title").value("Clean Code"))
            .andExpect(jsonPath("$.data.books[0].availableCopies").value(2));

        mockMvc.perform(patch("/api/borrow-records/{recordId}/return", recordId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("00000"))
            .andExpect(jsonPath("$.data.book.availableCopies").value(3))
            .andExpect(jsonPath("$.data.borrowRecord.status").value("RETURNED"));
    }

    @Test
    void shouldReturnBusinessErrorWhenBorrowingWithoutStock() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "title": "Domain-Driven Design",
                      "author": "Eric Evans",
                      "totalCopies": 1
                    }
                    """))
            .andExpect(status().isOk())
            .andReturn();

        JsonNode createResponse = objectMapper.readTree(createResult.getResponse().getContentAsString());
        String bookId = createResponse.path("data").path("book").path("bookId").asText();

        mockMvc.perform(post("/api/books/{bookId}/borrow-records", bookId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "borrowerName": "Samson"
                    }
                    """))
            .andExpect(status().isOk());

        MvcResult errorResult = mockMvc.perform(post("/api/books/{bookId}/borrow-records", bookId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "borrowerName": "Alex"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andReturn();

        JsonNode errorResponse = objectMapper.readTree(errorResult.getResponse().getContentAsString());
        assertThat(errorResponse.path("code").asText()).isEqualTo("A0002");
    }
}
