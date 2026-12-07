# Room304 — Tiến độ phát triển

## Hiện trạng 07/12/2026

Đánh giá trên `main` sau PR #13 (minigame sửa băng) và #14 (âm thanh), commit `d3e55b3`, chạy bằng Oracle JDK 21.0.11. `build` (gồm core regression), `:lwjgl3:desktopRegressionTest`, `:lwjgl3:storyDesktopTest` và `node game/tools/check-story-source.mjs` đều trả mã 0.

**Cập nhật 06/12/2026, nhánh `codex/ao-giac-chay` (chưa merge):** đoạn đầu thay vòng lặp cầu thang bằng ảo giác cháy. Ở C1-04, Linh ngất khi thấy bóng Nga, tỉnh giữa hành lang đang cháy (C2-01), lấy bình ở tủ cạnh Trang, dập lửa ở cầu thang bằng minigame (C2-02), xuống thẳng sảnh và gặp Đức cùng bà Năm trong phòng bảo vệ (C2-04 → C3-01). Đã bỏ tầng hai, minigame phấn/tay vịn và các event vòng lặp. Save lên snapshot v2; save v1 cũ tự chuyển (đang giữa vòng lặp thì về hành lang và phát lại cảnh tỉnh dậy, đã gặp Đức thì coi như đã dập lửa). Trên nhánh này cả năm lệnh kiểm tra đều trả mã 0: parity 539 chuỗi, 383 nhịp, 97 khối; core regression 97/97 khối, fuzz 200 lượt (A 85, B 101, C 14, 1.589 lần lưu/tải); story desktop 122 tương tác, 39.123 frame, có chơi minigame bằng phím thật. Dập xong thì lửa tắt dần theo nhịp C2-02-MAIN-E01 (đám lớn tắt trước, khói tan sau). Đã xem ảnh `game/lwjgl3/build/story-hallway-fire.png`, `story-fire-wake.png`, `story-fire-drill.png`, `story-fire-going-out.png`, `story-fire-out.png`.

**Cập nhật 07/12/2026, cùng nhánh:** tủ và bình cứu hỏa dùng ảnh người dùng gửi (qua `game/tools/import-fire-props.py`). Lửa to hơn, thêm ba đám lửa; khói bốc từ từng ngọn (`fx.smoke`), tàn lửa bay lên và lớp khói dưới trần dày hơn, tất cả tan theo hoạt ảnh tắt lửa. Tủ chỉ trống trong ảo giác; sau C2-04 tủ hiện lại bình nguyên, nhấn E mở C2-05-MAIN (Linh nhận ra mình bị ảo giác, không đổi tiến độ). Parity 542 chuỗi, 386 nhịp, 98 khối; build/core regression 98/98 khối; story desktop 124 tương tác, 39.869 frame; desktop regression trả mã 0. Đã xem `story-hallway-fire.png`, `story-fire-drill.png`, `story-fire-going-out.png`, `story-cabinet-after-fire.png`.

**Cập nhật tiếp 07/12/2026:** lửa lan lên cửa bốn lớp, bậu cửa sổ và chân tường (33 ngọn), có lớp khói đen đặc cuộn dưới trần. Minigame chỉ dập lửa ở cầu thang; phần còn lại của hành lang (cả cửa 304) cháy tới khi gặp bà Năm. Thoại C2-02/C2-04 đổi theo: hai bạn xuống báo cháy để mọi người sơ tán. Build/core regression 98/98 khối, parity 98 khối, story desktop 122 tương tác, 39.396 frame, desktop regression trả mã 0. Đã xem `story-hallway-fire.png`, `story-fire-out.png`.

**Sửa thoại 07/12/2026:** viết lại C2-04 (13 lượt, kết thúc ở `C2-04-MAIN-E14`) cho các lượt nối nhau, và C3-02 (bỏ câu sót lại từ vòng lặp cầu thang "Cầu thang cũng khác rồi"). Parity 543 chuỗi, 387 nhịp, 98 khối; build/core 98/98; story desktop 122 tương tác, 39.420 frame.

**Cập nhật 07/12/2026 — thanh oxi:** từ lúc tỉnh giữa lửa tới khi dập xong cầu thang có thanh oxi 40 giây (giữa trên màn hình), chỉ giảm khi đang đi trong hành lang cháy hoặc đang chơi minigame, dừng khi đọc thoại, mở ghi chú hay tạm dừng. Hết oxi hiện màn "Ngạt khói" (Thử lại / Về menu); Thử lại giữ những gì đã làm, chơi lại minigame hoặc tỉnh lại ở điểm fire_wake với oxi đầy. Oxi không được lưu: tải save giữa lúc cháy thì oxi đầy lại. Parity 547 chuỗi, 98 khối; build/core 98/98; story desktop 122 tương tác, 39.708 frame; desktop regression trả mã 0. Đã xem `story-suffocate.png`, `story-fire-drill.png`. Chưa chơi tay để cân độ khó 40 giây.

**Giao diện 07/12/2026:** màn dập lửa gom tiêu đề, thanh Oxi (kèm số giây) và số đám lửa vào một dải trên cùng; khung cảnh cầu thang to hơn, có viền đồng; Esc · Tạm dừng xuống dòng hướng dẫn. Thanh Oxi xanh lá trên 60 %, chuyển vàng rồi đỏ, nhấp nháy dưới 25 %. Ảnh cận cảnh tủ bình cứu hỏa dựng trên mảng tường hành lang cắt từ `maps/hallway.png`, viền tối và nền trong suốt như các cận cảnh khác (`game/tools/import-fire-props.py`). Đã xem `story-fire-drill.png`, `story-cabinet-after-fire.png`.

**Oxi và thoại 07/12/2026:** thanh oxi rút còn 25 giây. Khi đọc thoại, xem cận cảnh hay mở ghi chú trong hành lang cháy oxi vẫn giảm nhưng chỉ 1/3 tốc độ, và dừng ở 1 giây cho tới khi người chơi điều khiển lại (không chết giữa câu thoại); tạm dừng vẫn dừng hẳn. Sửa câu sót từ bản tủ điện: C2-01-MAIN-D05, C2-01-TAKE-D01 ("Tớ mở tủ rồi. Cậu cầm bình đi…"), RE-TRANG-FIRE.

