# SmileCare Chatbot

Bài tập nhóm xây dựng chatbot tư vấn và đặt lịch nha khoa bằng Spring Boot + Spring AI.

## Chức năng

- Tra cứu bác sĩ theo tên/chuyên khoa.
- Tra cứu dịch vụ và bảng giá.
- Tra cứu khung giờ trống theo bác sĩ và ngày.
- Đặt lịch, kiểm tra lịch và hủy lịch; có kiểm tra trùng giờ.
- Ghi nhớ hội thoại theo `conversationId` bằng `MessageWindowChatMemory`.
- REST API multi-turn tại `POST /api/chat`.

## Chạy thử

Yêu cầu Java 17+ và Gradle Wrapper. Đặt API key rồi chạy:

```powershell
$env:OPENAI_API_KEY="your-key"
.\gradlew.bat bootRun
```

Request đầu tiên không cần `conversationId`; response trả về một ID để dùng cho các lượt tiếp theo:

```json
{ "message": "Tôi muốn đặt lịch khám tổng quát vào ngày 2026-09-10" }
```

```json
{ "conversationId": "<id-trả-về>", "message": "Tên tôi là An, cho tôi biết bác sĩ phù hợp và giờ còn trống" }
```

Chatbot sẽ gọi tool để tra cứu dữ liệu. Khi thông tin đặt lịch thiếu, model phải hỏi lại thông tin còn thiếu; không có luồng hội thoại hard-code bằng `if-else`.

## Kịch bản demo multi-turn

1. Hỏi dịch vụ → chatbot gọi `listServices` và trả bảng giá.
2. Nói “Tôi tên An, muốn khám tổng quát ngày 2026-09-10” → chatbot nhớ tên/ngày, hỏi bác sĩ hoặc tra cứu theo yêu cầu.
3. Cung cấp bác sĩ và giờ → chatbot gọi `bookAppointment`, kiểm tra trùng giờ và trả mã lịch hẹn.

Có thể mở file `demo.http` bằng IntelliJ IDEA hoặc VS Code REST Client để chạy lần lượt ba request.

## Kiểm thử

Chạy toàn bộ test nghiệp vụ:

```powershell
.\gradlew.bat test
```

Các test kiểm tra tìm kiếm, dịch vụ, lịch trống, đặt lịch, chống trùng giờ, hủy lịch và dữ liệu thiếu.

## Phân công Git đề xuất

- Thành viên A: `AiConfig`, system prompt và ChatClient.
- Thành viên B: ChatMemory, `ChatController` và conversationId.
- Thành viên C: tool tra cứu bác sĩ, dịch vụ, lịch trống.
- Thành viên D: tool đặt/kiểm tra/hủy lịch và ràng buộc trùng giờ.
- Thành viên E: dữ liệu mẫu, README và test multi-turn.

Khi làm nhóm thật, mỗi người tạo branch riêng theo phần trên, commit rõ ràng, review rồi merge vào `main`.
