# Âm thanh

Đa số file âm thanh là tùy chọn (`"required": false` trong `config/asset-manifest.json`): thiếu file thì game vẫn chạy và nội dung vẫn đọc được trên màn hình. Hai file của cảnh cassette C4-05 là bắt buộc (`sfx.cassette.jam`, `audio.cassette.recording`). File có mặt nhưng sai định dạng sẽ báo lỗi rõ.

- **Nhạc lobby:** `MenuScreen` phát `audio.menu`.
- **Âm nền theo phòng:** mục `ambience` trong `config/story-audio.json` gắn mỗi cặp `PHÒNG/HIỆN_TƯỢNG` với một loop. Hiện `ACTIVE` dùng `audio.wind`, các trạng thái khác dùng `audio.school.birds`.
- **Hiệu ứng trong truyện:** mục `bindings` gắn từng cue (mã dòng thoại) với một asset; `StoryAudio` phát và dừng theo story. Mọi binding đều dùng kênh `fx`; kênh `voice` được hỗ trợ nhưng chưa có lồng tiếng.
- **Bản ghi băng C4-05:** `cassetteRecording` phát `audio.cassette.recording`; phụ đề cảnh nghe băng chạy theo vị trí của file này.
- **Gọi từ Java:** tiếng bước chân phát theo quãng đường Linh đi thực tế (`footsteps`). `fireLoop` (`sfx.fire.crackle`) phát trong ảo giác cháy ở hành lang và trong minigame dập lửa. Ngoài minigame, đám cháy thật ở ending C (C-03 đến C-05) dùng `realFireLoop` (`sfx.fire.real`). `breathLoop` chạy khi oxi dưới 30% ở C2 và C-04. Trong minigame dập lửa, giữ Space thì lặp `sprayLoop` (`sfx.extinguisher.spray`). Trong ảo giác cháy ở hành lang, `fireDoorLoop` phát tiếng đập cửa và tiếng khóc từ phòng 304 song song với tiếng lửa. Nó chạy từ lúc Linh tỉnh dậy giữa đám cháy, tiếp tục khi mới dập được lửa cầu thang và dừng khi Linh rời hành lang, ngạt khói hoặc ảo giác kết thúc.

Không cần sửa `game/assets/assets.txt` bằng tay: Gradle sinh lại danh sách khi build.

## Nguồn và giấy phép

Mỗi file đưa vào game phải ghi nguồn, giấy phép và credit trong bảng này. Bảng được lập ngày 06/12/2026 từ lịch sử Git, tên file gốc người thêm đã ghi lại, và metadata trong file. **Chưa file nào được xác nhận giấy phép**, trừ hai file tự tạo cho ảo giác cháy (06/12/2026). Người đã thêm file cần điền cột Giấy phép trước khi phát hành bản nộp, hoặc thay file bằng âm thanh có giấy phép rõ.

Cột "Dùng ở" ghi "Chưa dùng" khi không có cue, mục cấu hình hay code nào phát file đó.

### Nhạc, âm nền và bản ghi

