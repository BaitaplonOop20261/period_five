# Hướng dẫn cho Claude Code

@AGENTS/AGENTS.md

## Mô tả project

Room304 là game phiêu lưu pixel 2D/visual novel bằng Java 21 và libGDX, chạy desktop bằng LWJGL3. Project Gradle nằm trong `game/`, package gốc là `com.room304`. Runtime hiện có menu, story C0–C6, điều tra, thoại, các ending A/B/C, thành tựu, audio và save một slot kèm backup.

## Lệnh build và kiểm tra

Chạy từ thư mục gốc trên Windows:

```powershell
.\game\gradlew.bat -p game build --console=plain --stacktrace
.\game\gradlew.bat -p game :core:regressionTest --console=plain
.\game\gradlew.bat -p game :lwjgl3:desktopRegressionTest --console=plain
.\game\gradlew.bat -p game :lwjgl3:storyDesktopTest --console=plain
.\game\gradlew.bat -p game :lwjgl3:run --console=plain
node game/tools/check-story-source.mjs
```

`build` đã nối core regression vào `check`. Hai task `lwjgl3:*` cần OpenGL. Parity checker cần Node.js. Không có task lint riêng được xác nhận trong build file.

Trạng thái baseline ngày 06/12/2026 (`main` sau PR #13 và #14, commit `d3e55b3`): build, core regression, hai desktop regression và parity checker đều pass. Hiện trạng chi tiết và các phần còn thiếu nằm ở đầu `DEVELOPMENT_PROGRESS.md`. `game/build.gradle` dừng build nếu Gradle không chạy bằng Oracle JDK 21.0.11. Nguồn và giấy phép của các file âm thanh chưa được xác nhận (xem `game/assets/audio/README.md`).

## Quy ước code

- Giữ UTF-8 và dấu tiếng Việt.
- Class dùng `PascalCase`, phương thức/biến dùng `camelCase`, hằng số và enum dùng `UPPER_SNAKE_CASE`.
- Giữ mỗi class một trách nhiệm rõ ràng. Ưu tiên API nhỏ và tái sử dụng abstraction hiện có.
- Logic điều kiện story và ending nằm trong Java. JSON chứa nội dung, ID và metadata theo schema, không chứa code thực thi.
- `Room304Game` sở hữu tài nguyên dùng chung. Screen/view chỉ dispose tài nguyên do mình tạo và không dispose asset mượn.
- Không tạo texture, font hoặc listener trong mỗi frame. Không tiến story, cấp manh mối hoặc đổi ending trong `render`.
- Tọa độ player, hitbox chân, collision, spawn và placement phải lấy từ hệ thống/config hiện tại. Không áp lại tọa độ cũ chỉ vì tài liệu lịch sử có nhắc.

## Quy tắc làm việc

- Trước khi bắt đầu, nếu câu hỏi quá mơ hồ hoặc yêu cầu chưa rõ (phạm vi, file cần sửa, kết quả mong muốn), hỏi lại đúng điểm chưa rõ rồi mới làm. Không tự đoán rồi triển khai.
- Khi nhận nhiệm vụ, nếu mức suy nghĩ có vẻ không phù hợp với độ khó, nói ngắn một dòng đề xuất mức phù hợp trước khi làm. Ví dụ: sửa logic story/ending, lifecycle/dispose hoặc lỗi chưa rõ nguyên nhân nên dùng High; việc lặt vặt như chạy test, sửa chính tả, commit không cần Xhigh/Max.
- Với nhiệm vụ dài nhiều bước, ghi tiến độ vào `.claude/progress.md` sau mỗi bước hoàn tất: mục tiêu, đã xong, đang làm, bước tiếp theo, lệnh kiểm tra và kết quả gần nhất. Khi người dùng yêu cầu "tiếp tục" hoặc phiên mới bắt đầu giữa chừng, đọc file này và `git status` trước khi làm tiếp. Khi nhiệm vụ xong, ghi kết quả cuối và đánh dấu hoàn tất. File này là ghi chú làm việc cục bộ, không stage hoặc commit.
- Khi một tính năng, lỗi hoặc trạng thái kiểm thử thực sự thay đổi, cập nhật phần "Hiện trạng" ở đầu `DEVELOPMENT_PROGRESS.md` (sửa mục "Còn thiếu" nếu cần) kèm ngày, lệnh kiểm tra và kết quả. Không ghi từng bước nhỏ như `.claude/progress.md`, không đánh dấu hoàn tất khi chưa kiểm chứng. Mục ngày tháng cũ bên dưới là lịch sử, không sửa lại.

- Đọc `README.md`, `CODEX.md`, `AGENTS/AGENTS.md` và tài liệu liên quan trước khi sửa.
- Chạy `git status` trước khi bắt đầu và bảo toàn mọi thay đổi staged/unstaged của người khác.
- Không commit, push, merge hoặc reset nếu chưa được giao. Trước commit, đọc `git diff` và `git diff --cached`, chạy kiểm tra phù hợp, rồi xác nhận chỉ stage file thuộc công việc.
- Khi sửa story/content, chạy `node game/tools/check-story-source.mjs`.
- Khi sửa logic, chạy `:core:regressionTest`. Khi sửa input/render/lifecycle/UI, chạy desktop regression phù hợp và ghi rõ nếu môi trường OpenGL không chạy được.
- Không báo một tính năng đã hoàn tất chỉ vì tài liệu cũ ghi pass. Kiểm tra lệnh thực tế trên checkout hiện tại.
- Khi thêm asset ngoài, ghi nguồn, giấy phép và credit. Không sửa `game/assets/assets.txt` bằng tay vì Gradle tự sinh.
- Giữ save ngoài asset list/JAR và không đưa secret vào repo hoặc tài liệu.

## Không được làm

- Không dùng `reset --hard`, `git clean` hoặc xóa thay đổi chưa xác định để làm cây sạch.
- Không ghi đè hai map đang modified, file ending đang staged/modified hoặc file regression staged nếu chưa xác nhận quyền sở hữu thay đổi.
- Không đưa API key, token, mật khẩu, giá trị secret hoặc đường dẫn máy riêng vào code, commit hay tài liệu.
- Không mở rộng phạm vi sang chiến đấu, AI đi theo, mạng, Box2D hoặc scripting framework riêng nếu chưa có yêu cầu mới. Ngoại lệ đã được duyệt: nhóm bám vệt chân Linh trong đoạn dẫn nhóm C3-01 → C3-02 và trong đoạn thoát khỏi trường C-04 của kết thúc C (`world/FollowerTrail`); không mở rộng cơ chế này sang đoạn khác.
- Không coi `DemoGameScreen` là màn chơi launcher. Đây là source regression cho demo lịch sử.
- Không dùng fallback để che lỗi asset bắt buộc. Lỗi validate phải nêu rõ file/ID để sửa được.