**C3-02 thử cổng 07/12/2026:** xuống sảnh, Linh, Trang, Đức đứng lùi cách cổng; bà Năm tự đi tới sát cổng rồi mới dặn "Mấy đứa đứng lùi lại sau bà" và mở cổng (cue `C3-02-MAIN-D06/D07`). Bà đang dùng hình đứng nhìn xuống; khi có sprite quay lưng chỉ cần đổi `endPose` của cue D07 sang `idle.up`. Desktop test kiểm tra vị trí và chụp `story-gate-test.png`.

**Cập nhật 07/12/2026 — dẫn nhóm lên 304:** hết C3-01 không còn dịch chuyển vào 304. Đức rủ lên 304 cất sổ, Linh đáp xong thì người chơi điều khiển ngay trong phòng bảo vệ. Trang, Đức và bà Năm đi theo vệt chân Linh qua sảnh, lên cầu thang (`world/FollowerTrail`): không tìm đường, không chặn Linh, không giữ phím E. Hết thoại, cả nhóm bắt đầu đi từ chỗ đang đứng (không còn nhảy tới cạnh Linh). Qua mỗi cửa, Linh vào trước; mỗi khi Linh đi thêm một quãng thì một người nữa bước vào từ ô cửa, đi vòng bàn ghế từ khung cửa tới chỗ Linh xuất hiện (`StagePath`); desktop test kiểm tra từng frame lúc vào 304. Cả nhóm vẫn là người đi theo khi đang thoại hay xem cận cảnh, nên mở đồ vật không làm họ đổi chỗ (desktop test xem thùng thiết bị giữa lúc dẫn nhóm). Người đi theo bước đúng trên vệt chân Linh (không cắt chéo qua bàn ghế); desktop test kiểm tra không ai đứng trên bàn, ghế hay tường ở sảnh và 304. Trong lúc dẫn nhóm chỉ mở đường lên 304 (mục tiêu OBJ-05A). Lên tầng ba chạy cảnh mới C3-01-HALL: hành lang không cháy, Linh tự đi tới tủ, thấy bình còn nguyên và xác nhận ảo giác (`fire_disproved`). Sau đó dẫn nhóm vào 304, C3-02 chạy như cũ. C2-05 bỏ; từ đó nhấn E vào tủ chỉ ra câu RE-FIRE-CABINET. Save cũ đang ở 304 vẫn cất sổ được. Parity 554 chuỗi, 396 nhịp, 98 khối; build/core 98/98, fuzz 200 lượt (A 88, B 96, C 16, 1.499 lần lưu/tải); story desktop 138 tương tác, 45.008 frame; desktop regression trả mã 0. Đã xem `story-escort-lobby.png`, `story-escort-304.png`, `story-hall-calm.png`, `story-hall-calm-cabinet.png`. NPC chưa có sprite đi nên khi theo Linh họ trượt bằng hình đứng; chưa chơi tay đoạn này.

**Sửa chuyển cảnh C3-02 → C3-03, 07/12/2026:** trước đây cổng vừa mở là cả nhóm hiện ngay trong phòng thầy Hùng, không có lý do và không có chuyển cảnh. Giờ bà Năm đưa chìa rồi nói phải gọi thầy Hùng ra khỏi phòng giáo viên trước khi khóa cổng (`C3-02-MAIN-D13`); Linh xin đi cùng để hỏi về trang sổ bị viết đè (`D14`). Phụ đề `C3-02-MAIN-E15` ("Cả nhóm theo bà Năm quay vào sảnh, tới phòng giáo viên") hiện ở cổng, người chơi nhấn Enter thì mới đổi phòng. Câu mở đầu của thầy Hùng (`C3-03-MAIN-D02`) bỏ ý vòng lặp cầu thang. Hết C3-03 có phụ đề `C3-03-MAIN-E10` báo thầy theo nhóm lên 304. Parity 583 chuỗi, 414 nhịp, 103 khối; core regression 103/103 khối, fuzz 200 lượt (A 99, B 85, C 16) trả mã 0. `:lwjgl3:storyDesktopTest` từng lỗi `Wrong E target door.hall / null` ở phòng bảo vệ do phần phá khóa lấy pin đang làm dở; đã sửa, xem mục phá khóa bên dưới. Chưa chơi tay đoạn này.

**Phá khóa lấy pin C4-04, 07/12/2026:** bà Năm không đưa pin ngay nữa. Bà chỉ ngăn dưới tủ hồ sơ góc phải nhưng chùm chìa để quên ở nhà (`battery_cabinet_known`, mục tiêu OBJ-11A). Linh tự tìm tua vít trong ngăn kéo bàn (`guard.drawer`) và kẹp tóc trong hộp cạnh phích nước (`guard.table`), rồi E vào tủ (`guard.cabinet`) để chơi minigame `LockPick`: 5 chốt, A/D chọn chốt, giữ W/↑/Space nâng, thả trong vạch thì chốt cài. Nâng quá vạch thì chốt rơi, kẹp cong thêm; lỗi thứ 4 làm gãy kẹp, phải ra hộp lấy cái khác (lấy lại không giới hạn). Mở xong, Linh nhận pin và trả hai dụng cụ (C4-04-OPEN). Snapshot lên v3: save v2 đã có pin tự thêm `battery_cabinet_known`. Tua vít, kẹp, hộp kẹp và ba ảnh cận cảnh là asset tạm (`game/tools/make-lockpick-art.py`, xem `ASSET_SPEC/01`), ổ khóa vẽ bằng hình khối. Trên cây hiện tại (gồm cả phần sửa C3-02 → C3-03 ở trên) cả năm lệnh trả mã 0: parity 583 chuỗi, 414 nhịp, 103 khối; build/core 103/103 khối, fuzz 200 lượt (A 99, B 85, C 16, 1.931 lần lưu/tải, có lượt làm gãy kẹp); desktop regression; story desktop 147 tương tác, 48.506 frame, chơi minigame bằng phím thật (một lần quá vạch rồi mở đủ 5 chốt). Lỗi `Wrong E target door.hall / null` ghi ở mục trên là do test đi bộ không xét vùng `usableFrom` của cửa khi xuất phát từ tủ hồ sơ; đã sửa trong `StoryDesktopChecks.walk`. Đã xem `game/lwjgl3/build/story-lock-pick.png`. Chưa chơi tay để cân độ khó.

