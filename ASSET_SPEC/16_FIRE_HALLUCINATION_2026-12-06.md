# Ảo giác cháy ở hành lang — 06/12/2026

Đoạn đầu game thay vòng lặp cầu thang (vạch phấn, vệt tay vịn, tầng hai) bằng ảo giác cháy:

1. Ở C1-04, khi thấy bóng Nga ở bàn cuối, Linh ngất (hiệu ứng `faint`: tối dần tới đen).
2. Linh tỉnh giữa hành lang tầng ba (hiệu ứng `wake`: đen mở dần, viền tối giữ suốt C2-01). Cả hành lang đang cháy, chỉ Linh và Trang thấy.
3. Trang đứng cạnh tủ bình cứu hỏa (`fire.cabinet`). Lấy bình xong, người chơi tự dập đám lửa chặn cầu thang bằng minigame C2-02.
4. Cầu thang dẫn thẳng xuống sảnh tầng trệt; không còn SECOND_FLOOR.

Lửa là **lớp vẽ trên MAP-HALL** (`story-world.json` → scene HALLWAY → mảng `fires`): dọc chân tường, leo lên cửa các lớp 301–304 và bậu cửa sổ, rải trên sàn, kèm khói bốc từ từng ngọn, tàn lửa và một lớp khói đen đặc dưới trần. Lửa hiện từ `fire_woke` tới `duc_met`. Minigame chỉ dập ba ngọn có `"stairs": true` (đám lớn và hai bên cầu thang); phần còn lại cháy tiếp cho tới khi bà Năm bác bỏ đám cháy, nên Linh và Trang xuống phòng bảo vệ để báo sơ tán. Không có bản đồ cháy, không vẽ nạn nhân hay cảnh giải cứu. Ánh cam phủ khung dao động chậm, không nhấp nháy nhanh (MIX-01).

## Asset tạm (PROPOSED)

Lửa, khói và hai tiếng do `game/tools/make-fire-art.py` sinh ra theo seed cố định; chạy lại script sẽ ghi đè cùng file. Đây là hình/âm tự tạo, không lấy từ nguồn ngoài.

Từ 07/12/2026, tủ và bình cứu hỏa dùng hai ảnh do người dùng gửi trong phiên làm việc (`game/tools/art-source/fire/extinguisher_source.png`, `fire_cabinet_source.jpg`). `game/tools/import-fire-props.py` cắt và thu nhỏ hai ảnh này thành sprite tủ đầy/trống, hai ảnh cận cảnh và bình trong minigame; bản tủ trống được vẽ lại từ ảnh tủ đầy (che bình, thêm móc trống). Hai ảnh cận cảnh tủ mở/đóng khi bình còn trong tủ lấy từ hai ảnh người dùng gửi cùng ngày (`fire_cabinet_open_inspection_source.png`, `fire_cabinet_closed_inspection_source.png`), được tách khỏi nền đen. **Nguồn gốc và giấy phép của các ảnh gốc chưa được xác nhận**; người gửi cần bổ sung trước khi phát hành.

