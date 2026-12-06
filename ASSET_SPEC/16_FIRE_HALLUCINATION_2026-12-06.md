# Ảo giác cháy ở hành lang — 06/12/2026

Đoạn đầu game thay vòng lặp cầu thang (vạch phấn, vệt tay vịn, tầng hai) bằng ảo giác cháy:

1. Ở C1-04, khi thấy bóng Nga ở bàn cuối, Linh ngất (hiệu ứng `faint`: tối dần tới đen).
2. Linh tỉnh giữa hành lang tầng ba (hiệu ứng `wake`: đen mở dần, viền tối giữ suốt C2-01). Cả hành lang đang cháy, chỉ Linh và Trang thấy.
3. Trang đứng cạnh tủ bình cứu hỏa (`fire.cabinet`). Lấy bình xong, người chơi tự dập đám lửa chặn cầu thang bằng minigame C2-02.
4. Cầu thang dẫn thẳng xuống sảnh tầng trệt; không còn SECOND_FLOOR.

Lửa là **lớp vẽ trên MAP-HALL** (`story-world.json` → scene HALLWAY → mảng `fires`), chỉ hiện khi `fire_woke` và chưa `fire_out`. Không có bản đồ cháy, không vẽ nạn nhân hay cảnh giải cứu. Ánh cam phủ khung dao động chậm, không nhấp nháy nhanh (MIX-01).

## Asset tạm (PROPOSED)

Tất cả do `game/tools/make-fire-art.py` sinh ra theo seed cố định; chạy lại script sẽ ghi đè cùng file. Đây là hình/âm tự tạo, không lấy từ nguồn ngoài.

| ID | File (dưới `game/assets/`) | Quy cách | Dùng ở |
| --- | --- | --- | --- |
| fx.fire.small | effects/fire_small.png | 6 khung 24×36, 0,11 s | Lửa nhỏ dọc hành lang |
| fx.fire.large | effects/fire_large.png | 6 khung 80×72, 0,12 s | Đám lửa chặn cầu thang; cận cảnh minigame |
| prop.fire_cabinet / prop.fire_cabinet_empty | sprites/props/fire_cabinet*.png | 30×42 | Tủ bình cứu hỏa đầy/trống |
| inspection.fire_cabinet / inspection.fire_cabinet_empty | ui/inspection/fire_cabinet*.png | 480×320 RGBA | Cận cảnh khi nhấn E |
| prop.extinguisher | sprites/props/extinguisher.png | 20×40 | Bình trong minigame |
| sfx.fire.crackle | audio/sfx/sfx_fire_crackle.wav | WAV PCM16 mono 44,1 kHz, loop | Lửa cháy khi ảo giác còn |
| sfx.extinguisher.spray | audio/sfx/sfx_extinguisher_spray.wav | WAV PCM16 mono 44,1 kHz, loop | Khi giữ Space |

Họa sĩ có thể thay từng file, miễn giữ ID, kích thước khung và số khung trong `asset-manifest.json` (hoặc sửa manifest cùng lúc).

## Minigame dập lửa (C2-02)

Cận cảnh cầu thang cắt từ `map.story.hallway`, ba cụm lửa trái/giữa/phải. E rút chốt; WASD/phím mũi tên đưa vòi; giữ Space để xịt. Chỉ xịt vào **gốc** lửa (dải thấp) mới làm cụm đó nhỏ dần; xịt vào ngọn không có tác dụng. Không hẹn giờ, không thua.

## Không còn dùng

`audio.fx.chalk` (vạch phấn) và `audio.fx.knock_three` (tiếng gõ cuối hành lang) không còn cue trong flow. Overlay vạch phấn/vệt tay vịn, các object `chalk.left`, `chalk.right`, `rail.trace` và scene SECOND_FLOOR đã bỏ khỏi runtime.