- **Chơi được trọn vẹn:** story C0–C6 và ba kết thúc A/B/C (outro Ending A ở phòng bảo vệ, outro Ending C "Bàn cuối"), điều tra, minigame (nghiêng sổ, dập lửa, phá khóa lấy pin, khay pin, sửa băng cassette), lưu một slot kèm backup, lobby, pause, ghi chú, thành tựu, ảnh cận cảnh đồ vật.
- **Kiểm thử tự động (07/12/2026, nhánh `codex/ao-giac-chay`, gồm phần chưa commit):** core regression đi qua 103/103 khối truyện; 200 lượt chơi ngẫu nhiên có seed cố định ra A 99, B 85, C 16, không lượt nào kẹt, 1.931 lần lưu/tải lại. Story desktop đi bộ thật tới 147 điểm tương tác, 48.506 frame, đủ A/B/C, lưu/tải, 16:9 và 4:3. Parity kịch bản: 583 chuỗi, 414 nhịp, 396 đơn vị thoại, 103 khối.
- **Nghe nhìn đã có:** 8 nền bản đồ PNG, Linh đi bốn hướng, idle một hướng cho Đức/Trang/Hùng/bà Năm/Nga, 30 ảnh cận cảnh (3 ảnh phòng bảo vệ là bản tạm) và ảnh minigame sửa băng. Âm thanh: nhạc lobby, âm nền theo phòng (chim/trường và gió khi có hiện tượng), bản ghi băng C4-05 và 22 hiệu ứng đang được phát.
- **Kiểm tra JDK:** `game/build.gradle` dừng build nếu Gradle không chạy bằng Oracle JDK 21.0.11. `gradle/gradle-daemon-jvm.properties` để Gradle tự chọn JDK 21 trên máy, không theo `JAVA_HOME`.
- **PR đang mở:** #15 (nút "Bỏ qua" hội thoại) đã được yêu cầu sửa: conflict với `main` và nút chạy xuyên qua minigame giữa khối thoại.

Còn thiếu hoặc chưa nghiệm thu:

1. Chưa file âm thanh nào được xác nhận giấy phép (35 file, trừ hai file lửa/xịt tự tạo ngày 06/12); xem bảng trong `game/assets/audio/README.md`. Sau khi bỏ vòng lặp, 10 file đang không được phát ở đâu (thêm `sfx_chalk`, `sfx_footsteps_distant`).
2. Sprite cho `pose.seated`, `pose.phone`, `pose.book`, `pose.point` chưa có; runtime dùng hình thay thế. NPC chưa có animation đi hoặc idle theo hướng (đoạn dẫn nhóm C3-01 → C3-02 đang trượt bằng hình đứng; bà Năm thử cổng ở C3-02 cần hình quay lưng). Portrait học sinh vẫn là `student_placeholder.png`.
3. `OpeningScreen`/`OpeningAmbience` không được runtime dùng, nên `school_distant_voices.ogg` chưa phát.
4. Gói Windows (`:lwjgl3:packageWinX64`) chưa thử trên máy thứ hai.
5. Chưa có người chơi tay trọn A/B/C, chơi khi tắt tiếng, hay nghe duyệt âm lượng; chưa đo thời lượng một lượt A.
6. Hình lửa, khói và hai tiếng lửa/xịt là bản tạm do `game/tools/make-fire-art.py` sinh (PROPOSED, xem `ASSET_SPEC/16_FIRE_HALLUCINATION_2026-12-06.md`). Ảnh gốc tủ/bình cứu hỏa (người dùng gửi 07/12/2026) chưa có nguồn và giấy phép. Chưa ai chơi tay đoạn ngất → cháy → dập lửa → phòng bảo vệ.
7. Khối `C2-03-DUC` (Đức đọc nội san cùng nhóm) không còn đường chơi thường: Đức chỉ gặp nhóm trong phòng bảo vệ, rồi C3-01 khóa các tương tác khác tới lần thử. Regression chạy khối này bằng trạng thái dựng sẵn.
8. Minigame phá khóa C4-04 dùng asset tạm: tua vít, kẹp, hộp kẹp, ba ảnh cận cảnh (cắt từ nền phòng bảo vệ) và ổ khóa vẽ bằng hình khối; lúc phá khóa chưa có tiếng riêng. Danh sách thay thế ở cuối `ASSET_SPEC/01_ASSET_MASTER_LIST.md`.

Các mục ngày tháng bên dưới là lịch sử. Bảng **Trạng thái** đã được chỉnh các hàng lệch với hiện trạng ngày 06/12/2026; những hàng còn lại giữ như lần đánh giá 13/10/2026.

**26/11/2026 — Minigame nghiêng sổ ở cảnh C1-04.** Sau lời gợi ý của Trang, người chơi nghiêng sổ về phía ánh sáng rồi chụp khi nét mực cũ hiện rõ. Khi trở lại từ menu tạm dừng, trang sổ giữ nguyên góc nghiêng. Lần đọc lại dùng bản chụp. Kiểm thử logic đã đi qua 99/99 khối truyện. Kiểm thử desktop đã hoàn tất A/B/C, kiểm tra điều khiển bằng chuột và bàn phím, chụp sớm, tạm dừng và đọc lại. Hai ảnh kiểm tra là `game/lwjgl3/build/story-register-tilt-hidden.png` và `game/lwjgl3/build/story-register-tilt-readable.png`.

Cập nhật 10/11/2026 — bố trí thùng và máy cassette: chuyển thùng thiết bị sang bên phải bục giảng, sát tường dưới bảng thông báo `(480,355)`, đồng bộ collision chân và depth. Máy cassette dùng hình đã vẽ trong nền; không chồng sprite world lên máy, giữ ảnh cận cảnh theo trạng thái. Renderer tôn trọng `inBackground` cho hình cơ sở, vẫn vẽ biến thể explicit như tủ mở. Build/core và story desktop trả exit 0 (A/B/C, 20.168 frame); kiểm pixel phát hiện sprite cassette chồng, kiểm đi tới thùng/máy và chặn xuyên chân thùng. Đã xem `story-interaction-crate-16x9.png` và `story-interaction-player-16x9.png` trong `game/lwjgl3/build/`.

