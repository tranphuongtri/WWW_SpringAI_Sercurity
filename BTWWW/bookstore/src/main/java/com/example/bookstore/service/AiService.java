package com.example.bookstore.service;

import com.example.bookstore.entity.Book;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AiService {

    private final ChatClient.Builder chatClientBuilder;

    // =========================================================
    // Gợi ý sách dựa trên danh sách sách hiện có trong DB
    // =========================================================
    public String suggestBooks(List<Book> books, String userQuery) {
        // Tạo context từ danh sách sách
        String bookList = books.stream()
                .map(b -> String.format("- '%s' của %s, giá %.0f VND",
                        b.getTitle(), b.getAuthor(), b.getPrice()))
                .collect(Collectors.joining("\n"));

        String prompt = String.format("""
                Bạn là trợ lý tư vấn sách thông minh của cửa hàng sách trực tuyến.
                
                Danh sách sách hiện có trong cửa hàng:
                %s
                
                Câu hỏi của khách hàng: %s
                
                Hãy tư vấn ngắn gọn, thân thiện và chỉ gợi ý từ danh sách sách trên.
                Trả lời bằng tiếng Việt.
                """, bookList, userQuery);

        ChatClient client = chatClientBuilder.build();
        return client.prompt()
                .user(prompt)
                .call()
                .content();
    }
}