| File (tính từ `game/assets/`) | ID asset | Dùng ở | Thêm bởi | Nguồn | Giấy phép |
| --- | --- | --- | --- | --- | --- |
| `audio/ambience/menu.mp3` | `audio.menu` | Nhạc lobby | thangpd2k7 `694b851` | Chưa ghi | Chưa xác nhận |
| `audio/ambience/school_birds.ogg` | `audio.school.birds` | Âm nền mọi phòng khi không có hiện tượng | thangpd2k7 `e20dcc7` | Chưa ghi | Chưa xác nhận |
| `audio/ambience/wind.ogg` | `audio.wind` | Âm nền mọi phòng khi hiện tượng `ACTIVE` | thangpd2k7 `e20dcc7` | Chưa ghi | Chưa xác nhận |
| `audio/ambience/school_distant_voices.ogg` | `audio.school.voices` | Chưa dùng (chỉ `OpeningAmbience` nạp, `OpeningScreen` không được runtime khởi tạo) | thangpd2k7 `e20dcc7` | Chưa ghi | Chưa xác nhận |
| `audio/tape/cassette_record_audio.wav` | `audio.cassette.recording` | Bản ghi băng C4-05 | long `ac7c7e8` | Chưa ghi | Chưa xác nhận |
| `audio/voice/call.wav` | `audio.voice.call` | Giọng điểm danh: “Nguyễn Thu Nga.” (`C1-04`, `C5-06`, `C6-01`, `B-02`) | Người dùng cung cấp | Bản thu nhóm | Chưa xác nhận |
| `audio/voice/nga_stayed.wav` | `audio.voice.nga_stayed` | Nga: “Thầy bảo em ở lại.” (`C5-04-CONFESS`) | Người dùng cung cấp | Bản thu nhóm | Chưa xác nhận |
| `audio/voice/nga_present.wav` | `audio.voice.nga_present` | Nga ở Ending A: “Có.” (`A-01`) | Người dùng cung cấp | Bản thu nhóm | Chưa xác nhận |
| `audio/voice/linh_present.wav` | (đã bỏ khỏi manifest) | Không còn dùng: ending C cũ “Người trả lời thay” đã bỏ (08/12/2026) | Người dùng cung cấp | Bản thu nhóm | Chưa xác nhận |
| `audio/voice/enough.wav` | (đã bỏ khỏi manifest) | Không còn dùng: ending C cũ đã bỏ (08/12/2026) | Người dùng cung cấp | Bản thu nhóm | Chưa xác nhận |
| `audio/tape/sideb_d02_hung_call.wav` | `audio.tape.sideb_d02` | Mặt B: Thầy Hùng gọi Nga (`C4-05-SIDEB-TAPE-D02`) | Người dùng cung cấp | Bản thu nhóm | Chưa xác nhận |
| `audio/tape/sideb_d03_nga_reply.wav` | `audio.tape.sideb_d03` | Mặt B: Nga trả lời ngoài cửa cháy (`C4-05-SIDEB-TAPE-D03`) | Người dùng cung cấp | Bản thu nhóm | Chưa xác nhận |
| `audio/tape/sideb_d04_hung_promise.wav` | `audio.tape.sideb_d04` | Mặt B: Thầy Hùng dặn ở yên (`C4-05-SIDEB-TAPE-D04`) | Người dùng cung cấp | Bản thu nhóm | Chưa xác nhận |
| `audio/tape/sideb_d07_nga_wait.wav` | `audio.tape.sideb_d07` | Mặt B: Nga hỏi “Thầy ơi?… Thầy lên chưa ạ?” (`C4-05-SIDEB-TAPE-D07`) | Người dùng cung cấp | Bản thu nhóm | Chưa xác nhận |
| `audio/tape/sideb_d09_nga_last.wav` | `audio.tape.sideb_d09` | Mặt B: Nga câu cuối trước khi tắt băng (`C4-05-SIDEB-TAPE-D09`) | Người dùng cung cấp | Bản thu nhóm | Chưa xác nhận |

### Hiệu ứng