Cập nhật 10/11/2026 — điều chỉnh luồng bản lưu: đang chơi không tải bản khác. Lobby chỉ có một nút Chơi/Chơi tiếp theo sự tồn tại của bản chính/backup; Chơi tiếp xác nhận trực tiếp, ưu tiên bản chính, chỉ dùng backup khi không có bản chính. Cài đặt ngoài game có Bản lưu để xem/xóa từng bản có xác nhận và Khôi phục backup (vô hiệu khi thiếu file). Xóa không tự nhập lại save cũ ở lần khởi động sau. Backup chỉ được mở trong RAM, không tự ghi đè bản chính. Build/core và desktop truyện trả exit 0; desktop A/B/C, 20.298 frame, kiểm cả hủy/xác nhận xóa, không tự fallback từ bản chính lỗi, nút khôi phục bị vô hiệu và chặn tải từ màn đang chơi. Các kiểm tra dùng slot tạm riêng.

Cập nhật 10/11/2026 — save game: một slot thủ công và một backup trong thư mục người dùng, không phụ thuộc working directory. File v2 có contentVersion, mã lượt, thời điểm và mục tiêu; vẫn đọc v1, sao chép save cũ sang vị trí mới khi trống và giữ nguyên nguồn. Validator riêng cho resume kiểm cả completed/effect và loại các cảnh bắt buộc chưa hoàn tất. Menu có Tiếp tục/Chơi mới, preview/khôi phục backup, xác nhận ghi đè khác lượt; nút Lưu bị vô hiệu khi đang đọc. Save bị loại khỏi asset list/resources/JAR. Build/core và desktop truyện đã qua trên Temurin 21.0.12.101; desktop kiểm A/B/C, năm kích thước, routing tải thật, phục hồi, ghi đè và lỗi tải giữ input. Đã kiểm JAR không chứa saves và checksum save cũ không đổi. Oracle 21.0.11 chưa có trên máy; chưa thêm autosave, nhiều slot hoặc lưu giữa thoại. Ảnh: `game/lwjgl3/build/story-save-preview.png`, `story-save-recovery.png` và `story-lobby-960x540.png`.

Cập nhật 06/11/2026 — nền thoại bán trong suốt: `frameAlpha: 0.75` cho ruột khung, viền/bảng tên/nút giữ rõ. PixelFrame vẽ nền theo các dải không chồng nhau, bóng nằm ngoài khung, tránh alpha bị cộng dồn thành nền kín. Build/core và story desktop qua (19.168 frame, A/B/C); kiểm tra màu pixel trên nền biết trước xác nhận đúng 75% ở giữa và mép dưới, viền vẫn màu đồng đặc. Ảnh thực tế: `game/lwjgl3/build/dialogue-translucent-800x600.png`.

Cập nhật 06/11/2026 — lobby đầu game: thay modal mở đầu bằng ảnh trường học hoàng hôn và logo tĩnh, canvas960×540; menu native bên trái **Play → Cài đặt → Hướng dẫn → Thoát**. Âm thanh nằm trong Cài đặt, Esc quay lại từng trang. Phiên bản này chỉ có Play dù đã có save; Play mở lượt mới, không xóa file lưu. Pause/ending vẫn dùng modal riêng. Ảnh `game/assets/ui/menu.png` tạo bằng ImageGen tích hợp theo mẫu được duyệt; [nguồn, prompt và bàn giao](ASSET_SPEC/15_MAIN_MENU_LOBBY_2026-11-06.md).

Kiểm tra lobby: build/core regression và `lwjgl3:storyDesktopTest` qua, A/B/C, 63 tương tác và 19.167 frame. Kiểm tra thứ tự bốn nút, không có Continue khi save tồn tại, năm kích thước cửa sổ, keyboard wrap/Play, click Play/Cài đặt/Hướng dẫn, thay đổi âm lượng và Esc qua từng cấp. File save trước/sau Play được so sánh nguyên byte. Ảnh thực tế: `game/lwjgl3/build/story-lobby-1280x720.png`, `story-lobby-960x540.png`, `story-lobby-800x600.png`, `story-lobby-settings-audio.png`.

Cập nhật 06/11/2026 — menu: áp dụng mẫu nền than và viền đồng cho khung menu giữa màn hình, tiêu đề “Tạm dừng” không có dòng tên phòng phía trên. Nút đang chọn có nền nâu, viền sáng và mũi tên pixel; footer có chọn lên/xuống, Enter và Esc. Trang hướng dẫn, âm thanh, xác nhận, menu chính và ending dùng chung kiểu khung, có vùng cuộn cho nội dung dài. Đưa drawable `DialogueFrame` sang `ui/PixelFrame` để dùng chung với hội thoại; không thêm dependency hoặc asset mạng.

Kiểm tra menu: build/core regression và `lwjgl3:storyDesktopTest` qua (63 tương tác, 19.167 frame, A/B/C). Ca mới kiểm tra menu ở năm kích thước cửa sổ, không có phụ đề tên phòng, khóa di chuyển, click Hướng dẫn/Âm thanh/xác nhận/Tiếp tục, phím chỉnh âm lượng/tắt tiếng/quay lại. Ảnh thực tế: `game/lwjgl3/build/story-pause-menu-800x600.png`, `story-pause-menu-960x540.png`, `story-pause-help-16x9.png`, `story-pause-audio-16x9.png`.

Cập nhật 06/11/2026 — khung hội thoại: áp dụng mẫu nền than, viền vàng đồng hai lớp, góc pixel, bảng tên gắn mép trên và footer Enter/Tiếp tục/Menu. Khung và biểu tượng tiếp tục vẽ bằng code, không thêm tài nguyên mạng hay dependency. Lựa chọn có màu focus cùng tông; lời dẫn không có người nói ẩn bảng tên. Luồng chính dùng vùng chữ 556 đơn vị × 3 hàng, giữ typewriter/phân trang và khóa input hiện có.

Kiểm tra thay đổi UI: build/core regression và `lwjgl3:storyDesktopTest` qua, gồm A/B/C, 63 tương tác, 19.131 frame. Ca mới xác minh chữ/nút nằm trong khung, bảng tên gắn mép, resize 640×480/1280×960/800×600/960×540/1280×720, chuột Hiện hết/Tiếp tục/Menu và pause/resume. Ảnh chụp thực tế nằm trong `game/lwjgl3/build/story-dialogue-trang-960x540.png` và `story-dialogue-trang-800x600.png`. `lwjgl3:desktopRegressionTest` của demo cũ dừng ở yêu cầu portrait hiển thị vì thiếu `portraits/student_placeholder.png` (file không có trong HEAD); không coi bộ kiểm tra này đã qua.

