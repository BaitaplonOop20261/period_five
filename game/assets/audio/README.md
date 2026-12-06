# Âm thanh

Các thư mục hiện chỉ có `.gitkeep` để Git giữ thư mục trống. Chưa có asset âm thanh.

## C0-01: nền trường sau giờ học

Thêm hai file OGG Vorbis vào `ambience/` theo đúng tên dưới đây rồi khởi động lại game. `OpeningAmbience` tự nạp từng file nếu tồn tại; thiếu một hoặc cả hai file vẫn chơi được và không báo lỗi.

| Đường dẫn tính từ `game/assets/` | Nội dung | Âm lượng trong game |
| --- | --- | --- |
| `audio/ambience/school_birds.ogg` | Chim ngoài sân trường, nhẹ, tự nhiên | 15% |
| `audio/ambience/school_distant_voices.ogg` | Vài người nói chuyện rất xa, không nghe rõ lời | 8% |

Cả hai file phát lặp, vào nhẹ trong 2 giây khi chọn **Bắt đầu**, dừng khi rời mở màn để vào cảnh chơi hoặc về menu; pause/resume theo ứng dụng. Âm thanh trong cảnh chơi sẽ được bổ sung ở task sau. Chuẩn bị loop liền mạch, không có khoảng lặng hay tiếng bật ở điểm nối, âm lượng nguồn cân bằng và không clipping. Khi có asset thật, nghe thử rồi chỉnh mức trong `game/core/src/main/java/com/room304/audio/OpeningAmbience.java` nếu cần.

Không dùng nhạc, tiếng điểm danh, tiếng khóc, tiếng ghế kéo hoặc hội thoại có nghĩa trong C0-01. Nội dung cốt truyện luôn đọc được trên màn hình dù chưa có âm thanh.

## Sound effects

`sfx/` dành cho các hiệu ứng đơn lẻ ở các cảnh sau. C0-01 chưa sử dụng thư mục này. Chỉ thêm asset và nối mã phát khi triển khai cảnh tương ứng; không tự phát tiếng click hoặc hiệu ứng kinh dị ở đoạn mở màn.

Khi bổ sung asset từ bên ngoài, ghi nguồn, giấy phép và credit ở đây. Không cần sửa `game/assets/assets.txt` bằng tay: Gradle sinh lại danh sách khi build.

## Added SFX

These files were supplied from the user's local Downloads folder. The original
download pages and licenses were not included; confirm permission and attribution
before redistributing the game.

| Asset | Supplied filename | License |
| --- | --- | --- |
| `sfx_school_bell_normal.mp3` | `tieng_chuong_truong_hoc_ngan-www_tiengdong_com.mp3` | Not provided |
| `sfx_footsteps_distant.mp3` | `dragon-studio-footsteps-on-wood-397989.mp3` | Not provided |
| `sfx_lock_double.mp3` | `tieng_khoa_cua-www_tiengdong_com.mp3` | Not provided |
| `sfx_running.mp3` | `tieng_chay_cham-www_tiengdong_com.mp3` | Not provided |
| `sfx_button_press.mp3` | `tieng_bip_khi_nhan_nut_1_tieng-www_tiengdong_com.mp3` | Not provided |
| `sfx_page_turn.mp3` | `Am_thanh_chuyen_trang-www_tiengdong_com.mp3` | Not provided |
| `sfx_writing.mp3` | `tieng_dung_but_may_viet_cham-www_tiengdong_com.mp3` | Not provided |
| `sfx_gate_open.mp3` | First 4.5 seconds of `tieng_mo_cua_sat_nha_xuong_va_tieng_buoc_chan_di-www_tiengdong_com.mp3` | Not provided |
| `sfx_key_insert_turn.mp3` | `tieng_khoa_cua-www_tiengdong_com.mp3` | Not provided |

`sfx_key_insert_turn.mp3` is used for the key insertion/turning action while
locking the register in C3-02 and ending B. The clip is 2.32 seconds; its
original download page and license were not supplied.

## Ambience Still Needed

These ambience assets are referenced by the audio design but are not present
in the repository or the supplied Downloads folder:

| Asset | Intended sound | Intended scenes |
| --- | --- | --- |
| `audio/ambience/school_birds.ogg` | Light birds with very distant, indistinct school ambience | Opening and ordinary school scenes before the register haunting; return after the register is locked |
| `audio/ambience/wind.ogg` | Subtle wind for the anomalous atmosphere, not a musical sting | Active-haunting scenes after C1-04 |

The old `school_distant_voices.ogg` manifest slot is not a separate mix in the
current audio design; the school ambience is intended as one combined loop.
Neither ambience is bound in `story-audio.json` until a real, licensed audio
file is supplied.