| File (tính từ `game/assets/`) | ID asset | Dùng ở | Thêm bởi | Nguồn | Giấy phép |
| --- | --- | --- | --- | --- | --- |
| `audio/sfx/cassette_ket.wav` | `sfx.cassette.jam` | Băng kẹt khi phát thử (C4-05) | long `ac7c7e8` | Chưa ghi | Chưa xác nhận |
| `audio/sfx/roll_call_bell.mp3` | `sfx.rollcall.bell` | Chuông điểm danh ma (C1-04) | thangpd2k7 `eaccb5e` | Chưa ghi | Chưa xác nhận |
| `audio/sfx/sfx_school_bell_normal.mp3` | `sfx.school.bell.normal` | Chuông trường (Ending A) | thangpd2k7 `a5a7c24` | TiengDong.com, file gốc `tieng_chuong_truong_hoc_ngan` | Chưa xác nhận |
| `audio/sfx/sfx_battery_lid.mp3` | `sfx.battery.lid` | Nắp pin máy cassette | thangpd2k7 `694b851` | Chưa ghi | Chưa xác nhận |
| `audio/sfx/sfx_button_press.mp3` | `sfx.button.press` | Nút máy cassette, máy ghi | thangpd2k7 `ab243ac` | TiengDong.com, file gốc `tieng_bip_khi_nhan_nut_1_tieng` | Chưa xác nhận |
| `audio/sfx/sfx_camera.mp3` | `sfx.camera` | Chụp ảnh | thangpd2k7 `694b851` | Tag trong file: TiengDong.com | Chưa xác nhận |
| `audio/sfx/sfx_chair.mp3` | `sfx.chair` | Ghế kéo (C4-05, C5-05-DENY-E17, C-03-MAIN-E07) | thangpd2k7 `eaccb5e` | Chưa ghi | Chưa xác nhận |
| `audio/sfx/sfx_chalk.mp3` | `sfx.chalk` | Chưa dùng (bỏ minigame phấn 06/12/2026) | thangpd2k7 `694b851` | Chưa ghi | Chưa xác nhận |
| `audio/sfx/sfx_door_open.wav` | `sfx.door.open` | Mở cửa (C0-03, C2-04) | thangpd2k7 `2a8aea5` | Chưa ghi | Chưa xác nhận |
| `audio/sfx/sfx_footstep.mp3` | `sfx.footstep` | Bước chân Linh | thangpd2k7 `694b851` | Chưa ghi | Chưa xác nhận |
| `audio/sfx/sfx_footsteps_distant.mp3` | `sfx.footstep.distant` | Bước chân xa dần trên mặt B (C4-05-SIDEB-TAPE-E05) | thangpd2k7 `a5a7c24` | File gốc `dragon-studio-footsteps-on-wood-397989` | Chưa xác nhận |
| `audio/sfx/sfx_gate_open.mp3` | `sfx.gate.open` | Mở cổng (C3-02, Ending B, C-05-MAIN-E01) | thangpd2k7 `ab243ac` | TiengDong.com, 4,5 giây đầu của `tieng_mo_cua_sat_nha_xuong_va_tieng_buoc_chan_di` | Chưa xác nhận |
| `audio/sfx/sfx_key.wav` | `sfx.key` | Chìa khóa | thangpd2k7 `2a8aea5` | Chưa ghi | Chưa xác nhận |
| `audio/sfx/sfx_key_insert_turn.mp3` | `sfx.key.insert.turn` | Tra chìa, khóa tủ (C3-02, Ending B) | thangpd2k7 `ec7796f` | TiengDong.com, file gốc `tieng_khoa_cua` | Chưa xác nhận |
| `audio/sfx/sfx_key_rattle.wav` | `sfx.key.rattle` | Chùm chìa lắc (Ending B, C-04-GATE-D01) | thangpd2k7 `2a8aea5` | Chưa ghi | Chưa xác nhận |
| `audio/sfx/sfx_knock_one.mp3` | `sfx.knock.one` | Gõ cửa một tiếng (C3-04) | thangpd2k7 `694b851` | Chưa ghi | Chưa xác nhận |
| `audio/sfx/dap_cua_keu_gao.wav` | `sfx.fire.door` | Tiếng đập cửa và tiếng khóc lặp trong ảo giác cháy ở hành lang 304 | Người dùng cung cấp | File WAV gốc `dap_cua_keu_gao.wav` | Chưa xác nhận |
| `audio/sfx/sfx_message.wav` | `sfx.message` | Tin nhắn điện thoại | thangpd2k7 `2a8aea5` | Chưa ghi | Chưa xác nhận |
| `audio/sfx/sfx_page_turn.mp3` | `sfx.page.turn` | Lật trang sổ | thangpd2k7 `ab243ac` | TiengDong.com, file gốc `Am_thanh_chuyen_trang` | Chưa xác nhận |
| `audio/sfx/sfx_paper.mp3` | `sfx.paper` | Giấy tờ | thangpd2k7 `eaccb5e` | Tag trong file: TiengDong.com | Chưa xác nhận |
| `audio/sfx/sfx_phone.mp3` | `sfx.phone` | Chưa dùng (ending C cũ đã bỏ 08/12/2026) | thangpd2k7 `eaccb5e` | Tag trong file: TiengDong.com | Chưa xác nhận |
| `audio/sfx/sfx_unlock.wav` | `sfx.unlock` | Mở khóa (C3-04) | thangpd2k7 `2a8aea5` | Chưa ghi | Chưa xác nhận |
| `audio/sfx/sfx_writing.mp3` | `sfx.writing` | Viết (C5-05) | thangpd2k7 `ab243ac` | TiengDong.com, file gốc `tieng_dung_but_may_viet_cham` | Chưa xác nhận |
| `audio/sfx/sfx_fire_crackle.wav` | `sfx.fire.crackle` | Lửa ảo giác ở hành lang (C2-01/C2-02) và minigame dập lửa, lặp | Claude Code, 06/12/2026 | Tự tạo bằng `game/tools/make-fire-art.py` (nhiễu tổng hợp, không dùng mẫu ngoài) | Của dự án |
| `audio/sfx/sfx_extinguisher_spray.wav` | `sfx.extinguisher.spray` | Giữ Space trong minigame dập lửa (C2-02, lặp) | Claude Code, 06/12/2026 | Tự tạo bằng `game/tools/make-fire-art.py` (nhiễu tổng hợp, không dùng mẫu ngoài) | Của dự án |
| `audio/sfx/sfx_lockpick_move.wav` | `sfx.lockpick.move` | Chuyển / cọ chốt pin trong minigame phá khóa (C4-04) | Người dùng cung cấp | Bản thu / SFX nhóm | Chưa xác nhận |
| `audio/sfx/sfx_lockpick_set.wav` | `sfx.lockpick.set` | Chốt khóa khớp vào nấc (C4-04) | Người dùng cung cấp | Bản thu / SFX nhóm | Chưa xác nhận |
| `audio/sfx/sfx_lockpick_snap.wav` | `sfx.lockpick.snap` | Kẹp tóc gãy / trượt chốt (C4-04) | Người dùng cung cấp | Bản thu / SFX nhóm | Chưa xác nhận |
| `audio/sfx/sfx_breath_low.wav` | `sfx.breath.low` | Thở gấp và ho khẽ khi oxy thấp (C2-01/C2-02, C-04, lặp) | Người dùng cung cấp | Bản thu / SFX nhóm | Chưa xác nhận |
| `audio/sfx/sfx_suffocate_faint.wav` | `sfx.suffocate.faint` | Ngã ngất khi hết oxy (C2-01/C2-02) | Người dùng cung cấp | Bản thu / SFX nhóm | Chưa xác nhận |
| `audio/sfx/sfx_tape_cut.wav` | `sfx.tape.cut` | Cắt băng bằng kéo trong minigame sửa băng (C4-05) | Người dùng cung cấp | Bản thu / SFX nhóm | Chưa xác nhận |
| `audio/sfx/sfx_tape_remove.wav` | `sfx.tape.remove` | Gỡ đoạn băng hỏng trong minigame sửa băng (C4-05) | Người dùng cung cấp | Bản thu / SFX nhóm | Chưa xác nhận |
| `audio/sfx/sfx_tape_splice.wav` | `sfx.tape.splice` | Dán nối cuộn băng trong minigame sửa băng (C4-05) | Người dùng cung cấp | Bản thu / SFX nhóm | Chưa xác nhận |
| `audio/sfx/sfx_door_close.wav` | `sfx.door.close` | Chưa dùng | thangpd2k7 `2a8aea5` | Chưa ghi | Chưa xác nhận |
| `audio/sfx/sfx_knock_three.mp3` | `sfx.knock.three` | Chưa dùng | thangpd2k7 `694b851` | Chưa ghi | Chưa xác nhận |
| `audio/sfx/sfx_lock_double.mp3` | `sfx.lock.double` | Chưa dùng | thangpd2k7 `a5a7c24` | TiengDong.com, file gốc `tieng_khoa_cua` | Chưa xác nhận |
| `audio/sfx/sfx_running.mp3` | `sfx.running` | Chưa dùng | thangpd2k7 `a5a7c24` | TiengDong.com, file gốc `tieng_chay_cham` | Chưa xác nhận |
| `audio/sfx/sfx_siren.mp3` | `sfx.siren` | Nguồn còi báo cháy gốc (đã cắt `sfx_siren_loop.wav` để lặp liên tục) | thangpd2k7 `eaccb5e` | Chưa ghi | Chưa xác nhận |
| `audio/sfx/sfx_siren_loop.wav` | `sfx.siren.loop` | Còi báo cháy lặp liên tục trên mặt B (C4-05-SIDEB-TAPE-E01..D09) và ngoài cổng (C-05-MAIN) | Cắt loop từ `sfx_siren.mp3` | `sfx_siren.mp3` | Chưa xác nhận |
| `audio/sfx/sfx_tape_noise.mp3` | `sfx.tape.noise` | Chưa dùng | thangpd2k7 `694b851` | Chưa ghi | Chưa xác nhận |
| `audio/sfx/sfx_tape_stop.wav` | `sfx.tape.stop` | Băng tắt hẳn ở cuối mặt B (C4-05-SIDEB-TAPE-E10) | thangpd2k7 `2a8aea5` | Chưa ghi | Chưa xác nhận |
| `audio/sfx/sfx_sideb_tape_loop.wav` | `sfx.sideb.tape_loop` | Nền băng lúc đồng hồ đếm nhảy phút mặt B (`C4-05-SIDEB-TAPE-E06`, lặp) | Người dùng cung cấp | Bản thu / SFX nhóm | Chưa xác nhận |
| `audio/sfx/sfx_sideb_fire_cough.wav` | `sfx.sideb.fire_cough` | Nền lửa âm ỉ + rè băng kết hợp tiếng Nga ho ở 1,2–3,0 s (`C4-05-SIDEB-TAPE-E08`) | Người dùng cung cấp | Mix từ 2 lớp của nhóm | Chưa xác nhận |
| `audio/sfx/sfx_fire_real.wav` | `sfx.fire.real` | Nền đám cháy lớn thật cho Ending C (`C-03` đến `C-05`, lặp) | Người dùng cung cấp | Bản thu / SFX nhóm | Chưa xác nhận |
| `audio/sfx/sfx_sideb_fire_door.wav` | `sfx.sideb.fire_door` | Nền lửa ngoài cửa + rè băng cho đầu Mặt B (`C4-05-SIDEB-TAPE-E01`..`E05`, lặp) | Người dùng cung cấp | Bản thu / SFX nhóm | Chưa xác nhận |
| `audio/sfx/sfx_tape_head_loop.wav` | `sfx.tape.head_loop` | Nền đầu từ quay trong minigame ghép băng (`TAPE-SPLICE`, lặp) | Người dùng cung cấp | Bản thu / SFX nhóm | Chưa xác nhận |