Hiện trạng sau ghép 24/10/2026: giữ bố trí 640×480, 20 bàn ghế, bàn giáo viên tách lớp và sprite/animation mới từ bản local; ghép 24 ảnh xem chi tiết theo trạng thái từ GitHub. Tên NPC luôn trắng, đồ vật hiện tên vàng khi tương tác. Camera bám là tùy chọn scene.followCamera, mặc định tắt. Các mốc bên dưới mô tả lịch sử trước lần ghép này.


Cập nhật 13/10/2026. Phạm vi: game truyện chức năng từ menu tới ending, có năm idle thử và nền phòng 304; tài nguyên nghe nhìn hoàn chỉnh bổ sung sau. Gameplay A/B và C cấu hình bật đã được kiểm chứng tự động trong runtime. Không gọi đây là bản nghiệm thu mỹ thuật/audio hoặc bản phát hành Windows.

Đã đọc CODEX.md, AGENTS/AGENTS.md, AGENTS/SDD.md, toàn bộ kịch bản/flow liên quan, tiến độ và guide cũ; khảo sát source/asset theo dependency. Giữ migration/dirty worktree có sẵn. CODEX.md và tài liệu nguồn trong AGENTS/ không bị sửa; không thêm dependency, không tạo art/audio giả, không commit/push/đổi remote.

Camera cập nhật 17/10: world viewport cố định 320×240, map lớn cuộn theo Linh và khóa ở mép, HUD640×480 cố định. Phòng 304 vẫn hiện trọn phòng; geometry các map rộng giữ nguyên. Sân sau trong demo regression dùng cùng tỉ lệ. Build, legacy desktop và story desktop qua; story có 67 tương tác E, 12.267 frame, đủ A/B/C; kiểm tra camera/HUD, chuyển phòng, pause và resize qua. Xem [ghi chú camera](ASSET_SPEC/14_FOLLOW_CAMERA_2026-10-17.md).

## Kết quả theo giai đoạn

1. Discovery: nền state/director/snapshot tồn tại nhưng app cũ chỉ chạy demo 305/306/sân sau; NPC chưa đổi theo story; chưa có full dialogue/notes/save/endings trong runtime.
2. Architecture: dùng lại AssetManager, Player collision, nearest selector, DialogueController/UI, GameState/StoryDirector/ProgressSnapshot. StorySession nối cùng một state qua bốn room; không thêm state/quest engine song song.
3. Implementation: 99 khối JSON nguyên văn, routing và choice/gate/callback; bốn scene logic/spawn/collision/NPC stage; menu/pause/notes/doc/objective/end/replay; local file save/load; TMX/skin/audio integration points và optional fallback.
4. Verification: build, core regression, legacy desktop và story desktop qua. Thực thi đủ 99 khối trong core (hai biến thể ALONE dùng fixture NPC vắng); 24 biến thể thứ tự điều tra; A/B/C qua OpenGL, 58 tương tác E đi tới bằng movement/collision, 14.300 frame.
5. Handover: ASSET_INTEGRATION_GUIDE.md đã viết lại theo source/config/asset thực tế, gồm các trường hợp cần sửa presentation Java, bảng thiếu và checklist chưa nghiệm thu asset.

## Trạng thái

DONE chỉ trong phạm vi và bằng chứng ghi tại hàng. PARTIAL còn phần code/nghiệm thu; BLOCKED_BY_ASSETS thiếu nghe nhìn; BLOCKED_BY_REQUIREMENTS chưa chốt specs; TODO chưa làm.