| ID | File (dưới `game/assets/`) | Quy cách | Dùng ở |
| --- | --- | --- | --- |
| fx.fire.small | effects/fire_small.png | 6 khung 24×36, 0,11 s | Lửa nhỏ dọc hành lang |
| fx.fire.large | effects/fire_large.png | 6 khung 80×72, 0,12 s | Đám lửa chặn cầu thang; cận cảnh minigame |
| fx.smoke | effects/smoke.png | 4 khung 32×32, 0,2 s (dùng từng khung làm hình cụm khói) | Khói bốc từ mỗi ngọn lửa ở hành lang và trong minigame |
| prop.fire_cabinet / prop.fire_cabinet_empty | sprites/props/fire_cabinet*.png | 30×50 (import-fire-props.py) | Tủ bình cứu hỏa đầy/trống |
| inspection.fire_cabinet | ui/inspection/fire_cabinet.png | 716×1298 RGBA (import-fire-props.py) | Cận cảnh tủ **đóng** cửa kính, bình bên trong, nền trong suốt như `inspection.crate`; dùng ngoài ảo giác (từ `fire_cabinet_closed_inspection_source.png`) |
| inspection.fire_cabinet_open | ui/inspection/fire_cabinet_open.png | 996×980 RGBA (import-fire-props.py) | Cận cảnh tủ **mở**, bình còn bên trong; chỉ khi hành lang đang cháy và Linh chưa lấy bình (từ `fire_cabinet_open_inspection_source.png`) |
| inspection.fire_cabinet_empty | ui/inspection/fire_cabinet_empty.png | RGBA (import-fire-props.py) | Cận cảnh tủ trống trên mảng tường hành lang |
| prop.extinguisher | sprites/props/extinguisher.png | cao 76, rộng theo tỉ lệ ảnh, hiện 31×76 (import-fire-props.py) | Bình trong minigame; ảnh không có vòi (từ 07/12/2026), vòi do `FireExtinguishView` vẽ từ miệng van |
| sfx.fire.crackle | audio/sfx/sfx_fire_crackle.wav | WAV PCM16 mono 44,1 kHz, loop | Lửa cháy khi ảo giác còn |
| sfx.extinguisher.spray | audio/sfx/sfx_extinguisher_spray.wav | WAV PCM16 mono 44,1 kHz, loop | Khi giữ Space |

Họa sĩ có thể thay từng file, miễn giữ ID, kích thước khung và số khung trong `asset-manifest.json` (hoặc sửa manifest cùng lúc).

## Minigame dập lửa (C2-02)

Cận cảnh cầu thang cắt từ `map.story.hallway`, ba cụm lửa trái/giữa/phải. E rút chốt; WASD/phím mũi tên đưa vòi; giữ Space để xịt. Chỉ xịt vào **gốc** lửa (dải thấp) mới làm cụm đó nhỏ dần; xịt vào ngọn không có tác dụng. Từ 07/12/2026 có thanh oxi 25 giây (giữa trên màn hình) chạy cả lúc đi trong hành lang cháy lẫn trong minigame, và giảm 1/3 tốc độ khi đọc thoại hay xem cận cảnh; hết oxi là màn Game Over "Ngạt khói" với Thử lại / Về menu.

## Sau ảo giác (C3-01-HALL)

Tủ chỉ trống từ lúc lấy bình (`extinguisher_taken`) tới khi gặp bà Năm (`duc_met`). Sau C3-01, Linh dẫn Trang, Đức và bà Năm từ phòng bảo vệ lên tầng ba; nhóm đi theo vệt chân Linh, qua cửa thì Linh vào trước rồi từng người lần lượt bước vào. Lên tới nơi chạy cảnh C3-01-HALL: hành lang không cháy, Linh tự đi tới tủ (cue `walk.auto`, dừng bên trái tủ để tủ không bị che), thấy bình nguyên và xác nhận ảo giác (`fire_disproved`). Từ đó nhấn E vào tủ chỉ ra câu `RE-FIRE-CABINET` kèm cận cảnh tủ đầy. C2-05-MAIN đã bỏ.

NPC hiện chỉ có `idle.down` nên khi đi theo Linh họ trượt theo hình đứng; cần sprite đi bốn hướng cho Trang, Đức, bà Năm, và `idle.up` (quay lưng) cho bà Năm ở cảnh thử cổng C3-02 (đổi `endPose` cue `C3-02-MAIN-D07` khi có).

## Không còn dùng

`audio.fx.chalk` (vạch phấn) và `audio.fx.knock_three` (tiếng gõ cuối hành lang) không còn cue trong flow. Overlay vạch phấn/vệt tay vịn, các object `chalk.left`, `chalk.right`, `rail.trace` và scene SECOND_FLOOR đã bỏ khỏi runtime.