Các file "Chưa dùng" ở cảnh cassette (`sfx.tape.noise`, `sfx.running`, `sfx.door.close`) từng gắn vào các dòng C4-05 cũ; từ PR #13, cảnh nghe băng phát bản ghi thật nên các binding này đã được bỏ. `sfx.siren` và `sfx.tape.stop` được gắn lại cho mặt B và ending C (08/12/2026).

### Lồng tiếng còn thiếu (ending C “Điểm danh ngược”)

Các câu dưới đây có chỉ dẫn giọng ở cột âm thanh của `AGENTS/kich-ban-va-flow-can-phong-304.md`. Chưa có file nên game chỉ hiện phụ đề. Khi có file, thêm một mục `sound` vào manifest rồi một binding kênh `voice` với `cue` là mã dòng:

- Mặt B: đã đủ cả 5 câu (`D02`, `D03`, `D04`, `D07`, `D09`) ngày 08/12/2026.
- C-01: `C-01-MAIN-D03`, `D04`, `D05`, `D07`, `D09`, `D11`.
- C-02: `C-02-MAIN-D01` đến `D07`.
- C-03: `C-03-MAIN-D02`, `D03`, `D08`, `D09`.
- Giọng nền C-04 (`C-04-VOICE`, hiện lặp bằng phụ đề) và `C-05-MAIN-D09`.

## Yêu cầu khi thêm âm thanh

- Loop liền mạch, không có khoảng lặng hay tiếng bật ở điểm nối, âm lượng cân bằng, không clipping.
- Âm thanh quan trọng với cốt truyện phải có phụ đề hoặc lời dẫn tương ứng, để người chơi tắt tiếng vẫn hiểu.
- Đăng ký file trong `config/asset-manifest.json`, gắn cue trong `config/story-audio.json`, rồi ghi một dòng vào bảng nguồn ở trên.