| Nhiệm vụ | Trạng thái | Phạm vi và bằng chứng |
|---|---|---|
| Full text/data C0→C6/A/B/C | DONE | 06/12/2026: 97 khối; source parity 552 strings, 388 beats, 367 text units; core regression không còn khối chưa chạy. Không tự sáng tác truyện. |
| Story progression/choice/quest objectives | DONE | StorySession + Director chạy trong GameScreen; đủ gate, hai thử loop, xác minh rút lui, mở lại có hủy, cassette-owned khác heard, confess/sign/warning/final. Core chạy 24 biến thể và mọi khối. |
| Ending A/B | DONE | A đầy đủ; B EARLY/HEARD/FULL, từ tủ và final; không chốt trước trial/evidence; source vật giữ/khóa/ra ngoài/trả chìa. A/B desktop qua. |
| Ending C | DONE | Mở khóa sau khi hoàn thành cả A và B; nút quay lại được chọn sẵn ở hộp xác nhận. Outro "Bàn cuối" (PR #10, 06/12/2026): tên Linh trên trang sổ, cả nhóm ra cửa, khung bàn cuối; Nga ở bàn cuối dùng `pose.seated`. Còn thiếu sprite tư thế ngồi thật (đang dùng hình thay thế). |
| Runtime screen/menu/pause/end/replay | DONE | Menu thực mở New Game; Enter còn giữ không advance C0. Ending UI và Replay skip callback qua keyboard; fresh replay bắt đầu C1-01. Pause/help giữa final choice giữ pending choice. |
| Player movement/input/collision | DONE | WASD/arrows, E/Enter/N/Esc theo mode, normalized/substeps, khóa modal/fade; legacy thin-wall/collision và mới đi tới 58 điểm E bằng runtime physics. Canvas/footprint tách asset. |
| Bốn room/door/spawn/interaction | DONE | 304/HALLWAY/GUARD_ROOM/CLASSROOM; geometry JSON cấu hình, 0,35 s fade, gate đúng story. TMX fixture real loader/renderer xác minh scale, Y, ID và missing-layer rejection. Đây là logic, chưa map final. |
| NPC ID/stage/presence | DONE | Config stage/room/event và x/y override; Đức bàn cuối trước confess, lớp sau đó, family chuyển tạm; nhóm ending ngoài cổng. Không thoại từ NPC vắng; app validate refs/slots. |
| Common DialogueUI/controller | DONE | Một UI, speaker/portrait optional, pagination/typewriter, keyboard/click commands, choices theo flags, callback one-shot, mandatory scene không bị Esc hủy. Legacy và story desktop qua. |
| Notes/document/transcript/objective/evidence | DONE | Data nguyên văn, knowledge lọc nội dung, xem lại không cấp chứng cứ, đóng bìa không tắt hiện tượng; N runtime + book/notes/core variants qua. Không có inventory/quest state trùng. |
| Save/load logic + UI | DONE | Save v2 một slot kèm backup trong thư mục người dùng; đọc được v1; Continue ưu tiên bản chính, chỉ dùng backup khi không có bản chính; quản lý/xóa bản lưu ở lobby có xác nhận. Từ chối file hỏng/vị trí sai/state mâu thuẫn. Chỉ lưu lúc khám phá ổn định, không lưu giữa thoại. |
| Asset manifest/cache/missing fallback | DONE | Required chỉ font + năm data/config file story; art optional. PNG/music/sound/atlas manager cấp app, grid/path/type/ref validation; cache/dispose legacy qua. Main gameplay bằng shapes/text không cần asset story. |
| TMX adapter | DONE | Import finite orthogonal32, collision/spawn/interactables/doors/npcs; logical geometry cập nhật cho routing/save; cache từng room/lượt. Fixture loader/renderer qua; map final ở hàng dưới. |
| UI skin integration | DONE | Code có style menu/body/speaker/HUD/choice và drawable menu/dialogue/HUD; optional skin thiếu vẫn hoạt động, atlas/font ownership giữ nguyên. Asset skin cuối chưa nghiệm thu ở hàng nghe nhìn. |
| Audio/MIX-01 pipeline | DONE | Runtime hỗ trợ nhiều clip/line, voice/FX riêng, ambience, footsteps theo displacement thực, pause/mute/duck; bản ghi băng C4-05 điều khiển nhịp phụ đề. Đã có nhạc lobby, âm nền theo phòng/hiện tượng và 22 hiệu ứng đang phát (PR #13, #14). Giấy phép âm thanh chưa xác nhận. Chưa nghiệm thu bằng tai. |
| Animation/portrait/document/props art | BLOCKED_BY_ASSETS | Avatar/canvas technical và named NPC fallback, đủ logic. Directional idle cuối/poses, portraits, giấy hình, props-state, FX-memories/ghế/bóng đầy đủ chưa có. Có 25 visual cue bindings cho pose/anchor/bóng/chụp/ghi/viết/memory/C; idle theo hướng người nói, pose.* hỗ trợ sheet. Có config scene/prop variants/document/menu images; chỉ cần asset và metadata chuẩn. |
| Nền bản đồ | PARTIAL | Dùng 8 ảnh nền PNG trong `game/assets/maps/`; va chạm, spawn và điểm tương tác lấy từ `config/story-world.json`. Các scene có slot TMX tùy chọn (`map.tmx.*`) nhưng chưa có file `.tmx` nào; adapter TMX vẫn có test bằng fixture. Cần test lại reachability mỗi khi thay ảnh hoặc va chạm. |
| Specs bộ art cuối | BLOCKED_BY_REQUIREMENTS | Frame layout/count/duration/anchor/size chưa chốt. SDD32×48 không biến thành số frame giả; guide phân biệt metadata demo và test canvas. |
| Mid-cutscene save/migration/multi-slot/autosave | TODO | Chưa nằm trong contract version1. Lưu stable exploration đủ resume lượt chơi; nếu mở rộng phải lưu cursor/giao dịch rõ, không serialize runtime graph. |
| Async loading cho asset lớn | TODO | Load đồng bộ hiện đủ cho fallback/bộ nhỏ; AssetManager.update loading screen khi cần, giữ ownership hiện tại. |
| Máy Windows thứ hai / Oracle21.0.11 | PARTIAL | Máy phát triển build/test bằng Oracle 21.0.11; build dừng nếu sai JDK. Gói `packageWinX64` chạy trên máy phát triển (05/12/2026), chưa thử trên máy thứ hai. |
| Đo thời lượng A với người chơi thật | TODO | Chưa đo mục tiêu15–20 phút; automated stepping không là phép đo nhịp đọc của người. |
| Visual presentation bindings | DONE | StoryVisuals đọc 25 cues; real GL đã kiểm tra ghost/record/memory/C seated và chạy sheet demo qua profile runtime. Visual placements chỉ vẽ, không đổi Player physics hoặc tiến trình. Document refs + invalid cue/anchor có regression. |
| Bàn giao code/asset | DONE | Guide A–G, path thật, bảng tồn tại/thiếu/tạm/unknown, instructions và các schema/config và phạm vi cần Java khi đổi loại hiệu ứng; checklist asset chưa đánh dấu qua. |

## Quyết định kiến trúc

- Kịch bản 1.0 ưu tiên khi SDD cũ khác; điều kiện/effect Java if/switch theo SDD, chữ/references/geometry/audio/assets bằng JSON. Không scripting engine/ECS/library mới.
- Save được bật theo yêu cầu mới, thay “không lưu” của nguồn. Data vẫn giữ chuỗi nguồn để parity; UI xác nhận về menu dùng thông báo có save mới. Slot cũ không bị xóa khi New Game.
- GameState là tiến trình duy nhất; phenomenon/flags/objectives/notes suy ra, không serialize textures/NPC/Player/Screen. Snapshot completed/milestone/npcStage/ownership được kiểm tra nhất quán.
- SIGN→WARNING là giao dịch liên tục; vật có thể được staging trước nhưng chỉ commit tại mốc đã chọn. Cảnh đang đọc không save hoặc cancel; caller không được tạo callback trùng.
- C có đủ nội dung, mặc định off. UI không đưa C trước full_ready/warning/final_prepared; hủy về đúng final menu.
- Runtime pixel1/Fit320×240 cho world, HUD640×480 riêng; camera theo Linh và dừng tại mép map. Geometry và footprint18×10/speed120 là cấu hình kỹ thuật test, không spec final đã duyệt. NPC positions theo stage, scene slots và transient family presence, không clone NPC state.
- Main app không còn demo305/306/backyard. DemoGameScreen chuyển sang regression source; lớp/assets demo cũ giữ để kiểm thử lịch sử. OpeningScreen cũ chưa được app gọi.
- Config có thể thêm NPC/prop thoại đơn giản bằng dialogue/requiredEvent và placements; action truyện quan trọng hoặc RoomId mới cần Java gates/tests. Pose/anchor/document/props/background/cue art đã có mapping config; hiệu ứng mới ngoài schema có thể cần Java presentation nhỏ, không viết lại logic truyện.

## Kiểm thử đã thực hiện

Lệnh tổng thể cuối (từ root), sau sửa fixture resize, trả exit 0: build/core/legacy desktop/story desktop đều qua. StoryDesktopTest cũng đã qua khi chạy riêng:
~~~powershell
$env:GRADLE_USER_HOME = "$PWD\.gradle-user-home"
.\game\gradlew.bat -p game --offline --no-daemon -g .gradle-user-home build :lwjgl3:desktopRegressionTest :lwjgl3:storyDesktopTest --console=plain
.\game\gradlew.bat -p game --offline --no-daemon -g .gradle-user-home :lwjgl3:storyDesktopTest --console=plain
node game/tools/check-story-source.mjs
~~~

- Core: 9 nhóm regression cũ + 8 foundation + PresentationChecks; A/B/C, strict gate, ticket/stale/cancel/one-shot, snapshots, notes/book, 24 biến thể, file persistence và load-to-A; 99/99 block coverage. C4-02-ALONE/C4-03-ALONE được test bằng world fixture loại Đức, không tuyên bố là đường canonical khi source đặt Đức ở304.
- Desktop legacy: nearest/ties/order, map round trip, animation/collision, modal/held input/pause/wardrobe, managed texture identity/dispose. Main lifecycle checks đã chuyển sang MenuScreen mới.
- Desktop story: A/B/C, 58 E interactions đạt bằng walking thật qua Player.update, 14.300 frames; New Game menu và held Enter; N; pause save; load; pause giữa băng giữ cursor và chưa cấp heard; help/back/resume ở final; Continue UI; Ending/replay skip UI; C cancel và default-off trong core.
- TMX: TmxMapLoader + Orthogonal renderer thật trên fixture XML không tileset; scale1/Y conversion/ID preservation và missing-spawns rejection. Chưa thử bốn map final/TSX vì thiếu asset.
- PNG UI được chụp và xem: game/lwjgl3/build/story-explore-16x9.png, story-final-choices-16x9.png, story-ending-4x3.png (800×600 thực). Đã sửa nhãn tràn mép và glyph mũi tên thiếu bằng chữ “Lên / xuống”. Đây là kiểm thử tự động + xem ảnh, không tuyên bố tự tay chơi hết game.
- Source parity read-only: 538 strings, 385 metadata beats, 364 text units, 99 blocks khớp nguồn; tool chỉ đọc source/data.

Môi trường: Temurin JDK21.0.12, Gradle wrapper9.8.0, gdx/FreeType1.14.2, LWJGL3.4.3. AGENTS yêu cầu Oracle21.0.11; chưa đổi dependency/vendor guard để test qua. Standard test không có JUnit; meaningful checks là Java regression/assertion và real OpenGL tasks.

## Các lỗi tìm thấy và đã xử lý

- Nền cũ chưa nối StoryDirector vào GameScreen: đã tích hợp cùng session/state/NPC/dialogue/events và all endings.
- Nested JSON placements bị JsonValue cast: đọc placement list rõ bằng LibGDX Json, có validation.
- Avatar/NPC slot chồng collision bàn cuối: sửa geometry và stage position, kiểm chứng reachability desktop.
- Enter còn giữ từ menu tác động C0: prime/suppress controls khi show/screen switch; test hold-menu-Enter qua.
- Label đồ vật tràn canvas và font thiếu glyph ↑↓: label bounded + tên rõ, UI dùng chữ hướng; PNG đã xem.
- Load thất bại do vị trí/map/skin có thể bỏ tài nguyên screen đang tạo: thêm cleanup trước khi báo lỗi; slot cũ và màn trước không bị replace trên requestLoad lỗi.
- Snapshot nhận tương quan milestone/ownership/npcStage/completed mâu thuẫn: bổ sung invariant và negative cases; invariant prepared kiểm tra evidence/warning, không bắt giữ chìa đã trả ở endingA/B.
- Regression cũ gọi OpeningScreen.onFinished đã không còn runtime: cập nhật sang app request/menu mới, giữ DemoGameScreen fixture.
- Test UI mở rộng bị cleanup che assertion; resize LWJGL thay Gdx.input, nên Replay/Continue không nhận input giả: cleanup chỉ file fixture đã tạo và khôi phục proxy sau resize. Không sửa nút runtime để “làm test qua”. Test cuối Replay skip/Continue qua.

## Giới hạn/rủi ro còn lại và bước tiếp

Không có lỗi nghiêm trọng đã biết làm kẹt các đường chơi đã kiểm chứng. Điều này không thay nghiệm thu bản đồ/art/audio mới: collision mới có thể làm NPC/object không tới được hoặc save cũ bị từ chối. File save ở working directory; chưa có migration sau thay geometry, không auto-correct vị trí hoặc xóa slot.

Presentation code đã nối profile riêng, pose, anchor, visual movement, state variants, document/menu images, ghost/memory/chair/camera/recording/phone fallback và skin chrome. Bố cục hiện là geometry kiểm thử; cần hiệu chỉnh config theo art/map thật. Skin/Music/Sound thật và final tileset/layer occlusion chưa nghiệm thu; DONE logic không có nghĩa đã nghe/nhìn bộ cuối.

Sau nhận asset: xác nhận thông số → đăng ký manifest/config → import TMX theo IDs/spawns → link animations/portraits/skin/audio → hiệu chỉnh visual bindings trong story-visuals.json → chạy các regression và toàn bộ đường A/B/C/tắt âm/save-load → xem PNG/nghe thật → nghiệm thu Oracle21.0.11 và Windows máy thứ hai → đo thời lượng. Chi tiết tại ASSET_INTEGRATION_GUIDE.md.

## Lượt hoàn thiện điểm ghép nghe nhìn (11/10/2026)

Đã bổ sung config/story-visuals.json, document/menu/effect manifest entries; mở schema pose.*, canvas/anchor/footprint riêng NPC, background/prop variants. Tài liệu xem lần đầu và xem lại dùng cùng DOC-* lookup; không cấp chứng cứ khi đọc lại. Audio một nhịp nhiều clip và footsteps từ displacement, backend test không cần clip thật. Snapshot version1 và nội dung nguồn giữ nguyên. Core/backend đã kiểm tra concurrent clips, MIX-01, pause/mute/restore, bước chân và borrowed ownership.

Sửa lỗi tìm thấy khi mở rộng: animation profile dùng cadence theo speed của profile thay vì tốc độ demo220; footprint NPC được validate riêng; alpha marker của bóng không còn trắng đục; cleanup view/menu khi nạp metadata/art lỗi, New Game báo lỗi trên menu đang có; load từ vị trí NPC chiếm bị từ chối và giữ màn trước. Xem PNG thấy world header/controls trùng HUD thoại: chỉ vẽ world HUD lúc khám phá. Bóng không gắn nhãn tên trước cảnh nhận diện. Kiểm chứng cuối sau các sửa này được ghi ở mục kiểm thử; không có commit/push.

Kiểm chứng cuối lượt bổ sung: lệnh build + desktopRegressionTest + storyDesktopTest trả exit0 sau sửa HUD/load/cadence. Core 99/99 khối, 24 biến thể vẫn qua; PresentationChecks qua; desktop 58 tương tác E, 14.300 frames và các assertion ghost/record/memory/C seated qua. Ảnh final choices16:9 và ending4:3 đã xem lại, world HUD không còn chồng HUD thoại. Source parity 538/385/364/99 qua. Chưa có clip/skin/map/art cuối để nghiệm thu bằng tai hoặc trên máy thứ hai.

## Tích hợp thay đổi từ remote (13/10/2026)

Đã xử lý xung đột giữa bản `FULL` chuyển project vào `game/` và các cập nhật trên `origin/main`. Giữ một hệ thống `com.room304.dialogue`; chuyển ba lựa chọn và tám câu thoại Trang sang JSON mẫu trong `game/assets/dialogue/`, giữ nguyên nội dung được đóng góp. Hai nhánh hỏi quay lại menu, nhánh cuối đóng hội thoại. Đây là mẫu của `DemoGameScreen` trong regression, không thay nội dung truyện chính.

Ghép tên Linh và bảng tên vào màn demo, dùng chiều cao sprite thực tế, đường dẫn font từ catalog và giải phóng tài nguyên tại renderer. Input mẫu thống nhất W/S hoặc phím hướng để chọn, F/Enter để xác nhận. Regression kiểm tra hai nhánh hỏi, quay lại menu, lựa chọn thoát, khóa di chuyển và bật/tắt bảng tên. Các lớp `vn.room304.game` ngoài project không được khôi phục sau migration.

Kiểm chứng trên Windows 11 với Temurin JDK 21.0.12.1 và Gradle Wrapper 9.8.0: `build :lwjgl3:desktopRegressionTest :lwjgl3:storyDesktopTest` trả exit 0. Core đạt 99/99 khối; desktop A/B/C, lưu/đọc, 58 tương tác E và 14.300 frame qua. `node game/tools/check-story-source.mjs` vẫn đạt 538 chuỗi, 385 nhịp, 364 đơn vị thoại và 99 khối. Đã xem ảnh `game/lwjgl3/build/dialogue-checks/dialogue-choices.png`: đủ ba nút, chữ tiếng Việt trong canvas. Review độc lập không tìm thấy lỗi cần sửa trong phần ghép renderer/input/Player/màn demo. Chưa xác minh Oracle JDK 21.0.11 hoặc bộ art/audio cuối.

## Nhập asset thử và bố cục phòng 304 (13/10/2026)

Đã đọc toàn bộ Markdown trong ASSET_SPEC, kiểm sáu PNG nguồn và nhập đúng những ảnh đã nhận. Linh/Đức/Trang có sáu frame idle 32×32, 0,15 giây/frame; bà Năm/Hùng có ảnh tĩnh 32×32 dùng idle một frame, 1 giây/frame. Tên runtime chuẩn `sprites/<id>/idle_down.png`, profile/manifest và Nearest đã nối; vùng chân 18×10 và tốc độ 120 giữ nguyên. Nguồn trong `ASSET_SPEC/added_asset/` giữ nguyên byte; hướng khác/walk/pose và Nga chưa có vẫn dùng fallback, không tạo thêm asset thiếu.

Phòng PNG 640×480 nguồn được chỉnh bằng imagegen theo yêu cầu: bỏ khung đen lớn, tám bàn thường chia hai dãy đôi/hai hàng; lối giữa 101 px, lối ngang 65 px. Theo yêu cầu tiếp theo, nền đã được vẽ lại theo artstyle nguồn và xuất PNG RGBA kín đúng 640×480 ở 1×, lọc Nearest. Bố cục, geometry, điểm tương tác và vị trí NPC đã nhập giữ nguyên; ID, điều kiện và chuỗi truyện, phiên bản snapshot giữ nguyên. Nền kín chuyển ánh lạnh trong 300 ms, tên nhân vật vẫn hiển thị với sprite thật. Metadata/checksum/prompt/công cụ xuất/bảng bounds và giới hạn ở [biên bản nhập](ASSET_SPEC/09_IMPORTED_ASSETS_2026-10-13.md).

Build và core regression qua; desktop demo của đợt nhập đầu qua. Bản nền 640×480 cuối đã chạy lại build và desktop truyện: năm sheet đúng frame/filter/profile, khóa kích thước nền 640×480 cùng Nearest, 58 tương tác E bằng walking/collision, 11.774 frame, A/B/C, pause/notes/menu/replay và disk save/load. Toàn bộ 307.200 pixel nền có alpha 255; đã xem bản 1× và 2× Nearest, sai lệch vị trí đồ vật 0–2 px so với geometry đã nhập. Pixel nền (330,190) đổi RGB `[103,70,46]` → `[77,61,46]` sau 0,4 giây mà progress không đổi. Đã xem hai PNG trung tính/lạnh của năm nhân vật trong phòng; kiểm tra khớp nguồn sau tích hợp vẫn đạt 538 chuỗi, 385 nhịp, 364 đơn vị thoại và 99 khối. Dùng Temurin 21.0.12.1 trên Windows 11, chưa nghiệm thu Oracle 21.0.11 hoặc art/audio cuối. Các checkbox sản xuất trong ASSET_SPEC giữ mở vì bộ nhân vật thử và các asset thiếu chưa đạt quy cách sản xuất đầy đủ.
