# Room304 — Tài liệu thiết kế phần mềm (SDD)

**Phiên bản:** 0.2 · **Ngày:** 08/12/2026 · **Trạng thái:** mô tả kiến trúc và quy tắc của mã nguồn hiện tại trên `main`.

SDD thống nhất cách tổ chức chương trình, dữ liệu và việc ghép các phần của nhóm. Bản 0.1 (08/10/2026) là kế hoạch trước khi có code. Bản 0.2 viết lại theo code đã triển khai: tên lớp, enum và điều kiện bên dưới lấy từ mã nguồn. Khi tài liệu và code khác nhau, code là nguồn đúng. Người sửa code cập nhật mục tương ứng ở đây.

## 1. Căn cứ và hiện trạng

| Căn cứ | Vai trò |
|---|---|
| [README — môi trường chung](../README.md#moi-truong-phat-trien-chung) | Phiên bản phần mềm, cách build/run và đóng gói. |
| [Kịch bản và flow](kich-ban-va-flow-can-phong-304.md) | Nguồn chữ, mã cảnh, nhịp và nhánh. `game/tools/check-story-source.mjs` đối chiếu file này với `content.json`. |
| [Tiến độ phát triển](../DEVELOPMENT_PROGRESS.md) | Hiện trạng, kết quả kiểm thử gần nhất, phần còn thiếu. |
| [Hướng dẫn tích hợp asset](../ASSET_INTEGRATION_GUIDE.md) | Cách thêm hình, âm thanh và cấu hình scene. |

Hiện trạng: game chơi được trọn C0 → C6 và ba kết thúc A/B/C, có menu, tạm dừng, ghi chú, thành tựu, bảy minigame, âm thanh và lưu một slot kèm backup. Chi tiết và danh sách còn thiếu ở đầu `DEVELOPMENT_PROGRESS.md`.

Giữ môi trường đã thống nhất: **Oracle JDK 21.0.11**, **libGDX/FreeType 1.14.2**, **LWJGL 3.4.3**, **Gradle Wrapper 9.8.0**. Hưng phụ trách tích hợp. Nhóm có 5 người.

## 2. Phạm vi

- Windows, Java, pixel 2D nhìn từ trên xuống; một người điều khiển Linh.
- Năm khu vực (`RoomId`): phòng 304, hành lang tầng ba, lớp học (phòng thầy Hùng), phòng bảo vệ và sảnh tầng trệt. Hành lang và sảnh có camera cuộn ngang.
- Di chuyển, chạy nhanh, va chạm, tương tác đồ vật/NPC/cửa; thoại có lựa chọn; ghi chú manh mối; ảnh cận cảnh đồ vật.
- Trang, Đức, Hùng và bà Năm đứng theo mốc truyện (`NpcStage`). Ngoại lệ đi theo duy nhất: đoạn dẫn nhóm C3-01 → C3-02 và đoạn thoát C-04 dùng `world/FollowerTrail`.
- Ba kết thúc: **A — Đủ cả ba mươi ba**, **B — Căn phòng tiếp tục đóng**, **C — Điểm danh ngược** (chỉ mở trong lượt chơi sau khi đã đạt cả A và B).
- Minigame: nghiêng sổ, dập lửa (có thanh oxi), phá khóa lấy pin, lắp pin, sửa băng, ghép băng cháy (C), mở cổng (C).
- Lưu thủ công một slot + backup; lịch sử kết thúc lưu riêng để mở khóa C và thành tựu.

Ngoài phạm vi khi chưa có yêu cầu mới: chiến đấu, AI tìm đường, vật lý Box2D, mạng, ngôn ngữ viết kịch bản riêng, autosave.

## 3. Kiến trúc và trách nhiệm

`Room304Game` kế thừa `Game` và dùng ba màn hình: `MenuScreen`, `GameScreen` và `EndingScreen`. Mở màn, thoại, ghi chú, tạm dừng, minigame và ảnh kết (epilogue) của từng ending là các view/chế độ bên trong `GameScreen`. Khi ảnh kết xong, `GameScreen` gửi `EndingScreen.Summary` (ending, số manh mối) cho `Room304Game` để mở `EndingScreen`. `OpeningScreen` còn trong source nhưng runtime không dùng. `DemoGameScreen` nằm trong source regression của `lwjgl3`, không phải màn chơi.

```mermaid
flowchart TD
    Launcher[Lwjgl3Launcher] --> App[Room304Game]
    App --> Menu[MenuScreen]
    App --> End[EndingScreen]
    App --> Play[GameScreen]
    Play --> Session[StorySession]
    Session --> Director[StoryDirector]
    Session --> Dialogue[DialogueController]
    Director --> State[GameState]
    Director --> Cond[StoryConditions]
    Play --> View[StoryWorldView]
    View --> Scenes[SceneCatalog / Player / RoomInteractionSystem]
    Play --> Audio[StoryAudio]
    App --> Assets[GameAssets]
    App --> Saves[SaveStore]
```

| Thành phần | Trách nhiệm và ranh giới |
|---|---|
| `Room304Game` | Khởi động, sở hữu `GameAssets`, `StoryContent`, `SceneCatalog`, `SaveStore`, âm thanh; đổi screen sau khi frame/callback kết thúc và dispose screen cũ. |
| `screen/MenuScreen` | Lobby, Chơi tiếp/Chơi mới, cài đặt, bản lưu, thành tựu. |
| `screen/GameScreen` | Điều phối input → cập nhật → vẽ; chứa pause, ghi chú, minigame view, HUD oxi và ảnh kết A/B/C (`EndingAEpilogueView`, `EndingBEpilogueView`, `EndingCEpilogueView`). |
| `screen/EndingScreen` | Màn kết thúc riêng cho A, B, C: mặt tiền trường theo từng ending (A cửa 304 còn sáng, B tối, C trường cháy), tên và tóm tắt ending, số manh mối, các ending đã mở; nút Chơi lại, Về menu, Thoát. Khóa phím 1,6 giây khi mới hiện để Enter giữ từ câu thoại cuối không bấm nhầm. Mượn ảnh nền và icon thành tựu; tự giải phóng batch, shape và panel của mình. |
| `story/StorySession` | Một lượt chơi: nối `StoryDirector`, `DialogueController`, ghi chú, oxi, minigame và routing theo khối nội dung. |
| `story/StoryDirector` | Giữ bước đang chạy (`Step`), kiểm tra điều kiện của từng `Action`, áp dụng kết quả vào `GameState` đúng một lần. |
| `story/StoryConditions` | Các hàm điều kiện dùng chung cho ending và lựa chọn (mục 7). |
| `story/GameState` | Dữ liệu của một lượt (mục 6). Không có texture, UI, timer hay tọa độ Linh. |
| `story/StoryContent` | Nạp và kiểm tra `story/content.json`. |
| `story/SaveStore`, `ProgressSnapshot` | Lưu/tải slot và backup, xác thực và chuyển phiên bản snapshot. |
| `story/FireExtinguish`, `LockPick`, `TapeRepair`, `TapeSplice`, `GateLock` | Logic thuần Java của minigame; view tương ứng nằm trong `screen/`. |
| `dialogue/` | `DialogueController` (trạng thái thoại/lựa chọn), `DialogueUI` (vẽ, hiệu ứng chữ, ảnh cận cảnh). Không cấp đồ hay quyết định ending. |
| `screen/StoryInput` | Phím theo ngữ cảnh, chỉ nhận lần nhấn mới. |
| `world/SceneCatalog` | Nạp và kiểm tra scene trong `config/story-world.json`: nền, collision, spawn, đối tượng, vị trí NPC. |
| `world/StoryWorldView`, `StoryVisuals` | Vẽ scene, NPC, lửa, cue hình ảnh; sở hữu renderer và cache TMX của lượt chơi. |
| `world/Player`, `RoomInteractionSystem` | Tọa độ, hướng nhìn, vùng chân, animation; chọn một mục tiêu tương tác gần nhất. |
| `world/FollowerTrail`, `StagePath` | Người đi theo bám vệt chân Linh; đường đi dựng sẵn trong cảnh. Chỉ phục vụ phần vẽ. |
| `assets/GameAssets`, `AssetCatalog` | AssetManager dùng chung, đọc `config/asset-manifest.json`. |
| `audio/StoryAudio` | Âm nền theo phòng, hiệu ứng theo cue, bước chân, vòng lặp lửa/thở/xịt. |

`StoryDirector` và `GameState` giữ logic truyện bằng Java, không phụ thuộc việc vẽ hay thiết bị âm thanh. NPC không giữ bản tiến độ riêng.

### Hợp đồng giữa các module

| Thao tác | Đầu vào → kết quả |
|---|---|
| `StoryDirector.canBegin(action)` / `begin(action)` | Kiểm tra điều kiện; `begin` tạo một `Step` mới, báo lỗi nếu còn bước đang chạy. |
| `StoryDirector.complete(step, choiceId)` | Chỉ nhận đúng bước đang chạy; bỏ qua callback trùng, null hoặc cũ. Kiểm tra lại điều kiện rồi mới áp dụng. |
| `StoryDirector.cancel()` | Hủy bước đang chạy, không áp dụng gì. |
| `StoryDirector.blocksExploration()` | Khóa bản đồ khi có bước đang chạy hoặc đã yêu cầu ending (trừ đoạn đi ra cổng ở B và đoạn thoát ở C). |

Chỉ `REOPEN_REGISTER` nhận lựa chọn (`CONFIRM`/`CANCEL`); các bước khác truyền `choiceId = null`. `SIGN` hoàn tất thì tự bắt đầu `WARNING` vì hai cảnh là một chuỗi liền. JSON không tự gọi code hoặc thay đổi trạng thái.

## 4. Input và một vòng cập nhật

1. `StoryInput` nhận phím của ngữ cảnh hiện tại: WASD/mũi tên di chuyển, Shift chạy nhanh, E/Enter tương tác, Enter tiếp tục thoại, ↑/↓ chọn, N ghi chú, Esc tạm dừng. Minigame dùng thêm Space, A/D, F, Backspace.
2. Khi khám phá, cập nhật vị trí theo tốc độ × thời gian khung hình; chuẩn hóa đi chéo; collision kiểm tra vùng chân theo bước nhỏ.
3. E chỉ xử lý lần nhấn mới, chọn đúng một mục tiêu gần nhất trong tầm và hướng nhìn. Dấu tương tác hiện trên cùng mục tiêu đó.
4. Khi mở thoại/cảnh/chuyển phòng, phím đang giữ phải thả rồi nhấn lại. Phím vừa mở thoại không bỏ qua câu đầu.
5. Hoàn tất bước truyện → `StoryDirector` áp dụng kết quả → làm mới NPC, mục tiêu và hình ảnh theo `GameState`.
6. Vẽ scene, nhân vật theo vị trí chân, hiệu ứng, rồi HUD, thoại, ghi chú, pause.

Esc tạm dừng và trở lại đúng chế độ trước đó. Với thoại không mang tiến độ (thoại nhắc lại, tài liệu, ghi chú), Esc đóng thoại. Thanh oxi giảm chậm khi đọc thoại trong hành lang cháy và dừng hẳn khi tạm dừng.

## 5. Bản đồ, đồ họa và UI

| Quy ước | Hiện tại |
|---|---|
| ID phòng | `ROOM_304`, `HALLWAY`, `CLASSROOM`, `GUARD_ROOM`, `GROUND_FLOOR`. |
| Scene | Mỗi scene trong `config/story-world.json` có nền PNG (`map.story.*`), file TMX (`map.tmx.*`), spawn, collision, đối tượng, vị trí NPC và lửa. |
| Tọa độ | Một đơn vị thế giới bằng một pixel của nền. Tọa độ, collision và spawn lấy từ config, không áp lại bố cục 320×240 cũ. |
| Hiển thị | `FitViewport` 640 × 480 cho thế giới; HUD dùng `ExtendViewport`; lobby dùng canvas 960 × 540. Lọc Nearest. |
| Hộp thoại | Tên người nói, chữ chạy, lựa chọn, ảnh cận cảnh phía trên khi tương tác đồ vật. Font FreeType đủ dấu tiếng Việt. |
| Nhân vật | Linh có idle và đi bốn hướng; NPC có idle, một số có đi hướng xuống. |

Cửa chuyển phòng khi nhấn E và đặt Linh tại spawn hợp lệ. Thiếu ID, phòng đích hoặc spawn phải báo rõ file và tên bị lỗi.

## 6. Dữ liệu một lượt chơi

`GameState` được tạo khi bắt đầu/chơi lại và giữ nguyên khi chuyển phòng. Dùng `enum` cho tên cố định, `EnumSet` cho tập đã thu được. Vị trí và hướng Linh thuộc `Player`.

| Dữ liệu | Giá trị |
|---|---|
| `room` | `RoomId` ở mục 5. |
| `book` | `TABLE_304`, `CARRIED`, `LOCKED_CABINET`, `DESK_HUNG`, `FINAL_TABLE`, `LAST_DESK` (C). |
| `items` | `CABINET_KEY`, `CASSETTE`, `BATTERY_PACK`, `SCREWDRIVER`, `HAIRPIN` (hai dụng cụ chỉ mượn để phá khóa C4-04). |
| `clues` | `CLASS_PHOTO`, `ALTERED_REGISTER`, `EVACUATION_AND_REPORT`, `CASSETTE_CONTENT`, `SIGNED_ADDENDUM`. |
| `events` | Mốc truyện, ví dụ `OPENING_DONE`, `FIRE_WOKE`, `FIRE_OUT`, `DUC_MET`, `NAM_MET`, `RETREAT_TRIAL_DONE`, `HUNG_INTRO_DONE`, `INVESTIGATION_STARTED`, `HUNG_CONFESSION_DONE`, `FINAL_WARNING_DONE`, `FINAL_PREPARED`, `RESOLVED`, `OUTSIDE_ALL`, `FIRE_DISPROVED`, `BATTERY_CABINET_KNOWN`, `SIDE_B_HEARD`, `HUNG_DENIED_SIDE_B`, `ESCAPE_STAIRS_CLEAR`. Danh sách đầy đủ ở `GameState.Event`. |
| `requestedEnding`, `ending` | `NONE`, `A`, `B`, `C`. Yêu cầu ending trước, chốt `ending` khi phần kết hoàn tất; sau đó mở `EndingScreen`. |
| `npcStage` | `INTRO` … `ESCAPE`: quyết định NPC đứng đâu. |
| Vị trí vật | `tape`, `battery`, `records`, `supplement`, `cabinetLocked`, `bookCoverClosed`. |

Sổ chỉ quản lý bằng `book`, không thêm `hasBook`. **Thông tin suy ra:** đã nghe băng = có `CASSETTE_CONTENT` (có `CASSETTE` chưa đủ); có xác nhận = có `SIGNED_ADDENDUM`; tủ khóa = sổ `LOCKED_CABINET` và `cabinetLocked`. Không tạo boolean cùng nghĩa ở nơi khác.

Chỉ `StoryDirector` ghi đồ, manh mối, mốc, vị trí sổ và ending. `GameScreen` cập nhật phòng sau khi đặt Linh thành công.

**Bản lưu** (`SaveStore`, `ProgressSnapshot`): file ở `%LOCALAPPDATA%/Room304/saves/` (fallback `~/.room304/saves/`), một slot và một backup. Snapshot có phiên bản riêng và tự chuyển từ bản cũ. Chỉ lưu khi đang khám phá. Lịch sử kết thúc lưu riêng, không mất khi chơi mới.

## 7. Luồng truyện và điều kiện kết thúc

Bảng tóm tắt các `Action` chính trong `StoryDirector`. Lời thoại và nhịp chi tiết nằm trong kịch bản.

| Cảnh | Điều kiện và kết quả khi hoàn tất |
|---|---|
| Mở màn `C0` | → `OPENING_DONE`. |
| Ảnh lớp `C1-02` / cùng Đức | → `CLASS_PHOTO` (cùng Đức thêm `DUC_PHOTO_SEEN`, `NGA_IDENTIFIED`). |
| Mở sổ `C1-04` | Minigame nghiêng sổ, chụp trang → `ALTERED_REGISTER`, sổ `CARRIED`. |
| Hành lang cháy `C2-01` | Linh ngất, tỉnh giữa ảo giác cháy → `FIRE_WOKE`; lấy bình → `EXTINGUISHER_TAKEN`. |
| Dập lửa `C2-02` | Minigame dập lửa, thanh oxi → `FIRE_OUT`. Hết oxi thì Thử lại. |
| Gặp Đức, bà Năm `C2-04`, `C3-01` | → `DUC_MET`; nhận chìa → `CABINET_KEY`, `NAM_MET`. Dẫn nhóm lên 304 bằng `FollowerTrail`; ở hành lang → `FIRE_DISPROVED`. |
| Thử khóa `C3-02` | Có chìa, sổ đang mang, ở 304 → sổ `LOCKED_CABINET`. Ra cổng xác nhận → `RETREAT_TRIAL_DONE`. Chưa phải ending. |
| Gặp Hùng `C3-03` | → `HUNG_INTRO_DONE`. |
| Quyết định `C3-04` | Rút lui → yêu cầu B. Mở lại sổ (`CONFIRM`) → sổ `CARRIED`, `INVESTIGATION_STARTED`. `CANCEL` không đổi gì. |
| Hồ sơ `C3-05` | → `EVACUATION_AND_REPORT`. |
| Băng, pin `C4-02`..`C4-04` | Lấy băng → `CASSETTE`; kiểm tra máy → `RECORDER_CHECKED`; phá khóa tủ hồ sơ bằng tua vít + kẹp → `BATTERY_PACK`. |
| Nghe băng `C4-05` | Có băng + pin → `CASSETTE_CONTENT`. Trong lượt đã có A và B: ghép băng cháy, nghe mặt B → `SIDE_B_HEARD`. |
| Đối chất `C5-04` | Có `CASSETTE_CONTENT` → `HUNG_CONFESSION_DONE`. |
| Bản bổ sung, cảnh báo `C5-05`, `C5-06` | Đủ bằng chứng → `SIGNED_ADDENDUM`, nối ngay `FINAL_WARNING_DONE`. Có mặt B → thầy Hùng từ chối ghi (`HUNG_DENIED_SIDE_B`). |
| Chuẩn bị `C6-01` | `canPrepareFinal` → sổ và tư liệu lên `FINAL_TABLE`, `FINAL_PREPARED`, mở lựa chọn cuối. |
| Kết thúc A | Chờ Nga tự trả lời → `RESOLVED`; ra sảnh/phòng bảo vệ → `OUTSIDE_ALL`; `canFinishA` → `ending = A`. |
| Kết thúc B | Rút lui → cất sổ, khóa tủ (`LOCK_FOR_B`), tự đi ra cổng → `OUTSIDE_ALL`; `canFinishB` → `ending = B`. |
| Kết thúc C | `canGiveRegisterToNga` + đã đạt A và B → sổ `LAST_DESK`; `C-04` dẫn nhóm thoát khỏi trường (oxi, dập lửa cầu thang, mở cổng) → `OUTSIDE_ALL`; đọc xong thẻ cuối → `ending = C`. |

### Các hàm điều kiện dùng chung (`StoryConditions`)

- `canRetreat`: chưa có ending, có chìa, đã gặp bà Năm, đã thử khóa và đã gặp Hùng. **B sớm nhất ở C3-04**; có chìa thôi chưa đủ.
- `evidenceComplete`: đủ bốn manh mối trước xác nhận và Hùng đã thú nhận. `fullReady` thêm `SIGNED_ADDENDUM`, `FINAL_WARNING_DONE`, `INVESTIGATION_STARTED` và chìa.
- `canPrepareFinal`: ở 304, sổ `CARRIED`, `canRetreat` và `fullReady`.
- `canChooseFinalEnding`: ở 304, sổ `FINAL_TABLE`, đã `FINAL_PREPARED` và `fullReady`.
- `canRequestB`: trước khi mở lại sổ thì cần sổ đã khóa trong tủ; sau khi điều tra thì dùng lựa chọn cuối.
- `canFinishA`, `canFinishB`: chốt sau khi cả nhóm đã ra ngoài (`OUTSIDE_ALL`), đúng vị trí sổ.
- `canGiveRegisterToNga`, `canExitC`: điều kiện mở và kết thúc đoạn thoát của C. Điều kiện "đã đạt A và B" do `StoryDirector` kiểm tra qua lịch sử kết thúc.

**A chỉ xảy ra sau lựa chọn chờ Nga tự trả lời.** Đủ chứng cứ không tự kết thúc lượt. **B vẫn chọn được khi đã điều tra đủ.** Các điều kiện chỉ viết một lần ở đây, không chép lại trong NPC hay UI.

### Vị trí NPC và cảnh chạy một lần

NPC đứng theo `npcStage` và `placements` trong `story-world.json`. Chỉ người có mặt trong cảnh mới được nói. Một bước đang chạy không lên lịch lại; `render` không cấp đồ, không phát sự kiện. Âm thanh chạy theo cue, không phát lại mỗi khung hình.

## 8. Nội dung hội thoại và dữ liệu

`game/assets/story/content.json` (UTF-8) gồm:

| Khóa | Nội dung |
|---|---|
| `strings` | Chữ UI và câu thoại theo ID. |
| `dialogues` | Khối thoại: `id`, `lines` (người nói, biểu cảm, cue, chữ). |
| `blocks` | Liên kết giữa các khối (`next`, `targets`) và dòng nguồn trong kịch bản. |
| `choices` | Lựa chọn: `id`, `text`, điều kiện nguồn (để đối chiếu), `target`. |
| `speakers` | Danh sách người nói. |

JSON chỉ chứa câu chữ, ID và metadata. Điều kiện hiện lựa chọn và tác động nằm trong Java. Khi nạp, `StoryContent` báo lỗi kèm ID nếu trùng hoặc thiếu. Sửa câu chữ thì sửa cả kịch bản và chạy `node game/tools/check-story-source.mjs`.

Cấu hình khác trong `game/assets/config/`: `story-world.json` (scene, NPC, `enableC`), `story-visuals.json` và `story-audio.json` (cue), `asset-manifest.json` (ID, đường dẫn, bắt buộc/tùy chọn). `assets.txt` do Gradle sinh, không sửa tay.

## 9. Font, âm thanh và vòng đời tài nguyên

- Font sinh bằng FreeType, đủ dấu tiếng Việt. Thông tin âm thanh quan trọng đều có phụ đề; tắt tiếng vẫn chơi hết.
- `StoryAudio` phát âm nền theo phòng/hiện tượng, hiệu ứng theo cue, bản ghi băng và các vòng lặp gọi từ Java. Asset tùy chọn thiếu thì bỏ qua; asset bắt buộc thiếu hoặc sai định dạng thì báo lỗi kèm file/ID.
- `Room304Game` sở hữu `GameAssets` và tài nguyên dùng chung, nạp một lần, giải phóng khi thoát. Screen/view chỉ giải phóng batch, Stage, font và UI do mình tạo. `StoryWorldView` giải phóng renderer và cache TMX khi dispose screen.
- Không tạo texture, font hay listener trong `render`. `hide()` tháo input processor của screen; `show()` khôi phục.
- Đổi screen: `Room304Game` dừng callback, chuyển sau khi frame kết thúc và dispose screen cũ đúng một lần.

## 10. Quy trình phát triển

Mỗi thay đổi là một nhánh và một PR nhỏ vào `main`, cần review trước khi merge. Thay đổi lớp chung, định dạng JSON hoặc snapshot lưu cần cập nhật SDD và ghi trong PR. Kế hoạch tám tuần và năm mốc của bản 0.1 đã hoàn thành; tiến độ sau đó ghi ở `DEVELOPMENT_PROGRESS.md`.

## 11. Kiểm tra và tiêu chí bàn giao

| Lệnh | Phạm vi |
|---|---|
| `.\game\gradlew.bat -p game build --console=plain --stacktrace` | Compile, `check` (gồm core regression), đóng gói desktop. |
| `.\game\gradlew.bat -p game :core:regressionTest` | Điều kiện truyện, thoại/lựa chọn, input, routing, lưu/tải, 200 lượt chơi ngẫu nhiên có seed cố định. Không cần OpenGL. |
| `.\game\gradlew.bat -p game :lwjgl3:storyDesktopTest` | Đi trọn A/B/C bằng input, UI và render thật. Cần OpenGL. |
| `.\game\gradlew.bat -p game :lwjgl3:desktopRegressionTest` | Demo lịch sử: movement, collision, thoại, pause, vòng đời screen. Cần OpenGL. |
| `node game/tools/check-story-source.mjs` | Kịch bản và `content.json` khớp nhau. |

Source kiểm tra nằm trong `game/core/src/regression/java/` và `game/lwjgl3/src/regression/java/`. Chỉ coi là đạt khi lệnh trả mã 0. Task `test` chuẩn chưa có JUnit; `NO-SOURCE` không phải đã kiểm tra.

Các tình huống cần giữ khi sửa code:

| Mã | Tình huống | Kết quả cần đạt |
|---|---|---|
| T01 | Giữ E, callback hoàn tất gọi hai lần, nhấn hướng khi đang đọc | Kết quả áp dụng một lần; không bỏ nhiều dòng; Linh đứng yên. |
| T02 | Lấy manh mối khác thứ tự | Vẫn tới A; câu thoại khớp điều đã biết. |
| T03 | Có cassette nhưng chưa nghe | Không mở đối chất hay bản bổ sung. |
| T04 | Thiếu từng điều kiện A; sai phòng; sổ chưa `FINAL_TABLE` | Không mở lựa chọn cuối, không chốt A. |
| T05 | Có chìa chưa thử khóa; đã thử chưa gặp Hùng | Chưa mở B. |
| T06 | B sớm ở C3-04; B sau điều tra đầy đủ | B khóa đúng tủ; thoại không tiết lộ điều chưa biết. |
| T07 | Đi qua cửa, quay lại, đi chéo sát tường | Giữ tiến độ, không xuyên tường, không chuyển phòng liên tục. |
| T08 | Pause giữa cảnh, minigame; âm lượng 0 | Dừng/tiếp tục đúng chỗ; vẫn hiểu qua phụ đề. |
| T09 | Chơi lại, lưu/tải ở nhiều mốc, tải save cũ | Lượt mới sạch; tải lại đúng tiến độ; save cũ chuyển được. |
| T09b | Giữ Enter từ câu thoại cuối sang `EndingScreen`; chọn Chơi lại | Không kích hoạt nút nào trong 1,6 giây đầu; Chơi lại vẫn hỏi xem hay bỏ qua mở màn. |
| T10 | C khi chưa đạt A và B; hết oxi ở C-04 | Không hiện lựa chọn C; làm lại C-04 từ 304. |
| T11 | JSON thiếu/trùng ID, sai spawn; resize | Lỗi báo rõ file/ID; chữ không mất dấu. |

**Bàn giao đạt:** A/B/C chơi được trọn vẹn, không kẹt do thứ tự manh mối; chơi được khi tắt tiếng; gói Windows chạy trên máy khác.

## 12. Việc còn mở

1. Nguồn và giấy phép của phần lớn âm thanh và một số ảnh chưa xác nhận (xem `game/assets/audio/README.md`).
2. Sprite tư thế và đi các hướng còn thiếu cho NPC; một số asset minigame là bản tạm.
3. Gói Windows chưa thử trên máy thứ hai; chưa có người chơi tay trọn A/B/C.

Danh sách đầy đủ và cập nhật nằm ở mục "Còn thiếu" trong `DEVELOPMENT_PROGRESS.md`. Khi đổi một quyết định ảnh hưởng module khác, cập nhật mục tương ứng của SDD, tăng phiên bản và ghi lý do ngắn.
