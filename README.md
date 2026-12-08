# Room304

**Room304** là game phiêu lưu pixel 2D kết hợp visual novel, mang màu kinh dị tâm linh học đường. Game viết bằng **Java 21** và **libGDX**, chạy desktop qua LWJGL3 (mục tiêu chính là Windows).

Người chơi vào vai Linh, ở lại trường sau giờ học và bị cuốn vào bí ẩn quanh phòng 304. Linh đi lại giữa các khu vực trong trường, nói chuyện với mọi người, xem tài liệu, thu thập manh mối và đưa ra lựa chọn dẫn tới một trong ba kết thúc.

> Tiến độ chi tiết, kết quả kiểm thử gần nhất và danh sách việc còn thiếu nằm ở đầu [DEVELOPMENT_PROGRESS.md](DEVELOPMENT_PROGRESS.md).

## Mục lục

- [Tính năng](#tinh-nang)
- [Điều khiển](#dieu-khien)
- [Môi trường phát triển chung](#moi-truong-phat-trien-chung)
- [Chạy game và kiểm tra](#chay-game-va-kiem-tra)
- [Đóng gói bản nộp](#dong-goi-ban-nop)
- [Cấu trúc project](#cau-truc-project)
- [Lưu game](#luu-game)
- [Đóng góp](#dong-gop)
- [Tài nguyên và giấy phép](#tai-nguyen-va-giay-phep)

<a id="tinh-nang"></a>
## Tính năng

- **Cốt truyện C0 → C6** với ba kết thúc **A**, **B** và **C**. Lựa chọn dẫn tới kết thúc C ("Điểm danh ngược") chỉ mở trong lượt chơi sau khi đã hoàn thành cả A và B. Lịch sử kết thúc được lưu riêng, không mất khi chơi mới hoặc xóa bản lưu.
- **Khu vực khám phá:** phòng 304, hành lang tầng ba, sảnh tầng trệt, phòng bảo vệ và lớp học. Hành lang và sảnh có camera cuộn ngang.
- **Điều tra:** tương tác với đồ vật và nhân vật, ảnh cận cảnh đổi theo trạng thái, ghi chú (phím N) để đọc lại manh mối và tài liệu.
- **Minigame:** nghiêng sổ soi nét mực, dập lửa với thanh oxi, phá khóa lấy pin, lắp pin, sửa băng cassette, ghép băng cháy, mở cổng bằng chùm chìa.
- **Thành tựu:** sơ đồ mở dần theo các kết thúc đã đạt, xem từ màn hình chính hoặc menu tạm dừng.
- **Lưu game:** một slot thủ công kèm một bản backup (xem [Lưu game](#luu-game)).
- **Âm thanh và phụ đề:** nhạc lobby, âm nền theo phòng, hiệu ứng theo dòng truyện. Thông tin âm thanh quan trọng đều có phụ đề.

<a id="dieu-khien"></a>
## Điều khiển

| Thao tác | Phím |
| --- | --- |
| Di chuyển | WASD hoặc phím mũi tên |
| Chạy nhanh | Giữ Shift khi di chuyển |
| Tương tác với vật/NPC gần nhất | E hoặc Enter |
| Hiện hết chữ / tiếp tục thoại | Enter hoặc nút Tiếp tục |
| Chọn phương án, menu | ↑/↓ và Enter, hoặc nhấp chuột |
| Mở/đóng ghi chú | N |
| Tạm dừng / quay lại một cấp | Esc |

Một số minigame có phím riêng, luôn được ghi trên màn hình:

| Minigame | Phím |
| --- | --- |
| Nghiêng sổ | Giữ ←/→ hoặc A/D để nghiêng, Enter để chụp trang khi nét mực đã rõ |
| Dập lửa | E rút chốt, WASD/mũi tên đưa vòi, giữ Space để xịt vào gốc lửa |
| Phá khóa | A/D chọn chốt, giữ W/↑/Space để nâng, thả khi chốt nằm trong vạch |

Khi thoại, ghi chú, chuyển phòng hoặc menu tạm dừng đang mở, Linh không di chuyển và không tương tác được với cảnh phía sau. Với thoại không mang tiến độ (thoại nhắc lại, tài liệu, ghi chú), Esc đóng thoại và trả về khám phá.

<a id="moi-truong-phat-trien-chung"></a>
## Môi trường phát triển chung

Cả nhóm dùng chung các phiên bản sau (theo [hướng dẫn nhóm](AGENTS/AGENTS.md)):

| Thành phần | Phiên bản |
| --- | --- |
| JDK | **Oracle JDK 21.0.11** (language level 21, không preview) |
| Gradle | **Gradle Wrapper 9.8.0** (dùng wrapper của project) |
| libGDX / FreeType | **1.14.2** |
| LWJGL | **3.4.3** |
| Node.js | Bản bất kỳ chạy được `.mjs`, chỉ cần cho công cụ kiểm tra kịch bản |

- `game/build.gradle` dừng build nếu Gradle không chạy bằng đúng Oracle JDK 21.0.11. Nếu máy dùng sai JDK, sửa môi trường, đừng nới kiểm tra.
- Đặt `JAVA_HOME`, Project SDK và Gradle JVM về cùng JDK đó.
- Project Gradle nằm trong **`game/`**. Mở thư mục này trong IntelliJ. Package gốc là `com.room304`.
- Khi chạy từ IDE, working directory phải là **`game/assets/`**. Task `lwjgl3:run` đã đặt sẵn.

<a id="chay-game-va-kiem-tra"></a>
## Chạy game và kiểm tra

Chạy các lệnh trong PowerShell tại thư mục gốc repository. Trên Linux/macOS thay `.\game\gradlew.bat` bằng `./game/gradlew`.

```powershell
# Chạy game
.\game\gradlew.bat -p game :lwjgl3:run

# Build đầy đủ: compile, core regression, đóng gói desktop
.\game\gradlew.bat -p game build --console=plain --stacktrace

# Kiểm tra logic truyện, không cần OpenGL (đã nằm trong build)
.\game\gradlew.bat -p game :core:regressionTest --console=plain

# Kiểm tra desktop, cần OpenGL, chạy cửa sổ ẩn
.\game\gradlew.bat -p game :lwjgl3:desktopRegressionTest --console=plain
.\game\gradlew.bat -p game :lwjgl3:storyDesktopTest --console=plain

# Đối chiếu kịch bản với nội dung trong game
node game/tools/check-story-source.mjs
```

| Lệnh | Kiểm tra gì |
| --- | --- |
| `:core:regressionTest` | Điều kiện truyện, thoại/lựa chọn, input, routing, lưu/tải, kèm 200 lượt chơi ngẫu nhiên có seed cố định (lỗi báo kèm seed và chuỗi thao tác). |
| `:lwjgl3:desktopRegressionTest` | Bản demo lịch sử: movement/collision, tương tác gần nhất, thoại, pause, tủ đồ, vòng đời screen. |
| `:lwjgl3:storyDesktopTest` | Đi trọn A/B/C bằng input, UI và render thật, gồm minigame, ghi chú, lưu/tải, chơi lại và đổi kích thước cửa sổ. |
| `check-story-source.mjs` | Thoại, ID và nhịp trong `content.json` khớp với kịch bản trong `AGENTS/`. |

Ghi chú:

- Task `test` chuẩn chưa có suite JUnit. Kết quả `NO-SOURCE` không có nghĩa là test đã chạy.
- Chỉ coi một kiểm tra là đạt khi lệnh trả mã 0. Build và test tự động không thay thế việc chơi thử và duyệt art/âm thanh.
- Khi wrapper và dependency đã được cache, có thể thêm `--offline`. Muốn dùng cache riêng, thêm `-g .gradle-user-home` (Git bỏ qua thư mục này).

<a id="dong-goi-ban-nop"></a>
## Đóng gói bản nộp

Chạy sau khi `build` trả mã 0.

| Dạng | Lệnh | File tạo ra | Máy chạy cần |
| --- | --- | --- | --- |
| Gói Windows kèm Java (khuyên dùng) | `.\game\gradlew.bat -p game :lwjgl3:packageWinX64` | `game/lwjgl3/build/construo/dist/Room304-winX64.zip` (~90 MB) | Windows 64-bit, không cần cài Java |
| JAR chạy mọi hệ điều hành | `.\game\gradlew.bat -p game :lwjgl3:jar` | `game/lwjgl3/build/libs/Room304-1.0.0.jar` (~68 MB) | Java 21 trở lên |

- **Gói Windows:** giải nén rồi chạy `Room304.exe`, giữ nguyên `app/` và `runtime/` cạnh file exe. Lần đóng gói đầu cần mạng để tải JDK Temurin 21 cho runtime.
- **JAR:** chạy `java -jar Room304-1.0.0.jar` từ thư mục bất kỳ, asset đã nằm trong JAR.
- Đã thử ngày 05/12/2026 trên Windows 11: cả hai dạng mở tới màn hình chính. Chưa thử trên máy Windows thứ hai.

<a id="cau-truc-project"></a>
## Cấu trúc project

```text
.
├── README.md, DEVELOPMENT_PROGRESS.md   # Giới thiệu và tiến độ
├── AGENTS/                              # Hướng dẫn nhóm, SDD, kịch bản và flow truyện
├── ASSET_SPEC/                          # Đặc tả và ghi chú tích hợp asset
├── ASSET_INTEGRATION_GUIDE.md           # Cách thêm asset vào game
└── game/                                # Project Gradle
    ├── core/src/main/java/com/room304/  # Code game
    ├── core/src/regression/java/        # Core regression
    ├── lwjgl3/                          # Launcher desktop, đóng gói, desktop regression
    ├── assets/                          # Ảnh, âm thanh, font, cấu hình, nội dung truyện
    └── tools/                           # Script kiểm tra kịch bản và tạo asset
```

Các thành phần chính trong `com.room304`:

| Thành phần | Trách nhiệm |
| --- | --- |
| `Room304Game`, `screen/MenuScreen`, `screen/GameScreen` | Tài nguyên dùng chung, chuyển screen, input/update/render, pause |
| `story/StorySession`, `StoryDirector`, `GameState` | Chọn bước truyện, tiến độ, manh mối, điều kiện kết thúc |
| `story/StoryContent`, `SaveStore`, `ProgressSnapshot` | Nạp nội dung truyện, lưu/tải, xác thực tiến độ |
| `dialogue/`, `screen/StoryInput` | Thoại, lựa chọn, hiệu ứng chữ, phím theo ngữ cảnh |
| `world/` | Scene, spawn/collision, `Player`, NPC theo mốc truyện, tương tác gần nhất |
| `assets/GameAssets`, `audio/StoryAudio` | AssetManager dùng chung, animation, âm thanh theo dòng truyện |

Logic điều kiện và tác động nằm trong Java. JSON chỉ chứa nội dung, ID và metadata:

| File (trong `game/assets/`) | Nội dung |
| --- | --- |
| `story/content.json` | Thoại, tài liệu và lựa chọn của C0 → C6 và các kết thúc |
| `config/story-world.json` | Scene, collision, spawn, vị trí NPC, cấu hình nhân vật |
| `config/story-visuals.json`, `config/story-audio.json` | Cue hình ảnh và âm thanh theo dòng truyện |
| `config/asset-manifest.json` | ID, đường dẫn, loại asset, bắt buộc hay tùy chọn |
| `story/ui-layout.json` | Bố cục giao diện luồng chính |

`game/assets/assets.txt` do task `generateAssetList` sinh lại khi build, đừng sửa bằng tay. `DemoGameScreen` trong `game/lwjgl3/src/regression/java/` là bản demo lịch sử dùng cho regression, không phải màn chơi launcher mở.

<a id="luu-game"></a>
## Lưu game

- Lưu thủ công một slot tại `%LOCALAPPDATA%\Room304\saves\room304.json` trên Windows (nơi khác: `~/.room304/saves/room304.json`), kèm backup `room304.backup.json`. Vị trí không phụ thuộc thư mục chạy game.
- Chỉ lưu được khi đang khám phá. Không có autosave và không lưu giữa thoại, ghi chú hay cảnh truyện.
- Mỗi lần lưu, bản chính hợp lệ trước đó trở thành backup. Bản chính lỗi không ghi đè backup tốt, và game không tự dùng backup khi bản chính lỗi.
- **Chơi tiếp** tải bản chính. Mục **Khôi phục backup** trong Cài đặt mở lượt chơi từ backup. Mục **Bản lưu** xem và xóa riêng từng bản, luôn hỏi xác nhận.
- Muốn thử như máy mới, xóa thư mục `saves`. Thao tác này xóa cả lịch sử kết thúc dùng để mở khóa C.

<a id="dong-gop"></a>
## Đóng góp

Đọc [AGENTS/AGENTS.md](AGENTS/AGENTS.md) và [CODEX.md](CODEX.md) trước khi sửa. Thiết kế nằm ở [AGENTS/SDD.md](AGENTS/SDD.md), kịch bản ở [AGENTS/kich-ban-va-flow-can-phong-304.md](AGENTS/kich-ban-va-flow-can-phong-304.md).

- Một nhánh cho một việc, mở PR vào nhánh chính. Không push thẳng lên nhánh chính và không force push.
- Giữ UTF-8 và dấu tiếng Việt. Class dùng `PascalCase`, phương thức/biến dùng `camelCase`, hằng số và enum dùng `UPPER_SNAKE_CASE`.
- `Room304Game` sở hữu tài nguyên dùng chung. Screen/view chỉ giải phóng tài nguyên do mình tạo. Không tạo texture, font hay listener trong mỗi frame, và không tiến truyện hay cấp manh mối trong `render`.
- Sửa logic: chạy `:core:regressionTest`. Sửa input/render/vòng đời/UI: chạy desktop regression phù hợp. Sửa truyện: chạy `check-story-source.mjs`.
- Khi tính năng hoặc trạng thái kiểm thử thay đổi, cập nhật phần "Hiện trạng" ở đầu [DEVELOPMENT_PROGRESS.md](DEVELOPMENT_PROGRESS.md).

<a id="tai-nguyen-va-giay-phep"></a>
## Tài nguyên và giấy phép

- Thêm asset theo [ASSET_INTEGRATION_GUIDE.md](ASSET_INTEGRATION_GUIDE.md). Đặc tả từng nhóm asset nằm trong [ASSET_SPEC/](ASSET_SPEC/), cách viết thoại trong [game/assets/dialogue/README.md](game/assets/dialogue/README.md).
- Mọi asset ngoài phải ghi nguồn, giấy phép và credit.
- **Nguồn và giấy phép của phần lớn file âm thanh chưa được xác nhận**, xem bảng trong [game/assets/audio/README.md](game/assets/audio/README.md). Một số ảnh người dùng gửi cũng chưa có nguồn. Cần bổ sung hoặc thay thế trước khi phát hành.
- **Giọng trong băng cassette hiện được tạo bằng AI** (ElevenLabs, do Thắng thực hiện) và là bản tạm. Vì không có người thật lồng tiếng, giọng nghe còn thiếu cảm xúc. Nhóm dự kiến thay bằng giọng thu từ người thật, hoặc trong lúc chờ thì thêm hiệu ứng băng cũ (tiếng rè, méo tốc độ nhẹ) để cảnh nghe băng tự nhiên hơn.
- Asset tùy chọn còn thiếu được thay bằng hình đơn giản hoặc bỏ qua để vẫn chơi được. Asset bắt buộc thiếu hoặc sai định dạng sẽ báo lỗi kèm tên file/ID.
