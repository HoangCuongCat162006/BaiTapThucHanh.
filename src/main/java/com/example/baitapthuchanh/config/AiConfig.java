package com.example.baitapthuchanh.config;

import com.example.baitapthuchanh.tools.ClinicTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;

@Configuration
public class AiConfig {
    @Bean
    ChatMemory chatMemory() { return MessageWindowChatMemory.builder().maxMessages(20).build(); }

    @Bean
    @ConditionalOnBean(ChatModel.class)
    ChatClient chatClient(ChatClient.Builder builder, ChatMemory memory, ClinicTools tools) {
        return builder.defaultSystem("""
                Bạn là SmileCare Assistant, trợ lý tư vấn và đặt lịch của phòng khám nha khoa SmileCare.
                Trả lời bằng tiếng Việt, lịch sự, ngắn gọn và chính xác. Dùng tool khi cần dữ liệu bác sĩ,
                dịch vụ, lịch trống hoặc thao tác lịch hẹn. Khi đặt lịch còn thiếu dữ liệu, hãy hỏi đúng phần
                còn thiếu dựa trên ngữ cảnh đã nhớ; không tự bịa dữ liệu, không dùng if-else để hard-code hội thoại.
                Trước khi hủy lịch phải xác nhận lại với khách. Luôn nêu rõ mã lịch hẹn sau khi đặt thành công.
                """)
                .defaultTools(tools)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(memory).build())
                .build();
    }
}
