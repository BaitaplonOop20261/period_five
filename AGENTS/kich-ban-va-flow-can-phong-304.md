# CĂN PHÒNG 304 — BUỔI ĐIỂM DANH CUỐI CÙNG
## Kịch bản và flow triển khai đầy đủ — bản thiết kế 1.0

## 1. Phạm vi, giả định thiết kế và trải nghiệm mục tiêu

Game chơi đơn, điều khiển Linh, điều tra và kinh dị tâm lý. Bản chính có A/B; C hoàn chỉnh ở mục 8 nhưng mặc định tắt. Không chiến đấu, đuổi bắt, thanh máu, điểm quan hệ, lựa chọn có hạn giờ, lưu phiên hay checkpoint. Bốn khu vực duy nhất: 304, hành lang tầng ba, phòng bảo vệ kèm lối cổng, lớp học hiện tại của Hùng. Sân chỉ hiện qua cửa sổ và âm nền. Đám cháy ở C2-01/C2-02 là ảo giác chỉ Linh và Trang thấy, dựng trên chính MAP-HALL; không thêm khu vực hay bản đồ cháy riêng.

Mọi sự kiện hiện tại diễn ra trong năm 2025, mở màn khoảng 16:40; không xác định ngày/tháng. Vụ cháy: 11/09/2015. Nga là chị Đức, học 12A3; Đức bảy tuổi khi chị mất. Ảnh có 33 học sinh chỉ xác nhận sĩ số. Sổ bị sửa và ghi 32 cần sơ tán; bà Năm tận mắt đếm 32 người ngoài sân. Báo cáo ghi chập điện hành lang. Hùng giao Nga ở lại cất tư liệu, báo đủ khi chưa kiểm tra Nga, rồi sửa hồ sơ. Nga chưa ra ngoài rồi quay lại. Băng là vật gốc thu hồi có kiểm kê. Không kết luận Nga chắc chắn được cứu nếu báo sớm. Lời thú nhận không miễn trách nhiệm; không buộc Đức hoặc Nga tha thứ.

**Giọng nhân vật khi viết thoại:**

- **Linh:** xưng “tớ/cậu” với bạn, “em” với thầy, “con” với bà Năm; chỉ nói “mình” khi gộp cả nhóm. Tò mò, nói thẳng, hay nghĩ thành lời. Câu tự nhắc là suy nghĩ có cảm xúc, không đọc lại mục tiêu. Diễn biến: việc vặt → bất an → bướng muốn biết → sợ khi thấy tên mình (C5-06) → tự kìm, không đáp thay.
- **Trang:** thực tế, hay đùa lúc đầu, muốn về kịp bữa tối. Khi có hiện tượng thì sợ và muốn về, nên lựa chọn B có trọng lượng. Về sau vững lại, nghi ngờ Hùng, và là người giữ Linh lại ở C5-06 và C.
- **Đức:** nói ít, câu ngắn. Lời đồn “chị tự quay vào” đè lên gia đình mười năm; mẹ cậu tự trách. Dè dặt → bám từng chi tiết → vỡ ra khi nghe băng → giận nhưng kìm; đòi Hùng tự nói, không tha thứ.
- **Bà Năm:** “bà – con”, nói chậm, thực tế, có chút tin dân gian. Áy náy vì đếm 32 mà vẫn tin chữ “đủ”. Chỉ khẳng định điều tận mắt thấy.
- **Hùng:** ban đầu né, viện “hồ sơ ghi”, nói vấp ở chi tiết lấy sổ ra sáng nay. Lung lay khi nghe giọng Nga, rồi nhận không bào chữa. Thầy tự lấy sổ ra và nhờ học sinh chụp vì không đủ can đảm tự mở trang đó. Chữ “đủ” năm xưa là lần thầy đã trả lời thay Nga.
- **Nga:** câu rất ngắn, gắn với ký ức ngày 11/09/2015.

**Giả định thiết kế được chốt để dựng:**

- G01: 2D nhìn từ trên xuống, mỗi khu vực một màn hình; cửa nối bản đồ bằng mờ chuyển 0,35 giây. Không dựng tầng hai hoặc sân riêng; cầu thang hành lang nối thẳng sảnh tầng trệt.
- G02: NPC được đặt lại bằng cảnh chuyển có lời dẫn cụ thể; không cần AI đi theo. Vị trí theo bảng mục 2. Không gọi thoại của người ở bản đồ khác.
- G03: Máy cassette dùng **4 pin AA 1,5 V**, cực pin in trên khay. Đây là chi tiết bổ sung, không lấy từ nguồn. Không chọn loại pin như câu đố; không hết pin trong phiên.
- G04: Thùng được kiểm kê nhưng còn buộc dây chuyển đồ; chỉ mở lấy băng sau khi nhóm chọn tiếp tục và bà Năm cho xem đồ. Trước đó vẫn xem được nhãn ngoài. Vì vậy băng có thể lấy trước ảnh/bóng và trước bản ghi, nhưng không trước quyết định tiếp tục. Nội san chỉ trở thành tương tác sau khi mở sổ; trước đó chỉ đọc thông báo sửa chữa ở cùng bảng tin.
- G05: Lối xuống trước nhiệm vụ xong được chặn bằng tự nhắc của Linh, không bằng hiện tượng. Sau sổ, lối xuống bị đám lửa ảo giác chặn tới khi người chơi tự dập (C2-02); dập lửa không có hẹn giờ, không có thua. Lớp Hùng trước lần thử chỉ cho lời nhắc ngoài cửa; cảnh gặp chính thức là C3-03.
- G06: Bản ghi, báo cáo và kiểm kê chỉ hiển thị phần liên quan; các đoạn được chốt đầy đủ ở mục 5. Không chế thêm 32 tên học sinh. Giấy bổ sung ghi năm 2025, không đặt ngày/tháng hiện tại. Chữ ký ghi “Hùng” vì nguồn không cung cấp họ tên đầy đủ.
- G07: Giữ A hướng tới 15–20 phút trên đường chính; đó là mục tiêu cần đo. Đọc mọi câu hỏi, xem lại tài liệu có thể lâu hơn. Không cắt nội dung hoặc tăng tốc chữ để ép thời lượng.
- G08: Bỏ qua mở màn chỉ có trong cùng lần chạy ứng dụng sau khi đã hoàn tất một ending. Đây là cờ giao diện trong RAM; không lưu game. “Chơi lại” hỏi xem hoặc bỏ mở màn, luôn khởi tạo phiên mới.
- G09: Lời gọi cuối B là đoạn cắt cảnh ngoài điều khiển, cho thấy việc khóa chỉ tạm ngừng. Không đặt lại hiện tượng giữ người trong phiên đã kết thúc. Ở C, thay tên là chữ của hiện tượng; ảnh chụp và giấy bổ sung không tự đổi.

**Điều khiển và nhịp chung:** WASD/↑↓←→ di chuyển chỉ khi EXP; E tương tác chỉ khi EXP và trong tầm. Enter tiếp tục chữ hoặc xác nhận lựa chọn; ↑/↓ chọn nút; N mở/đóng ghi chú chỉ khi EXP; Esc tạm dừng, từ tạm dừng Esc trở lại. E không chuyển thoại, Enter không tương tác thế giới. Chỉ nhận cạnh nhấn mới sau khi nhả phím; khi đổi chế độ xóa đầu vào cũ. Giữ phím không bỏ thoại. Lựa chọn đầu tiên chỉ được tô viền, không tự chọn; xác nhận cần Enter mới. Đọc tài liệu nhiều trang dùng Enter tới trang sau, trang cuối Enter đóng; ghi chú dùng ↑/↓ chọn và Enter mở. Không đặt một lần bấm làm cả đóng hộp và mở đồ vật.

**MIX-01:** khi có thoại/phụ đề cốt truyện, nền xuống 25% mức người dùng chọn, hiệu ứng trang trí xuống 40%; khôi phục trong 0,25 giây sau hộp cuối. Âm trên băng chỉ chạy trong nhịp đang hiển thị, không chạy sang câu kế khi người chơi chưa bấm. Hết âm vẫn giữ chữ. Hiệu ứng tự động ghi thời gian trong bảng không đóng hộp chữ đang đọc; âm cần hiểu có phụ đề và hình. Không nhấp nháy nhanh; đổi sáng trong 0,2–0,4 giây, vẫn thấy đường. Trước C1-04 không có hiện tượng theo thời gian chờ.

**Quy ước đọc bảng:** EXP = khám phá tự do ở vị trí cuối; OBJ = bộ chọn mục tiêu tại mục 5; CHOICE = bảng lựa chọn của cảnh hiện tại; RETURN-HUNG = C5-01-MENU; END = màn kết thúc UI-END. Một dòng “@tài liệu” trong bảng đã được chuyển thành tham chiếu chuỗi có nội dung trọn vẹn ở mục 5. Nhãn khối là điểm vào duy nhất, chạy các hàng từ trên xuống. Dòng cuối chỉ rõ khối kế; điều kiện nhánh loại trừ nhau hoặc có thứ tự ưu tiên. Không phát tất cả biến thể trong một lượt.

## 2. Bản đồ, đối tượng và vị trí nhân vật

| Khu vực | Bố cục và tương tác | Lối đi |
|---|---|---|
| MAP-304 | Cửa dưới; bàn giáo viên phía trên với sổ; ảnh trên tường trái; máy trên bàn phụ phải; thùng dưới máy; tủ ngăn dưới góc trên phải; bàn cuối gần cửa sổ phải. Đường đi rộng tối thiểu hai ô nhân vật. | Cửa ra hành lang luôn đi qua được khi đang khám phá; không khóa cửa 304 để tạo vòng lặp. |
| MAP-HALL | 304 giữa; lớp Hùng bên trái; cầu thang đầu trái; tủ bình cứu hỏa cạnh chỗ Trang đứng; điểm tỉnh dậy fire_wake giữa hành lang. Ảo giác cháy (từ C2-01 tới khi duc_met): lửa dọc chân tường, leo lên cửa các lớp và bậu cửa sổ, đám lớn chặn cầu thang, khói đen đặc dưới trần, ánh cam phủ cả khung. Minigame C2-02 chỉ dập đám ở cầu thang; phần còn lại cháy tới khi bà Năm bác bỏ đám cháy. | Cầu thang dẫn thẳng xuống sảnh tầng trệt. Trước fire_out, cầu thang bị chặn (RE-FIRE-STAIRS / C2-02-AIM). Cửa 304 vẫn khóa khi ảo giác còn hiện trên hành lang. |
| MAP-GUARD | Sảnh tầng trệt: bảng tin treo trên tường bên phải cửa phòng bảo vệ. Trong phòng: bàn giấy bên trái, bà Năm cạnh bảng chìa, ngăn pin dưới bàn; lối cổng ở dưới, ngưỡng ngoài cổng vẫn trong bản đồ này. | Khi hiện tượng: cổng trả về cửa 304, chỉ một chuyển ngắn + nhắc; không ending. Sau khóa: cổng mở, nhưng chỉ B-01/A-02 mới hoàn tất rời trường. |
| MAP-HUNG | Hùng bên bàn sách giữa; bàn đối chiếu bên phải; Trang đứng cạnh bàn; lối vào dưới. | Nối hành lang; dùng cùng bản đồ khi đối chất và ký. |

| Giai đoạn npc_stage | Linh | Trang | Đức | Bà Năm | Hùng | Nga |
|---|---|---|---|---|---|---|
| INTRO | Theo C0 | Cạnh Linh | Chưa hiện | Không hiện | Chỉ qua tin nhắn | Không hiện |
| INITIAL | Tự đi 304/hành lang | 304 gần bàn phụ | Chưa hiện | Chưa hiện | Sau cửa lớp, chưa tương tác | Không hiện |
| FIRE | Tỉnh giữa hành lang sau C1-04 | Hành lang, cạnh tủ bình cứu hỏa; theo Linh khi đổi bản đồ | Phòng bảo vệ, đang nói chuyện với bà Năm | Phòng bảo vệ | Lớp bên cạnh | Không hiện |
| GROUP | Tự đi giữa 304/hành lang/bảo vệ | Cùng bản đồ Linh ở điểm cửa | Cùng bản đồ sau C2-04 | Bảo vệ, rồi cùng nhóm C3-02 | Lớp bên cạnh | Bóng theo sự kiện |
| DECISION | C3-03 rồi cả nhóm trước tủ 304 | Cùng nhóm | Cùng nhóm | Cùng nhóm | Cùng nhóm | Không có bóng; gõ tủ một lần |
| INVESTIGATE | Tự đi bốn vùng | MAP-HUNG | MAP-304 | MAP-GUARD | MAP-HUNG | Chỉ các nhịp chỉ thùng/băng |
| CONFRONT | Tự đi sau đối chất | MAP-HUNG | MAP-HUNG, giữ tới hết cảnh báo | MAP-GUARD | MAP-HUNG | Bóng ở C5-04 |
| READY | Tự đi sau cảnh báo | MAP-HUNG | MAP-HUNG | MAP-GUARD | MAP-HUNG | Chưa ngồi chờ cuối |
| FINAL | Trước bàn giáo viên 304 | Cạnh Linh | Cạnh bàn cuối | Gần tủ | Cạnh bàn giáo viên | Bàn cuối |
| EXIT_A / EXIT_B | Nhóm tại ngưỡng cổng | Cùng nhóm | Cùng nhóm | Cùng nhóm | Cùng nhóm | A tan ở cửa; B không giải thoát |

Tên biển cửa, nhãn đồ và câu chặn nằm trong mục 5. Mọi tương tác định vị bởi biểu tượng E và viền sáng nhẹ, không phụ thuộc âm thanh. Ngoài các đồ đã liệt kê, bàn ghế nền không có tương tác; bàn cuối và cửa sổ có một câu quan sát đã chốt. Không tạo lời thoại ngẫu nhiên.

## 3. Flow tổng thể

```mermaid
flowchart TD
 M[Menu] --> O[C0-01 → C0-02 → C0-03]
 M -->|Chơi lại và bỏ mở màn| I[C1-01]
 O --> I
 I --> X[EXP trước hiện tượng]
 X -->|Ảnh| P[C1-02]
 X -->|Máy trống| R[C1-03]
 P --> X
 R --> X
 X -->|Đúng trang sổ| S[C1-04]
 S -->|Ngất, tỉnh giữa hành lang cháy| L[C2-01]
 L -->|Lấy bình ở tủ| D[C2-02 dập lửa]
 D -->|Xuống sảnh, vào phòng bảo vệ| G[C2-04]
 D -->|Tùy chọn| N[C2-03]
 N -->|Trở lại EXP theo tiến độ| X2[EXP hiện tượng]
 G --> K[C3-01 → C3-02 → C3-03 → C3-04]
 K -->|Rời trường| B[B-01 → B-02]
 K -->|Hủy mở lại| K
 K -->|Xác nhận mở lại| Q[EXP điều tra]
 Q --> V[C3-05]
 Q --> F[C4-01]
 Q --> T[C4-02 → C4-03 → C4-04 → C4-05]
 Q -->|Ảnh còn thiếu| P2[C1-02]
 V --> Q
 F --> Q
 T --> Q
 P2 --> Q
 Q --> H[C5-01]
 H -->|Có sổ| H2[C5-02]
 H -->|Đã đọc báo cáo| H3[C5-03]
 H2 --> H
 H3 --> H
 H -->|Đã nghe băng| H4[C5-04]
 H4 --> H
 H -->|Đã nhận trách nhiệm| W[C5-05]
 W -->|Thiếu tư liệu| Q
 W -->|Đủ và ký| WARN[C5-06]
 WARN --> Q
 Q --> FINAL[C6-01]
 FINAL -->|Thiếu điều kiện, tiếp tục tìm| Q
 FINAL -->|Đủ và chờ Nga| A[A-01 → A-02]
 Q -->|Tủ, chủ động rút lui| B
 FINAL -->|Cất sổ| B
 FINAL -->|Đã đạt A và B, nghe mặt B, thầy chối: đưa sổ cho Nga| C[C-01 → C-02 → C-03]
 FINAL -->|Quay lại ở hộp xác nhận| FINAL
 C --> C4[C-04 thoát khỏi trường]
 C4 -->|Ngạt khói, chơi lại C-04| C4
 C4 --> C2[C-05]
 A --> E[UI-END]
 B --> E
 C2 --> E
 E -->|Chơi lại, phiên mới| M
```

Sơ đồ X là hub trước sổ; các mũi tên P/R về X chỉ áp dụng khi chưa đọc sổ. Trong mọi giai đoạn khác, cùng tương tác trả EXP hiện tại, không đặt lại trạng thái. X2 tiếp tục tới phòng bảo vệ (C2-04) nếu chưa gặp Đức; không đưa ngược về X. C6-01 khi “Quay lại.” ở hộp xác nhận C chỉ mở lại bảng chọn cuối, không chạy lại tập hợp và điểm danh.

| Mã đường | Nguồn → đích | Điều kiện và tác dụng |
|---|---|---|
| F01 | C1-01 → EXP → C1-02/C1-03/C1-04 | Tự chọn thứ tự; chỉ C1-04 bật hiện tượng. |
| F02 | C1-04 → C2-01 | Linh ngất khi thấy bóng Nga, tỉnh giữa hành lang đang cháy; không qua EXP ở 304. |
| F03 | C2-01 → C2-02 → C2-04 | Lấy bình ở tủ, tự dập lửa ở cầu thang, xuống sảnh rồi vào phòng bảo vệ. Nội san không phải điều kiện. |
| F04 | C3-01 → C3-02 → C3-03 → C3-04 | Giữ chuỗi bắt buộc, kiểm chứng cổng trước khi hiện B. |
| F05 | C3-04 → EXP điều tra | Chỉ khi xác nhận mở lại; hủy giữ sổ trong tủ. |
| F06 | EXP → C3-05/C4-01/C4-02/C1-02 | Không ép thứ tự; C4-01 có thể bỏ. |
| F07 | Máy → C4-03 → bà Năm C4-04 → máy C4-05 | Cần băng; biết loại pin mới xin; nhận băng chưa bằng nghe. |
| F08 | C5-01 → C5-02/C5-03 → C5-01 | Hỏi thêm; cờ thú nhận ưu tiên lời xác nhận mới. |
| F09 | C5-01 → C5-04 → C5-01 | Đã nghe băng, chưa thú nhận; không cần hai câu hỏi trước. |
| F10 | C5-05 thiếu → EXP | Chỉ món thiếu đầu tiên theo bảng; không cấp giấy. |
| F11 | C5-05 đủ → C5-06 → EXP | Một giao dịch liên tục; không được đi giữa ký và cảnh báo. |
| F12 | EXP → C6-01 thiếu → EXP/B-01 | Không tập hợp NPC; A không xuất hiện. |
| F13 | C6-01 đủ → A-01/B-01 | Đủ bộ tư liệu và cảnh báo; chọn chờ mới để Nga đáp. |
| F14 | Tủ sau C3-04 → B-01 | Chìa còn giữ, đã kiểm chứng; khóa thật trước kết thúc. |
| F15 | C6-01 đủ → hộp C6-01-GIVE → C-01 → C-05 hoặc menu cuối | Đã đạt A và B, side_b_heard, hung_denied_side_b; quay lại không đổi chỗ sổ. |
| F16 | C4-05 → C4-05-SIDEB → C4-05-RECORDS/NORECORDS | Chỉ ở lượt đã đạt A và B, khi chưa nghe mặt B. |
| F17 | C5-05-FULL → C5-05-DENY → C5-05-SIGN; C5-06-MAIN → C5-06-RULE | Chỉ khi side_b_heard; lượt khác giữ C5-05/C5-06 như cũ. |

## 4. Kịch bản chi tiết bản A/B

### C0-01 — Màn đen và địa điểm

**Vai trò:** Bắt buộc khi xem mở màn.

**Khu vực và môi trường:** Nền đen rồi nắng hành lang; chỉ chim và tiếng trường xa. Chưa có đường đi.

**Nhân vật, đầu → cuối:** Chưa hiện người; cuối vẫn nền đen.

**Điều kiện vào:** Phiên mới; mọi manh mối false.

**Kích hoạt:** Bắt đầu / xem mở màn.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** Không hiện mục tiêu.

**Mục tiêu sau:** Không hiện mục tiêu.

**Khối C0-01-MAIN** — Luôn chạy nếu không bỏ mở màn

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C0-01-MAIN-TXT01 | Chữ màn hình | TRƯỜNG THPT AN BÌNH | Chữ giữa khung, đủ tương phản. | Giữ nền hiện tại. | Enter | Không đổi. | C0-01-MAIN-TXT02 |
| C0-01-MAIN-TXT02 | Chữ màn hình | 16:40 — NĂM 2025 | Chữ giữa khung, đủ tương phản. | Giữ nền hiện tại. | Enter | Không đổi. | C0-01-MAIN-TXT03 |
| C0-01-MAIN-TXT03 | Chữ màn hình | Cuối học kỳ này, trường sẽ bị phá dỡ để xây lại. | Chữ giữa khung, đủ tương phản. | Giữ nền hiện tại. | Enter | Không đổi. | C0-01-MAIN-E04 |
| C0-01-MAIN-E04 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Chữ hiện trong 1 giây, sau đó giữ tới Enter; không giả tiếng người gọi. | Chim và tiếng nói xa không rõ lời. | Enter sau khi đọc | npc_stage=INTRO | C0-02 |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Không quay lại bằng thế giới; xem lại tin nhắn được từ ghi chú.

**Kết quả, đường ra:** Sang C0-02; chưa bật hiện tượng.

**Tài nguyên:** MAP-HALL, AUD-SCHOOL, UI-DIALOG. **Ước tính:** đọc 8–12 giây; khám phá 0; hiệu ứng 1 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C0-02 — Vì sao hai bạn còn ở trường?

**Vai trò:** Bắt buộc khi xem mở màn.

**Khu vực và môi trường:** Nền tối; khung tin nhắn đơn giản; âm trường bình thường.

**Nhân vật, đầu → cuối:** Linh và Trang chưa cần hiện sprite; hai giọng cùng ngữ cảnh mở màn.

**Điều kiện vào:** C0-01 xong.

**Kích hoạt:** Tiếp tục.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** Không hiện mục tiêu.

**Mục tiêu sau:** Không hiện mục tiêu.

**Khối C0-02-MAIN** — Luôn

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C0-02-MAIN-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Hiện biểu tượng tin nhắn đã nhận. | `C0-02-MAIN-SFX01`: [Tin nhắn đã nhận từ thầy Hùng.] | 0,3 giây rồi giữ phụ đề tới Enter | message_available=true | C0-02-MAIN-T02 |
| C0-02-MAIN-T02 | Tài liệu | Hiện nguyên văn các chuỗi `DOC-MSG-01 đến DOC-MSG-03` tại mục 5. | Mở tài liệu trên nền tối vừa; không che chữ. | Tiếng giấy nhỏ; không đọc chồng lời. | Enter | Không đổi. | C0-02-MAIN-D03 |
| C0-02-MAIN-D03 | Thoại | Trang: Chụp xong trong hôm nay nhé. Tối tớ còn phải chọn ảnh, mai là hạn nộp bản tin rồi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C0-02-MAIN-D04 |
| C0-02-MAIN-D04 | Thoại | Linh: Được thôi. Tớ cũng muốn chụp căn phòng lúc còn nguyên. Mấy tháng nữa là nơi này thành đống gạch vụn rồi, sẽ chẳng còn ai nhớ nó trông thế nào nữa. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C0-03 |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Tin nhắn được đọc lại ở NOTE-MESSAGE, kể cả bỏ mở màn.

**Kết quả, đường ra:** Tin nhận trước khi tới 304; sang C0-03.

**Tài nguyên:** UI-DOC, AUD-MESSAGE. **Ước tính:** đọc 15–25 giây; khám phá 0; hiệu ứng 0,3 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C0-03 — Hành lang trước cửa 304

**Vai trò:** Bắt buộc khi xem mở màn.

**Khu vực và môi trường:** Nắng vàng nhạt qua cửa sổ; giấy bảng tin rung do gió. Cửa 304 khép hờ, mở bình thường.

**Nhân vật, đầu → cuối:** Linh gần cửa; Trang sau một bước → cả hai bên trong ngưỡng 304.

**Điều kiện vào:** C0-02 xong.

**Kích hoạt:** Đóng tin nhắn bằng Enter.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** Không hiện mục tiêu.

**Mục tiêu sau:** Không hiện mục tiêu trước C1-01.

**Khối C0-03-MAIN** — Luôn

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C0-03-MAIN-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Mờ vào hành lang; giữ rõ biển phòng. | Bước chân của hai bạn dừng; chim xa. | 0,5 giây | Không đổi. | C0-03-MAIN-D02 |
| C0-03-MAIN-D02 | Thoại | Trang: Trường vắng nhanh thật, mới nãy dưới sân còn ồn ào lắm kia mà. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C0-03-MAIN-D03 |
| C0-03-MAIN-D03 | Thoại | Linh: Tầng ba toàn phòng bỏ trống, ai lên làm gì. Ba năm học ở đây, tớ mới lên có đúng hai lần. Giờ người ta sắp đập thì lại phải lên. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C0-03-MAIN-D04 |
| C0-03-MAIN-D04 | Thoại | Trang: Thầy dặn chụp xong để nguyên đồ đấy. Cậu đừng có thấy cái gì cũ cũ là cũng cầm lên vặn vặn. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C0-03-MAIN-D05 |
| C0-03-MAIN-D05 | Thoại | Linh: Tớ chỉ mang mỗi cái điện thoại. Muốn tháo cũng chẳng có gì mà tháo. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C0-03-MAIN-D06 |
| C0-03-MAIN-D06 | Thoại | Trang: Hồi ở phòng thí nghiệm cậu cũng nói y như vậy. Rồi cả nhóm phải ở lại lau sàn. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C0-03-MAIN-E07 |
| C0-03-MAIN-E07 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh đẩy cửa, khung cửa thông thoáng. | Bản lề khô, nhỏ. | 0,5 giây | Không đổi. | C0-03-MAIN-D08 |
| C0-03-MAIN-D08 | Thoại | Trang: Đây rồi, 304. Sao cửa phòng này trông cũ hơn hẳn mấy phòng bên cạnh nhỉ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C0-03-MAIN-TXT09 |
| C0-03-MAIN-TXT09 | Chữ màn hình | Tiếng bước chân vang dọc hành lang vắng. Linh và Trang dừng lại trước cửa phòng 304. | Chữ giữa khung, đủ tương phản. | Giữ nền hiện tại. | Enter | Không đổi. | C0-03-MAIN-E10 |
| C0-03-MAIN-E10 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Chuyển hai bạn qua cửa; bỏ khung tên sau Enter. | Nền trường giảm nhẹ vì vào phòng. | 0,5 giây | npc_stage=INITIAL | C1-01 |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Không tự phát lại khi trở về hành lang.

**Kết quả, đường ra:** Cửa mở; C1-01.

**Tài nguyên:** MAP-HALL, CHAR-LINH, CHAR-TRANG, AUD-DOOR, UI-TITLE. **Ước tính:** đọc 20–30 giây; khám phá 0; hiệu ứng 1,5 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C1-01 — Vào phòng 304

**Vai trò:** Bắt buộc.

**Khu vực và môi trường:** Nắng cuối chiều, quạt đứng im, sổ trên bàn, máy trống; không âm lạ. Cửa thông hành lang.

**Nhân vật, đầu → cuối:** Linh ở ngưỡng → tự đi; Trang cạnh bàn phụ → giữ tại 304 khi Linh ra ngoài trước sổ.

**Điều kiện vào:** Phiên mới đã xem hoặc bỏ mở màn; register_location=TEACHER_304.

**Kích hoạt:** Vào lần đầu.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** Không hiện mục tiêu.

**Mục tiêu sau:** OBJ-01: “Chụp lại tư liệu trong phòng 304.”

**Quy tắc nhánh:** MAIN chỉ một lần; EXIT là phản hồi lối đi. Không teleport lặp, không hiện Đức, không mở cửa bảo vệ bất thường, không mở B. Cửa lớp Hùng dùng RE-HUNG-EARLY ở mục 5.

**Khối C1-01-MAIN** — Lần đầu

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C1-01-MAIN-D01 | Thoại | Trang: Mình chỉ chụp ảnh, ghi tên đồ rồi về. Tớ đã hứa với mẹ là về kịp bữa tối rồi đấy. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-01-MAIN-D02 |
| C1-01-MAIN-D02 | Thoại | Linh: Chúng ta chỉ xem phòng kho thôi mà. Mười phút là xong. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-01-MAIN-D03 |
| C1-01-MAIN-D03 | Thoại | Trang: Lần nào cậu bảo “mười phút” là y như rằng mất một tiếng. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-01-MAIN-D04 |
| C1-01-MAIN-D04 | Thoại | Linh: Thầy Hùng bảo sổ lớp cũ để trên bàn giáo viên. Tớ chụp trang tên lớp trước nhé. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-01-MAIN-D05 |
| C1-01-MAIN-D05 | Thoại | Trang: Uhm. Cậu lo cái sổ, tớ đi một vòng xem còn món nào chưa có trong danh sách. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-01-MAIN-T06 |
| C1-01-MAIN-T06 | Tài liệu | Hiện nguyên văn các chuỗi `UI-HELP-01 đến UI-HELP-05` tại mục 5. | Mở tài liệu trên nền tối vừa; không che chữ. | Tiếng giấy nhỏ; không đọc chồng lời. | Enter | Không đổi. | C1-01-MAIN-E07 |
| C1-01-MAIN-E07 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Trả di chuyển, viền ảnh/máy/sổ hiện khi lại gần. | Nền trường giữ ổn định. | Ngay sau Enter | npc_stage=INITIAL; mục tiêu OBJ-01 | EXP |

**Khối C1-01-EXIT** — Tương tác lối cầu thang khi chưa register_read

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C1-01-EXIT-D01 | Thoại | Linh: Chưa chụp được trang tên lớp thì mai lấy gì mà đăng. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | EXP |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Không lặp lời chào; ảnh/máy/sổ còn tương tác. Ra cửa tới hành lang bình thường.

**Kết quả, đường ra:** EXP; cho ảnh, máy, sổ theo thứ tự tự chọn. Bỏ mở màn cũng chỉ đặt message_available=true, không cấp manh mối.

**Tài nguyên:** MAP-304, PROP-DESKS, PROP-REGISTER, PROP-PHOTO, PROP-PLAYER, UI-HINT. **Ước tính:** đọc 25–40 giây; khám phá 20–60 giây; hiệu ứng 0,3 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C1-02 — Ảnh lớp

**Vai trò:** Tùy chọn sớm; bắt buộc cho A nếu chưa nhận ở C4-01.

**Khu vực và môi trường:** Ảnh trên tường trái 304, sáng đủ đếm 33. Môi trường theo hiện tượng, cửa luôn đi được.

**Nhân vật, đầu → cuối:** Linh cạnh ảnh. Trang chỉ góp lời nếu đang cùng MAP-304; cuối giữ vị trí. Đức không tự xen lời cảnh này.

**Điều kiện vào:** Chưa photo_seen; mọi giai đoạn khám phá 304.

**Kích hoạt:** E vào ảnh; nếu đã xem dùng RE-PHOTO.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ hiện tại, nguyên văn theo bảng mục tiêu mục 5.

**Mục tiêu sau:** Giữ OBJ hiện tại hoặc tính lại OBJ nếu đang điều tra.

**Quy tắc nhánh:** Chọn WITH hoặc ALONE theo vị trí Trang, rồi chọn phần đối chiếu sổ nếu đã đọc. Không đánh dấu nhận diện Nga bằng ảnh gia đình ở cảnh này.

**Khối C1-02-WITH** — Trang cùng phòng; photo_seen=false

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C1-02-WITH-T01 | Tài liệu | Hiện nguyên văn các chuỗi `DOC-PHOTO-01 đến DOC-PHOTO-03` tại mục 5. | Mở tài liệu trên nền tối vừa; không che chữ. | Tiếng giấy nhỏ; không đọc chồng lời. | Enter | Không đổi. | C1-02-WITH-D02 |
| C1-02-WITH-D02 | Thoại | Linh: Lớp 12A3… năm học 2015–2016. Cái này cũng đã mười năm rồi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-02-WITH-D03 |
| C1-02-WITH-D03 | Thoại | Trang: Ba mươi ba người. Tớ đếm hai lần rồi, tính cả hàng cuối. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-02-WITH-D04 |
| C1-02-WITH-D04 | Thoại | Linh: Cậu xem dưới ảnh có ghi tên không? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-02-WITH-D05 |
| C1-02-WITH-D05 | Thoại | Trang: Mép giấy bong đã mất một đoạn. Tên mấy người hàng cuối thì chỉ còn nửa chữ. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-02-WITH-D06 |
| C1-02-WITH-D06 | Thoại | Linh: Để tớ chụp lại đã, lát mình đối chiếu với sổ có khớp không. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-02-WITHREAD nếu register_read; ngược lại C1-02-SAVE |

**Khối C1-02-WITHREAD** — Sau WITH, đã register_read

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C1-02-WITHREAD-D01 | Thoại | Trang: Khoan. Tớ thấy trong sổ ghi ba mươi hai người cần sơ tán mà? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-02-WITHREAD-D02 |
| C1-02-WITHREAD-D02 | Thoại | Linh: Ảnh chỉ cho biết lớp có ba mươi ba người; còn ta đâu biết hôm đó ai đi học, ai nghỉ. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-02-SAVE |

**Khối C1-02-ALONE** — Trang không cùng phòng; photo_seen=false

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C1-02-ALONE-T01 | Tài liệu | Hiện nguyên văn các chuỗi `DOC-PHOTO-01 đến DOC-PHOTO-03` tại mục 5. | Mở tài liệu trên nền tối vừa; không che chữ. | Tiếng giấy nhỏ; không đọc chồng lời. | Enter | Không đổi. | C1-02-ALONE-D02 |
| C1-02-ALONE-D02 | Thoại | Linh: Lớp 12A3, năm học 2015–2016. Ba mươi ba học sinh, đứng ở giữa là thầy Hùng. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-02-ALONE-D03 |
| C1-02-ALONE-D03 | Thoại | Linh: Chụp một tấm đã. Lát mình còn so với sổ lớp. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-02-ALONEREAD nếu register_read; ngược lại C1-02-SAVE |

**Khối C1-02-ALONEREAD** — Sau ALONE, đã register_read

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C1-02-ALONEREAD-D01 | Thoại | Linh: Sổ ghi ba mươi hai người cần sơ tán, ảnh thì có ba mươi ba. Có thể hôm đó một bạn nghỉ… nhưng tớ vẫn thấy rất lạ. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-02-SAVE |

**Khối C1-02-SAVE** — Sau nhánh phù hợp

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C1-02-SAVE-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh chụp toàn bộ ảnh. | Tiếng chụp nhỏ, biểu tượng ảnh lưu. | 0,4 giây | photo_seen=true; thêm NOTE-PHOTO-01; OBJ tính lại | EXP |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Ảnh còn trên tường, xem lại bản chụp trong ghi chú; không cấp ảnh trùng.

**Kết quả, đường ra:** photo_seen=true ở khối SAVE; chưa xác nhận ai có mặt ngày cháy; EXP.

**Tài nguyên:** PROP-PHOTO, UI-DOC, AUD-CAMERA. **Ước tính:** đọc 15–35 giây; khám phá 5–10 giây; hiệu ứng 0,4 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C1-03 — Máy ghi âm chưa dùng được

**Vai trò:** Tùy chọn giới thiệu.

**Khu vực và môi trường:** Máy trên bàn phụ 304; nắp cassette mở, ngăn trống. Ánh sáng theo giai đoạn.

**Nhân vật, đầu → cuối:** Linh cạnh máy; Trang chỉ nói khi có mặt → giữ nguyên.

**Điều kiện vào:** Chưa tape_owned. Nếu tape_owned thì bỏ cảnh này, dùng bộ chọn máy ở mục 5.

**Kích hoạt:** E máy lần đầu.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ hiện tại.

**Mục tiêu sau:** OBJ hiện tại; chưa mở nhiệm vụ pin.

**Quy tắc nhánh:** Thông tin thiết bị là dòng danh mục dán cạnh máy DOC-EQUIP-01; không phải đã đọc giấy kiểm kê thu hồi của băng.

**Khối C1-03-WITH** — Trang cùng phòng

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C1-03-WITH-D01 | Thoại | Linh: Có máy cassette, nhưng ngăn băng trống trơn. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-03-WITH-D02 |
| C1-03-WITH-D02 | Thoại | Trang: Danh sách kiểm kê có ghi cả hộp băng mà. Chắc lúc dọn người ta xếp riêng vào thùng. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-03-WITH-D03 |
| C1-03-WITH-D03 | Thoại | Linh: Thôi để sau đi. Giờ chúng ta có tìm ra băng cũng chẳng biết nên nghe cuộn nào. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | EXP |

**Khối C1-03-ALONE** — Trang vắng mặt

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C1-03-ALONE-D01 | Thoại | Linh: Ngăn băng trống. Vậy mà danh sách kiểm kê lại có ghi hộp băng của 12A3. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-03-ALONE-D02 |
| C1-03-ALONE-D02 | Thoại | Linh: Chắc lúc dọn người ta cất băng vào thùng thiết bị. Để sau đã. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | EXP |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Lần sau RE-PLAYER-EMPTY. Đồ vật không biến mất.

**Kết quả, đường ra:** Chỉ thêm nhận biết máy vào once; không power_known, không nhận băng. EXP.

**Tài nguyên:** PROP-PLAYER, UI-DIALOG. **Ước tính:** đọc 10–20 giây; khám phá 0; hiệu ứng 0,3 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C1-04 — Dòng tên bị sửa

**Vai trò:** Bắt buộc.

**Khu vực và môi trường:** 304 từ nắng bình thường sang nhạt lạnh; cửa vẫn mở. Chỉ đúng trang 11/09/2015 kích hoạt.

**Nhân vật, đầu → cuối:** Linh ở bàn giáo viên; Trang từ bàn phụ bước tới trong 0,4 giây → sau cảnh cùng Linh khi đổi 304/hành lang. Nga chỉ là bóng ở bàn cuối.

**Điều kiện vào:** register_read=false; sổ trên bàn.

**Kích hoạt:** E sổ; tự mở đúng trang, không câu đố lật trang.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ-01: “Chụp lại tư liệu trong phòng 304.”

**Mục tiêu sau:** OBJ-02: “Tìm bà Năm ở phòng bảo vệ.”

**Quy tắc nhánh:** Không nút “Có”, không đáp theo phím, không gọi Nga thêm lần hai. Hiện tượng chỉ bắt đầu sau phần đọc/chụp; đóng bìa không tắt.

**Khối C1-04-READ** — Lần mở đầu

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C1-04-READ-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Trang bước tới cạnh Linh; mở trang. | Giấy lật; nền trường còn bình thường. | 0,4 giây | Không đổi. | C1-04-READ-T02 |
| C1-04-READ-T02 | Tài liệu | Hiện nguyên văn các chuỗi `DOC-REGISTER-01 đến DOC-REGISTER-05` tại mục 5. | Mở tài liệu trên nền tối vừa; không che chữ. | Tiếng giấy nhỏ; không đọc chồng lời. | Enter | Không đổi. | C1-04-READ-D03 |
| C1-04-READ-D03 | Thoại | Linh: Ngày mười một tháng chín. “Số học sinh cần sơ tán: ba mươi hai.” Họ sơ tán vì chuyện gì nhỉ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-04-READ-D04 |
| C1-04-READ-D04 | Thoại | Trang: Linh. Nhìn dòng cuối kìa! | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-04-READ-D05 |
| C1-04-READ-D05 | Thoại | Linh: Nguyễn Thu Nga. “Vắng.” Nét mực chỗ này đậm hơn hẳn mấy dòng trên. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-04-READ-D06 |
| C1-04-READ-D06 | Thoại | Trang: Hình như bên dưới còn chữ khác. Cậu nghiêng sổ ra phía cửa sổ xem. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-04-READ-D08 |
| C1-04-READ-D08 | Thoại | Trang: Chụp nguyên trang luôn đi. Đừng tẩy sửa gì, đồ của trường đấy. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | Nghiêng sổ và chụp → C1-04-READ-E09 |
| C1-04-READ-E09 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Chụp toàn trang, thấy hai lớp mực; chưa quy người sửa. | Tiếng chụp nhỏ. | 0,4 giây | Giữ ảnh chụp tạm trong cảnh; chốt register_read tại nhịp mất âm nền | C1-04-READ-D07 |
| C1-04-READ-D07 | Thoại | Linh: Ban đầu nó ghi là “có mặt”… rồi có người viết đè thành “vắng”. Ai lại đi sửa điểm danh của đúng ngày hôm đó cơ chứ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-04-READ-D10 |
| C1-04-READ-D10 | Thoại | Trang: Cậu giữ tấm ảnh đó nhé. Lát gặp bà Năm mình hỏi thử, bà làm ở trường lâu nhất. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-04-PHOTO nếu photo_seen; ngược lại C1-04-HAUNT |

**Khối C1-04-PHOTO** — Đã xem ảnh

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C1-04-PHOTO-D01 | Thoại | Linh: Lớp có ba mươi ba người, sổ chỉ tính ba mươi hai. Có thể một bạn nghỉ thật… nhưng sao lại phải viết đè lên chữ cũ nhỉ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-04-HAUNT |

**Khối C1-04-HAUNT** — Đúng thứ tự; chỉ một lần

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C1-04-HAUNT-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Giữ khung phòng, hai bạn chưa hoảng; âm nền mất. | `C1-04-HAUNT-SFX01`: [Tiếng sân trường và tiếng chim đột ngột ngừng.] | Giữ chữ tới Enter, sau đó lặng 1 giây | register_read=true; thêm NOTE-REGISTER-01; phenomenon suy ra ACTIVE | C1-04-HAUNT-E02 |
| C1-04-HAUNT-E02 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Nắng nhạt lạnh dần, còn nhìn rõ lối đi. | `C1-04-HAUNT-SFX02`: [Tiếng chuông trường — sau giờ tan học.] | Âm 2 giây; Enter sau khi đọc phụ đề | Không đổi. | C1-04-HAUNT-E03 |
| C1-04-HAUNT-E03 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Ghế cuối kéo khỏi bàn một đoạn nhỏ. | `C1-04-HAUNT-SFX03`: [Tiếng ghế kéo — bàn cuối.] | Âm 1 giây; Enter sau khi đọc phụ đề | Không đổi. | C1-04-HAUNT-D04 |
| C1-04-HAUNT-D04 | Thoại | Trang: Linh… cậu vừa kéo ghế à? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-04-HAUNT-D05 |
| C1-04-HAUNT-D05 | Thoại | Linh: Tớ đứng ngay đây mà. Cái bàn đó cách tớ cả chục bước. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-04-HAUNT-D06 |
| C1-04-HAUNT-D06 | Thoại | Giọng điểm danh: Nguyễn Thu Nga. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-04-HAUNT-D12 |
| C1-04-HAUNT-D12 | Thoại | Linh: …Đó là cái tên ở dòng cuối sổ. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C1-04-HAUNT-E07 |
| C1-04-HAUNT-E07 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Im lặng trước khi bóng xuất hiện. | Không âm bổ sung. | 1 giây | Không đổi. | C1-04-HAUNT-E08 |
| C1-04-HAUNT-E08 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Bóng nữ sinh ngồi hiện trên tường, ghế thật trống; giữ khung rõ rồi mờ. | Không lời Nga. | 1,5 giây | Không đổi. | C1-04-HAUNT-E09 |
| C1-04-HAUNT-E09 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh nhìn sững vào cái bóng; khung tối dần tới đen hẳn (Linh ngất). Không nháy sáng. | `C1-04-HAUNT-SFX09`: [Tiếng điểm danh kéo dài rồi tắt hẳn.] | 1,2 giây; Enter giữ phụ đề | Không đổi. | C1-04-HAUNT-E11 |
| C1-04-HAUNT-E11 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Màn hình vẫn đen; Linh vẫn giữ sổ, chuyển ra giữa hành lang. | Không âm bổ sung. | 0,4 giây | register_location=LINH; npc_stage=FIRE; Linh tới HALLWAY điểm fire_wake | C2-01-MAIN |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Đọc lại ảnh sổ không chạy chuông/bóng nữa. Sổ được Linh mang, bàn còn điểm tương tác chuẩn bị khi investigate.

**Kết quả, đường ra:** register_read=true; hiện tượng ACTIVE; Linh ngất ngay khi thấy bóng Nga và tỉnh dậy giữa hành lang ở C2-01. Chạm vào sổ không gây ngất.

**Tài nguyên:** PROP-REGISTER, CHAR-NGA, AUD-BELL, AUD-CHAIR, AUD-CALL, AUD-WIND. **Ước tính:** đọc 40–65 giây; khám phá 0; hiệu ứng 7 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C2-01 — Hành lang cháy

**Vai trò:** Bắt buộc. Ảo giác: chỉ Linh và Trang thấy lửa, vì cả hai đã chạm vào sổ/ảnh và thấy bóng ở bàn cuối. Không có cháy thật.

**Khu vực và môi trường:** MAP-HALL phủ lửa động (hoạt ảnh), ánh cam, khói mỏng; một đám lửa lớn chặn kín cầu thang. Không phải bản đồ mới. Lửa không gây sát thương, không đuổi. Thanh oxi 25 giây chạy từ lúc tỉnh giữa lửa tới khi dập xong cụm lửa cuối ở cầu thang; giảm đủ tốc độ khi đang khám phá hành lang hoặc chơi minigame, giảm 1/3 tốc độ khi đọc thoại, xem cận cảnh hay mở ghi chú (trong lúc thoại oxi dừng ở 1 giây, chỉ hết khi người chơi điều khiển lại), dừng hẳn khi tạm dừng. Hết oxi: khung chìm vào khói rồi hiện UI-SUFFOCATE (Thử lại hoặc Về menu); Thử lại giữ mọi thứ đã làm trong lửa (bình đã lấy vẫn trong tay), chết trong minigame thì chơi lại minigame, chết khi đang đi thì tỉnh lại ở điểm fire_wake, oxi đầy lại. Không phải ending, không ghi thành tựu. Tải save giữa lúc cháy thì oxi đầy.

**Nhân vật, đầu → cuối:** Linh nằm giữa hành lang rồi gượng dậy; Trang đứng cạnh tủ bình cứu hỏa (vị trí Trang ở hành lang). Đức, bà Năm ở phòng bảo vệ.

**Điều kiện vào:** register_read=true; fire_woke=false. Tự nối sau C1-04-HAUNT, không cần kích hoạt.

**Kích hoạt:** Tiếp ngay C1-04-HAUNT-E11 khi màn hình còn đen.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** Không hiển thị (đang ngất).

**Mục tiêu sau:** OBJ-02: “Tới chỗ Trang lấy bình cứu hỏa.”

**Khối C2-01-MAIN** — Tỉnh dậy giữa đám cháy

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C2-01-MAIN-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Mở mắt: đen sáng dần trong 0,4 giây, viền tối thu lại chậm. Linh nằm giữa hành lang, lửa khắp nơi, đám lửa lớn chặn cầu thang. | `C2-01-MAIN-SFX01`: [Tiếng lửa cháy lách tách.] | Âm 1 giây; Enter giữ phụ đề | Không đổi. | C2-01-MAIN-D02 |
| C2-01-MAIN-D02 | Thoại | Trang: Linh! Linh, dậy đi! Cháy rồi! | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-01-MAIN-D03 |
| C2-01-MAIN-D03 | Thoại | Linh: Trang? Sao… sao tụi mình lại nằm ngoài này? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-01-MAIN-D04 |
| C2-01-MAIN-D04 | Thoại | Trang: Tớ cũng vừa tỉnh. Lửa chặn kín cầu thang rồi, không xuống được đâu! | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-01-MAIN-D05 |
| C2-01-MAIN-D05 | Thoại | Trang: Tủ bình cứu hỏa ngay cạnh tớ đây. Lại đây, nhanh lên! | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-01-MAIN-E06 |
| C2-01-MAIN-E06 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Trả điều khiển; tủ bình cứu hỏa cạnh Trang có viền sáng. | Lửa cháy nền. | 0,3 giây | fire_woke=true; OBJ-02 | EXP |

**Khối C2-01-DOOR** — Lần đầu thử cửa 304 khi lửa còn chặn cầu thang

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C2-01-DOOR-T01 | Chữ màn hình | [Từ trong 304 vọng ra mấy tiếng đập cửa, xen một tiếng khóc nghẹn.] | Linh thử tay nắm. Cửa khóa, khói đen rịn dưới khe. | Hiện phụ đề cho tiếng đập cửa và tiếng khóc đang vọng ra. | Enter | Không đổi. | C2-01-DOOR-D02 |
| C2-01-DOOR-D02 | Thoại | Linh: Có ai trong đó không? | Giữ khung cửa 304. | Chữ luôn hiển thị. | Enter | Không đổi. | C2-01-DOOR-D03 |
| C2-01-DOOR-D03 | Thoại | Linh: Cửa khóa rồi… Khói trong đó đặc quá. Phải dập lửa ở cầu thang thì mới xuống gọi bà Năm được. | Giữ khung cửa 304. | Chữ luôn hiển thị. | Enter | fire_door_checked=true | EXP |

**Khối C2-01-TAKE** — E tủ bình cứu hỏa khi lửa còn cháy, chưa cầm bình

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C2-01-TAKE-D01 | Thoại | Trang: Tớ mở tủ rồi. Cậu cầm bình đi, tay tớ run quá. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-01-TAKE-D02 |
| C2-01-TAKE-D02 | Thoại | Linh: Rút chốt, nhắm vào gốc lửa… phải không? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-01-TAKE-E03 |
| C2-01-TAKE-E03 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh nhấc bình cứu hỏa khỏi giá trong tủ. | Tiếng kim loại nhỏ. | 0,3 giây | extinguisher_taken=true; OBJ-03 | EXP |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp.

**Lối quay lại và tương tác sau:** Cầu thang khi lửa còn cháy và chưa có bình dùng RE-FIRE-STAIRS. Cửa 304 dùng C2-01-DOOR lần đầu, RE-FIRE-304-REPEAT từ lần sau. Sau khi dập lửa, người chơi có thể thử lại cửa để đọc RE-FIRE-304-AFTER hoặc xuống thẳng phòng bảo vệ. Tủ bình cứu hỏa sau khi lấy bình không còn tương tác.

**Kết quả, đường ra:** fire_woke=true; extinguisher_taken=true; E cầu thang chạy C2-02.

**Tài nguyên:** MAP-HALL, FX-FIRE-SMALL, FX-FIRE-LARGE, PROP-FIRE-CABINET, AUD-FIRE. **Ước tính:** đọc 20–30 giây; khám phá 5–15 giây; hiệu ứng 1,6 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C2-02 — Dập lửa ở cầu thang

**Vai trò:** Bắt buộc. Minigame ngắn, bị giới hạn bởi thanh oxi của hành lang cháy (xem C2-01); hết oxi thì Game Over, Thử lại chơi lại minigame.

**Khu vực và môi trường:** Đầu cầu thang tầng ba; cận cảnh ba cụm lửa trái/giữa/phải chặn bậc xuống.

**Nhân vật, đầu → cuối:** Linh cầm bình; Trang đứng sau Linh.

**Điều kiện vào:** fire_woke; extinguisher_taken; fire_out=false.

**Kích hoạt:** E cầu thang khi đã cầm bình.

**Quyền điều khiển:** Trong minigame: E rút chốt; A/D hoặc ←/→ đưa vòi; giữ Space để xịt. Chỉ xịt đúng gốc cụm lửa mới làm cụm đó nhỏ đi; phải quét qua cả ba cụm. Không giới hạn thời gian, không có thua. Esc không thoát minigame.

**Mục tiêu trước:** OBJ-03: “Dập đám lửa chặn cầu thang.”

**Mục tiêu sau:** OBJ-04: “Xuống phòng bảo vệ báo cháy.”

**Khối C2-02-AIM** — Trước minigame

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C2-02-AIM-D01 | Thoại | Trang: Đứng lùi lại chút, cẩn thận không lửa bén vào người. Cậu xịt vào gốc, rồi quét qua lại! | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | FIRE-EXTINGUISH |

**Khối C2-02-MAIN** — Sau khi cụm lửa cuối tắt

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C2-02-MAIN-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Đám lửa chặn cầu thang lụi dần rồi tắt, khói ở đó tan; lửa trên cửa lớp, bậu cửa sổ, dọc hành lang vẫn cháy, khói đen vẫn phủ trần. | `C2-02-MAIN-SFX01`: [Tiếng xịt tắt dần. Đám lửa ở cầu thang lụi xuống.] | Âm 1 giây; Enter giữ phụ đề | Không đổi. | C2-02-MAIN-D02 |
| C2-02-MAIN-D02 | Thoại | Trang: Cầu thang… thông rồi! | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-02-MAIN-D03 |
| C2-02-MAIN-D03 | Thoại | Linh: Lửa vẫn lan khắp hành lang. Xuống báo bà Năm, phải cho mọi người sơ tán! | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-02-MAIN-E04 |
| C2-02-MAIN-E04 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Trả điều khiển; cầu thang nhìn thấy bậc xuống. | Gió nhỏ. | 0,3 giây | fire_out=true; thêm NOTE-FIRE-01; OBJ-04 | EXP |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp.

**Lối quay lại và tương tác sau:** Cầu thang từ đây dẫn thẳng xuống sảnh tầng trệt (không qua tầng hai). Cổng vẫn giữ cả nhóm khi hiện tượng ACTIVE (RE-GATE-LOOP).

**Kết quả, đường ra:** fire_out=true; xuống sảnh, E cửa phòng bảo vệ chạy C2-04.

**Tài nguyên:** FX-FIRE-LARGE, PROP-EXTINGUISHER, AUD-SPRAY, UI-MINIGAME. **Ước tính:** minigame 20–40 giây; đọc 10–15 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C2-03 — Mẩu nội san

**Vai trò:** Tùy chọn; A không yêu cầu.

**Khu vực và môi trường:** Bảng tin ở sảnh tầng trệt, bên phải cửa phòng bảo vệ, có viền sáng; môi trường theo giai đoạn.

**Nhân vật, đầu → cuối:** Linh ở bảng; Trang/Đức chỉ nói nếu cùng có mặt ở sảnh; cuối giữ nguyên.

**Điều kiện vào:** register_read=true; newsletter_read=false; Linh đang ở sảnh tầng trệt (xuống được sau khi dập lửa ở C2-02). Trước đó bảng chỉ là thông báo sửa chữa. Khối C2-03-DUC chỉ chạy khi Đức đã đi cùng nhóm và có mặt ở sảnh; ở tuyến hiện tại Đức gặp nhóm trong phòng bảo vệ rồi C3-01 khóa các tương tác khác tới lần thử, nên khối này là nhánh phòng hờ.

**Kích hoạt:** E bảng tin.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ hiện tại.

**Mục tiêu sau:** Giữ OBJ hiện tại.

**Khối C2-03-DOC** — Luôn

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C2-03-DOC-T01 | Tài liệu | Hiện nguyên văn các chuỗi `DOC-NEWS-01 đến DOC-NEWS-03` tại mục 5. | Mở tài liệu trên nền tối vừa; không che chữ. | Tiếng giấy nhỏ; không đọc chồng lời. | Enter | Không đổi. | C2-03-DOC-E02 |
| C2-03-DOC-E02 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Lưu ảnh mẩu nội san. | Tiếng chụp nhỏ. | 0,2 giây | newsletter_read=true; NOTE-WARNING-01 | C2-03-WITH nếu Trang cùng phòng; ngược lại C2-03-ALONE |

**Khối C2-03-WITH** — Trang cùng phòng

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C2-03-WITH-D01 | Thoại | Trang: Điểm danh sau giờ tan học… y hệt cái tụi mình vừa nghe. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-03-WITH-D02 |
| C2-03-WITH-D02 | Thoại | Linh: Không biết ai viết, nhưng cứ làm theo đã. Ai gọi tên gì thì gọi, không ai đáp thay ai nhé. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-03-DUC nếu duc_met và Đức cùng phòng; ngược lại EXP |

**Khối C2-03-DUC** — Đức đã gặp và cùng phòng

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C2-03-DUC-D01 | Thoại | Đức: Kể cả khi đó là tên chị tớ. Tớ muốn nghe chính chị đáp, chứ không muốn ai bị giữ lại thay chị. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | EXP |

**Khối C2-03-ALONE** — Trang vắng; trong bố trí hiện tại Đức cũng không đứng hành lang

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C2-03-ALONE-D01 | Thoại | Linh: Đừng đáp thay một cái tên không phải của mình… Tớ nhớ rồi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | EXP |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** RE-NEWS và mở lại tài liệu nếu chọn đọc; không tự lặp trao đổi.

**Kết quả, đường ra:** newsletter_read=true; thêm NOTE-WARNING-01; không warning_seen. EXP theo tiến độ.

**Tài nguyên:** PROP-BOARD, UI-DOC. **Ước tính:** đọc 20–40 giây; khám phá 0; hiệu ứng 0,2 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C2-04 — Không có đám cháy nào

**Vai trò:** Bắt buộc.

**Khu vực và môi trường:** Phòng bảo vệ ánh sáng lạnh nhưng rõ; bảng báo cháy trên tường đèn xanh đều.

**Nhân vật, đầu → cuối:** Đức đang đứng trước bàn bà Năm xin ảnh chị; Linh/Trang chạy vào cửa → ba bạn và bà Năm cùng phòng; Đức theo bố trí GROUP sau cảnh.

**Điều kiện vào:** fire_out; duc_met=false; register_location=LINH.

**Kích hoạt:** E cửa phòng bảo vệ lần đầu.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ-04: “Xuống phòng bảo vệ báo cháy.”

**Mục tiêu sau:** Nối thẳng C3-01.

**Khối C2-04-MAIN** — Lần đầu vào phòng bảo vệ

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C2-04-MAIN-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh và Trang chạy vào; Đức đang đứng trước bàn bà Năm. | `C2-04-MAIN-SFX01`: [Cửa phòng bảo vệ bật mở.] | Âm 0,5 giây; Enter giữ phụ đề | Không đổi. | C2-04-MAIN-D02 |
| C2-04-MAIN-D02 | Thoại | Đức: …Bà tìm giúp cháu một tấm thôi ạ. Trường sắp bị phá rồi, ảnh lớp nào có chị cháu cũng được. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-04-MAIN-D03 |
| C2-04-MAIN-D03 | Thoại | Linh: Bà Năm ơi! Tầng ba cháy lớn lắm, lửa lan khắp hành lang rồi. Bà gọi mọi người sơ tán ngay đi ạ! | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-04-MAIN-D04 |
| C2-04-MAIN-D04 | Thoại | Bà Năm: Cháy ở đâu? Con nhìn bảng báo cháy đây này: đèn vẫn xanh hết, còi không kêu, bà cũng chẳng ngửi thấy mùi khét nào. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-04-MAIN-D05 |
| C2-04-MAIN-D05 | Thoại | Trang: Không thể nào… Tụi con phải dập lửa ở cầu thang mới xuống được đây. Trên đó khói đen kín cả trần! | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-04-MAIN-D06 |
| C2-04-MAIN-D06 | Thoại | Bà Năm: Bà ngồi trực ở đây từ chiều. Tầng ba mà cháy thật thì đứng dưới sân cũng phải thấy khói rồi con ạ. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-04-MAIN-D07 |
| C2-04-MAIN-D07 | Thoại | Linh: Không thể nào… lửa còn bén lên tận cửa lớp, tụi con nhìn thấy tận mắt mà. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-04-MAIN-D08 |
| C2-04-MAIN-D08 | Thoại | Đức: Khoan đã. Hai cậu vừa từ tầng ba xuống à? Ở phòng nào? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-04-MAIN-D09 |
| C2-04-MAIN-D09 | Thoại | Linh: Phòng 304. Tớ vừa mở cuốn sổ điểm danh lớp 12A3 thì có giọng ai đó đọc tên, rồi một cái bóng hiện ở bàn cuối. Tớ ngất đi, tỉnh dậy đã thấy lửa. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-04-MAIN-D10 |
| C2-04-MAIN-D10 | Thoại | Đức: Phòng 304, lớp 12A3… À, tớ nhớ ra rồi, chị tớ ngày trước học đúng lớp đó. Nhưng chị đã mất trong vụ cháy mười năm trước. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-04-MAIN-D11 |
| C2-04-MAIN-D11 | Thoại | Trang: Lúc nãy trong lớp học, sau khi chúng tớ mở sổ điểm danh đã xuất hiện một giọng điểm danh cứ gọi đi gọi lại một cái tên… Nguyễn Thu Nga. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-04-MAIN-D12 |
| C2-04-MAIN-D12 | Thoại | Đức: Đ…Đó là tên chị tớ. Tớ chỉ đến xin một tấm ảnh của chị trước khi trường bị phá. Cho tớ đi cùng các cậu được không? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-04-MAIN-D13 |
| C2-04-MAIN-D13 | Thoại | Linh: Được chứ. Có thêm cậu, tụi tớ cũng đỡ sợ hơn. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C2-04-MAIN-E14 |
| C2-04-MAIN-E14 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Đức đứng sang cạnh Linh; bà Năm nhìn cuốn sổ Linh đang cầm. | Không âm bổ sung. | 0,3 giây | duc_met=true; thêm NOTE-DUC-01; npc_stage=GROUP | C3-01-MAIN |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp.

**Lối quay lại và tương tác sau:** Không lặp. Vào lại phòng bảo vệ sau đó dùng menu bà Năm như cũ.

**Kết quả, đường ra:** duc_met=true; nối thẳng C3-01 trong cùng phòng.

**Tài nguyên:** MAP-GUARD, CHAR-DUC, CHAR-NAM, PROP-FIRE-PANEL (vẽ trong nền nếu có). **Ước tính:** đọc 40–60 giây; khám phá 0; hiệu ứng 0,3 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C3-01 — Bà Năm nhận ra cuốn sổ

**Vai trò:** Bắt buộc.

**Khu vực và môi trường:** Phòng bảo vệ ánh sáng lạnh nhưng rõ; cổng khi hiện tượng trả về hành lang.

**Nhân vật, đầu → cuối:** Linh/Trang/Đức đã ở trong phòng sau C2-04; bà Năm cạnh bảng chìa → cả nhóm còn trong phòng bảo vệ, Trang, Đức, bà Năm đi theo Linh; Hùng còn ở lớp.

**Điều kiện vào:** duc_met; register_location=LINH.

**Kích hoạt:** Nối thẳng sau C2-04-MAIN-E14.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ-04: “Xuống phòng bảo vệ báo cháy.”

**Mục tiêu sau:** OBJ-05A: “Cùng mọi người lên phòng 304.”

**Khối C3-01-MAIN** — Lần gặp đầu

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C3-01-MAIN-D01 | Thoại | Bà Năm: Thôi, đứa nào mặt cũng tái mét cả rồi. Ngồi xuống đây đã các cháu. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-MAIN-D02 |
| C3-01-MAIN-D02 | Thoại | Trang: Tụi con cứ tưởng… lần này chết thật. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-MAIN-D03 |
| C3-01-MAIN-D03 | Thoại | Bà Năm: Cuốn sổ con đang cầm… sổ ở phòng 304 phải không? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-MAIN-D04 |
| C3-01-MAIN-D04 | Thoại | Linh: Dạ. Từ lúc con mở nó ra, mấy chuyện kì lạ mới bắt đầu. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-MAIN-D05 |
| C3-01-MAIN-D05 | Thoại | Bà Năm: Cháy thì bà không thấy. Nhưng tiếng điểm danh ấy thì bà nghe rồi. Mấy lần dọn lớp, đứa nào để cuốn sổ ấy nằm ngoài tủ là tối đó thể nào cũng nghe tiếng điểm danh. Nói ra người ta lại bảo bà già lẩm cẩm. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-MAIN-D06 |
| C3-01-MAIN-D06 | Thoại | Đức: Bà có nghe tên chị Nga không ạ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-MAIN-D07 |
| C3-01-MAIN-D07 | Thoại | Bà Năm: Có. Lần đầu bà còn tưởng đứa nào nghịch, mở máy ghi âm. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-MAIN-D08 |
| C3-01-MAIN-D08 | Thoại | Linh: Thế bà làm sao cho nó im đi ạ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-MAIN-D09 |
| C3-01-MAIN-D09 | Thoại | Bà Năm: Cất sổ về đúng ngăn dưới, khóa lại. Bà không biết vì sao, chỉ biết làm thế thì nó yên. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-MAIN-D10 |
| C3-01-MAIN-D10 | Thoại | Bà Năm: Còn cái cổng… chiều nay bà ra khóa cổng, bước qua rồi lại thấy mình đứng trong sảnh. Ba lần liền. Bà sợ nói ra người ta cười, nên cứ ngồi im đây. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-MAIN-D11 |
| C3-01-MAIN-D11 | Thoại | Linh: Bà cho tụi con thử cách đó được không ạ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-MAIN-D12 |
| C3-01-MAIN-D12 | Thoại | Bà Năm: Được. Chìa bà giữ đây. Cả bọn đi cùng nhau, đừng đứa nào tách ra. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-MAIN-D13 |
| C3-01-MAIN-D13 | Thoại | Đức: Vậy mình lên 304 cất sổ luôn đi, càng sớm càng tốt. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-MAIN-D14 |
| C3-01-MAIN-D14 | Thoại | Linh: Ừ, đi thôi. Mọi người theo sát tớ nhé. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-MAIN-E15 |
| C3-01-MAIN-E15 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Bà Năm trao chìa cho Linh; cả nhóm đứng dậy chờ Linh dẫn đường. Không chuyển cảnh. | Tiếng chìa nhỏ. | 0,7 giây | nam_met=true; key_held=true; npc_stage=GROUP; Trang, Đức, bà Năm đi theo Linh; mục tiêu OBJ-05A | EXP |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Trả điều khiển trong phòng bảo vệ. Trang, Đức, bà Năm đi theo Linh (bám theo vệt chân Linh, không chặn đường). Chỉ mở đường lên 304: cửa phòng bảo vệ, cầu thang lên, cửa 304, tủ bình cứu hỏa và tủ 304; mọi thứ khác nói RE-TEST-FIRST. Trở lại bảo vệ sau quyết định dùng menu bà Năm.

**Kết quả, đường ra:** nam_met=true; key_held=true; người chơi dẫn nhóm lên tầng ba (C3-01-HALL) rồi vào 304 (C3-02), không tiêu hao chìa.

**Khối C3-01-HALL** — Lần đầu lên hành lang tầng ba khi dẫn nhóm, chưa fire_disproved

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C3-01-HALL-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Cả nhóm lên tới đầu cầu thang tầng ba. Hành lang nắng chiều, không lửa, không khói; Trang, Đức, bà Năm đứng cạnh cầu thang. | `C3-01-HALL-SFX01`: [Tiếng sân trường vọng lên, bình thường như mọi chiều.] | Âm 1 giây; Enter giữ phụ đề | Không đổi. | C3-01-HALL-D02 |
| C3-01-HALL-D02 | Thoại | Trang: Linh… nhìn kìa. Hành lang vẫn y nguyên, không có lấy một vết cháy. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-HALL-D03 |
| C3-01-HALL-D03 | Thoại | Linh: Không thể nào. Lúc nãy lửa bén lên tận cửa lớp, khói đen kín cả trần nhà cơ mà. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-HALL-D04 |
| C3-01-HALL-D04 | Thoại | Trang: Tường không ám khói, sàn cũng chẳng có tí bột chữa cháy nào… Vậy là bà Năm nói đúng. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-HALL-D05 |
| C3-01-HALL-D05 | Thoại | Linh: Khoan, để tớ xem cái tủ bình cứu hỏa đã. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-HALL-E06 |
| C3-01-HALL-E06 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh tự đi tới tủ bình cứu hỏa, dừng bên trái tủ để tủ không bị che; trong tủ bình vẫn nguyên. | `C3-01-HALL-SFX06`: [Tiếng bước chân Linh dọc hành lang, dừng trước tủ bình cứu hỏa.] | Tới nơi; Enter giữ phụ đề | Không đổi. | C3-01-HALL-D07 |
| C3-01-HALL-D07 | Thoại | Linh: Bình vẫn nằm nguyên trên giá, chốt niêm phong còn chưa đứt. Lúc nãy chính tay tớ rút chốt, xịt gần hết cả bình mà… | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-HALL-D08 |
| C3-01-HALL-D08 | Thoại | Linh: Vậy là đúng rồi. Lúc nãy tụi mình thực sự bị ảo giác. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-HALL-D09 |
| C3-01-HALL-D09 | Thoại | Đức: Vậy càng phải cất cuốn sổ đi sớm. Vào 304 thôi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-01-HALL-E10 |
| C3-01-HALL-E10 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Trả điều khiển; Linh đứng trước tủ, cả nhóm lại đi theo. | Không âm bổ sung. | 0,3 giây | fire_disproved=true; mục tiêu OBJ-05 | EXP |


**Tài nguyên:** MAP-GUARD, CHAR-NAM, PROP-KEY. **Ước tính:** đọc 45–65 giây; khám phá 0; hiệu ứng 0,7 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C3-02 — Thử cất sổ và kiểm chứng lối thoát

**Vai trò:** Bắt buộc.

**Khu vực và môi trường:** 304 còn lạnh trước khóa; khóa xong trở lại nắng chiều. Cầu thang dẫn xuống bảo vệ; cổng nhìn ra ngoài.

**Nhân vật, đầu → cuối:** Bốn người trước tủ → chân cầu thang (hình chuyển) → ngưỡng trong cổng → bà Năm dẫn nhóm vào phòng giáo viên gọi thầy Hùng; chưa rời trường.

**Điều kiện vào:** key_held; nam_met; chưa lock_verified.

**Kích hoạt:** Sau C3-01-HALL, Linh dẫn nhóm vào 304 và E đúng ngăn dưới; các đồ khác chỉ nhắc RE-TEST-FIRST.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ-05: “Cất sổ vào ngăn dưới và khóa tủ cùng bà Năm.”

**Mục tiêu sau:** OBJ-06: “Gặp thầy Hùng ở phòng giáo viên dưới sảnh.”

**Khối C3-02-MAIN** — E ngăn dưới

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C3-02-MAIN-D01 | Thoại | Bà Năm: Ngăn dưới cùng đây con. Đặt sổ nằm phẳng vào trong rồi khóa cửa lại cho bà. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-02-MAIN-E02 |
| C3-02-MAIN-E02 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh dùng chìa mở ngăn dưới, đặt sổ nằm phẳng, đóng ngăn, xoay khóa; không tạo sổ thứ hai. | `C3-02-MAIN-SFX02`: [Ổ khóa khép lại. Tiếng ghế kéo ngừng.] | 0,8 giây; Enter giữ phụ đề | register_location=CABINET; cabinet_locked=true; book_cover_closed=true; phenomenon suy ra SUSPENDED | C3-02-MAIN-D03 |
| C3-02-MAIN-D03 | Thoại | Trang: …Linh, cậu còn nghe thấy gì không? Tiếng điểm danh ấy. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-02-MAIN-D04 |
| C3-02-MAIN-D04 | Thoại | Linh: Không. Im hẳn rồi, cả tiếng ghế kéo ở bàn cuối cũng ngừng. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-02-MAIN-E05 |
| C3-02-MAIN-E05 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Cắt ngắn: cả nhóm xuống cầu thang, qua sảnh, đứng trước cổng trường. | Nền trường bình thường trở lại. | 0,5 giây | Không đổi. | C3-02-MAIN-D06 |
| C3-02-MAIN-D06 | Thoại | Đức: Nếu lần này cổng chịu mở thì đúng là cuốn sổ đã giữ tụi mình lại trong trường. | Linh, Trang, Đức đứng lùi cách cổng vài bước; bà Năm đứng bên phải nhóm. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-02-MAIN-D07 |
| C3-02-MAIN-D07 | Thoại | Bà Năm: Để bà ra mở thử xem. Mấy đứa đứng lùi lại sau bà. | Bà Năm tự đi tới sát cổng, quay lưng về phía bọn trẻ (tạm dùng hình đứng tới khi có sprite quay lưng); câu thoại hiện khi bà tới nơi. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-02-MAIN-E08 |
| C3-02-MAIN-E08 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Bà Năm mở cổng; sau cổng là ánh chiều và đường ngoài trường, không phải hành lang. Nhóm đứng bên trong. | `C3-02-MAIN-SFX08`: [Cổng mở ra phía ngoài trường.] | 0,7 giây; Enter giữ phụ đề | lock_verified=true; NOTE-ESCAPE-01 | C3-02-MAIN-D09 |
| C3-02-MAIN-D09 | Thoại | Bà Năm: Mở rồi… Ra được thật rồi các con ạ. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-02-MAIN-D10 |
| C3-02-MAIN-D10 | Thoại | Trang: Vậy là cất sổ vào tủ thì yên thật. Cách của bà đã có tác dụng. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-02-MAIN-D12 |
| C3-02-MAIN-D12 | Thoại | Trang: Về thôi, Linh. Về ngay lúc còn về được. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-02-MAIN-D11 |
| C3-02-MAIN-D11 | Thoại | Linh: Bà cho con giữ chiếc chìa này được không ạ? Lỡ có chuyện gì, tụi con còn tự khóa tủ lại được. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-02-MAIN-D13 |
| C3-02-MAIN-D13 | Thoại | Bà Năm: Ừ, con cứ cầm lấy. Mà thầy Hùng vẫn còn ở phòng giáo viên ngoài sảnh. Bà phải gọi thầy ra đã rồi mới khóa cổng được. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-02-MAIN-D14 |
| C3-02-MAIN-D14 | Thoại | Linh: Tụi con sẽ đi cùng bà ạ. Trang sổ hôm cháy bị viết đè, con muốn hỏi thầy trước khi về. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-02-MAIN-E15 |
| C3-02-MAIN-E15 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Cắt ngắn: bà Năm dẫn cả nhóm từ cổng quay vào sảnh, tới cửa phòng giáo viên. | `C3-02-MAIN-SFX15`: [Cả nhóm theo bà Năm quay vào sảnh, tới phòng giáo viên.] Bước chân thường. | 0,5 giây; Enter giữ phụ đề | Chuyển nhóm vào phòng giáo viên. | C3-03 |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Không chạy lại thử. Kiểm tra ngăn trên dùng RE-CAB-UPPER, đóng bìa không thay khóa. Không chọn ending tại đây.

**Kết quả, đường ra:** Sổ nằm CABINET, cabinet_locked=true; lock_verified chỉ true sau nhìn thấy cổng mở; giữ chìa. Bà Năm cần gọi thầy Hùng ra trước khi khóa cổng, nên nhóm theo bà vào phòng giáo viên (E15); tự chuyển C3-03.

**Tài nguyên:** PROP-CABINET, MAP-GUARD, AUD-LOCK. **Ước tính:** đọc 20–35 giây; khám phá 3–8 giây; hiệu ứng 2 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C3-03 — Gặp thầy Hùng

**Vai trò:** Bắt buộc.

**Khu vực và môi trường:** Phòng giáo viên dưới sảnh có sách đóng thùng; ánh chiều bình thường; trường đang tạm yên.

**Nhân vật, đầu → cuối:** Nhóm bốn người theo bà Năm từ cổng vào phòng giáo viên; Hùng cạnh bàn sách → Hùng đòi lên xem tủ, đi trước, cả nhóm theo lên 304 ở đầu C3-04.

**Điều kiện vào:** lock_verified; sổ trong tủ; chưa hung_met.

**Kích hoạt:** Chuyển tiếp sau thử lối ra.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ-06: “Gặp thầy Hùng ở phòng giáo viên dưới sảnh.”

**Mục tiêu sau:** OBJ-07: “Quyết định rời trường hoặc tiếp tục tìm hiểu.”

**Khối C3-03-MAIN** — Gặp chính thức lần đầu

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C3-03-MAIN-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Phòng giáo viên dưới sảnh; Hùng đang thu xếp sách vào thùng trước khi nghỉ hưu, ngẩng lên khi nhóm bước vào. | Bước chân dừng ở cửa. | 0,7 giây | npc_stage=DECISION | C3-03-MAIN-D02 |
| C3-03-MAIN-D02 | Thoại | Thầy Hùng: Các em vẫn còn ở đây à? Nãy giờ thầy ra cổng mấy lần mà cổng cứ khóa chặt. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-03-MAIN-D13 |
| C3-03-MAIN-D13 | Thoại | Trang: Tụi em cũng bị kẹt ạ. Linh vừa mở cuốn sổ điểm danh 12A3 trên 304 là có giọng ai cứ đọc mãi một cái tên. Rồi tụi em mở mắt ra đã thấy lửa cháy khắp hành lang. Dập lửa xuống được tới đây thì bà Năm bảo chẳng có cháy nào cả, còn cổng thì bước qua lại thấy mình đứng trong sảnh. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-03-MAIN-D03 |
| C3-03-MAIN-D03 | Thoại | Trang: Bà Năm bảo phải cất cuốn sổ vào tủ rồi khóa lại thì mọi chuyện sẽ trở lại bình thường. Sau khi tụi em làm xong thì cổng đã mở ra được rồi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-03-MAIN-D04 |
| C3-03-MAIN-D04 | Thoại | Thầy Hùng: Sổ 12A3? À… sáng nay thầy lấy ra, định… kiểm tra trước khi đóng thùng. Chắc là thầy quên cất. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-03-MAIN-D05 |
| C3-03-MAIN-D05 | Thoại | Linh: Trang ngày xảy ra cháy có một dòng bị viết đè. Dòng tên Nguyễn Thu Nga. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-03-MAIN-D06 |
| C3-03-MAIN-D06 | Thoại | Thầy Hùng: Hồ sơ ghi về em ấy đã lâu lắm rồi. Chuyện cũng hơn mười năm rồi, các em đừng… | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-03-MAIN-D07 |
| C3-03-MAIN-D07 | Thoại | Đức: Em là em trai chị Nga. Mười năm nay nhà em chỉ được nghe một câu: chị đã tự quay vào lấy đồ lúc trường bốc cháy. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-03-MAIN-D08 |
| C3-03-MAIN-D08 | Thoại | Thầy Hùng: Đức… thầy biết em. Nhưng giờ không phải lúc nói đến chuyện này. Các em nên về đi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-03-MAIN-D09 |
| C3-03-MAIN-D09 | Thoại | Linh: Tụi em chưa biết hôm đó đã xảy ra chuyện gì. Nhưng nếu phải hỏi, tụi em muốn hỏi đúng người. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-03-MAIN-D11 |
| C3-03-MAIN-D11 | Thoại | Thầy Hùng: …Cuốn sổ đang để ở tủ nào? Thầy phải lên xem tận mắt nó đã khóa chắc chưa. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-03-MAIN-D12 |
| C3-03-MAIN-D12 | Thoại | Bà Năm: Ngăn dưới cùng phòng 304, con bé khóa rồi. Thầy không yên tâm thì lên mà xem. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-03-MAIN-E10 |
| C3-03-MAIN-E10 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Hùng rời bàn, đi trước lên 304 xem tủ; cả nhóm theo sau. | `C3-03-MAIN-SFX10`: [Thầy Hùng đặt chồng sách xuống, đi trước lên phòng 304. Cả nhóm theo sau.] Bước chân ngắn. | 0,5 giây; Enter giữ phụ đề | hung_met=true; NOTE-HUNG-01 | C3-04 |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Chưa có tự do điều tra trong chuỗi thử–gặp–quyết định; các lần sau là C5-01.

**Kết quả, đường ra:** hung_met=true; chưa confessed, chưa records_read; C3-04.

**Tài nguyên:** MAP-HUNG, CHAR-HUNG, PROP-BOOKS. **Ước tính:** đọc 35–50 giây; khám phá 0; hiệu ứng 0,7 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C3-04 — Có thể ra về

**Vai trò:** Bắt buộc; quyết định B sớm hoặc tiếp tục.

**Khu vực và môi trường:** 304 ánh chiều bình thường; sổ trong tủ khóa; cổng thông. Tiếng gõ tủ là dư âm một lần, không bật lại vòng lặp.

**Nhân vật, đầu → cuối:** Cả năm người quanh tủ → nếu tiếp tục: Linh ở 304, Đức bàn cuối, Trang/Hùng lớp bên, bà Năm bảo vệ.

**Điều kiện vào:** lock_verified và hung_met và key_held; register_location=CABINET.

**Kích hoạt:** Kết thúc C3-03: thầy Hùng nghe sổ đã cất thì đòi lên xem tận mắt; cả nhóm theo thầy lên 304, tiếng gõ vang lên khi thầy đứng sát tủ.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ-07: “Quyết định rời trường hoặc tiếp tục tìm hiểu.”

**Mục tiêu sau:** Rời: OBJ-18 “Cùng mọi người ra khỏi trường.”; tiếp tục: OBJ-08 “Đọc bản ghi sơ tán và báo cáo ở phòng bảo vệ.”

**Quy tắc nhánh:** DECIDE và REOPEN là hai màn nút riêng, không bày cả bốn cùng lúc. Không có xác nhận thứ hai cho B vì nhãn đã nêu kết quả rõ. Mở lại xong gợi C3-05 nhưng người chơi có thể tới ảnh hoặc thùng trước.

**Khối C3-04-MAIN** — Lần vào đầu

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C3-04-MAIN-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Hùng đứng sát tủ đóng; một nhịp rung rất nhẹ, thầy lùi lại một bước. | `C3-04-MAIN-SFX01`: [Một tiếng gõ — trong tủ đã khóa.] | 0,3 giây; Enter giữ phụ đề | Không đổi. | C3-04-MAIN-D02 |
| C3-04-MAIN-D02 | Thoại | Đức: Tủ khóa rồi, không còn nghe tiếng điểm danh nữa… Nhưng như thế chẳng phải chị tớ lại bị nhốt trong đó sao? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-04-MAIN-D03 |
| C3-04-MAIN-D03 | Thoại | Bà Năm: Bà cũng không biết nữa, con ạ. Bao năm nay bà chỉ biết khóa lại thì sẽ không còn nghe tiếng điểm danh đấy nữa… còn con bé có được yên hay không, bà không dám chắc. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-04-MAIN-D04 |
| C3-04-MAIN-D04 | Thoại | Đức: Nếu tụi mình quay về lúc, người ta vẫn sẽ kể lại chuyện chị dại dột tự đâm đầu vào chỗ chết. Như mười năm nay. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-04-MAIN-D05 |
| C3-04-MAIN-D05 | Thoại | Trang: Linh… cổng đang mở. Tớ thì muốn về lắm rồi. Nhưng nếu cậu quyết tâm đi.. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | CHOICE nhóm DECIDE |

**Khối C3-04-STAY** — Chọn ở lại; phát một lần, lần chọn lại mở thẳng xác nhận

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C3-04-STAY-D01 | Thoại | Linh: Tớ muốn xem hết giấy tờ còn lại. Nhưng mở sổ ra, có khi mình lại bị giữ trong này. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-04-STAY-D02 |
| C3-04-STAY-D02 | Thoại | Trang: …Thì tớ ở cùng. Cậu giữ chìa, có gì mình khóa lại rồi chạy. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-04-STAY-D03 |
| C3-04-STAY-D03 | Thoại | Đức: Tớ cũng ở lại. Tớ phải biết được hôm đó chị đã ở đâu. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-04-STAY-D04 |
| C3-04-STAY-D04 | Thoại | Bà Năm: Sổ thì lúc nào cũng cất về ngăn này được. Còn giấy tờ cũ hồi đó, để bà lấy cho các con xem. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-04-STAY-D05 |
| C3-04-STAY-D05 | Thoại | Thầy Hùng: Thầy… về phòng giáo viên dưới sảnh. Để thầy xem còn giữ được giấy tờ gì. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-04-CONFIRMBOX |

**Khối C3-04-CONFIRMBOX** — Trước khi mở sổ

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C3-04-CONFIRMBOX-TXT01 | Chữ màn hình | Mở lại sổ sẽ kích hoạt ký ức và chặn đường ra. Bạn vẫn giữ chìa khóa để cất sổ và rút lui. | Chữ giữa khung, đủ tương phản. | Giữ nền hiện tại. | Enter | Không đổi. | CHOICE nhóm REOPEN |

**Khối C3-04-CONFIRM** — Xác nhận mở lại

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C3-04-CONFIRM-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh mở khóa, lấy sổ, mở trang ngày cháy. Ánh chiều nhạt lạnh, không phát lại C1-04. | `C3-04-CONFIRM-SFX01`: [Âm thanh ngoài sân lại lặng đi.] | 0,7 giây; Enter giữ phụ đề | cabinet_locked=false; register_location=LINH; book_cover_closed=false; investigate=true; phenomenon=ACTIVE | C3-04-CONFIRM-D02 |
| C3-04-CONFIRM-D02 | Thoại | Trang: Tớ xuống phòng giáo viên ngồi cùng thầy. Thầy mà giấu gì, tớ sẽ thấy. Có chuyện gì cậu cứ xuống đó tìm tớ. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-04-CONFIRM-D03 |
| C3-04-CONFIRM-D03 | Thoại | Bà Năm: Bà về phòng bảo vệ lục lại bản ghi hôm ấy. Đứa nào muốn xem thì sang phòng bà. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-04-CONFIRM-E04 |
| C3-04-CONFIRM-E04 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Mờ chuyển ngắn đặt Trang/Hùng ở lớp, bà Năm ở bảo vệ; Đức giữ 304. | Gió nhỏ. | 0,4 giây | npc_stage=INVESTIGATE; OBJ tính lại | EXP |

**Các lựa chọn** — chỉ xuất hiện tại đích CHOICE được chỉ định; hỏi thêm không quyết định kết thúc.

| Mã | Nhãn nguyên văn | Điều kiện hiển thị | Câu đáp / nhịp đáp | Kết quả | Đích |
| --- | --- | --- | --- | --- | --- |
| C3-04-CHOICE01 | Về thôi. Để sổ khóa trong tủ. | Nhóm DECIDE | B-01-EARLY | Chủ động B; sổ chưa lấy ra | B-01 |
| C3-04-CHOICE02 | Ở lại tìm xem Nga đã ở đâu. | Nhóm DECIDE | C3-04-STAY; đã xem thì C3-04-CONFIRMBOX | Chưa đổi trạng thái | C3-04-STAY hoặc C3-04-CONFIRMBOX |
| C3-04-CHOICE03 | Mở sổ và tiếp tục điều tra. | Nhóm REOPEN | C3-04-CONFIRM | Mở lại, giữ chìa | C3-04-CONFIRM |
| C3-04-CHOICE04 | Chưa mở. Xem lại quyết định. | Nhóm REOPEN | Không thêm thoại. | Không mất chìa, không đổi sổ/hiện tượng | CHOICE nhóm DECIDE |

**Lối quay lại và tương tác sau:** Hủy xác nhận quay đúng menu hai nút; không lặp gõ/đối thoại mở. Chưa xác nhận thì không trả khám phá.

**Kết quả, đường ra:** Chọn ở lại chưa thay sổ; chỉ CONFIRM mở tủ. Không tự đọc bản ghi, không tự lấy băng.

**Tài nguyên:** PROP-CABINET, UI-CHOICE, AUD-KNOCK. **Ước tính:** đọc 35–60 giây; lựa chọn tùy người; hiệu ứng 1 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C3-05 — Ba mươi hai người ở cổng

**Vai trò:** Bắt buộc cho A; có thể đọc trước/sau băng và thú nhận.

**Khu vực và môi trường:** Bảo vệ trong hiện tượng, ánh bàn giấy rõ; lối cổng chưa thoát.

**Nhân vật, đầu → cuối:** Linh tới bàn; bà Năm bên bàn → giữ nguyên. Trang/Đức/Hùng không nói từ phòng khác.

**Điều kiện vào:** investigate; records_read=false.

**Kích hoạt:** E giấy trên bàn hoặc menu bà Năm chọn bản ghi.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ hiện tại theo mục 5.

**Mục tiêu sau:** Nếu chưa tape_heard: OBJ-09 “Tìm bằng chứng về vị trí của Nga lúc báo động.”; nếu đã nghe/chưa confessed: OBJ-13 “Đối chiếu tư liệu với thầy Hùng.”; nếu confessed: bộ chọn OBJ cho ảnh thiếu hoặc bản bổ sung.

**Khối C3-05-MAIN** — Lần đọc đầu

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C3-05-MAIN-D01 | Thoại | Linh: Hôm cháy, bà trực ở cổng phải không ạ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-05-MAIN-D02 |
| C3-05-MAIN-D02 | Thoại | Bà Năm: Ừ. Còi vừa hú là bà ra đứng cổng, đếm từng tốp học sinh chạy ra sân. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-05-MAIN-D03 |
| C3-05-MAIN-D03 | Thoại | Linh: Lớp 12A3 bà đếm được bao nhiêu người ạ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-05-MAIN-D04 |
| C3-05-MAIN-D04 | Thoại | Bà Năm: Ba mươi hai. Đây, bà ghi ngay lúc ấy, tay còn run. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-05-MAIN-T05 |
| C3-05-MAIN-T05 | Tài liệu | Hiện nguyên văn các chuỗi `DOC-GATE-01 đến DOC-GATE-04; DOC-REPORT-01 đến DOC-REPORT-05` tại mục 5. | Mở tài liệu trên nền tối vừa; không che chữ. | Tiếng giấy nhỏ; không đọc chồng lời. | Enter | Không đổi. | C3-05-MAIN-D06 |
| C3-05-MAIN-D06 | Thoại | Linh: Còn tờ báo cáo này ghi “12A3 đã đủ”. Người báo là thầy Hùng. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-05-MAIN-D07 |
| C3-05-MAIN-D07 | Thoại | Linh: Nguyên nhân ghi là chập điện ở hành lang. Vậy lửa không bắt đầu trong lớp. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-05-MAIN-D08 |
| C3-05-MAIN-D08 | Thoại | Bà Năm: Thầy báo đủ thì bà tin là đủ. Bà cứ nghĩ thầy đã dò lại danh sách lớp rồi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-05-MAIN-D09 |
| C3-05-MAIN-D09 | Thoại | Linh: Trước đó bà có thấy Nga đi qua cổng không ạ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-05-MAIN-D10 |
| C3-05-MAIN-D10 | Thoại | Bà Năm: Bà không nhớ thấy con bé. Mà chiều ấy người ra người vào, bà đâu dám nói là đã nhìn hết. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-05-MAIN-D11 |
| C3-05-MAIN-D11 | Thoại | Bà Năm: Ba mươi hai… Mười năm nay bà vẫn nghĩ về con số ấy. Giá như hôm đó bà hỏi lại thầy một câu. Giờ trường đập đi, chuyện năm ấy cũng chôn luôn cùng nó. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-05-HEARD nếu tape_heard; ngược lại C3-05-UNHEARD |

**Khối C3-05-UNHEARD** — Chưa nghe băng

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C3-05-UNHEARD-D01 | Thoại | Linh: Vậy ngoài sân chỉ có ba mươi hai người. Còn Nga ở đâu thì phải tìm cách khác chứng minh. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-05-UNHEARD-D02 |
| C3-05-UNHEARD-D02 | Thoại | Bà Năm: Phải. Cái gì bà không thấy, bà không dám nói là thật. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-05-SAVE |

**Khối C3-05-HEARD** — Đã nghe băng

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C3-05-HEARD-D01 | Thoại | Linh: Băng ghi Nga vẫn ở trong lớp lúc còi hú. Còn bản ghi của bà cho thấy ngoài sân chỉ có ba mươi hai người. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-05-HEARD-D02 |
| C3-05-HEARD-D02 | Thoại | Bà Năm: Thế thì con giữ cả hai. Bà chỉ làm chứng được con số bà đếm thôi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C3-05-SAVE |

**Khối C3-05-SAVE** — Sau biến thể

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C3-05-SAVE-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh chụp đủ hai giấy; đặt bản gốc lại trên bàn. | Tiếng chụp nhỏ. | 0,4 giây | records_read=true; NOTE-RECORDS-01; OBJ tính lại | EXP |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Lần sau mở DOC-GATE và DOC-REPORT bằng menu xem lại, không lặp hỏi đáp.

**Kết quả, đường ra:** records_read=true sau chụp; lưu bản sao cả hai. Khi đủ bộ cuối, bà cho mang bản gốc ở C6-01; hiện tại bản gốc trên bàn.

**Tài nguyên:** PROP-PAPERS, UI-DOC. **Ước tính:** đọc 40–65 giây; khám phá 5–15 giây; hiệu ứng 0,4 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C4-01 — Ảnh gia đình của Đức

**Vai trò:** Tùy chọn; có thể cung cấp ảnh lớp nếu chưa xem.

**Khu vực và môi trường:** 304, ánh lạnh, thùng có nhãn rõ. Bóng chỉ hướng, không tạo băng.

**Nhân vật, đầu → cuối:** Linh tới Đức ở bàn cuối; Đức cùng xem ảnh. Sau đối chất, dùng chọn “Xem ảnh của chị ở 304” tại Đức ở lớp: Đức nói câu TRANS rồi cùng Linh chuyển về; xong trở về lớp.

**Điều kiện vào:** investigate; family_seen=false; Đức đã gặp.

**Kích hoạt:** E Đức chọn ảnh; không tự chạy khi vào phòng.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ hiện tại.

**Mục tiêu sau:** OBJ tính lại; không bắt xem bóng để mở thùng.

**Khối C4-01-TRANS** — Chỉ nếu Đức đang ở lớp Hùng

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-01-TRANS-D01 | Thoại | Đức: Ừ, mình sang 304 xem ảnh lớp. Xong tớ quay lại với thầy. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-01-TRANS-E02 |
| C4-01-TRANS-E02 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh và Đức chuyển qua hành lang tới bàn cuối 304; không dịch chuyển người khác. | Bước chân nhỏ. | 0,5 giây | Lưu vị trí Đức để trả cuối cảnh | C4-01-MAIN |

**Khối C4-01-MAIN** — Từ TRANS hoặc tương tác tại 304

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-01-MAIN-D01 | Thoại | Đức: Tớ mang ảnh chị theo đây. Mẹ dặn lúc hỏi thì cho người ta xem ảnh để họ còn biết. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-01-MAIN-T02 |
| C4-01-MAIN-T02 | Tài liệu | Hiện nguyên văn các chuỗi `DOC-FAMILY-01` tại mục 5. | Mở tài liệu trên nền tối vừa; không che chữ. | Tiếng giấy nhỏ; không đọc chồng lời. | Enter | Không đổi. | C4-01-MAIN-D03 |
| C4-01-MAIN-D03 | Thoại | Linh: Cậu bé này là cậu à? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-01-MAIN-D04 |
| C4-01-MAIN-D04 | Thoại | Đức: Đúng rồi. Năm đó tớ bảy tuổi. Tớ chỉ nhớ chị hay đèo tớ đi học… | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-01-MAIN-D05 |
| C4-01-MAIN-D05 | Thoại | Linh: Người đứng hàng cuối trong ảnh lớp… trông giống chị cậu lắm. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-01-MAIN-D06 |
| C4-01-MAIN-D06 | Thoại | Đức: Đó là chị tớ đấy. Chị tớ cao nên lúc nào chụp ảnh cũng bị đẩy xuống cuối. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-01-COUNT nếu chưa photo_seen; ngược lại C4-01-PLACE |

**Khối C4-01-COUNT** — Ảnh lớp chưa kiểm tra

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-01-COUNT-T01 | Tài liệu | Hiện nguyên văn các chuỗi `DOC-PHOTO-01 đến DOC-PHOTO-03` tại mục 5. | Mở tài liệu trên nền tối vừa; không che chữ. | Tiếng giấy nhỏ; không đọc chồng lời. | Enter | Không đổi. | C4-01-COUNT-D02 |
| C4-01-COUNT-D02 | Thoại | Linh: Ba mươi ba người. Tớ chụp lại cả bức nhé. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-01-COUNT-D03 |
| C4-01-COUNT-D03 | Thoại | Linh: Hôm cháy có những ai ở đây thì không thể nhìn mỗi ảnh để đoán được. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-01-COUNT-E04 |
| C4-01-COUNT-E04 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Chụp ảnh lớp đủ khung. | Tiếng chụp nhỏ. | 0,3 giây | photo_seen=true; NOTE-PHOTO-01 | C4-01-PLACE |

**Khối C4-01-PLACE** — Sau nhận diện

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-01-PLACE-D01 | Thoại | Linh: Mình để ảnh chị cậu lên bàn cuối nhé? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-01-PLACE-D02 |
| C4-01-PLACE-D02 | Thoại | Đức: Được… Tớ muốn chị biết là tớ vẫn nhận ra chị. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-01-PLACE-E03 |
| C4-01-PLACE-E03 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Đặt ảnh cạnh bàn; bóng trên tường giơ tay về thùng có nhãn. | Gió rất nhẹ; không giọng giải câu đố. | 1,5 giây | family_seen=true; nga_identified=true; family_photo_location=LAST_DESK; NOTE-FAMILY-01 | C4-01-HEARD nếu tape_heard; C4-01-OWNED nếu tape_owned và chưa nghe; còn lại C4-01-FIND |

**Khối C4-01-FIND** — Chưa băng

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-01-FIND-D01 | Thoại | Linh: Đức… cái bóng ở bàn cuối. Nó đang chỉ về cái thùng kia. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-01-FIND-D02 |
| C4-01-FIND-D02 | Thoại | Đức: Tớ thấy rồi. Chắc chị muốn tụi mình mở nó. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-01-FIND-D03 |
| C4-01-FIND-D03 | Thoại | Linh: Xem nhãn trước đã. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-01-END |

**Khối C4-01-OWNED** — Có băng, chưa nghe

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-01-OWNED-D01 | Thoại | Linh: Tớ tìm được cuộn băng này trong thùng. Chắc chị ấy muốn tụi mình nghe nó. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-01-END |

**Khối C4-01-HEARD** — Đã nghe

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-01-HEARD-D01 | Thoại | Linh: Thùng này đựng cuộn băng mình đã nghe. Còn tiếng chị gọi trong băng, tớ ghi lại hết rồi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-01-END |

**Khối C4-01-END** — Mọi biến thể

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-01-END-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Đức lấy lại ảnh gia đình; nếu đến từ lớp, cậu trở về lớp qua mờ chuyển; Linh ở lại 304. | Giấy nhỏ. | 0,4 giây | family_photo_location=DUC; khôi phục vị trí Đức theo npc_stage; OBJ tính lại | EXP |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Ảnh gia đình trả Đức sau cảnh; chỉ giữ ảnh chụp nếu Đức đồng ý qua câu hiện tại. Lần sau RE-DUC-FAMILY.

**Kết quả, đường ra:** family_seen=true, nga_identified=true; nếu chưa photo_seen thì khối COUNT cấp. Đức trở lại vị trí theo npc_stage.

**Tài nguyên:** PROP-FAMILY, PROP-PHOTO, CHAR-NGA, PROP-CRATE. **Ước tính:** đọc 35–55 giây; khám phá 0; hiệu ứng 2 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C4-02 — Hộp băng đúng ngày

**Vai trò:** Bắt buộc cho A.

**Khu vực và môi trường:** 304; thùng dưới máy; nhãn và giấy kiểm kê cùng băng, không giấu trong bóng tối.

**Nhân vật, đầu → cuối:** Linh bên thùng; Đức chỉ nói nếu đang tại 304 → không đổi.

**Điều kiện vào:** investigate; tape_owned=false; không cần family_seen/photo_seen/records_read.

**Kích hoạt:** E thùng.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ hiện tại.

**Mục tiêu sau:** OBJ-10: “Thử cuộn băng trên máy cassette trong 304.”, trừ ưu tiên hậu thú nhận của OBJ.

**Khối C4-02-MAIN** — Lấy lần đầu

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-02-MAIN-T01 | Tài liệu | Hiện nguyên văn các chuỗi `DOC-TAPE-01; DOC-INVENTORY-01 đến DOC-INVENTORY-05` tại mục 5. | Mở tài liệu trên nền tối vừa; không che chữ. | Tiếng giấy nhỏ; không đọc chồng lời. | Enter | Không đổi. | C4-02-MAIN-D02 |
| C4-02-MAIN-D02 | Thoại | Linh: “Tập phát thanh — 12A3 — 11/09/2015.” | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-02-DUC1 nếu Đức cùng phòng; ngược lại C4-02-LABEL |

**Khối C4-02-DUC1** — Đức có mặt

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-02-DUC1-D01 | Thoại | Đức: …Hôm đó là hôm cháy. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-02-LABEL |

**Khối C4-02-LABEL** — Mọi nhánh

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-02-LABEL-D01 | Thoại | Linh: Bên dưới có giấy kiểm kê này: “Băng lấy từ máy ghi âm thu hồi tại phòng 304.” | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-02-DUC2 nếu Đức cùng phòng; ngược lại C4-02-ALONE |

**Khối C4-02-DUC2** — Đức có mặt

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-02-DUC2-D01 | Thoại | Đức: Vậy là cuộn băng đã nằm đây từ hồi dọn phòng. Mười năm rồi chả có ai nghe cả. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-02-DUC2-D02 |
| C4-02-DUC2-D02 | Thoại | Linh: Mang ra máy thử xem. Nhẹ tay thôi, đừng để băng bị kéo ra. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-02-TAKE |

**Khối C4-02-ALONE** — Đức vắng

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-02-ALONE-D01 | Thoại | Linh: Mang ra máy thử xem. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-02-TAKE |

**Khối C4-02-TAKE** — Chốt vật phẩm

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-02-TAKE-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh lấy một băng gốc và chụp nhãn/kiểm kê; để giấy gốc ở thùng. | Giấy và tiếng chụp nhỏ. | 0,4 giây | tape_owned=true; tape_location=LINH; NOTE-TAPE-01; OBJ tính lại | EXP |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Thùng mở, giấy gốc còn; băng không tái xuất. RE-CRATE.

**Kết quả, đường ra:** tape_owned=true; có nhãn/ảnh kiểm kê; chưa tape_heard; tới máy C4-03.

**Tài nguyên:** PROP-CRATE, PROP-TAPE, PROP-INVENTORY. **Ước tính:** đọc 15–30 giây; khám phá 3–10 giây; hiệu ứng 0,4 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C4-03 — Máy hết pin

**Vai trò:** Bắt buộc trước khi xin pin.

**Khu vực và môi trường:** 304; máy không lên nguồn, khay trống in loại pin.

**Nhân vật, đầu → cuối:** Linh cạnh máy; Đức tại bàn cuối nếu INVESTIGATE; nếu vắng chỉ Linh.

**Điều kiện vào:** tape_owned; chưa power_known; chưa batteries_owned.

**Kích hoạt:** E máy.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ-10: “Thử cuộn băng trên máy cassette trong 304.”

**Mục tiêu sau:** OBJ-11: “Hỏi bà Năm lấy bộ 4 pin AA 1,5 V.”

**Khối C4-03-MAIN** — Lần đầu kiểm tra nguồn

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-03-MAIN-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh lắp băng, nhấn nút; đèn không sáng. Mở nắp khay pin. | Nút bấm cơ, không âm phát. | 0,5 giây | tape_location=PLAYER | C4-03-MAIN-D02 |
| C4-03-MAIN-D02 | Thoại | Linh: Nguồn không sáng… À, trong máy không có pin | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-03-MAIN-T03 |
| C4-03-MAIN-T03 | Tài liệu | Hiện nguyên văn các chuỗi `DOC-BATTERY-01` tại mục 5. | Mở tài liệu trên nền tối vừa; không che chữ. | Tiếng giấy nhỏ; không đọc chồng lời. | Enter | Không đổi. | C4-03-WITH nếu Đức cùng phòng; ngược lại C4-03-ALONE |

**Khối C4-03-WITH** — Đức cùng phòng

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-03-WITH-D01 | Thoại | Đức: Hay ta thử hỏi bà Năm đi. Mấy thứ lặt vặt của trường bà cất hết ở phòng bảo vệ. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-03-WITH-D02 |
| C4-03-WITH-D02 | Thoại | Linh: Oke. Bốn viên AA một phẩy năm vôn… Để tớ ghi lại cho khỏi quên. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-03-END |

**Khối C4-03-ALONE** — Đức vắng

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-03-ALONE-D01 | Thoại | Linh: Bốn viên AA, một phẩy năm vôn… Xuống hỏi bà Năm xem. Phòng bảo vệ chắc có. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-03-END |

**Khối C4-03-END** — Sau ghi loại pin

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-03-END-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh tháo băng, đóng nắp khay. | Nắp khép nhẹ. | 0,3 giây | tape_location=LINH; power_known=true; NOTE-POWER-01; OBJ-11 | EXP |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Nhắc RE-PLAYER-POWER, không giả hỏng băng; máy không nuốt băng.

**Kết quả, đường ra:** power_known=true; băng được tháo và giữ sau thử, không biến mất; mở câu xin pin.

**Tài nguyên:** PROP-PLAYER, PROP-BATTERY. **Ước tính:** đọc 15–25 giây; khám phá 0; hiệu ứng 0,8 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C4-04 — Xin pin ở phòng bảo vệ, phá khóa tủ hồ sơ

**Vai trò:** Bắt buộc cho A.

**Khu vực và môi trường:** Bảo vệ; tủ hồ sơ xanh góc phải (ngăn dưới có pin), bàn bà Năm có ngăn kéo, bàn nhỏ có phích nước và hộp kẹp tóc.

**Nhân vật, đầu → cuối:** Linh trước bà Năm; bà chỉ tủ nhưng quên chùm chìa ở nhà → Linh tự tìm tua vít và kẹp tóc, phá khóa ngăn dưới.

**Điều kiện vào:** power_known; tape_owned; chưa batteries_owned.

**Kích hoạt:** Menu bà Năm chọn xin pin (chỉ khi chưa battery_cabinet_known); không tự nhận khi chỉ hỏi bản ghi. Sau C4-04-MAIN, ba đồ vật mới trong phòng bảo vệ mới tương tác được: ngăn kéo bàn (UI-GDRAWER), hộp kẹp tóc (UI-GTABLE), tủ hồ sơ (UI-GCABINET).

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Minigame phá khóa: A/D hoặc ←/→ chọn chốt; giữ W/↑/Space nâng chốt, thả khi chốt nằm trong vạch để cài. Nâng quá vạch là cài hỏng: chốt rơi, kẹp cong thêm một nấc; lần hỏng thứ 4 làm gãy kẹp. Esc tạm dừng.

**Mục tiêu trước:** OBJ-11: “Hỏi bà Năm lấy bộ 4 pin AA 1,5 V.”

**Mục tiêu giữa:** OBJ-11A: “Tìm đồ quanh phòng bảo vệ để mở tủ hồ sơ của bà Năm.”

**Mục tiêu sau:** OBJ-12: “Lắp pin và thử băng tại phòng 304.”

**Khối C4-04-MAIN** — Bà Năm chỉ tủ pin

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-04-MAIN-D01 | Thoại | Linh: Bà ơi, bà có bốn viên pin AA loại một phẩy năm vôn không ạ? Tụi con tìm được cuộn băng thu đúng ngày cháy. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-04-MAIN-D02 |
| C4-04-MAIN-D02 | Thoại | Bà Năm: Bà có. Vỉ mới bà cất ở ngăn dưới cái tủ hồ sơ góc kia. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-04-MAIN-D03 |
| C4-04-MAIN-D03 | Thoại | Bà Năm: Ơ… chùm chìa tủ đâu rồi nhỉ? Thôi chết, sáng nay bà để quên ở nhà mất rồi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-04-MAIN-D04 |
| C4-04-MAIN-D04 | Thoại | Linh: Hôm đó lớp 12A3 có tập phát thanh phải không bà? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-04-MAIN-D05 |
| C4-04-MAIN-D05 | Thoại | Bà Năm: Ừm. Hôm đó bà nghe tiếng nhạc trên tầng ba. Bà ở dưới nên cũng chẳng biết các cháu tập đến lúc nào. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-04-MAIN-D06 |
| C4-04-MAIN-D06 | Thoại | Linh: Dạ. Để tụi con nghe thử xem băng ghi được gì. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-04-MAIN-D07 |
| C4-04-MAIN-D07 | Thoại | Linh: Nhưng con phải mở được tủ đã, mà muốn mở được thì phải có mẹo. Bà cho con thử mở nhé? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-04-MAIN-D08 |
| C4-04-MAIN-D08 | Thoại | Bà Năm: Được thôi. Nhưng mà, mẹo gì vậy con? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-04-MAIN-D09 |
| C4-04-MAIN-D09 | Thoại | Linh: Dạ, mẹo m… Con cần một cái mảnh để nâng chốt, với một cái cứng để xoay ổ khóa. Để con tìm quanh đây xem có gì dùng được ạ. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | EXP |

Kết thúc khối đặt battery_cabinet_known=true; NOTE-POWER-01A; OBJ-11A.

**Khối C4-04-DRAWER** — Tua vít trong ngăn bàn

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-04-DRAWER-D01 | Thoại | Linh: Ngăn kéo bàn bà Năm… sổ trực, bút bi, mấy con ốc. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-04-DRAWER-E02 |
| C4-04-DRAWER-E02 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh lấy chiếc tua vít đầu dẹt nhỏ trong ngăn kéo. | Kim loại lách cách khẽ. | 0,3 giây | screwdriver_held=true | C4-04-DRAWER-D03 |
| C4-04-DRAWER-D03 | Thoại | Linh: Tua vít nhỏ. Cắm vào đáy ổ khóa mở được đó. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | EXP |

**Khối C4-04-HAIRPIN** — Kẹp tóc cạnh phích nước

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-04-HAIRPIN-D01 | Thoại | Linh: Hộp kẹp tóc của bà Năm, để ngay cạnh phích nước. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-04-HAIRPIN-E02 |
| C4-04-HAIRPIN-E02 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh lấy một chiếc kẹp tóc, bẻ thẳng một đầu. | Tiếng kẹp kim loại bật nhẹ. | 0,3 giây | hairpin_held=true | C4-04-HAIRPIN-D03 |
| C4-04-HAIRPIN-D03 | Thoại | Linh: Bà cho con mượn một cái kẹp nhé. Con duỗi thẳng ra nâng chốt thử xem. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | EXP |

**Khối C4-04-PICK** — Bắt đầu phá khóa

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-04-PICK-D01 | Thoại | Linh: Tua vít giữ lực ở đáy ổ, kẹp nâng từng chốt một… Từ từ thôi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | LOCK-PICK |

**Minigame LOCK-PICK:** năm chốt, mỗi chốt một vạch cài cố định. Mở đủ năm chốt → C4-04-OPEN. Gãy kẹp → hairpin_held=false → C4-04-BREAK; hộp kẹp còn nhiều cái nên người chơi lấy lại được, không kẹt tiến độ.

**Khối C4-04-OPEN** — Tủ mở, lấy pin

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-04-OPEN-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Ngăn dưới bật mở; Linh lấy vỉ bốn viên pin đúng nhãn, đặt tua vít lại lên bàn. | Ổ khóa xoay cạch, ngăn kéo trượt ra. | 0,4 giây | batteries_owned=true; battery_location=LINH; screwdriver_held=false; hairpin_held=false; NOTE-POWER-02; OBJ-12 | C4-04-OPEN-D02 |
| C4-04-OPEN-D02 | Thoại | Linh: Mở được rồi! Vỉ bốn viên AA, vừa đủ luôn. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-04-OPEN-D03 |
| C4-04-OPEN-D03 | Thoại | Bà Năm: Ơ, con mở được thật à. Thế con cầm pin đi, tua vít để lại trên bàn cho bà. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-04-OPEN-D04 |
| C4-04-OPEN-D04 | Thoại | Linh: Con cảm ơn bà. Con mang pin lên lắp luôn ạ. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | EXP |

**Khối C4-04-BREAK** — Kẹp gãy

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-04-BREAK-D01 | Thoại | Linh: Tách… gãy mất rồi. Phải lấy cái kẹp khác thôi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | EXP |

**Lựa chọn:** không có nút quyết định; Enter đọc tiếp. Phá khóa là thao tác, không có đáp án đúng/sai để chọn.

**Lối quay lại và tương tác sau:** Đã biết tủ, chưa pin: bà Năm dùng RE-NAM-LOCK. Tủ thiếu đồ: RE-GCAB-NEED-BOTH / RE-GCAB-NEED-SCREWDRIVER / RE-GCAB-NEED-HAIRPIN. Đã cầm đồ: RE-GDRAWER-TAKEN / RE-GTABLE-TAKEN. Đã có pin: RE-NAM-BAT, RE-GCAB-DONE, RE-GDRAWER-DONE, RE-GTABLE-DONE.

**Kết quả, đường ra:** batteries_owned=true, battery_location=LINH; tua vít và kẹp trả lại; không records_read nếu chưa đọc.

**Tài nguyên:** PROP-BATTERY, CHAR-NAM, ảnh tạm `ui/lockpick/screwdriver.png`, `ui/lockpick/hairpin.png`, `sprites/props/hairpin_box.png`; ổ khóa vẽ bằng hình khối (asset tạm, có thể thay). **Ước tính:** đọc 40–60 giây; khám phá 20–40 giây; minigame 20–60 giây.

### C4-05 — Phát băng

**Vai trò:** Bắt buộc cho A; phát đầy đủ một lần.

**Khu vực và môi trường:** 304; đèn máy sáng; khung vẫn là hiện tại, không dựng cái chết.

**Nhân vật, đầu → cuối:** Linh bên máy; Đức ở bàn cuối chuyển tới cạnh máy → giữ 304. Cảnh này luôn trước thú nhận nên Đức chưa bị đặt sang lớp.

**Điều kiện vào:** tape_owned và batteries_owned; chưa tape_heard; npc_stage=INVESTIGATE.

**Kích hoạt:** E máy đủ đồ.

**Quyền điều khiển:** Khóa di chuyển trong cảnh. Người chơi bấm **Phát thử**, **Lấy băng** và **Phát băng** trên ảnh máy. Esc tạm dừng và trở lại đúng nhịp. Khung hình lộ đoạn cháy giữ đến khi người chơi tiếp tục sang màn sửa.

**Mục tiêu trước:** OBJ-12: “Lắp pin và thử băng tại phòng 304.”

**Mục tiêu sau khi nghe trọn bản thu:** OBJ-13: “Đối chiếu tư liệu với thầy Hùng.”

**Khối C4-05-TRIAL** — Phát thử. Linh lắp pin, người chơi bấm phát thử, nghe băng rè rồi kẹt và bấm lấy băng. Sau ảnh cận dây băng cháy, người chơi đặt hai vạch cắt, bỏ đoạn cháy, kéo hai đầu sạch lại gần và dán mối nối. Linh lắp lại băng, sau đó người chơi bấm **Phát băng** để nghe bản thu. Tiến độ cấp `CASSETTE_CONTENT` khi kết thúc cảnh nghe băng.

**Khối C4-05-MAIN** — Lắp lại băng và chờ người chơi bấm Play

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-05-MAIN-E01 | Dàn cảnh | [Linh lắp lại cuộn cassette.] | Linh lắp lại cuộn băng đã nối. Đức tới cạnh máy. | Giữ nền hiện tại. | 1,6 giây | tape_location=PLAYER | C4-05-MAIN-D02 |
| C4-05-MAIN-D02 | Thoại | Linh: Máy lên nguồn rồi. Để tớ ghi lại đoạn phát bằng điện thoại, sau còn đối chiếu. | Giữ cận cảnh máy cassette. | Nền giảm theo MIX-01; chữ luôn hiển thị. | 3 giây | Không đổi. | C4-05-MAIN-D03 |
| C4-05-MAIN-D03 | Thoại | Đức: Cậu cứ để băng chạy đi. Tớ muốn nghe hết. | Nút Phát băng trên ảnh cận cảnh máy cassette. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Bấm Phát băng | Không đổi. | C4-05-MAIN-E05 |

**Khối C4-05-RECORDING** — Bản thu và phụ đề chạy tự động theo mốc WAV. Sau lần nghe đầu, menu máy cassette có **Phát lại** và **Đọc bản chép**.

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-05-MAIN-TXT04 | Chữ màn hình | Băng cassette — bản thu ngày 11/09/2015 | Tiêu đề trên ảnh cận cảnh máy khi phát băng. | Bản thu cassette. | Hiện trong lúc phát | Không đổi. | C4-05-MAIN-E05 |
| C4-05-MAIN-E05 | Dàn cảnh | [Tiếng rè.] | Máy chạy; biểu tượng ghi âm ở lần nghe đầu. | Bản thu cassette. | 0–5,00 giây | Không đổi. | C4-05-MAIN-ROOM05 |
| C4-05-MAIN-ROOM05 | Dàn cảnh | [Âm thanh lớp học.] | Giữ cận cảnh máy và hiện phụ đề. | Bản thu cassette. | 5,00–7,90 giây | Không đổi. | C4-05-MAIN-D06 |
| C4-05-MAIN-D06 | Thoại | Thầy Hùng (trên băng): Nga ở lại cất giúp thầy bộ tư liệu nhé, xong rồi em xuống. | Giữ cận cảnh máy và hiện phụ đề. | Bản thu cassette. | 7,90–11,90 giây | Không đổi. | C4-05-MAIN-D07 |
| C4-05-MAIN-D07 | Thoại | Nga (trên băng): Dạ, em cất máy ghi âm luôn phải không thầy? | Giữ cận cảnh máy và hiện phụ đề. | Bản thu cassette. | 11,90–14,70 giây | Không đổi. | C4-05-MAIN-D08 |
| C4-05-MAIN-D08 | Thoại | Thầy Hùng (trên băng): Ừ, để băng chạy hết rồi cất giúp thầy. | Giữ cận cảnh máy và hiện phụ đề. | Bản thu cassette. | 14,70–17,10 giây | Không đổi. | C4-05-MAIN-E09 |
| C4-05-MAIN-E09 | Dàn cảnh | [Tiếng xếp tài liệu.] | Giữ cận cảnh máy và hiện phụ đề. | Bản thu cassette. | 17,10–20,70 giây | Không đổi. | C4-05-MAIN-E10 |
| C4-05-MAIN-E10 | Dàn cảnh | [Còi báo động, hỗn loạn.] | Giữ cận cảnh máy và hiện phụ đề. | Bản thu cassette. | 20,70–23,00 giây | Không đổi. | C4-05-MAIN-D11 |
| C4-05-MAIN-D11 | Thoại | Nga (trên băng): Có ai ngoài đó không, em vẫn ở trong lớp. | Giữ cận cảnh máy và hiện phụ đề. | Bản thu cassette. | 23,00–26,70 giây | Không đổi. | C4-05-MAIN-D12 |
| C4-05-MAIN-D12 | Thoại | Nga (trên băng): Có ai nghe... không... | Giữ cận cảnh máy và hiện phụ đề. | Bản thu cassette. | 26,70 giây đến hết băng | Không đổi. | C4-05-MAIN-E14 hoặc EXP khi phát lại |

**Khối C4-05-REACTIONS** — Linh và Đức đối chiếu điều vừa nghe

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-05-MAIN-E14 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Ghế cuối dịch; bóng Nga đứng sau kính cửa, không chặn lối. | `C4-05-MAIN-SFX14`: [Tiếng ghế kéo — bàn cuối.] | 0,7 giây; Enter giữ phụ đề | Không đổi. | C4-05-MAIN-D15 |
| C4-05-MAIN-D15 | Thoại | Đức: Vậy là… chị gọi… Nhưng mà không ai nghe thấy cả! | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-05-MAIN-D16 |
| C4-05-MAIN-D16 | Thoại | Linh: Lúc còi hú, chị ấy vẫn ở trong lớp. Thầy Hùng nhờ chị ở lại cất đồ mà. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-05-MAIN-D18 |
| C4-05-MAIN-D18 | Thoại | Đức: Đã 10 năm rồi mẹ tớ luôn tự trách mình đã không dặn chị ấy cẩn thận hơn, để chị ấy mất tích. Huhu | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-05-MAIN-D19 |
| C4-05-MAIN-D19 | Thoại | Linh: Đây rõ ràng không phải lỗi của chị ấy. Giờ mình có đoạn băng rồi, Đức. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-05-SIDEB nếu mở C và chưa nghe mặt B; ngược lại C4-05-RECORDS nếu records_read; ngược lại C4-05-NORECORDS |

**Khối C4-05-SIDEB** — Mặt B, chỉ ở lượt đã đạt A và B, khi chưa nghe mặt B. Lý do trong truyện: Linh lờ mờ nhớ những lần lặp trước.

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-05-SIDEB-D01 | Thoại | Linh: Khoan đã. Lúc nãy máy kẹt, tớ kéo ra được một đoạn băng bị cháy đen rồi cắt bỏ đi cho máy chạy được. | Trang bước vào 304 từ cửa, tới đứng cạnh máy cassette. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-05-SIDEB-D02 |
| C4-05-SIDEB-D02 | Thoại | Trang: Ý cậu là sao? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-05-SIDEB-D03 |
| C4-05-SIDEB-D03 | Thoại | Linh: Đoạn ngay sau tiếng còi ấy. Một mặt cháy đen, mặt kia biết đâu vẫn nghe được. Để tớ thử nối lại. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | TAPE-SPLICE |

**Minigame TAPE-SPLICE — Ghép băng cháy.** Đoạn băng cắt ra lúc nãy đã đứt thành bốn mẩu ngắn, xoăn và cháy sém. ←/→ chọn mẩu, Space đặt mẩu lên đầu đọc để nghe thử vài giây có phụ đề (`SPLICE-UI-PIECE-*`). Mẩu ngược mặt chỉ cho `SPLICE-UI-NOISE`, F lật lại. Enter đặt mẩu vào khe kế tiếp, Backspace gỡ mẩu cuối. Đủ bốn khe thì Enter dán: sai thứ tự hiện `SPLICE-UI-JUMBLED` và `SPLICE-UI-HINT-TRANG`, bốn mẩu về khay để xếp lại; còn mẩu ngược thì giữ khe và nhắc lật. Thứ tự đúng: còi hú, thầy gọi, Nga trả lời, bước chân. Không giới hạn thời gian; Esc tạm dừng. Dán đúng mới phát C4-05-SIDEB-TAPE.

**Khối C4-05-SIDEB-TAPE** — Mặt B phát trọn trên ảnh cận máy; side_b_heard chỉ ghi khi hết nhịp cuối.

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-05-SIDEB-TAPE-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Ảnh cận máy cassette; cuộn băng vừa nối chạy qua đầu đọc. | `C4-05-SIDEB-TAPE-SFX01`: [Băng rè. Còi báo cháy hú. Tiếng lửa lách tách ngay ngoài cửa. Từ phía đầu hành lang, có tiếng gọi vọng lại.] | Enter giữ phụ đề | Không đổi. | C4-05-SIDEB-TAPE-D02 |
| C4-05-SIDEB-TAPE-D02 | Thoại | Thầy Hùng (trên băng): Nga ơi! Nga, em còn ở trong lớp không? | Giữ cận cảnh máy và hiện phụ đề. | Lồng tiếng (chưa có file, hiện phụ đề): trên băng; giọng xa, vọng từ đầu hành lang, hổn hển vì chạy cầu thang, hét to qua tiếng còi và tiếng lửa, hoảng hốt thật sự. | Enter | Không đổi. | C4-05-SIDEB-TAPE-D03 |
| C4-05-SIDEB-TAPE-D03 | Thoại | Nga (trên băng): Thầy ơi! Ngoài cửa cháy hết rồi, em không ra được… | Giữ cận cảnh máy và hiện phụ đề. | Lồng tiếng (chưa có file, hiện phụ đề): trên băng; gần mic, giọng con gái 17 tuổi vỡ ra vì sợ, nửa mừng vì nghe thấy thầy, nửa hoảng loạn; ho một tiếng giữa câu. | Enter | Không đổi. | C4-05-SIDEB-TAPE-D04 |
| C4-05-SIDEB-TAPE-D04 | Thoại | Thầy Hùng (trên băng): Thầy không qua được, lửa chắn hết rồi! Em đóng cửa lại, ra chỗ cửa sổ mà ngồi, đừng lao ra hành lang. Thầy xuống gọi người lên cứu em! | Giữ cận cảnh máy và hiện phụ đề. | Lồng tiếng (chưa có file, hiện phụ đề): trên băng; vẫn xa, giọng gấp và quả quyết như đang ra lệnh để trấn an; câu cuối hét to, dứt khoát, nghe như một lời hứa. | Enter | Không đổi. | C4-05-SIDEB-TAPE-E05 |
| C4-05-SIDEB-TAPE-E05 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Giữ cận cảnh máy và hiện phụ đề. | `C4-05-SIDEB-TAPE-SFX05`: [Tiếng bước chân xa dần.] | Enter giữ phụ đề | Không đổi. | C4-05-SIDEB-TAPE-E06 |
| C4-05-SIDEB-TAPE-E06 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Bộ đếm băng trên ảnh máy nhảy từng phút. | `C4-05-SIDEB-TAPE-SFX06`: [Băng vẫn chạy. Tiếng lửa lách tách, còi báo động xa dần. Máy đếm băng trên màn hình nhảy từng phút.] | Enter giữ phụ đề | Không đổi. | C4-05-SIDEB-TAPE-D07 |
| C4-05-SIDEB-TAPE-D07 | Thoại | Nga (trên băng): Thầy ơi?… Thầy lên chưa ạ? | Giữ cận cảnh máy và hiện phụ đề. | Lồng tiếng (chưa có file, hiện phụ đề): trên băng; nhỏ hơn, khàn vì khói, cố gọi to nhưng hụt hơi; còn chút hy vọng. | Enter | Không đổi. | C4-05-SIDEB-TAPE-E08 |
| C4-05-SIDEB-TAPE-E08 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Giữ cận cảnh máy và hiện phụ đề. | `C4-05-SIDEB-TAPE-SFX08`: [Một lúc lâu. Chỉ có tiếng lửa và tiếng ho.] | Enter giữ phụ đề | Không đổi. | C4-05-SIDEB-TAPE-D09 |
| C4-05-SIDEB-TAPE-D09 | Thoại | Nga (trên băng): Thầy bảo em ở yên mà… tại sao thầy không quay lại… | Giữ cận cảnh máy và hiện phụ đề. | Lồng tiếng (chưa có file, hiện phụ đề): trên băng; thì thầm, đứt quãng, khóc không thành tiếng; không trách móc, chỉ ngơ ngác và cô đơn; câu cuối tắt dần vào tiếng rè. | Enter | Không đổi. | C4-05-SIDEB-TAPE-E10 |
| C4-05-SIDEB-TAPE-E10 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Máy dừng; bộ đếm đứng yên. | `C4-05-SIDEB-TAPE-SFX10`: [Không có tiếng bước chân nào quay lại. Băng rè rồi tắt hẳn.] | Enter giữ phụ đề | side_b_heard=true; NOTE-SIDEB-01 | C4-05-SIDEB-REACT |

**Khối C4-05-SIDEB-REACT** — Phản ứng sau mặt B; ghi chú NOTE-SIDEB-01 đã mở.

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-05-SIDEB-REACT-D01 | Thoại | Đức: Giọng nói đó… Đó là của thầy Hùng. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-05-SIDEB-REACT-D02 |
| C4-05-SIDEB-REACT-D02 | Thoại | Linh: Băng còn chạy gần bốn phút sau khi thầy đi. Chừng đó thời gian mà chẳng ai lên. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-05-SIDEB-REACT-D03 |
| C4-05-SIDEB-REACT-D03 | Thoại | Trang: Nhưng thầy biết rõ chị Nga vẫn còn ở trên đấy, thế thì sao báo cáo lại ghi là lớp đủ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-05-SIDEB-REACT-D04 |
| C4-05-SIDEB-REACT-D04 | Thoại | Linh: Tớ đoán là thầy xuống dưới rồi nhưng chẳng nói với ai cả. Chứ nếu thầy báo thì kiểu gì cũng phải có người lên. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-05-SIDEB-REACT-D05 |
| C4-05-SIDEB-REACT-D05 | Thoại | Đức: Vậy còn chị tớ bị nhốt ở đó, đợi thầy đến cứu. Rốt cuộc vì sao thầy lại không quay lại!?? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-05-SIDEB-REACT-D06 |
| C4-05-SIDEB-REACT-D06 | Thoại | Linh: Chuyện này chúng ta phải hỏi thầy cho ra nhẽ. Hôm ấy thầy đã lên tới tận nơi rồi, thế tại sao thầy đi xuống rồi không quay lại nữa? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-05-RECORDS nếu records_read; ngược lại C4-05-NORECORDS |

**Khối C4-05-RECORDS** — Đã đọc báo cáo

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-05-RECORDS-D01 | Thoại | Linh: Phải cho thầy Hùng nghe đoạn băng này. Thầy ghi “đã đủ” trong khi chị ấy còn ở trong phòng. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-05-END |

**Khối C4-05-NORECORDS** — Chưa đọc báo cáo

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-05-NORECORDS-D01 | Thoại | Linh: Phải cho thầy Hùng nghe đoạn băng này. Thầy kêu chị ấy ở lại nhưng chính thầy ghi trong hồ sơ là chị đã về rồi? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C4-05-END |

**Khối C4-05-END** — Kết thúc lần nghe

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C4-05-END-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh dừng ghi âm, lưu bản thu và tháo băng gốc; bóng mờ đi. | Nút dừng cơ nhỏ. | 0,4 giây | tape_heard=true; tape_location=LINH; NOTE-TAPE-02; TRANSCRIPT mở; OBJ-13 | EXP |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Sau nghe chỉ RE-PLAYER-HEARD và bản chép; không bắt phát lại kêu cứu. Bản chép đủ cả đoạn.

**Kết quả, đường ra:** tape_heard=true khi hết nhịp, lưu bản thu điện thoại. Tháo băng gốc mang theo; pin ở máy. C5-04 mở dù chưa records_read/photo_seen.

**Tài nguyên:** PROP-PLAYER, PROP-TAPE, CHAR-NGA, AUD-TAPE, AUD-ALARM, AUD-RUN, UI-RECORD. **Ước tính:** đọc 45–75 giây; khám phá 0; hiệu ứng 6 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C5-01 — Chọn điều muốn hỏi thầy

**Vai trò:** Hub bắt buộc cho A; hỏi thêm tùy chọn.

**Khu vực và môi trường:** Lớp hiện tại, sách và bàn tư liệu. Ánh lạnh trong hiện tượng, đủ đọc.

**Nhân vật, đầu → cuối:** Hùng cạnh bàn, Trang bên phải; Linh đối diện. Đức ở 304 trước đối chất; sau C5-04 ở cạnh Trang.

**Điều kiện vào:** investigate và hung_met.

**Kích hoạt:** E Hùng.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ hiện tại.

**Mục tiêu sau:** OBJ hiện tại; hỏi thêm không đổi mục tiêu chính trừ biết thêm.

**Quy tắc nhánh:** Ưu tiên mở SIGNED > AFTER > OPEN lần đầu > MENU. Hỏi xong dùng MENU trực tiếp. Khi signed, nút viết được thay bằng đọc lại; không tạo giấy trùng.

**Khối C5-01-OPEN** — Lần đầu vào hub trước thú nhận

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-01-OPEN-D01 | Thoại | Thầy Hùng: Các em… tìm được gì rồi? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-01-OPEN-D02 |
| C5-01-OPEN-D02 | Thoại | Linh: Có mấy chỗ… bọn em thấy trong hồ sơ không khớp. Em muốn hỏi thầy từng chuyện một. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-01-MENU |

**Khối C5-01-AFTER** — Tương tác mới sau confessed, chưa signed

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-01-AFTER-D01 | Thoại | Thầy Hùng: Các em mang đủ giấy tờ tới đây nhé. Mình đặt cạnh nhau xem cho rõ, rồi thầy viết lại những việc thầy đã làm. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-01-MENU |

**Khối C5-01-SIGNED** — Tương tác mới sau signed

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-01-SIGNED-D01 | Thoại | Thầy Hùng: Thầy ký xong rồi. Lên phòng 304 đi, thầy đi với các em. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-01-MENU |

**Khối C5-01-MENU** — Đích quay về từ câu hỏi; hoặc tương tác lại trước thú nhận

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-01-MENU-TXT01 | Chữ màn hình | Chọn điều muốn hỏi thầy Hùng. | Chữ giữa khung, đủ tương phản. | Giữ nền hiện tại. | Enter | Không đổi. | CHOICE |

**Các lựa chọn** — chỉ xuất hiện tại đích CHOICE được chỉ định; hỏi thêm không quyết định kết thúc.

| Mã | Nhãn nguyên văn | Điều kiện hiển thị | Câu đáp / nhịp đáp | Kết quả | Đích |
| --- | --- | --- | --- | --- | --- |
| C5-01-CHOICE01 | Hỏi về dòng tên Nga bị sửa. | register_read | C5-02 | Hỏi thêm, không quyết định ending | C5-02 |
| C5-01-CHOICE02 | Hỏi về bản báo lớp đã đủ. | records_read | C5-03 | Hỏi thêm | C5-03 |
| C5-01-CHOICE03 | Cho thầy nghe băng ngày 11/09. | tape_heard và chưa confessed | C5-04 | Đối chất; có băng chưa nghe không hiện | C5-04 |
| C5-01-CHOICE04 | Đối chiếu đủ tư liệu để viết bản xác nhận. | confessed và chưa signed | C5-05 | Kiểm tra điều kiện; không tự cấp giấy | C5-05 |
| C5-01-CHOICE05 | Đọc lại bản bổ sung đã ký. | signed | DOC-SIGNED | Chỉ đọc lại, không ký thêm | UI-READ → C5-01-MENU |
| C5-01-CHOICE06 | Để em kiểm tra thêm. | Luôn | Không thêm lời. | Trả di chuyển | EXP |

**Lối quay lại và tương tác sau:** Mỗi lần quay menu không lặp lời mở; sau thú nhận không có câu chối cũ.

**Kết quả, đường ra:** Các câu hỏi về menu; chọn kiểm tra thêm trả EXP.

**Tài nguyên:** MAP-HUNG, UI-CHOICE. **Ước tính:** đọc mở 8–15 giây; menu tùy người; khám phá 0; hiệu ứng 0. Thời gian đọc là dự kiến, không tự đóng chữ.

### C5-02 — Dòng tên Nga

**Vai trò:** Tùy chọn hỏi thêm.

**Khu vực và môi trường:** Lớp Hùng, ánh sáng theo hiện tượng, lối ra không đổi.

**Nhân vật, đầu → cuối:** Linh/Trang/Hùng cùng bàn; Đức chỉ có sau đối chất và không phát câu trong cảnh này.

**Điều kiện vào:** register_read và menu Hùng.

**Kích hoạt:** Chọn câu hỏi dòng tên.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ hiện tại.

**Mục tiêu sau:** OBJ hiện tại.

**Quy tắc nhánh:** Khi bỏ HINT vì đã nghe băng vẫn đặt asked_register=true và về menu. Sau thú nhận không xét ảnh/chưa ảnh để phát lại lời phủ nhận.

**Khối C5-02-DENY** — Chưa confessed và chưa asked_register

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-02-DENY-D01 | Thoại | Linh: Dòng tên Nga bị viết đè từ “có mặt” thành “vắng”. Vậy ai đã sửa ạ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-02-DENY-D02 |
| C5-02-DENY-D02 | Thoại | Thầy Hùng: Sau vụ cháy năm đó, tất cả sổ sách đều được rà soát lại. Có người bảo Nga về trước rồi nên thầy đã sửa. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-02-DENY-D03 |
| C5-02-DENY-D03 | Thoại | Linh: Người đó tận mắt thấy chị ấy về, hay chỉ đoán thế ạ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-02-DENY-D04 |
| C5-02-DENY-D04 | Thoại | Thầy Hùng: Thầy… lúc đó thầy không hỏi kỹ. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-02-PHOTO nếu photo_seen và chưa asked_register_photo; ngược lại C5-02-HINT |

**Khối C5-02-PHOTO** — Ảnh đã đọc; chưa hỏi đối chiếu ảnh; chưa confessed

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-02-PHOTO-D01 | Thoại | Linh: Ảnh lớp có ba mươi ba người. Sao hồ sơ chỉ tính ba mươi hai ạ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-02-PHOTO-D02 |
| C5-02-PHOTO-D02 | Thoại | Thầy Hùng: Ảnh lớp chỉ cho biết sĩ số. Nó đâu có nói được hôm ấy ai đi học chứ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-02-PHOTO-D03 |
| C5-02-PHOTO-D03 | Thoại | Linh: Dạ, em biết. Nên em mới đi tìm thêm, chứ chưa kết luận gì cả. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-02-HINT; đặt asked_register_photo=true |

**Khối C5-02-HINT** — Sau câu hỏi trước thú nhận; chưa tape_heard thì hiện dòng dưới, đã nghe bỏ khối

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-02-HINT-D01 | Thoại | Trang: Trong danh sách kiểm kê có thiết bị phát thanh của lớp. Hôm đó lớp tập phát thanh… biết đâu máy ghi lại được gì đó quan trọng. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | RETURN-HUNG; đặt asked_register=true |

**Khối C5-02-REPEAT** — Chưa confessed; đã asked_register

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-02-REPEAT-D01 | Thoại | Thầy Hùng: Thầy đã nghe người ta nói Nga về trước. Thầy không hỏi rõ ai đã thấy. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-02-REPEAT-D02 |
| C5-02-REPEAT-D02 | Thoại | Linh: Tụi em vẫn cần chứng cứ để đối chiếu. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-02-PHOTO nếu ảnh mới đọc và chưa asked_register_photo; ngược lại RETURN-HUNG |

**Khối C5-02-CONFIRMED** — confessed ưu tiên cao nhất

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-02-CONFIRMED-D01 | Thoại | Thầy Hùng: Thầy đã sửa dòng đó. Nga có mặt; thầy đã ghi em vắng để che việc thầy báo sai. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-02-CONFIRMED-D02 |
| C5-02-CONFIRMED-D02 | Thoại | Linh: Tụi em sẽ giữ nguyên trang gốc. Việc đính chính phải ghi ở bản bổ sung. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | RETURN-HUNG |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Lần sau trước thú nhận dùng REPEAT, có thể thêm phần ảnh một lần nếu ảnh vừa mới có. Sau thú nhận luôn CONFIRMED.

**Kết quả, đường ra:** Không tự đặt confessed từ câu né; kết thúc RETURN-HUNG.

**Tài nguyên:** UI-DIALOG, PROP-REGISTER. **Ước tính:** đọc lần đầu 20–45 giây; lần sau 5–12 giây; khám phá 0; hiệu ứng 0. Thời gian đọc là dự kiến, không tự đóng chữ.

### C5-03 — “Đủ” là bao nhiêu người?

**Vai trò:** Tùy chọn hỏi thêm.

**Khu vực và môi trường:** Lớp hiện tại; bản chụp hai giấy mở trên điện thoại.

**Nhân vật, đầu → cuối:** Linh/Trang/Hùng ở bàn; Đức không chen lời.

**Điều kiện vào:** records_read.

**Kích hoạt:** Chọn hỏi báo đủ.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ hiện tại.

**Mục tiêu sau:** OBJ hiện tại.

**Khối C5-03-DENY** — Chưa confessed; chưa asked_count

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-03-DENY-D01 | Thoại | Linh: Bà Năm đếm được ba mươi hai học sinh ngoài sân. Vậy mà báo cáo của thầy ghi lớp đã đủ. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-03-DENY-D02 |
| C5-03-DENY-D02 | Thoại | Thầy Hùng: Lúc ấy thầy nghĩ Nga về trước rồi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-03-DENY-D03 |
| C5-03-DENY-D03 | Thoại | Linh: Thầy có tìm chị ấy trước khi báo không ạ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-03-DENY-D04 |
| C5-03-DENY-D04 | Thoại | Thầy Hùng: Không. Lúc đó khói lửa, còi báo động, còn học sinh thì chạy khắp nơi… Các em không biết lúc đó hỗn loạn thế nào đâu. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-03-DENY-D05 |
| C5-03-DENY-D05 | Thoại | Linh: Vậy “đã đủ” là thầy nghĩ thế, chứ thầy chưa kiểm tra. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-03-DENY-D06 |
| C5-03-DENY-D06 | Thoại | Thầy Hùng: Mười năm rồi. Thầy không còn nhớ rõ từng chi tiết nữa. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-03-HEARD nếu tape_heard; ngược lại C5-03-UNHEARD; đặt asked_count=true |

**Khối C5-03-REPEAT** — Chưa confessed; đã asked_count

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-03-REPEAT-D01 | Thoại | Linh: Con số bên ngoài vẫn là ba mươi hai. Mình chưa có lời xác nhận đầy đủ về Nga. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-03-HEARD nếu tape_heard; ngược lại C5-03-UNHEARD |

**Khối C5-03-UNHEARD** — Chưa nghe

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-03-UNHEARD-D01 | Thoại | Trang: Giữ cả hai tờ đã. Mấu chốt là lúc còi hú, chị Nga đang ở đâu? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | RETURN-HUNG |

**Khối C5-03-HEARD** — Đã nghe nhưng chưa đối chất

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-03-HEARD-D01 | Thoại | Trang: Mình có đoạn băng rồi. Cho thầy nghe đi, Linh. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | RETURN-HUNG |

**Khối C5-03-CONFIRMED** — confessed ưu tiên

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-03-CONFIRMED-D01 | Thoại | Linh: Bản ghi ở cổng và lời thầy xác nhận đều là ba mươi hai người ra ngoài. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-03-CONFIRMED-D02 |
| C5-03-CONFIRMED-D02 | Thoại | Thầy Hùng: Đúng. Thầy đã không báo còn thiếu Nga. Thầy sẽ ghi rõ điều đó. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | RETURN-HUNG |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Hỏi lại trước thú nhận dùng REPEAT, sau đó gợi theo trạng thái băng; sau thú nhận CONFIRMED.

**Kết quả, đường ra:** Không nhận giấy mới, không tự confessed; RETURN-HUNG.

**Tài nguyên:** PROP-PAPERS, UI-DIALOG. **Ước tính:** đọc 20–35 giây lần đầu; 8–15 giây lần sau; khám phá 0; hiệu ứng 0. Thời gian đọc là dự kiến, không tự đóng chữ.

### C5-04 — Không thể nói là “đã về”

**Vai trò:** Bắt buộc cho A.

**Khu vực và môi trường:** Lớp hiện tại; tối nhẹ một nhịp có bóng sau Hùng rồi sáng lại. Chữ không chớp tắt.

**Nhân vật, đầu → cuối:** Linh/Trang/Hùng đầu cảnh; Đức được gọi từ 304 qua cảnh chuyển → Đức ở lại lớp đến hết C5-06. Bà Năm vẫn bảo vệ. Nga xuất hiện một nhịp.

**Điều kiện vào:** tape_heard và chưa confessed; không yêu cầu ảnh/bản ghi/các câu hỏi phụ.

**Kích hoạt:** Chọn phát đoạn giao việc ở menu Hùng.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ-13: “Đối chiếu tư liệu với thầy Hùng.”

**Mục tiêu sau:** OBJ-14 “Chụp ảnh lớp trong phòng 304 để đối chiếu.” nếu thiếu ảnh; OBJ-08 nếu thiếu bản ghi; đủ thì OBJ-15 “Nhờ thầy Hùng viết và ký bản bổ sung.”

**Quy tắc nhánh:** Hùng nói “xuống văn phòng” là kể việc thầy làm năm 2015, không thêm khu vực chơi. Khi chưa đọc báo cáo, dùng câu dựa vào lời C3-03, không làm Linh biết trước tường trình.

**Khối C5-04-MAIN** — Một lần

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-04-MAIN-D01 | Thoại | Linh: Để em gọi Đức sang. Chuyện này cậu ấy phải được nghe. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-MAIN-E02 |
| C5-04-MAIN-E02 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Đức bước vào từ cửa phòng giáo viên và đi đến chỗ đứng bên phải thầy Hùng. | Bước chân nhỏ. | Chờ Đức đi tới vị trí. | npc_stage=CONFRONT | C5-04-MAIN-D03 |
| C5-04-MAIN-D03 | Thoại | Linh: Thầy nghe đoạn này giúp em. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-MAIN-D04 |
| C5-04-MAIN-D04 | Thoại | Thầy Hùng (trên băng): Nga ở lại cất giúp thầy bộ tư liệu nhé. Xong rồi em xuống. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-MAIN-D05 |
| C5-04-MAIN-D05 | Thoại | Nga (trên băng): Dạ. Em cất máy ghi âm luôn phải không thầy? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-MAIN-E06 |
| C5-04-MAIN-E06 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh dừng đoạn thu điện thoại ngay sau câu hỏi; băng gốc vẫn được giữ. | Nút dừng nhỏ; không phát kêu cứu. | 0,2 giây | Không đổi. | C5-04-MAIN-D07 |
| C5-04-MAIN-D07 | Thoại | Linh: Chính thầy đã nhờ chị ấy ở lại. Rồi lúc còi hú, băng vẫn còn ghi được cả tiếng chị ấy gọi người. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-MAIN-D08 |
| C5-04-MAIN-D08 | Thoại | Thầy Hùng: Giọng Nga…? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-REPORT nếu records_read; ngược lại C5-04-NOREPORT |

**Khối C5-04-REPORT** — Đã đọc báo cáo

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-04-REPORT-D01 | Thoại | Linh: Vậy sao thầy lại báo lớp đã đủ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-CONFESS |

**Khối C5-04-NOREPORT** — Chưa đọc báo cáo

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-04-NOREPORT-D01 | Thoại | Linh: Vậy sao thầy lại bảo hồ sơ ghi chị ấy đã về trước? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-CONFESS |

**Khối C5-04-CONFESS** — Sau câu hỏi phù hợp

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-04-CONFESS-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Ánh lớp hạ trong 0,3 giây, bóng sau Hùng hiện; hộp chữ giữ sáng. | Gió ngắn, không tiếng nổ. | 0,5 giây | Không đổi. | C5-04-CONFESS-D02 |
| C5-04-CONFESS-D02 | Thoại | Nga: Thầy bảo em ở lại mà. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-CONFESS-E03 |
| C5-04-CONFESS-E03 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Sáng lại, Hùng nhìn bàn, bóng mờ. | Nền hạ thấp. | 0,4 giây | Không đổi. | C5-04-CONFESS-D04 |
| C5-04-CONFESS-D04 | Thoại | Thầy Hùng: Ừ. Thầy dặn em cất tư liệu xong thì xuống văn phòng tìm thầy… | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-CONFESS-D05 |
| C5-04-CONFESS-D05 | Thoại | Thầy Hùng: Xuống tới sân, thầy chỉ đếm được ba mươi hai bạn. Nhưng có em bảo rằng Nga đã về rồi, nên thầy mới báo là lớp đã đủ. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-CONFESS-D06 |
| C5-04-CONFESS-D06 | Thoại | Linh: Nhưng thầy vừa mới giao việc cho chị ấy cơ mà. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-CONFESS-D07 |
| C5-04-CONFESS-D07 | Thoại | Thầy Hùng: Thầy biết. Lúc đó thầy chỉ muốn tin là Nga đã về. Nếu em ấy còn ở trên kia thì là vì thầy đã bảo em ấy ở lại. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-CONFESS-D08 |
| C5-04-CONFESS-D08 | Thoại | Đức: Rồi thầy sửa tên chị em thành “vắng”? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-CONFESS-D09 |
| C5-04-CONFESS-D09 | Thoại | Thầy Hùng: Đúng… Là thầy đã sửa, tại lúc đó thầy sợ phải thừa nhận rằng mình đã báo sai. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-CONFESS-D10 |
| C5-04-CONFESS-D10 | Thoại | Thầy Hùng: Cái dòng "Nga đã rời lớp trước báo động" trong tường trình là do thầy tự viết vào. Chẳng ai thấy em ấy ra khỏi lớp cả. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-CONFESS-D11 |
| C5-04-CONFESS-D11 | Thoại | Đức: MƯỜI NĂM. Mười năm qua gia đình em đã tin khi nghe người ta đồn rằng chị tự chạy vào chỗ chết. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-CONFESS-D12 |
| C5-04-CONFESS-D12 | Thoại | Thầy Hùng: Thầy biết người ta nói vậy, thầy biết chứ, nhưng suốt chừng ấy năm, thầy vẫn cứ phải che giấu. Thầy xin lỗi, Đức. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-CONFESS-D17 |
| C5-04-CONFESS-D17 | Thoại | Thầy Hùng: Sáng nay thầy tự lấy sổ ra, để trên bàn rồi nhắn các em lên chụp. Lúc đó thầy cứ tự nhủ là mình làm vậy vì bản tin. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-CONFESS-D18 |
| C5-04-CONFESS-D18 | Thoại | Thầy Hùng: Chắc có lẽ thầy vẫn sợ tự tay mở lại đúng trang ấy. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-CONFESS-D13 |
| C5-04-CONFESS-D13 | Thoại | Đức: Em không biết nói gì với thầy lúc này. Nhưng thầy phải tự nói lại với mẹ em, với nhà trường. Không phải qua ai hết. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-CONFESS-D14 |
| C5-04-CONFESS-D14 | Thoại | Linh: Chuyện cũng đã qua, chị Nga cũng không thể trở lại được nữa. Nhưng việc thầy bỏ sót chị, rồi sửa hồ sơ, phải được ghi lại đúng như nó đã xảy ra. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-CONFESS-D15 |
| C5-04-CONFESS-D15 | Thoại | Thầy Hùng: Thầy sẽ viết bản xác nhận. Chuyện thầy bảo Nga ở lại rồi vẫn báo lớp đủ khi còn thiếu em ấy, thầy sẽ ghi rõ. Cả việc thầy sửa sổ sau đó nữa. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-04-CONFESS-E16 |
| C5-04-CONFESS-E16 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh ghi rõ đây là lời nhận của Hùng; không thêm ảnh hoặc giấy chưa đọc. | Không âm mới. | Sau Enter | confessed=true; NOTE-CONFESSION-01; OBJ tính lại | RETURN-HUNG |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Không phát lại thú nhận; nút băng biến mất, lời Hùng chuyển sang trách nhiệm. Đức ở lớp kể cả Linh đi tìm tài liệu.

**Kết quả, đường ra:** confessed=true chỉ cuối cảnh; không tự photo_seen/records_read. Bản bổ sung chưa có. RETURN-HUNG.

**Tài nguyên:** CHAR-HUNG, CHAR-DUC, CHAR-NGA, AUD-TAPE, UI-DIALOG. **Ước tính:** đọc 90–130 giây; khám phá 0; hiệu ứng 2 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C5-05 — Bản bổ sung, không xóa trang cũ

**Vai trò:** Bắt buộc cho A.

**Khu vực và môi trường:** Lớp hiện tại, bàn đối chiếu đủ sáng; tài liệu gốc không bị tẩy.

**Nhân vật, đầu → cuối:** Linh/Trang/Hùng/Đức ở lớp → giữ nguyên để C5-06 liền sau. Bà Năm không có mặt.

**Điều kiện vào:** confessed; register_read và tape_heard là bất biến từ đường đối chất. signed=false.

**Kích hoạt:** Chọn đối chiếu viết xác nhận.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ-14/OBJ-08 nếu còn thiếu; đủ thì OBJ-15: “Nhờ thầy Hùng viết và ký bản bổ sung.”

**Mục tiêu sau:** Thiếu: mục tiêu món thiếu. Đủ: tạm giữ OBJ-15, chuyển ngay cảnh báo rồi OBJ-16.

**Quy tắc nhánh:** Bộ lọc menu không cho vào khi chưa confessed, nên không dựng nhánh chưa đọc sổ/chưa nghe băng không thể đạt. Nếu dữ liệu lỗi thiếu các bất biến, không cấp giấy và quay EXP với UI-STATE-ERROR; đây là bảo vệ kỹ thuật, không là nhánh truyện. Con số 33 có mặt do Hùng xác nhận ở đây, không suy từ ảnh.

**Khối C5-05-MISSINGPHOTO** — Ưu tiên 1: chưa photo_seen

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-05-MISSINGPHOTO-D01 | Thoại | Trang: Còn thiếu ảnh lớp để đối chiếu sĩ số. Ảnh vẫn treo trên tường phòng 304. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | EXP; OBJ-14 |

**Khối C5-05-MISSINGRECORDS** — Ưu tiên 2: photo_seen nhưng chưa records_read

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-05-MISSINGRECORDS-D01 | Thoại | Trang: Mình cũng chưa có bản ghi ở cổng. Phải xem bà Năm đếm được bao nhiêu người đã. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | EXP; OBJ-08 |

**Khối C5-05-FULL** — photo_seen và records_read và register_read và tape_heard và confessed

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-05-FULL-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh đặt sổ thật trên bàn; mở ảnh và hai bản chụp, đặt băng gốc cạnh điện thoại. | Giấy nhỏ. | 0,3 giây | register_location=DESK_HUNG | C5-05-FULL-D02 |
| C5-05-FULL-D02 | Thoại | Trang: Ảnh lớp, trang sổ gốc, bản ghi ở cổng, cuộn băng. Đủ cả rồi, thầy ạ. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-FULL-D03 |
| C5-05-FULL-D03 | Thoại | Thầy Hùng: Hôm đó lớp có đủ ba mươi ba em. Thầy điểm danh trước giờ tập phát thanh. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-FULL-D04 |
| C5-05-FULL-D04 | Thoại | Linh: Nhưng ngoài sân chỉ đếm được ba mươi hai. Lúc còi hú, chị Nga vẫn ở trong phòng. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-FULL-D05 |
| C5-05-FULL-D05 | Thoại | Thầy Hùng: Phải. Thầy báo lớp đủ là sai. Còn dòng điểm danh của Nga, thầy biết em ấy có mặt mà vẫn sửa lại thành "Vắng". | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-DENY nếu side_b_heard; ngược lại C5-05-SIGN |

**Khối C5-05-DENY** — Thầy chối mặt B; chỉ khi side_b_heard. Hết khối ghi hung_denied_side_b, rồi thầy viết và ký như C5-05-SIGN. Bản bổ sung không có dòng nào về mặt B.

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-05-DENY-D01 | Thoại | Linh: Thầy ơi, cuộn băng này vẫn còn một đoạn nữa ạ. Thầy nghe giúp em một chút được không ạ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-DENY-E02 |
| C5-05-DENY-E02 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh mở bản ghi mặt B trên điện thoại, đặt trước mặt thầy. | `C5-05-DENY-SFX02`: [Băng mặt B: “Thầy không qua được, lửa chắn hết rồi!… Thầy xuống gọi người lên cứu em!” Rồi tiếng bước chân đi xa, và bốn phút không ai quay lại.] Bản rút gọn của mặt B; chưa có file. | Enter giữ phụ đề | Không đổi. | C5-05-DENY-D03 |
| C5-05-DENY-D03 | Thoại | Thầy Hùng: …Băng cũng cũ rồi, lại còn cháy mất một nửa. Nghe giọng ai mà chẳng giống. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-DENY-D04 |
| C5-05-DENY-D04 | Thoại | Đức: Đấy đúng là giọng thầy ạ. Ban nãy nghe mặt trước, chính thầy cũng đã nhận ra giọng mình rồi mà. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-DENY-E05 |
| C5-05-DENY-E05 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Thầy Hùng cúi nhìn bàn, không ai cử động. | `C5-05-DENY-SFX05`: [Thầy Hùng im lặng rất lâu.] | Enter giữ phụ đề | Không đổi. | C5-05-DENY-D06 |
| C5-05-DENY-D06 | Thoại | Thầy Hùng: …Đúng. Thầy lúc đấy có lên. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-DENY-D07 |
| C5-05-DENY-D07 | Thoại | Thầy Hùng: Hôm đó tập phát thanh xong, thầy cho cả lớp xuống sân sinh hoạt, chỉ nhờ Nga ở lại cất máy với tư liệu giúp thầy. Lúc ấy chưa có gì cả, thầy đi xuống văn phòng như mọi ngày. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-DENY-D08 |
| C5-05-DENY-D08 | Thoại | Thầy Hùng: Phòng 304 không có ổ cắm gần bàn máy, nên thầy kéo một cái ổ cắm kéo dài từ ngoài hành lang vào, cắm cả âm ly, loa lẫn máy ghi âm. Trường cấm kéo điện kiểu đó, thầy biết chứ. Thầy mới đi được mấy phút thì nó quá tải, bén sang mấy thùng bìa để sát chân tường, rồi còi báo cháy hú lên. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-DENY-D09 |
| C5-05-DENY-D09 | Thoại | Thầy Hùng: Thầy chạy ngược lên tầng ba. Nhưng lên tới đầu hành lang thì lửa đã lan rất lớn rồi, chắn kín cả đoạn từ cầu thang tới cửa 304. Thầy gọi, Nga trả lời từ trong lớp. Thầy không qua được nên thầy dặn em ở yên rồi chạy xuống gọi người. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-DENY-D10 |
| C5-05-DENY-D10 | Thoại | Linh: Nhưng thầy ơi, đã xuống tới sân rồi thì sao thầy lại không báo là Nga vẫn còn ở trên đó ạ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-DENY-D11 |
| C5-05-DENY-D11 | Thoại | Thầy Hùng: Vì xuống tới sân thì thầy mới nghĩ ra. Lửa bắt từ cái ổ cắm của thầy. Nếu thầy báo còn Nga ở trên, lính cứu hỏa sẽ lên thẳng 304, sẽ thấy sợi dây, rồi người ta sẽ hỏi vì sao thầy giữ một học sinh ở lại. Đúng lúc ấy có một em trong lớp bảo Nga về rồi… thế là thầy bám lấy câu đó, báo với nhà trường là lớp đã đủ. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-DENY-D12 |
| C5-05-DENY-D12 | Thoại | Thầy Hùng: Thầy cứ tự nhủ là thế nào lính cứu hỏa cũng kiểm tra hết các tầng. Nhưng không ai biết còn người ở trên, nên họ chỉ dập lửa ngoài hành lang thôi… | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-DENY-D13 |
| C5-05-DENY-D13 | Thoại | Đức: Thế nên sau đấy thầy mới sửa tên chị em thành "Vắng", rồi ghi là chị đã về trước lúc có báo động… Thầy làm vậy để không ai lần ra cái ổ cắm ấy, phải không ạ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-DENY-D14 |
| C5-05-DENY-D14 | Thoại | Thầy Hùng: …Phải. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-DENY-D15 |
| C5-05-DENY-D15 | Thoại | Trang: Thầy đã kể ra hết rồi thì em nghĩ thầy nên ghi luôn vào bản bổ sung ạ, cả chuyện thầy lên tới tầng ba lẫn chuyện sợi dây điện nữa. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-DENY-D16 |
| C5-05-DENY-D16 | Thoại | Thầy Hùng: Không được. Nếu ghi chuyện đó ra thì đâu còn là chuyện sửa hồ sơ nữa, mà là chính thầy gây ra đám cháy. Thầy sẽ chỉ viết những gì thầy đã nhận thôi: thầy bảo Nga ở lại, thầy báo lớp đủ, rồi thầy sửa sổ. Như vậy là quá đủ rồi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-DENY-E17 |
| C5-05-DENY-E17 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Đèn phòng giáo viên chớp một nhịp. | `C5-05-DENY-SFX17`: [Đèn chớp một nhịp. Từ phía 304 vọng sang tiếng ghế kéo ở bàn cuối.] | Enter giữ phụ đề | Không đổi. | C5-05-DENY-D18 |
| C5-05-DENY-D18 | Thoại | Đức: Thầy ạ… thầy lại vừa nói "đủ" rồi. Y như mười năm trước. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-DENY-D19 |
| C5-05-DENY-D19 | Thoại | Linh: Vậy em vẫn xin phép chụp lại bản thầy ký ạ. Còn cuộn băng mặt B thì em xin được giữ lại. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Hết khối: hung_denied_side_b=true | C5-05-SIGN |

**Khối C5-05-SIGN** — Viết và ký bản bổ sung; giữ nguyên ở mọi lượt

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-05-FULL-D06 | Thoại | Trang: Thầy đừng sửa gì vào trang cũ. Thầy viết bản bổ sung, ghi năm 2025, ký tên, rồi nói rõ chỗ nào cần đính chính. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-FULL-E07 |
| C5-05-FULL-E07 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Hùng viết trên tờ mới, ký “Hùng”; không tô lại trang cũ. | `C5-05-FULL-SFX07`: [Tiếng bút viết trên giấy.] | 1 giây; Enter giữ phụ đề | Chưa cấp signed cho tới khi đọc hết tài liệu | C5-05-FULL-T08 |
| C5-05-FULL-T08 | Tài liệu | Hiện nguyên văn các chuỗi `DOC-SIGNED-01 đến DOC-SIGNED-07` tại mục 5. | Mở tài liệu trên nền tối vừa; không che chữ. | Tiếng giấy nhỏ; không đọc chồng lời. | Enter | Không đổi. | C5-05-FULL-D09 |
| C5-05-FULL-D09 | Thoại | Linh: Em chụp lại bản này. Băng với trang sổ gốc cũng phải giữ nguyên. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-FULL-D10 |
| C5-05-FULL-D10 | Thoại | Thầy Hùng: Thầy sẽ mang bản này cho nhà trường và gia đình Nga xem. Khi gặp mẹ em ấy, thầy sẽ tự kể lại chuyện đã xảy ra ngày hôm đó. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-05-FULL-E11 |
| C5-05-FULL-E11 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh chụp giấy ký, để sổ mở trên bàn cho cảnh kế; băng ở cạnh. | Tiếng chụp nhỏ. | 0,2 giây | signed=true; supplement_location=DESK_HUNG; NOTE-SIGNED-01; chưa trả di chuyển | C5-06 |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Chưa đủ: về EXP, lần sau kiểm lại, không phát khối đủ. Đã signed chỉ đọc lại bản bổ sung.

**Kết quả, đường ra:** Thiếu ảnh/bản ghi không cấp bản; đủ thì signed=true, bản chụp và giấy thật; tự C5-06 trước trả điều khiển.

**Tài nguyên:** PROP-PAPERS, PROP-REGISTER, UI-DOC, AUD-WRITE. **Ước tính:** đọc 55–90 giây khi đủ; thiếu 5–10 giây; khám phá 0; hiệu ứng 1,5 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C5-06 — Cái tên không phải của Linh

**Vai trò:** Bắt buộc sau ký, kể cả bỏ nội san.

**Khu vực và môi trường:** Lớp Hùng, giọng vọng hành lang; sổ thật trên bàn.

**Nhân vật, đầu → cuối:** Linh/Trang/Đức/Hùng quanh bàn → Linh cầm lại sổ và giấy, cả ba NPC giữ lớp.

**Điều kiện vào:** signed; chưa warning_seen; không có điểm trả khám phá giữa ký và cảnh này.

**Kích hoạt:** Tự chạy ngay từ C5-05.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ-15: “Nhờ thầy Hùng viết và ký bản bổ sung.”

**Mục tiêu sau:** OBJ-16: “Trở lại 304 với bản xác nhận.”

**Khối C5-06-MAIN** — Một lần, không chọn đáp

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-06-MAIN-D01 | Thoại | Giọng điểm danh: Nguyễn Thu Nga. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-06-MAIN-E02 |
| C5-06-MAIN-E02 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Chữ Linh mờ dưới dòng 33, không đè vĩnh viễn tên Nga. | Gió nhỏ; không đọc tên Linh. | 0,5 giây | overlay_name=FAINT_LINH | C5-06-MAIN-TXT03 |
| C5-06-MAIN-TXT03 | Chữ màn hình | Linh | Chữ giữa khung, đủ tương phản. | Giữ nền hiện tại. | Enter | Không đổi. | C5-06-MAIN-D04 |
| C5-06-MAIN-D04 | Thoại | Linh: Tên… tên tớ? Sao tên tớ lại ở đây? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-06-MAIN-D05 |
| C5-06-MAIN-D05 | Thoại | Trang: Linh, nhìn tớ. Họ không gọi cậu. Đừng trả lời, đừng nói gì cả. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-06-MAIN-D06 |
| C5-06-MAIN-D06 | Thoại | Đức: Để chị tớ tự trả lời. Tên chị, chị tự đáp. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-06-MAIN-E07 |
| C5-06-MAIN-E07 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh im lặng; bàn tay không chạm mực; tên mờ hết. | Im lặng. | 1,5 giây | overlay_name=NONE | C5-06-MAIN-D08 |
| C5-06-MAIN-D08 | Thoại | Linh: …Mờ đi rồi. Mất rồi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-06-MAIN-D09 |
| C5-06-MAIN-D09 | Thoại | Trang: Cậu thấy chưa? Nó chỉ cần một người đáp. Ai đáp, người đó sẽ ngồi vào chỗ ấy. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-06-RULE nếu hung_denied_side_b; ngược lại C5-06-HUNG |

**Khối C5-06-HUNG** — Khi thầy chưa chối mặt B

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-06-MAIN-D10 | Thoại | Thầy Hùng: Năm đó thầy báo "đủ" khi chưa hề thấy Nga đâu — có khác gì thầy đã trả lời thay em ấy. Lần này thầy sẽ im lặng, để em ấy tự đáp lại. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-06-END |

**Khối C5-06-RULE** — Khi thầy đã chối mặt B: thay câu D10, luật đáp thay trỏ vào thầy

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-06-RULE-D01 | Thoại | Thầy Hùng: Lần này thầy sẽ im lặng. Để em ấy tự đáp. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-06-RULE-D02 |
| C5-06-RULE-D02 | Thoại | Đức: Nhưng năm đó thầy đâu có im lặng ạ. Lúc thầy báo "đủ", tức là thầy đã đáp thay chị em rồi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-06-RULE-D03 |
| C5-06-RULE-D03 | Thoại | Trang: Nếu luật đúng là như thế… thì cái chỗ ở bàn cuối ấy, ngay từ đầu đã không phải là chỗ của Linh rồi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C5-06-RULE-E04 |
| C5-06-RULE-E04 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Cuốn sổ trên bàn tự lật thêm một trang về phía cuối. | `C5-06-RULE-SFX04`: [Thầy Hùng không trả lời. Cuốn sổ tự lật thêm một trang về phía cuối.] | 0,8 giây; Enter giữ phụ đề | Không đổi. | C5-06-END |

**Khối C5-06-END** — Cảnh báo kết thúc ở mọi lượt

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C5-06-MAIN-E11 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh cầm sổ, bản ký và băng; Trang/Đức/Hùng giữ lớp. | Giấy nhỏ. | 0,3 giây | warning_seen=true; register_location=LINH; supplement_location=LINH; tape_location=LINH; npc_stage=READY; NOTE-WARNING-02; OBJ-16 | EXP |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Không lặp hiện tên; bản chụp gốc không đổi. Nếu đọc sổ lại chỉ nhắc RE-REGISTER-WARN.

**Kết quả, đường ra:** warning_seen=true; npc_stage=READY; register_location=LINH; EXP.

**Tài nguyên:** PROP-REGISTER, AUD-CALL, UI-NAMEFX. **Ước tính:** đọc 25–40 giây; khám phá 0; hiệu ứng 2 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### C6-01 — Chuẩn bị buổi điểm danh

**Vai trò:** Bắt buộc cho A; điểm rút lui muộn.

**Khu vực và môi trường:** Bàn giáo viên 304; nếu thiếu chỉ xem ghi chú. Đủ mới chuyển nhóm và dàn ký ức; cửa vẫn không bị khóa.

**Nhân vật, đầu → cuối:** Thiếu: Linh một mình hoặc Đức theo vị trí hiện tại, không gọi ai. Đủ: cảnh GATHER tập hợp Linh/Trang/Đức/Hùng/bà Năm, Nga ở bàn cuối.

**Điều kiện vào:** investigate; E bàn. full_ready tại mục 6 mới vào GATHER.

**Kích hoạt:** E bàn giáo viên chọn chuẩn bị; nút được bật từ investigate.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ hiện tại theo mục 5.

**Mục tiêu sau:** Thiếu: OBJ món thiếu. Đủ: OBJ-17 “Để Nga tự trả lời tên mình.”

**Quy tắc nhánh:** Bản A/B không tạo phần tử nút C trong giao diện, không hiện nút khóa. warning_seen luôn đi liền signed qua C5-06; không dựng nhánh thiếu cảnh báo như một món đồ cần tìm. Nếu có lỗi dữ liệu signed mà chưa warning_seen, giữ khóa di chuyển, hoàn tất C5-06 ở lớp trước khi cho chuẩn bị.

**Khối C6-01-MISS-PHOTO** — Ưu tiên thiếu 1: photo_seen=false

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C6-01-MISS-PHOTO-D01 | Thoại | Linh: Tớ còn chưa đối chiếu sĩ số. Ảnh lớp vẫn treo trên tường phòng 304. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | CHOICE nhóm MISSING |

**Khối C6-01-MISS-RECORDS** — Ưu tiên thiếu 2: records_read=false

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C6-01-MISS-RECORDS-D01 | Thoại | Linh: Còn thiếu bản ghi ở cổng với báo cáo hôm đó. Bà Năm giữ ở phòng bảo vệ. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | CHOICE nhóm MISSING |

**Khối C6-01-MISS-TAPE** — Ưu tiên thiếu 3: tape_heard=false

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C6-01-MISS-TAPE-D01 | Thoại | Linh: Mình chưa nghe cuộn băng ngày 11/09, nên vẫn chưa biết hôm đó trong lớp đã xảy ra chuyện gì. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | CHOICE nhóm MISSING |

**Khối C6-01-MISS-CONFESS** — Ưu tiên thiếu 4: confessed=false

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C6-01-MISS-CONFESS-D01 | Thoại | Linh: Thầy Hùng vẫn chưa nhận chuyện giao Nga ở lại và báo sai. Tớ mang băng xuống phòng giáo viên cho thầy nghe đã. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | CHOICE nhóm MISSING |

**Khối C6-01-MISS-SIGNED** — Ưu tiên thiếu 5: signed=false

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C6-01-MISS-SIGNED-D01 | Thoại | Linh: Thầy chưa viết và ký bản bổ sung. Không có nó, mọi chuyện vẫn chỉ là lời nói. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | CHOICE nhóm MISSING |

**Khối C6-01-GATHER** — full_ready và chưa final_prepared

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C6-01-GATHER-D01 | Thoại | Linh: Bằng chứng đã có cả rồi, giờ tớ đi gọi mọi người lên 304 thôi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C6-01-GATHER-E02 |
| C6-01-GATHER-E02 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Mờ chuyển: Linh tới cửa lớp mời ba người, sang bảo vệ đón bà Năm. Bà lấy hai bản giấy gốc ở bàn rồi cả nhóm về 304. Không thêm bản đồ. | Bước chân nhỏ. | 1 giây | npc_stage=FINAL; records_location=FINAL_TABLE | C6-01-GATHER-D03 |
| C6-01-GATHER-D03 | Thoại | Bà Năm: Bà mang bản ghi với báo cáo lên đây. Giấy gốc với bản chụp, bà đều giữ cả. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C6-01-GATHER-E04 |
| C6-01-GATHER-E04 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Đặt Trang cạnh Linh, Hùng cạnh bàn giáo viên, bà Năm gần tủ, Đức cạnh bàn cuối. | Gió nhỏ. | 0,5 giây | register_location=FINAL_TABLE; tape_location=FINAL_TABLE; supplement_location=FINAL_TABLE | C6-01-GATHER-D05 |
| C6-01-GATHER-D05 | Thoại | Trang: Trang sổ gốc để đây. Bản bổ sung đặt ngay cạnh. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C6-01-GATHER-D06 |
| C6-01-GATHER-D06 | Thoại | Linh: Bản ghi ở cổng với cuộn băng nữa. Không cần phát lại tiếng chị kêu đâu. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C6-01-GATHER-D07 |
| C6-01-GATHER-D07 | Thoại | Thầy Hùng: Nga… Hôm ấy em có mặt. Là thầy bảo em ở lại. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C6-01-GATHER-D08 |
| C6-01-GATHER-D08 | Thoại | Thầy Hùng: Lúc ấy em vẫn ở trên này. Thầy chưa đi tìm em đã báo lớp đủ. Sau đó thầy còn viết là em về rồi. Thầy xin lỗi em. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C6-01-GATHER-D09 |
| C6-01-GATHER-D09 | Thoại | Đức: Chị không tự quay vào, chị ạ. Giờ thì tụi em đã biết sự thật rồi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C6-01-GATHER-E10 |
| C6-01-GATHER-E10 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Ghế ngừng chuyển động; bóng Nga ngồi thẳng. Sổ lật vài trang, dừng dòng 33. Không tạo thêm tên học sinh để thu âm. | `C6-01-GATHER-SFX10`: [Tiếng lật sổ dừng ở tên cuối.] | 0,5 giây; Enter giữ phụ đề | Không đổi. | C6-01-GATHER-D11 |
| C6-01-GATHER-D11 | Thoại | Giọng điểm danh: Nguyễn Thu Nga. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C6-01-GATHER-E12 |
| C6-01-GATHER-E12 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Giữ khung tên Nga, chờ lựa chọn không hạn giờ. | Im lặng. | Không tự chuyển | final_prepared=true; OBJ-17 | C6-01-FINALMENU |

**Khối C6-01-FINALMENU** — Sau GATHER hoặc hủy C; không chạy lại phần chuẩn bị

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C6-01-FINALMENU-TXT01 | Chữ màn hình | Tên vừa được gọi: Nguyễn Thu Nga. | Chữ giữa khung, đủ tương phản. | Giữ nền hiện tại. | Enter | Không đổi. | CHOICE nhóm FINAL |

**Các lựa chọn** — chỉ xuất hiện tại đích CHOICE được chỉ định; hỏi thêm không quyết định kết thúc.

| Mã | Nhãn nguyên văn | Điều kiện hiển thị | Câu đáp / nhịp đáp | Kết quả | Đích |
| --- | --- | --- | --- | --- | --- |
| C6-01-CHOICE01 | Tiếp tục tìm | Nhóm MISSING | Không thêm lời. | OBJ nhắc đúng món thiếu đầu tiên | EXP |
| C6-01-CHOICE02 | Cất sổ và rời trường | Nhóm MISSING; can_retreat | B-01 theo tiến độ | Rút lui chủ động | B-01 |
| C6-01-CHOICE03 | Im lặng, chờ Nga tự trả lời. | Nhóm FINAL; full_ready | A-01 | Chờ không kiểm tra phản xạ | A-01 |
| C6-01-CHOICE04 | Cất sổ, khóa tủ và rời trường. | Nhóm FINAL; can_retreat | B-01-FULL | Rút lui sau điều tra | B-01 |
| C6-01-CHOICE06 | Đưa sổ cho Nga. | Nhóm FINAL; đã đạt A và B, side_b_heard và hung_denied_side_b | Hộp C6-01-GIVE | Chỉ mở xác nhận, sổ chưa đổi chỗ | C6-01-GIVE |

**Hộp xác nhận C6-01-GIVE** — Mở khi chọn C6-01-CHOICE06

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C6-01-GIVE-TXT01 | Chữ màn hình | Nga sẽ tự đọc buổi điểm danh. Bạn không biết em sẽ gọi tên ai. | Hộp chọn trên khung FINAL. | Giữ nền hiện tại. | Chọn | Không đổi. | CHOICE nhóm GIVE |

| Mã | Nhãn nguyên văn | Điều kiện hiển thị | Câu đáp / nhịp đáp | Kết quả | Đích |
| --- | --- | --- | --- | --- | --- |
| C6-01-GIVE-CHOICE01 | Đặt sổ lên bàn cuối. | Nhóm GIVE; điều kiện C vẫn đủ | C-01-MAIN | ending_requested=C; register_location=LAST_DESK | C-01 |
| C6-01-GIVE-CHOICE02 | Quay lại. | Nhóm GIVE | Không thêm thoại. | Sổ chưa đổi chỗ; ending_requested=NONE | C6-01-FINALMENU |

**Lối quay lại và tương tác sau:** Thiếu trả EXP giữ NPC. Sau đã GATHER không khám phá; “Quay lại.” ở hộp C6-01-GIVE trở về FINALMENU, không gọi tên lại.

**Kết quả, đường ra:** Đủ: register_location=FINAL_TABLE, bộ tư liệu tại bàn, final_prepared=true; chọn A/B, hoặc C khi đủ điều kiện.

**Tài nguyên:** MAP-304, ALL-CHAR, PROP-EVIDENCE, AUD-CALL. **Ước tính:** thiếu đọc 5–10 giây; đủ đọc 30–50 giây; khám phá 0; hiệu ứng 2 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### A-01 — Nga tự trả lời

**Vai trò:** Kết thúc A.

**Khu vực và môi trường:** 304; im lặng, ánh chiều ấm dần; cửa mở.

**Nhân vật, đầu → cuối:** Cả năm tại vị trí FINAL; Nga bàn cuối → bóng Nga và bóng ký ức rời cửa, người thật cùng đi.

**Điều kiện vào:** full_ready; final_prepared; chọn chờ.

**Kích hoạt:** C6-01-CHOICE03.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ-17: “Để Nga tự trả lời tên mình.”

**Mục tiêu sau:** OBJ-18: “Cùng mọi người ra khỏi trường.”

**Khối A-01-MAIN** — Đã chọn chờ

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| A-01-MAIN-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Giữ im lặng, Linh không nói; không có thanh thời gian. | Im lặng. | 1,5 giây | Không đổi. | A-01-MAIN-D02 |
| A-01-MAIN-D02 | Thoại | Nga: Có. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | A-01-MAIN-E03 |
| A-01-MAIN-E03 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Tiếng lật sổ dừng, không quay về đầu; bóng học sinh mờ rời bàn và qua cửa, Nga đi sau. Dùng bóng ký ức không vết thương, không bia tên nạn nhân. | `A-01-MAIN-SFX03`: [Tiếng lật sổ ngừng hẳn.] | 2 giây; Enter giữ phụ đề | resolved=true; phenomenon=RESOLVED | A-01-MAIN-D04 |
| A-01-MAIN-D04 | Thoại | Đức: Chị… Chị Nga. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | A-01-MAIN-E05 |
| A-01-MAIN-E05 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Nga dừng trước Đức, rồi mờ ở cửa; không cử chỉ xác nhận tha thứ. | Gió lắng. | 2 giây | Không đổi. | A-01-MAIN-D06 |
| A-01-MAIN-D06 | Thoại | Trang: Lần này… không còn bắt đầu lại nữa. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | A-01-MAIN-D07 |
| A-01-MAIN-D07 | Thoại | Linh: Cửa mở rồi. Mình ra thôi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | A-01-MAIN-E08 |
| A-01-MAIN-E08 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh gom sổ gốc, bản ký và băng; bà Năm cầm bản ghi/báo cáo. Cả nhóm qua hành lang xuống cổng. | Bước chân thường. | 0,5 giây | register_location=LINH; tape_location=LINH; supplement_location=LINH; records_location=NAM; npc_stage=EXIT_A; outside_all=true | A-02 |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Không trở lại khám phá sau chọn; cả đoạn là kết thúc.

**Kết quả, đường ra:** resolved=true khi Nga tự đáp; không cần khóa tủ. Linh mang sổ/giấy/băng ra; Cổng bình thường; sang A-02.

**Tài nguyên:** CHAR-NGA, FX-MEMORY, AUD-PAGE. **Ước tính:** đọc 12–20 giây; khám phá 0; hiệu ứng 6 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### A-02 — Sau cánh cổng

**Vai trò:** Kết thúc A.

**Khu vực và môi trường:** Ngưỡng ngoài cổng trong MAP-GUARD, nắng chiều; khung cuối ảnh lớp. Chuông cuối là âm nối ký ức đời thường, không xác lập một giờ học mới trong chiều hiện tại.

**Nhân vật, đầu → cuối:** Cả năm ở ngoài cổng, Linh/Trang gần nhau, Đức đối diện Hùng; Nga vắng → giữ khung ảnh.

**Điều kiện vào:** A-01 xong, resolved.

**Kích hoạt:** Chuyển từ A-01.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ-18: “Cùng mọi người ra khỏi trường.”

**Mục tiêu sau:** Ẩn mục tiêu; tên kết A.

**Khối A-02-MAIN** — Nhóm đã ra cổng

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| A-02-MAIN-D01 | Thoại | Thầy Hùng: Đức, thầy sẽ qua nhà em. Những chuyện trong bản xác nhận, thầy sẽ thú nhận tất cả sự thật. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | A-02-MAIN-D02 |
| A-02-MAIN-D02 | Thoại | Đức: Em sẽ kể với mẹ là tụi em tìm được cuộn băng. Còn phần của thầy, thầy phải tự nói với mẹ em. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | A-02-MAIN-D03 |
| A-02-MAIN-D03 | Thoại | Thầy Hùng: Thầy hiểu. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | A-02-MAIN-D04 |
| A-02-MAIN-D04 | Thoại | Trang: Ảnh chụp với đoạn ghi âm vẫn còn trong máy chứ? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | A-02-MAIN-D05 |
| A-02-MAIN-D05 | Thoại | Linh: Còn. Cả băng gốc nữa. Mai mình mang hết tới nhà trường. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | A-02-MAIN-D06 |
| A-02-MAIN-D06 | Thoại | Đức: Ảnh lớp ấy… nhờ cậu ghi đủ tên chị tớ dưới đó nhé. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | A-02-MAIN-D07 |
| A-02-MAIN-D07 | Thoại | Linh: Ừ. Nguyễn Thu Nga, lớp 12A3. Đầy đủ họ tên. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | A-02-MAIN-E08 |
| A-02-MAIN-E08 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh trả chìa; bà Năm trao hai bản giấy cho Linh giữ cùng bộ. Khung chuyển ảnh lớp, chú thích mới đặt dưới ảnh, không sửa ảnh gốc. | `A-02-MAIN-SFX08`: [Tiếng chuông của một buổi học bình thường.] | 1 giây; Enter giữ phụ đề | key_held=false; records_location=LINH; ending=A; replay_available=true | A-02-MAIN-T09 |
| A-02-MAIN-T09 | Tài liệu | Hiện nguyên văn các chuỗi `DOC-PHOTO-FINAL` tại mục 5. | Mở tài liệu trên nền tối vừa; không che chữ. | Tiếng giấy nhỏ; không đọc chồng lời. | Enter | Không đổi. | A-02-MAIN-TXT10 |
| A-02-MAIN-TXT10 | Chữ màn hình | ĐỦ CẢ BA MƯƠI BA | Chữ giữa khung, đủ tương phản. | Giữ nền hiện tại. | Enter | Không đổi. | A-02-MAIN-TXT11 |
| A-02-MAIN-TXT11 | Chữ màn hình | Buổi điểm danh đã kết thúc. Việc đính chính mới bắt đầu. | Chữ giữa khung, đủ tương phản. | Giữ nền hiện tại. | Enter | Không đổi. | UI-END |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Chỉ UI-END; chơi lại là phiên mới.

**Kết quả, đường ra:** ending=A; Linh giữ bộ tư liệu để đưa nhà trường. Trả chìa cho bà sau đã ra ngoài, không thêm cảnh khóa sổ.

**Tài nguyên:** MAP-GUARD, PROP-PHOTO, UI-END, AUD-BELL-NORMAL. **Ước tính:** đọc 30–45 giây; khám phá 0; hiệu ứng 1 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### B-01 — Quyết định rút lui

**Vai trò:** Kết thúc B; ba biến thể tiến độ.

**Khu vực và môi trường:** 304; đang yên nếu chưa mở lại, đang hiện tượng nếu đã mở; tủ đúng ngăn dưới là lối rút.

**Nhân vật, đầu → cuối:** Đầu có thể rải bốn vùng; TRANS tập hợp cả năm quanh tủ, Hùng đứng gần cửa → sau khóa, bốn người chờ ở cổng sảnh → tất cả tại ngưỡng ngoài cổng.

**Điều kiện vào:** can_retreat và người chơi chọn nút B; không tự kích hoạt từ đóng bìa/cầu thang.

**Kích hoạt:** C3-04, menu tủ hoặc C6-01.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP: sau B-01-EXIT, Linh tự đi trong sảnh tới cổng. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ hiện tại.

**Mục tiêu sau:** OBJ-18: “Cùng mọi người ra khỏi trường.”

**Quy tắc nhánh:** B không đổi các cờ photo_seen, records_read, tape_heard, confessed, signed. Chọn biến thể FULL > HEARD > EARLY. Trong EARLY nếu đã nhặt băng nhưng chưa nghe thì vẫn mang băng, không nói biết nội dung.

**Khối B-01-TRANS** — Mọi đường B

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| B-01-TRANS-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Nếu chưa tập hợp, Linh lần lượt gọi qua cửa lớp và phòng bảo vệ trong mờ chuyển; mọi người về 304. Nếu đã FINAL/DECISION chỉ quay về tủ, không nhân đôi NPC. | Bước chân nhỏ. | 0,7 giây | npc_stage=FINAL; không đổi cờ chứng cứ | B-01-FULL nếu signed; B-01-HEARD nếu tape_heard và chưa signed; còn lại B-01-EARLY |

**Khối B-01-EARLY** — Chưa nghe băng

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| B-01-EARLY-D01 | Thoại | Linh: Mình về trước đã. Tớ vẫn giữ ảnh trang sổ, còn hỏi lại được. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | B-01-EARLY-D02 |
| B-01-EARLY-D02 | Thoại | Đức: Đừng xóa tên chị Nga khỏi ghi chú của cậu nhé. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | B-01-EARLY-D03 |
| B-01-EARLY-D03 | Thoại | Linh: Tớ không xóa đâu. Chỉ là hôm nay mình chưa biết đủ. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | B-01-ALREADY nếu sổ đang khóa; ngược lại B-01-LOCK |

**Khối B-01-HEARD** — Đã nghe, chưa signed; kể cả đã confessed nhưng còn thiếu tài liệu

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| B-01-HEARD-D01 | Thoại | Linh: Mình ra ngoài trước. Đoạn ghi lại vẫn còn; chuyện này chưa dừng ở đây. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | B-01-HEARD-D02 |
| B-01-HEARD-D02 | Thoại | Đức: Ít nhất tớ biết chị đã ở trong lớp khi còi vang. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | B-01-HEARD-D03 |
| B-01-HEARD-D03 | Thoại | Trang: Giữ băng và ghi chú. Những chỗ chưa khớp mình chưa thể coi là đã xong. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | B-01-ALREADY nếu sổ đang khóa; ngược lại B-01-LOCK |

**Khối B-01-FULL** — Đã signed

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| B-01-FULL-D01 | Thoại | Linh: Tớ muốn đưa mọi người ra ngoài trước. Bản xác nhận với cuộn băng vẫn phải tới tay nhà trường. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | B-01-FULL-D02 |
| B-01-FULL-D02 | Thoại | Thầy Hùng: Thầy sẽ mang cả hai nộp lại cho nhà trường. Khi nộp, thầy sẽ nói rõ những gì thầy đã làm. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | B-01-FULL-D03 |
| B-01-FULL-D03 | Thoại | Đức: Còn chị… vẫn chưa được tự đáp tên mình. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | B-01-ALREADY nếu sổ đang khóa; ngược lại B-01-LOCK |

**Khối B-01-ALREADY** — register_location=CABINET và cabinet_locked=true

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| B-01-ALREADY-D01 | Thoại | Bà Năm: Sổ vẫn nằm đúng ngăn. Bà thử khóa rồi, chắc lắm. Chúng ta đi được rồi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | B-01-ALREADY-E02 |
| B-01-ALREADY-E02 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Bà thử tay nắm; ngăn không mở. Không có sổ trên tay Linh, không diễn đặt sổ lần nữa. | Tiếng tay nắm nhỏ. | 0,3 giây | Giữ CABINET và cabinet_locked=true; npc_stage=LEAVE_B | B-01-EXIT |

**Khối B-01-LOCK** — Sổ ở LINH hoặc FINAL_TABLE

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| B-01-LOCK-D01 | Thoại | Bà Năm: Cất sổ vào đúng ngăn. Chìa con giữ, con khóa đi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | B-01-LOCK-E02 |
| B-01-LOCK-E02 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Nếu FINAL_TABLE Linh lấy sổ từ bàn; sau đó đặt đúng ngăn dưới, đóng và xoay chìa. Giữ giấy ký/băng riêng nếu đã có. | `B-01-LOCK-SFX02`: [Ổ khóa khép lại. Tiếng điểm danh ngừng.] | 0,8 giây; Enter giữ phụ đề | register_location=CABINET; cabinet_locked=true; book_cover_closed=true; supplement_location=LINH nếu signed; phenomenon=SUSPENDED; npc_stage=LEAVE_B | B-01-EXIT |

**Khối B-01-EXIT** — Chỉ sau xác nhận khóa hợp lệ

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| B-01-EXIT-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Nhóm đi xuống bằng cầu thang thật. Mọi người ra trước, đứng chờ ở cổng sảnh; Linh đứng ở chân cầu thang. | Bước chân thường. | 0,5 giây | Không đổi. | B-01-EXIT-D02 |
| B-01-EXIT-D02 | Thoại | Trang: Cổng mở rồi. Chúng ta đi cùng nhau nhé, đừng ai ngoái lại. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | EXP: Linh tự đi tới cổng sảnh (OBJ-18) |

**Khối B-01-GATE** — Linh tự bước qua cổng

Sau B-01-EXIT, người chơi điều khiển Linh từ chân cầu thang tới cổng sảnh. Trang, Đức, bà Năm và thầy Hùng đứng chờ hai bên cổng; Nga không xuất hiện. Cầu thang, cửa phòng giáo viên và cửa phòng bảo vệ chỉ trả RE-B-BACK; nói chuyện với người đang chờ trả RE-B-WAIT. Không lưu được trong đoạn này. E tại cổng mở khối dưới.

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| B-01-GATE-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh tự đi tới cổng và nhấn E. Cả năm bước qua ngưỡng ngoài. Linh giữ chìa tới khi người cuối qua; băng đã lấy vẫn theo Linh. Giấy gốc bản ghi bà Năm thu lại nếu đã mang tới bàn cuối. Cắt sang phòng bảo vệ: cả nhóm đứng giữa phòng, Linh ở giữa hàng. | Cổng mở nhẹ. | 0,5 giây | npc_stage=EXIT_B; outside_all=true; tape_location=LINH nếu tape_owned; records_location=NAM nếu trước đó FINAL_TABLE, ngược lại giữ GUARD | B-02 |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** Đã chọn B thì không trở lại điều tra trong phiên. Sổ không mất ảnh chụp hoặc ký ức.

**Kết quả, đường ra:** Khóa thật, Linh tự bước qua cổng cùng mọi người; chưa giải thoát; sang B-02. Giữ băng và giấy đã có, không cấp đồ chưa tìm.

**Tài nguyên:** MAP-304, MAP-GUARD, PROP-CABINET, AUD-LOCK. **Ước tính:** đọc 20–40 giây; khám phá 0; hiệu ứng 2 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

### B-02 — Chìa khóa trên bảng

**Vai trò:** Kết thúc B.

**Khu vực và môi trường:** Ngưỡng ngoài cổng cùng bản đồ bảo vệ, sau đó cắt ra mặt tiền trường lúc chiều tối (ảnh menu, bỏ phần chữ tiêu đề); không trở lại điều khiển.

**Nhân vật, đầu → cuối:** Năm người đã ngoài; bà Năm nhận chìa rồi trở vào mép bàn treo → mặt tiền trường, ô cửa tầng ba tắt đèn, không hiện người bị bỏ lại.

**Điều kiện vào:** outside_all và register_location=CABINET và cabinet_locked; chìa vẫn Linh giữ.

**Kích hoạt:** B-01 kết thúc.

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Tại bảng lựa chọn dùng ↑/↓ và Enter; không giới hạn thời gian. Chỉ trả di chuyển khi đích là EXP. Esc tạm dừng và trở lại đúng nhịp; không bỏ nhịp, không đóng tài liệu bắt buộc bằng Esc.

**Mục tiêu trước:** OBJ-18: “Cùng mọi người ra khỏi trường.”

**Mục tiêu sau:** Ẩn mục tiêu, hiện kết B.

**Khối B-02-MAIN** — Sau khi ra ngoài

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| B-02-MAIN-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh trả chìa qua ngưỡng; bà Năm treo đúng móc bảng chìa. | Tiếng chìa chạm móc. | 0,5 giây | key_held=false; key_location=BOARD | B-02-MAIN-D02 |
| B-02-MAIN-D02 | Thoại | Bà Năm: Bà sẽ ghi lại chuyện hôm nay. Từ giờ, sẽ không ai mở cái ngăn ấy một mình nữa. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | B-02-MAIN-E03 |
| B-02-MAIN-E03 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Cắt ra mặt tiền trường lúc chiều tối; ô cửa sổ tầng ba còn sáng. Tiếng chìa rung vọng ra từ phòng bảo vệ. | `B-02-MAIN-SFX03`: [Chìa khóa khẽ rung trên bảng.] | 1 giây; Enter giữ phụ đề | Không đổi. | B-02-MAIN-D04 |
| B-02-MAIN-D04 | Thoại | Giọng điểm danh: Nguyễn Thu Nga. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | B-02-MAIN-E05 |
| B-02-MAIN-E05 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Giữ mặt tiền, không lời đáp; đèn ô cửa tầng ba tắt dần. Đây là cắt cảnh kết, không nối lại bản đồ chơi. | Im lặng. | 1,5 giây | ending=B; replay_available=true | B-02-MAIN-E06 |
| B-02-MAIN-E06 | Dàn cảnh | Không thêm chữ ngoài trang sổ NOTE-B-*. | Trang cuối sổ ghi chú của Linh trên nền mặt tiền tối: chỉ những manh mối lượt này đã tìm được, dòng cuối theo tiến độ. | Tiếng lật giấy nhỏ. | Enter | Không đổi. | B-02-MAIN-TXT07 |
| B-02-MAIN-TXT07 | Chữ màn hình | CĂN PHÒNG TIẾP TỤC ĐÓNG | Chữ giữa khung, đủ tương phản. | Giữ nền hiện tại. | Enter | Không đổi. | B-02-MAIN-TXT08 |
| B-02-MAIN-TXT08 | Chữ màn hình | Mọi người đã ra ngoài. Buổi điểm danh còn thiếu một người. | Chữ giữa khung, đủ tương phản. | Giữ nền hiện tại. | Enter | Không đổi. | UI-END |

**Lựa chọn:** không có nút quyết định trong cảnh này; Enter đọc tiếp. Các khối điều kiện do trạng thái chọn, không phải câu đố.

**Lối quay lại và tương tác sau:** UI-END; không cho bước ngược vào hiện tượng sau chữ kết.

**Kết quả, đường ra:** ending=B; resolved=false; chứng cứ giữ; không trách người chơi.

**Tài nguyên:** MAP-GUARD, PROP-KEYBOARD, ảnh mặt tiền ui/menu.png, AUD-CALL, UI-END. **Ước tính:** đọc 12–20 giây; khám phá 0; hiệu ứng 3 giây. Thời gian đọc là dự kiến, không tự đóng chữ.

## 5. Toàn bộ chữ giao diện, tài liệu, ghi chú và tương tác lại

Chuỗi trong các bảng nhịp mục 4 và 8 là phần của danh mục chữ, dùng chính mã nhịp của chúng; không tạo bản sao có nội dung khác. Các bảng dưới định nghĩa phần dùng chung. Tiêu đề, nút, biển, chữ trên giấy đều có mã. Các tên người nói là UI-SPEAKER. Phụ đề trong cột âm thanh mang mã SFX riêng. Chỉ dẫn dựng không xuất hiện trong game. Mọi tài liệu mở theo thứ tự số mã, một dòng là một đơn vị chữ; nhiều dòng có thể nằm cùng trang nhưng không cắt mất chữ.

### 5.1. Menu và các màn dùng chung

**UI-MAIN:** nền 304 lúc bình thường, chưa có bóng hoặc tiếng gọi. Bắt đầu luôn tạo phiên mới → C0-01. Hướng dẫn/Âm thanh mở lớp phủ và quay đúng nơi gọi. Thoát ở menu chính đóng ứng dụng; không cần hỏi vì không có phiên đang chơi. Trên nền tảng không cho đóng cửa sổ, hiển thị UI-EXIT-WEB và giữ menu; đó là hành vi nền tảng, không thêm bản đồ.

**UI-PAUSE:** Esc đóng băng di chuyển, lịch sự kiện, âm băng và nhịp hiệu ứng; chữ hiện tại vẫn giữ trong bộ nhớ. Tiếp tục/Esc khôi phục đúng nhịp. Về menu mở xác nhận, hủy về tạm dừng; xác nhận xóa tiến độ phiên và về UI-MAIN. Không có tải lại/checkpoint. Cài đặt âm chỉ giữ trong lần chạy ứng dụng, không lưu phiên.

**UI-END:** dùng tên và câu kết đúng của A-02/B-02/C-05; ba nút Chơi lại, Về menu, Thoát. Chơi lại mở UI-REPLAY. Xem mở màn → reset phiên → C0-01; bỏ mở màn → reset phiên → C1-01 với message_available=true. Không giữ bất kỳ chứng cứ, chìa, chữ ký hoặc cờ gặp nhân vật nào. replay_available giữ trong RAM của ứng dụng, không trong trạng thái truyện. Về menu không khôi phục phiên kết thúc.

**UI-NOTES:** N khi EXP mở danh sách những mục đã mở khóa, xếp thứ tự theo bảng ghi chú. Chưa có manh mối hiện NOTE-EMPTY cùng tin nhắn giao việc. Chọn bằng ↑/↓, Enter mở; dùng UI-BACK trở về danh sách, N đóng cả ghi chú. Không cho N vượt qua sự kiện bắt buộc đang chạy. Nhật ký không tự phát âm băng. Mục “Tư liệu đã chụp” cho đọc lại đúng tài liệu đã mở khóa; bản chép chỉ khi tape_heard.

**UI-READ:** dùng để xem lại tài liệu đã đọc; Enter tới trang sau, trang cuối trở về nơi gọi. Dòng hướng dẫn UI-DOC-NEXT/UI-DOC-CLOSE hiển thị đúng trang. Không phát lại hội thoại lần đầu, không chạy lại hiệu ứng nhận đồ. Tài liệu bắt buộc lần đầu hoàn tất khi đã đi qua hết trang bằng Enter.

### Chuỗi giao diện

| Mã chuỗi | Nội dung nguyên văn | Dùng khi |
| --- | --- | --- |
| UI-TITLE | CĂN PHÒNG 304 — BUỔI ĐIỂM DANH CUỐI CÙNG | Tiêu đề menu |
| UI-START | Bắt đầu | UI-MAIN → C0-01 |
| UI-HELP | Hướng dẫn | Menu chính/tạm dừng |
| UI-AUDIO | Âm thanh | Menu chính/tạm dừng |
| UI-EXIT | Thoát | Menu chính/kết thúc |
| UI-BACK | Quay lại | Về màn đã mở màn phụ |
| UI-RESUME | Tiếp tục | Tạm dừng → phiên đang chơi |
| UI-MENU | Về menu | Tạm dừng → xác nhận; màn kết → menu |
| UI-PAUSE-TITLE | Tạm dừng | Tiêu đề |
| UI-OXYGEN | Oxi | Thanh oxi khi hành lang đang cháy (C2-01 → C2-02) |
| UI-SUFFOCATE-TITLE | Ngạt khói | Tiêu đề màn hết oxi |
| UI-SUFFOCATE-BODY | Khói đen tràn kín hành lang. Linh và Trang không thở nổi nữa… cả hai không thoát ra được. | Màn hết oxi |
| UI-RETRY | Thử lại | Màn hết oxi → chơi lại từ minigame hoặc từ điểm tỉnh dậy, oxi đầy |
| UI-LEAVE-TITLE | Về menu chính? | Xác nhận từ phiên đang chơi |
| UI-LEAVE-BODY | Tiến độ của phiên đang chơi sẽ mất. Game không lưu phiên này. | Xác nhận |
| UI-LEAVE-YES | Về menu và bỏ tiến độ phiên | Xóa phiên, UI-MAIN |
| UI-LEAVE-NO | Ở lại phiên đang chơi | Hủy → UI-PAUSE |
| UI-REPLAY | Chơi lại | Màn kết → lựa chọn mở màn |
| UI-REPLAY-TITLE | Bắt đầu lượt chơi mới | Màn chọn chơi lại |
| UI-REPLAY-BODY | Lượt mới bắt đầu từ đầu. Bạn muốn xem lại đoạn mở màn không? | UI-REPLAY |
| UI-REPLAY-WATCH | Xem mở màn | Reset → C0-01 |
| UI-REPLAY-SKIP | Bỏ qua mở màn | Reset → C1-01 |
| UI-REPLAY-BACK | Quay lại màn kết thúc | Hủy chưa reset |
| UI-EXIT-WEB | Phiên chơi đã kết thúc. Bạn có thể đóng thẻ này. | Chỉ nếu nền tảng không thể tự đóng |
| UI-HELP-TITLE | Hướng dẫn | Màn hướng dẫn |
| UI-HELP-01 | WASD / phím mũi tên: di chuyển; giữ Shift để chạy. | Khi khám phá |
| UI-HELP-02 | E: tương tác với người hoặc đồ vật ở gần. | Khi khám phá |
| UI-HELP-03 | Enter: đọc tiếp hoặc xác nhận. ↑ / ↓: chọn câu trả lời. | Khi đọc/chọn |
| UI-HELP-04 | N: mở hoặc đóng ghi chú khi đang khám phá. Esc: tạm dừng. | Hướng dẫn |
| UI-HELP-05 | Không có giới hạn thời gian để đọc hoặc chọn, trừ thanh oxi khi Linh còn kẹt trong hành lang cháy. Mọi thông tin cần thiết đều có chữ trên màn hình. | Hướng dẫn |
| UI-AUDIO-TITLE | Âm thanh | Màn chỉnh âm |
| UI-AUDIO-MASTER | Âm lượng tổng | Thanh 0–100%; mặc định 70% |
| UI-AUDIO-MUSIC | Nhạc nền | Thanh 0–100%; mặc định 30%; bản không nhạc vẫn có thanh đặt 0 |
| UI-AUDIO-FX | Hiệu ứng và âm nền | Thanh 0–100%; mặc định 70% |
| UI-AUDIO-VOICE | Giọng nói và băng ghi âm | Thanh 0–100%; mặc định 80% |
| UI-AUDIO-MUTE | Tắt toàn bộ âm thanh | Công tắc |
| UI-ON | Bật | Trạng thái công tắc |
| UI-OFF | Tắt | Trạng thái công tắc |
| UI-AUDIO-HINT | ↑ / ↓: chọn mục. ← / →: đổi âm lượng. Enter: đổi công tắc hoặc quay lại. | Màn âm thanh |
| UI-AUDIO-SUB | Lời thoại và phụ đề luôn hiển thị. | Màn âm thanh, không có nút tắt chữ |
| UI-NOTES-TITLE | Ghi chú của Linh | N |
| UI-NOTES-HINT | ↑ / ↓: chọn mục. Enter: mở. N: đóng ghi chú. | Danh sách ghi chú |
| UI-DOC-NEXT | Enter: trang tiếp | Tài liệu còn trang |
| UI-DOC-CLOSE | Enter: đóng | Trang cuối |
| UI-DIALOG-NEXT | Enter: tiếp tục | Hộp thoại |
| UI-CHOICE-HINT | ↑ / ↓: chọn. Enter: xác nhận. | Mọi lựa chọn |
| UI-INTERACT | E — Tương tác | NPC và đồ chưa có nhãn riêng |
| UI-PHOTO | E — Xem ảnh lớp | Ảnh |
| UI-REGISTER | E — Xem sổ | Sổ đầu game |
| UI-PLAYER | E — Kiểm tra máy cassette | Máy |
| UI-CRATE | E — Kiểm tra thùng thiết bị | Thùng |
| UI-CABINET | E — Kiểm tra ngăn dưới | Tủ |
| UI-PREPARE | E — Chuẩn bị buổi điểm danh | Bàn giáo viên khi investigate |
| UI-BOARD | E — Đọc bảng tin | Bảng tin |
| UI-DOOR | E — Mở cửa | Cửa bảo vệ đã hiện |
| UI-RECORDS | E — Xem giấy tờ sơ tán | Bàn bảo vệ khi investigate |
| UI-GDRAWER | E — Lục ngăn kéo | Ngăn kéo bàn bà Năm sau C4-04-MAIN |
| UI-GTABLE | E — Xem hộp kẹp tóc | Bàn phích nước sau C4-04-MAIN |
| UI-GCABINET | E — Xem tủ hồ sơ | Tủ hồ sơ bà Năm sau C4-04-MAIN |
| UI-RECORD-ICON | Đang ghi âm | Điện thoại trong C4-05 |
| UI-STATE-ERROR | Không thể tiếp tục cảnh này vì dữ liệu phiên không nhất quán. Hãy về menu để bắt đầu lại. | Chỉ bảo vệ dữ liệu lỗi khi dựng; không là nhánh truyện |
| UI-SPEAKER-LINH | Linh | Tên hộp thoại |
| UI-SPEAKER-TRANG | Trang | Tên hộp thoại |
| UI-SPEAKER-DUC | Đức | Tên hộp thoại |
| UI-SPEAKER-NAM | Bà Năm | Tên hộp thoại |
| UI-SPEAKER-HUNG | Thầy Hùng | Tên hộp thoại |
| UI-SPEAKER-NGA | Nga | Tên hộp thoại |
| UI-SPEAKER-CALL | Giọng điểm danh | Tên hộp thoại |
| UI-SPEAKER-HUNG-TAPE | Thầy Hùng (trên băng) | C4-05/C5-04/bản chép |
| UI-SPEAKER-NGA-TAPE | Nga (trên băng) | Băng/bản chép |
| WORLD-SIGN-304 | 304 | Biển cửa |
| WORLD-SIGN-GUARD | Phòng bảo vệ | Cửa phòng bảo vệ ở sảnh tầng trệt |
| WORLD-SIGN-HUNG | Phòng giáo viên | Nhãn định vị lối Hùng, không đặt số lớp mới |
| WORLD-SIGN-STAIR | Cầu thang | Nhãn định vị |
| WORLD-SIGN-EXTINGUISHER | Bình cứu hỏa | Tủ bình cứu hỏa ở hành lang (C2-01) |
| WORLD-SIGN-GATE | Cổng trường | Nhãn lối ra |
| WORLD-CRATE | Thiết bị phát thanh 12A3 | Nhãn thùng |
| WORLD-KEY | 304 — ngăn dưới | Thẻ chìa; thiết kế bổ sung |
| WORLD-NOTICE | Trường sẽ phá dỡ để xây dựng lại. Tư liệu và thiết bị được kiểm kê, chuyển sang kho tạm trước ngày tháo dỡ. | Bảng tin trước mở sổ |

Các con số phần trăm trong màn âm là giá trị của thanh, hiển thị theo mẫu `UI-PERCENT: {n}%`, n nguyên 0–100; mỗi lần ←/→ đổi 5. Mã UI-PERCENT là chuỗi định dạng duy nhất. Tab không dùng; mọi nút đều chọn được bằng phím mũi tên. Chuỗi không tràn hộp: xuống dòng tự nhiên, tối đa khoảng 170 ký tự mỗi lượt; đoạn dài tự chia theo các đơn vị tài liệu đã cấp mã, không cắt giữa một đơn vị.

### Mục tiêu — nguyên văn

| Mã chuỗi | Nội dung nguyên văn | Dùng khi |
| --- | --- | --- |
| OBJ-01 | Chụp lại tư liệu trong phòng 304. | INITIAL |
| OBJ-02 | Tới chỗ Trang lấy bình cứu hỏa. | fire_woke, chưa extinguisher_taken |
| OBJ-03 | Dập đám lửa chặn cầu thang. | extinguisher_taken, chưa fire_out |
| OBJ-04 | Xuống phòng bảo vệ báo cháy. | fire_out, chưa nam_met |
| OBJ-05A | Cùng mọi người lên phòng 304. | nam_met, chưa fire_disproved |
| OBJ-05 | Cất sổ vào ngăn dưới và khóa tủ cùng bà Năm. | fire_disproved (hoặc save cũ đã ở 304), chưa lock_verified |
| OBJ-06 | Gặp thầy Hùng ở phòng giáo viên dưới sảnh. | lock_verified, chưa hung_met |
| OBJ-07 | Quyết định rời trường hoặc tiếp tục tìm hiểu. | C3-04 trước xác nhận |
| OBJ-08 | Đọc bản ghi sơ tán và báo cáo ở phòng bảo vệ. | Thiếu bản ghi theo bộ chọn |
| OBJ-09 | Tìm bằng chứng về vị trí của Nga lúc báo động. | Đã records_read, chưa băng |
| OBJ-10 | Thử cuộn băng trên máy cassette trong 304. | Có băng, chưa power_known |
| OBJ-11 | Hỏi bà Năm lấy bộ 4 pin AA 1,5 V. | power_known, chưa batteries_owned |
| OBJ-11A | Tìm đồ quanh phòng bảo vệ để mở tủ hồ sơ của bà Năm. | battery_cabinet_known, chưa batteries_owned |
| OBJ-12 | Lắp pin và thử băng tại phòng 304. | Có pin, chưa tape_heard |
| OBJ-13 | Đối chiếu tư liệu với thầy Hùng. | tape_heard, chưa confessed |
| OBJ-14 | Chụp ảnh lớp trong phòng 304 để đối chiếu. | confessed và thiếu ảnh; hoặc nhắc thiếu ở C6 |
| OBJ-15 | Nhờ thầy Hùng viết và ký bản bổ sung. | Đủ chứng cứ và confessed, chưa signed |
| OBJ-16 | Trở lại 304 với bản xác nhận. | warning_seen, chưa final_prepared |
| OBJ-17 | Để Nga tự trả lời tên mình. | Đã chuẩn bị cuối |
| OBJ-18 | Cùng mọi người ra khỏi trường. | A-01/B-01 tới cổng |

**Bộ chọn OBJ (chạy sau mỗi thay đổi có ý nghĩa, không phát thoại):** trước investigate dùng thứ tự tuyến tính OBJ-01→07 như bảng. Trong điều tra, ưu tiên: warning_seen →16; confessed và thiếu ảnh →14; confessed và thiếu records →08; confessed và chưa signed →15; tape_heard →13; batteries_owned →12; power_known →11; tape_owned →10; chưa records_read →08; còn lại →09. final_prepared ưu tiên 17; đã chọn A/B đi ra ưu tiên 18; màn kết ẩn mục tiêu. Khi C6 thiếu và chọn tìm, mục tiêu tạm trỏ đúng món vừa nhắc: ảnh→14, records→08, băng→10/11/12/09 theo đồ đang có, thú nhận→13, ký→15. Tới khi thực hiện một tương tác mới thì tính lại bộ chọn. Ghi chú luôn chứa các món đã biết còn thiếu, không cưỡng chế đi theo mục tiêu.

### 5.2. Văn bản tài liệu trong truyện

G06 áp dụng cho cách trình bày các giấy tờ bên dưới. Không giả rằng nguồn đã cung cấp bản scan hoặc chữ của mọi trang. Các dòng thống kê, nhãn và lời băng quan trọng giữ nguyên; bổ sung phần đầu giấy, mô tả vết mực và kiểm kê để người dựng không phải viết tiếp. Tài liệu giấy không do NPC đọc thành tiếng trừ câu đã có trong kịch bản.

### Tin nhắn, ảnh, sổ, nội san

| Mã chuỗi | Nội dung nguyên văn | Dùng khi |
| --- | --- | --- |
| DOC-MSG-01 | Thầy Hùng | Người gửi; DOC-MSG |
| DOC-MSG-02 | Hai em chụp giúp thầy tư liệu trong phòng 304 để làm số bản tin chia tay trường cũ nhé. Đồ trong đó sắp chuyển đi hết. | Tin nhận trước khi mắc kẹt |
| DOC-MSG-03 | Thầy để sổ lớp cũ trên bàn. Chụp cả trang tên lớp; chụp xong cứ để nguyên đồ. Thầy đang thu xếp sách ở phòng giáo viên dưới sảnh. | Tin nhắn |
| DOC-PHOTO-01 | LỚP 12A3 — NĂM HỌC 2015–2016 | Dòng in dưới ảnh |
| DOC-PHOTO-02 | Ảnh chụp 33 học sinh. | Chú giải khi phóng ảnh; không phải xác nhận buổi cháy |
| DOC-PHOTO-03 | Mép chú thích bị bong. Một phần tên dưới hàng cuối không còn đọc trọn vẹn. | Mô tả trong khung xem |
| DOC-PHOTO-FINAL | Nguyễn Thu Nga — Lớp 12A3, năm học 2015–2016. | Chú thích mới A; không thay ảnh gốc |
| DOC-FAMILY-01 | Ảnh gia đình — Nga và Đức, trước năm 2015. | Chú thích ảnh của Đức |
| DOC-REGISTER-01 | SỔ LỚP 12A3 | Đầu trang sổ |
| DOC-REGISTER-02 | Ngày 11/09/2015 | Ngày trang |
| DOC-REGISTER-03 | Số học sinh cần sơ tán: 32 | Dòng thống kê |
| DOC-REGISTER-04 | 33. Nguyễn Thu Nga — vắng | Dòng còn đọc được trên sổ |
| DOC-REGISTER-05 | Dưới chữ “vắng” còn nét chữ “có mặt” bị viết đè. | Chú giải quan sát, không in giả vào sổ |
| DOC-NEWS-01 | Chuyện lạ sau giờ học | Tiêu đề nội san |
| DOC-NEWS-02 | “Nếu nghe tiếng điểm danh sau giờ tan học, đừng trả lời thay một cái tên không phải của mình.” | Nội san |
| DOC-NEWS-03 | Ghi chép của học sinh: “Tớ suýt đáp khi họ gọi Nguyễn Thu Nga. Trên trang sổ, tên tớ hiện dưới dòng đó. Tớ im lặng. Chữ mờ đi.” | Nội san |

### Hồ sơ, băng và nguồn điện

| Mã chuỗi | Nội dung nguyên văn | Dùng khi |
| --- | --- | --- |
| DOC-GATE-01 | BẢN GHI TẠI CỔNG — SƠ TÁN NGÀY 11/09/2015 | Đầu giấy; bổ sung trình bày |
| DOC-GATE-02 | Lớp 12A3: đếm được 32 học sinh ở ngoài sân. | Dữ kiện bà Năm chứng kiến |
| DOC-GATE-03 | Người ghi: bà Năm, bảo vệ trường. | Dòng nhận diện |
| DOC-GATE-04 | Bản ghi số người được đếm tại điểm tập hợp. Không phải danh sách theo dõi mọi người ra vào trong buổi chiều. | Chú giải khung đọc, không gán bà biết mọi việc |
| DOC-REPORT-01 | BÁO CÁO SƠ TÁN — NGÀY 11/09/2015 | Đầu báo cáo |
| DOC-REPORT-02 | Nguyên nhân được ghi nhận: chập điện ở hành lang. | Phần nguyên nhân |
| DOC-REPORT-03 | Lớp 12A3 đã đủ. | Nội dung Hùng báo |
| DOC-REPORT-04 | Nguyễn Thu Nga đã rời lớp trước báo động. | Dòng khai sai; chỉ xác nhận sai sau đối chiếu |
| DOC-REPORT-05 | Người báo và viết tường trình lớp 12A3: thầy Hùng. | Dòng tên; không khẳng định thầy tự điều tra nguyên nhân điện |
| DOC-EQUIP-01 | Danh mục thiết bị: máy cassette; hộp băng phát thanh lớp 12A3. | Dán cạnh máy, giới thiệu thiết bị |
| DOC-TAPE-01 | Tập phát thanh — 12A3 — 11/09/2015 | Nhãn băng gốc |
| DOC-INVENTORY-01 | GIẤY KIỂM KÊ THIẾT BỊ THU HỒI — PHÒNG 304 | Đầu phiếu |
| DOC-INVENTORY-02 | Vật được lưu: 01 băng cassette. | Số lượng |
| DOC-INVENTORY-03 | Nhãn: Tập phát thanh — 12A3 — 11/09/2015. | Đối chiếu nhãn |
| DOC-INVENTORY-04 | Băng lấy từ máy ghi âm thu hồi tại phòng 304. | Nguồn gốc vật |
| DOC-INVENTORY-05 | Cất trong thùng thiết bị phát thanh 12A3 cùng phiếu này. | Nơi lưu; không đặt thêm ngày thu hồi/người ký không có nguồn |
| DOC-BATTERY-01 | Nguồn pin: 4 × AA 1,5 V. Lắp theo dấu + / − trong khay. | Khay máy; G03 |

### Bản bổ sung đã ký — DOC-SIGNED

| Mã chuỗi | Nội dung nguyên văn | Dùng khi |
| --- | --- | --- |
| DOC-SIGNED-01 | XÁC NHẬN BỔ SUNG VỀ BUỔI HỌC NGÀY 11/09/2015 | Tiêu đề |
| DOC-SIGNED-02 | Lớp 12A3 có 33 học sinh tham gia buổi tập phát thanh. Tôi đã kiểm tra lớp trước buổi tập. Tôi giao Nguyễn Thu Nga ở lại phòng 304 cất tư liệu. | Xác nhận trực tiếp của Hùng |
| DOC-SIGNED-03 | Khi sơ tán, chỉ có 32 học sinh được đếm bên ngoài. Tôi báo lớp đã đủ mà không kiểm tra vị trí của Nga. Băng ghi âm cho thấy em còn trong lớp khi báo động vang lên. | Đối chiếu |
| DOC-SIGNED-04 | Sau tai nạn, tôi sửa dòng điểm danh của Nga thành “vắng” và viết em đã rời lớp trước báo động. Thông tin đó không đúng. | Thừa nhận sửa hồ sơ |
| DOC-SIGNED-05 | Tôi nhận trách nhiệm về việc bỏ sót Nga khi báo số người, báo sai và sửa hồ sơ. Tôi đã để lời đồn em tự quay lại lấy đồ tồn tại mà không đính chính. | Trách nhiệm, không miễn trừ |
| DOC-SIGNED-06 | Bản bổ sung được lập trong năm 2025, kèm trang sổ gốc được giữ nguyên. | Không chốt ngày/tháng hiện tại |
| DOC-SIGNED-07 | Người xác nhận: thầy Hùng. Chữ ký: Hùng. | Có nét chữ ký trên giấy, không chỉ lời hứa sẽ ký |

**Bản chép băng (TRANSCRIPT)** mở từ ghi chú sau tape_heard. Tiêu đề là TRANSCRIPT-TITLE bên dưới; thân dùng đúng các chuỗi sau theo thứ tự, không lược tiếng cầu cứu: C4-05-MAIN-TXT04 → C4-05-MAIN-D06 → C4-05-MAIN-D07 → C4-05-MAIN-D08 → C4-05-MAIN-SFX09 → C4-05-MAIN-SFX10 → C4-05-MAIN-D11 → C4-05-MAIN-D12 → C4-05-MAIN-SFX13. Mỗi chuỗi đã viết nguyên văn ở C4-05, đọc lại bằng chữ, không tự phát âm. Các tên “trên băng” giữ nguyên để phân biệt người đang ở phòng. Không chép lời Đức/Linh hiện tại thành nội dung băng. Đoạn phát đối chất dùng đúng hai câu đầu giao việc và hỏi cất máy ở C5-04, không phát lại kêu cứu.

### Tiêu đề bản chép

| Mã chuỗi | Nội dung nguyên văn | Dùng khi |
| --- | --- | --- |
| TRANSCRIPT-TITLE | Bản chép băng ngày 11/09/2015 | Chỉ sau tape_heard |

### 5.3. Ghi chú — nội dung đầy đủ và cập nhật theo điều đã biết

### Danh sách và thân ghi chú

| Mã chuỗi | Nội dung nguyên văn | Dùng khi |
| --- | --- | --- |
| NOTE-EMPTY | Chưa ghi được gì. Mới chỉ có tin nhắn thầy Hùng giao việc. | Chưa đọc đồ |
| NOTE-MESSAGE | Tin nhắn giao việc | Luôn; mở DOC-MSG-01…03 |
| NOTE-PHOTO-TITLE | Ảnh lớp 12A3 | photo_seen |
| NOTE-PHOTO-01 | Ảnh lớp năm học 2015–2016 có 33 người. Nhưng đó chỉ là sĩ số; ảnh không cho biết ai có mặt hôm 11/09/2015. | Trước signed |
| NOTE-PHOTO-02 | Ảnh có 33 người. Thầy Hùng đã xác nhận riêng rằng cả 33 em có mặt buổi tập hôm 11/09/2015, và đã ký bản bổ sung. Kết luận không dựa vào mỗi tấm ảnh. | signed; thay NOTE-PHOTO-01 |
| NOTE-REGISTER-TITLE | Trang sổ ngày 11/09/2015 | register_read |
| NOTE-REGISTER-01 | Sổ ghi 32 học sinh cần sơ tán. Dòng 33, Nguyễn Thu Nga, ban đầu là “có mặt”, bị viết đè thành “vắng”. Tớ đã chụp nguyên trang. Chưa biết ai sửa. | Trước confessed |
| NOTE-REGISTER-02 | Thầy Hùng nhận chính thầy sửa dòng của Nga từ “có mặt” thành “vắng” sau tai nạn, để che việc báo sai. Trang gốc và ảnh chụp vẫn giữ nguyên. | confessed; thay bản trước |
| NOTE-FIRE-TITLE | Hành lang cháy | fire_out |
| NOTE-FIRE-01 | Thấy bóng ở bàn cuối 304 thì tớ ngất. Tỉnh dậy, cả hành lang đang cháy, lửa chặn kín cầu thang. Trang cũng thấy y như tớ. Dập được lửa ở cầu thang, chạy xuống báo sơ tán thì đèn báo cháy vẫn xanh, không ai ngửi thấy mùi khét. Chỉ hai đứa đã chạm vào sổ mới thấy lửa. | fire_out |
| NOTE-DUC-TITLE | Đức và chị Nga | duc_met |
| NOTE-DUC-01 | Đức là em trai Nga. Chị học 12A3, mất trong vụ cháy mười năm trước. Đức đến xin ảnh lớp cũ trước khi trường bị phá dỡ. Gia đình cậu ấy nghe lời đồn chị tự quay vào lấy đồ suốt mười năm; chưa có gì chứng minh điều đó. | Trước tape_heard |
| NOTE-DUC-02 | Băng ghi lại: lúc báo động, Nga vẫn ở trong lớp vì thầy Hùng giao chị ở lại. Chị chưa hề ra ngoài rồi quay vào. Lời đồn đó sai. | Sau tape_heard, thay đoạn lời đồn ở NOTE-DUC-01; vẫn giữ thông tin quan hệ |
| NOTE-ESCAPE-TITLE | Cách làm tiếng điểm danh ngừng | nam_met |
| NOTE-ESCAPE-BEFORE | Bà Năm bảo mỗi lần cất sổ về đúng ngăn dưới rồi khóa lại thì sẽ không còn nghe tiếng điểm danh nữa. Chưa thử, chưa biết có ra được không. | nam_met, chưa lock_verified |
| NOTE-ESCAPE-01 | Đã thử: cất sổ đúng ngăn dưới và khóa tủ thì cầu thang, cổng trở lại bình thường. Chỉ gập sổ thì không đủ. Tớ giữ chìa. Nhưng khóa lại không giúp gì cho Nga, cũng không xóa được những gì mình đã biết. | lock_verified |
| NOTE-HUNG-TITLE | Lời thầy Hùng | hung_met |
| NOTE-HUNG-01 | Thầy Hùng bảo sáng nay thầy lấy sổ ra rồi quên cất, và hồ sơ ghi Nga về trước. Đó là lời thầy; chưa rõ ai sửa sổ. Lúc nhắc đến Nga, thầy lảng đi. | Trước confessed |
| NOTE-CONFESSION-01 | Thầy Hùng nhận: thầy giao Nga ở lại cất tư liệu; biết vậy mà vẫn bám vào câu “Nga về rồi”; báo đủ khi chưa kiểm tra; sau tai nạn sửa sổ và tường trình; để lời đồn chị tự quay vào tồn tại suốt mười năm. Không ai nói chắc được nếu báo sớm hơn thì chị có kịp ra không. | confessed; thay NOTE-HUNG-01 |
| NOTE-RECORDS-TITLE | Bản ghi ở cổng và báo cáo | records_read |
| NOTE-RECORDS-01 | Bà Năm đếm được 32 học sinh ngoài sân. Báo cáo ghi chập điện ở hành lang, “12A3 đã đủ”, người báo là thầy Hùng, và viết Nga rời lớp trước báo động. Bà Năm nói rõ bà không theo dõi được mọi người cả buổi chiều. | Chưa tape_heard |
| NOTE-RECORDS-02 | Bản ghi: ngoài sân chỉ có 32 người. Băng: lúc báo động, Nga còn trong lớp. Dòng “Nga đã rời lớp” trong báo cáo là sai. | tape_heard; nối NOTE-RECORDS-01, giữ nguyên phần nguồn điện |
| NOTE-RECORDS-03 | Thầy Hùng nhận đã báo đủ khi chưa tìm Nga, và viết sai chuyện chị rời lớp. Lời nhận không thay được hai tờ giấy gốc; vẫn phải giữ cả. | confessed; nối phần đối chiếu, không cấp records_read nếu chưa đọc |
| NOTE-FAMILY-TITLE | Ảnh gia đình của Đức | family_seen |
| NOTE-FAMILY-01 | Đức nhận ra chị ở hàng cuối ảnh lớp. Năm chị mất, cậu ấy mới bảy tuổi. Cái bóng ở bàn cuối chỉ về thùng thiết bị; nhãn và giấy kiểm kê cho biết cuộn băng nào cần nghe. | family_seen; ảnh vẫn thuộc Đức |
| NOTE-TAPE-TITLE | Cuộn băng gốc | tape_owned |
| NOTE-TAPE-01 | Nhãn ghi “Tập phát thanh — 12A3 — 11/09/2015”. Phiếu kiểm kê ghi băng lấy từ máy thu hồi ở 304. Đúng băng gốc rồi, nhưng chưa phát thì chưa biết bên trong có gì. | Trước tape_heard |
| NOTE-TAPE-02 | Đã nghe và ghi lại bằng điện thoại: thầy Hùng giao Nga ở lại cất tư liệu, dặn để băng chạy hết rồi cất máy. Khi báo động vang, Nga vẫn trong lớp và gọi người ngoài hành lang. Băng chỉ ghi tiếng, không phải cảnh chị mất. Băng gốc vẫn giữ. | tape_heard; thay câu chưa nghe, vẫn giữ nhãn/nguồn gốc |
| NOTE-POWER-TITLE | Nguồn điện cho máy cassette | power_known |
| NOTE-POWER-01 | Khay pin trống. Cần bốn viên AA 1,5 V; xuống phòng bảo vệ hỏi bà Năm. | power_known, chưa pin |
| NOTE-POWER-01A | Pin ở ngăn dưới tủ hồ sơ của bà Năm, chìa bà để quên ở nhà. Cần một cái kẹp mảnh để nâng chốt và một vật cứng nhỏ để giữ lực xoay. | battery_cabinet_known, chưa pin |
| NOTE-POWER-02 | Lấy được vỉ 4 pin AA 1,5 V trong tủ của bà Năm. Mang lên 304 lắp vào máy. | batteries_owned, chưa nghe |
| NOTE-POWER-03 | Đã lắp pin, máy chạy được. | tape_heard |
| NOTE-SIGNED-TITLE | Bản bổ sung có chữ ký | signed |
| NOTE-SIGNED-01 | Thầy Hùng đã viết và ký bản bổ sung năm 2025: 33 em có mặt buổi tập, Nga được giao ở lại, chỉ 32 người được đếm ngoài sân, thầy báo sai rồi sửa hồ sơ. Giữ cả bản gốc lẫn ảnh chụp. Việc nói lại với gia đình Nga và nhà trường vẫn chưa xong. | signed |
| NOTE-WARNING-TITLE | Không trả lời thay | newsletter_read hoặc warning_seen |
| NOTE-WARNING-01 | Nội san kể một học sinh suýt đáp thay khi nghe gọi tên Nga, rồi thấy tên mình hiện lên trong sổ; im lặng thì tên mờ đi. Không biết ai viết, nhưng tớ sẽ nhớ: không đáp thay. | newsletter_read, chưa warning_seen |
| NOTE-WARNING-02 | Tớ đã tận mắt thấy tên mình hiện mờ dưới dòng 33 khi tên Nga được gọi. Tớ im lặng, tên biến mất. Không đáp thay. Để Nga tự trả lời. | warning_seen; ưu tiên hơn nội san, kể cả chưa đọc nội san |
| NOTE-READY | Đủ tư liệu, thầy Hùng đã ký, cả nhóm đã thấy lời cảnh báo. Về bàn giáo viên trong 304 để chuẩn bị. Nga phải tự trả lời; không ai được đáp thay. | full_ready; mục gợi ý cuối |
| NOTE-B-TITLE | Trang cuối sổ ghi chú | B-02-MAIN-E06; tiêu đề trang |
| NOTE-B-PHOTO | Ảnh lớp 12A3 năm học 2015–2016 có 33 học sinh. | B-02-MAIN-E06; photo_seen |
| NOTE-B-REGISTER | Dòng 33, Nguyễn Thu Nga, bị sửa từ “có mặt” thành “vắng”. | B-02-MAIN-E06; register_read |
| NOTE-B-RECORDS | Ở cổng, bà Năm đếm được 32 người; báo cáo vẫn ghi “12A3 đã đủ”. | B-02-MAIN-E06; records_read |
| NOTE-B-TAPE | Băng ghi lại: khi báo động vang, Nga vẫn ở trong lớp. | B-02-MAIN-E06; tape_heard |
| NOTE-B-SIGNED | Thầy Hùng đã ký bản bổ sung: thầy báo đủ khi chưa kiểm tra và đã sửa sổ. | B-02-MAIN-E06; signed |
| NOTE-B-EARLY | Sổ khóa lại rồi. Tớ vẫn chưa biết ai sửa dòng của Nga, và vì sao. | B-02-MAIN-E06; dòng cuối khi B trước final_prepared |
| NOTE-B-FULL | Tớ đã biết đủ. Vậy mà tớ vẫn chọn khóa cửa. Tên Nga vẫn chưa có ai đáp. | B-02-MAIN-E06; dòng cuối khi B sau final_prepared |

Khi hai cập nhật cùng đúng: dùng bản số cao nhất cho từng phần. NOTE-RECORDS-02/03 là đoạn nối có điều kiện vào cùng mục, không thay mất nguồn gốc bản ghi. NOTE-DUC-02 nối vào thông tin Đức thay riêng phần lời đồn. NOTE-PHOTO/REGISTER/POWER/WARNING chọn đúng một bản. Không mở ghi chú bản ghi chỉ vì Hùng thú nhận; records_read vẫn phải do C3-05. Tin nhắn/bản chép/tài liệu mở lại dùng nguyên chuỗi nguồn, không tạo chứng cứ mới khi xem.

### Lời nhắc của NPC và đồ vật

| Mã chuỗi | Nội dung nguyên văn | Dùng khi |
| --- | --- | --- |
| RE-TRANG-START | Trang: Cậu xem ảnh lớp trên tường chưa? Chụp rồi so với sổ luôn cho tiện. | INITIAL, chưa ảnh |
| RE-TRANG-START2 | Trang: Sổ ở trên bàn giáo viên ấy. Chụp trang tên lớp xong là mình về được rồi. | INITIAL, đã ảnh |
| RE-TRANG-FIRE | Trang: Bình cứu hỏa trong tủ này đây! Nhanh lên Linh, lửa lan tới nơi rồi! | fire_woke, chưa extinguisher_taken |
| RE-TRANG-SPRAY | Trang: Cầu thang kìa! Xịt vào gốc lửa ấy! | extinguisher_taken, chưa fire_out |
| RE-TRANG-DOWN | Trang: Cầu thang thông rồi. Xuống báo bà Năm cho mọi người sơ tán đi! | fire_out, chưa nam_met |
| RE-TRANG-LOCK | Trang: Bà Năm giữ chìa. Làm theo cách của bà trước đã. | nam_met, chưa lock_verified; trong cảnh thử |
| RE-TRANG-RECORDS | Trang: Bà Năm có tờ đếm người ra sân hôm đó. Cậu phải xem nó. | Thiếu records theo ưu tiên |
| RE-TRANG-TAPE | Trang: Thầy cứ bảo không nhớ. Hôm đó lớp tập phát thanh mà, xem thử thùng thiết bị trong 304 đi. | Chưa băng |
| RE-TRANG-UNHEARD | Trang: Có băng rồi thì nghe đi chứ. Máy vẫn ở trong 304. | Có băng, chưa nghe |
| RE-TRANG-CONFESS | Trang: Hãy cho thầy nghe đoạn thầy giao việc. Xem thầy còn nói “không nhớ” được không. | Đã nghe, chưa nhận |
| RE-TRANG-PHOTO | Trang: Còn thiếu ảnh lớp. Cậu chụp bức trên tường phòng 304 nhé. | Đã nhận, thiếu ảnh |
| RE-TRANG-SIGN | Trang: Đủ giấy tờ rồi. Đặt hết lên bàn, nhờ thầy viết bản bổ sung. | Đủ tư liệu, chưa signed |
| RE-TRANG-READY | Trang: Mang hết lên 304 thôi, lần này tớ sẽ đi cùng cậu. | warning_seen |
| RE-DUC-START | Đức: Tớ chỉ muốn biết lúc cháy chị đang ở đâu. Chỉ thế thôi. | Chưa ảnh gia đình, chưa nghe |
| RE-DUC-FAMILY | Đức: Tớ nhận ra chị trong ảnh rồi. Nhưng ta vẫn không biết lúc cháy chị đang ở đâu. | Đã ảnh gia đình, chưa nghe |
| RE-DUC-HEARD | Đức: Mẹ tớ phải được nghe đoạn băng này. Đừng để nó thất lạc thêm lần nào nữa. | Đã nghe |
| RE-DUC-READY | Đức: Mình về 304 đi, vì tớ muốn có mặt ở đó khi tên chị được gọi. | warning_seen |
| RE-NAM-KEY | Bà Năm: Chìa con giữ rồi đấy. Nhớ đúng ngăn dưới, con hãy khóa cho chặt vào. | Đã chìa, chưa xin pin |
| RE-NAM-BAT | Bà Năm: Pin con cầm rồi đó. Máy phát thanh thì ở trên 304. | Có pin, chưa nghe |
| RE-NAM-LOCK | Bà Năm: Chìa bà để quên ở nhà mất rồi. Con xem có gì chọc được cái khóa thử xem. | battery_cabinet_known, chưa pin |
| RE-GDRAWER-TAKEN | Linh: Tua vít lấy rồi. Trong ngăn chỉ còn sổ trực với bút. | Ngăn kéo bàn khi đang cầm tua vít |
| RE-GDRAWER-DONE | Linh: Ngăn kéo bàn bà Năm. Tua vít đã để lại trên bàn. | Ngăn kéo bàn sau khi có pin |
| RE-GTABLE-TAKEN | Linh: Đang cầm một cái kẹp rồi. Có gãy thì quay lại lấy cái khác. | Hộp kẹp khi đang cầm kẹp |
| RE-GTABLE-DONE | Linh: Phích nước với hộp kẹp tóc của bà Năm. | Hộp kẹp sau khi có pin |
| RE-GCAB-NEED-BOTH | Linh: Khóa chặt. Cần một cái gì mảnh để nâng chốt, với một cái cứng để giữ lực xoay. | Tủ hồ sơ, chưa có tua vít lẫn kẹp |
| RE-GCAB-NEED-SCREWDRIVER | Linh: Có kẹp rồi, nhưng còn thiếu một cái gì cứng, nhỏ để giữ lực xoay ổ khóa. | Tủ hồ sơ, có kẹp, thiếu tua vít |
| RE-GCAB-NEED-HAIRPIN | Linh: Có tua vít giữ lực rồi. Giờ cần một cái gì mảnh để nâng chốt. | Tủ hồ sơ, có tua vít, thiếu kẹp |
| RE-GCAB-DONE | Linh: Tủ hồ sơ của bà Năm. Pin lấy rồi, ngăn dưới đã đóng lại. | Tủ hồ sơ sau khi có pin |
| RE-NAM-RECORDS | Bà Năm: Bản ghi với báo cáo vẫn để trên bàn. Con cần thì cứ xem lại. | Đã records_read |
| RE-NAM-HEARD | Bà Năm: Chuyện trong lớp hôm đó thì bà không biết. Con giữ cuộn băng với giấy tờ cho cẩn thận, rồi hỏi cho ra lẽ. | Đã nghe |
| RE-NAM-READY | Bà Năm: Các con chuẩn bị xong thì gọi bà. Bà mang giấy gốc lên cùng. | warning_seen |
| RE-PHOTO | Linh: Ba mươi ba người. Ảnh chụp rồi, ghi chú cũng có rồi. | Ảnh đã xem |
| RE-CRATE | Linh: Cuộn băng tớ lấy rồi. Giấy kiểm kê vẫn để trong thùng. | Đã tape_owned |
| RE-CRATE-EARLY | Linh: Thùng thiết bị phát thanh 12A3, dây còn buộc để chuyển đi. Phải hỏi bà Năm trước khi mở. | Chưa investigate; không hé kiểm kê |
| RE-PLAYER-EMPTY | Linh: Ngăn băng vẫn trống. Băng chắc nằm trong thùng thiết bị. | Máy sau lần đầu, chưa tape_owned |
| RE-PLAYER-POWER | Linh: Không có pin thì chịu. Bốn viên AA loại một phẩy năm vôn, phải xuống hỏi bà Năm xem bà có không. | power_known, chưa pin |
| RE-PLAYER-HEARD | Linh: Đoạn băng tớ ghi lại rồi, còn bản chép nằm trong ghi chú. | Đã nghe |
| RE-REGISTER | Linh: Trang này tớ chụp rồi. Chữ “vắng” vẫn đè lên dòng tên Nga. | Sổ sau đọc, chưa confessed |
| RE-REGISTER-CONFESS | Linh: Thầy Hùng đã nhận là thầy sửa dòng này nên trang gốc phải giữ nguyên như thế. | confessed, chưa warning_seen |
| RE-REGISTER-WARN | Linh: Tên tớ đã mờ đi rồi này, vì dòng này vốn không phải để tớ trả lời. | warning_seen |
| RE-CLOSE-UNKNOWN-WITH | Trang: Vẫn còn nghe tiếng điểm danh… Gập sổ lại cũng chẳng ăn thua. | Hiện tượng, chưa nam_met, Trang cùng phòng |
| RE-CLOSE-UNKNOWN-ALONE | Linh: Vẫn còn nghe tiếng điểm danh. Gập sổ lại cũng không làm nó dừng. | Hiện tượng, chưa nam_met, Trang vắng |
| RE-CLOSE-KNOWN-WITH | Trang: Gập sổ không đủ đâu. Phải cất đúng ngăn dưới rồi khóa lại, như bà Năm làm. | nam_met, Trang cùng phòng |
| RE-CLOSE-KNOWN-ALONE | Linh: Gập sổ không đủ. Phải cất đúng ngăn dưới rồi khóa lại. | nam_met, Trang vắng |
| RE-CABINET-LOCKED | Linh: Ngăn dưới khóa rồi. Mình không có chìa. | Trước hiện tượng; chưa biết cần bà Năm |
| RE-CABINET-ASK | Linh: Ngăn dưới bị khóa. Phải hỏi bà Năm chìa khóa đã. | Sau sổ, chưa chìa |
| RE-CAB-UPPER | Linh: Không phải ngăn này. Bà Năm bảo ngăn dưới cơ. | Ngăn trên trong lúc thử/đã biết cách |
| RE-CAB-UPPER-EARLY | Linh: Ngăn trên chỉ còn mấy bìa hồ sơ rỗng. | Trước biết cách, không cho cất sổ |
| RE-TEST-FIRST | Linh: Lên 304 cất sổ cùng mọi người trước đã. | nam_met, chưa thử cất sổ: mọi đồ/cửa ngoài đường lên 304 và tủ |
| RE-FIRE-STAIRS | Linh: Lửa to quá, lao qua là bỏng mất. Phải có bình cứu hỏa. | Lửa còn cháy, chưa extinguisher_taken |
| RE-FIRE-304-REPEAT | Linh: Vẫn khóa. Dập lửa ở cầu thang trước đã. | fire_door_checked, chưa fire_out |
| RE-FIRE-304-AFTER | Linh: Cửa vẫn khóa. Phải xuống nhờ bà Năm lên mở mới được. | fire_out, chưa duc_met; cửa 304 |
| Linh: Bình vẫn nằm nguyên trên giá. Lúc nãy đúng là chỉ có tụi mình nhìn thấy lửa. | fire_disproved; tủ bình cứu hỏa |
| RE-GATE-LOOP | Linh bước qua cổng, nhưng lại đứng trong sảnh. Lửa đã tắt, còn ngôi trường vẫn giữ cả nhóm lại. | Thử cổng khi ACTIVE |
| RE-B-WAIT | Trang: Đủ người rồi. Ra cổng thôi, Linh. | B sau khóa: nói với người đang chờ ở cổng sảnh |
| RE-B-BACK | Linh: Không quay lại nữa. Mọi người đang đợi ở cổng. | B sau khóa: cầu thang, cửa phòng giáo viên/bảo vệ |
| RE-HUNG-EARLY | Linh: Thầy đang bận thu xếp sách. Tớ chụp xong trang sổ rồi quay lại báo thầy sau. | Trước register_read ở cửa lớp |
| RE-HUNG-LOOP | Linh: Phải tìm bà Năm và đường ra trước đã. | Sau sổ, trước C3-03; cửa lớp chưa dẫn hội thoại Hùng |
| RE-ENDDESK-NORMAL | Linh: Bàn cuối sát cửa sổ. Bụi phủ dày, chắc lâu lắm không ai ngồi. | Bàn cuối trước sổ |
| RE-ENDDESK-HAUNT | Linh: Cái ghế này tự xê dịch, dù… không ai chạm vào nó cả. | Bàn cuối sau sổ |
| RE-WINDOW-NORMAL | Linh: Sân trường thưa dần. Mấy bạn học sinh cuối cùng đang dắt xe ra cổng. | Cửa sổ trước sổ |
| RE-WINDOW-HAUNT | Linh: Vẫn thấy sân trường… nhưng không còn nghe thấy tiếng ai nữa. | Cửa sổ ACTIVE |
| RE-NEWS | Linh: Lời cảnh báo này tớ ghi lại rồi. "Không đáp thay tên người khác." | Nội san đã đọc |

### Nút menu tương tác phụ

| Mã chuỗi | Nội dung nguyên văn | Dùng khi |
| --- | --- | --- |
| CHO-NAM-RECORDS | Xem bản ghi sơ tán và báo cáo. | investigate → C3-05 hoặc UI-READ nếu records_read |
| CHO-NAM-BAT | Xin bộ 4 pin AA 1,5 V. | power_known và chưa battery_cabinet_known → C4-04 |
| CHO-NAM-LEAVE | Để con kiểm tra thêm. | Đóng menu → EXP |
| CHO-DUC-FAMILY | Xem ảnh của chị ở 304. | investigate và chưa family_seen → C4-01 |
| CHO-DUC-LEAVE | Mình đi kiểm tra tiếp. | Đóng menu → EXP |
| CHO-CAB-LEAVE | Cất sổ và rời trường | can_retreat và sổ ngoài → B-01 |
| CHO-CAB-STAY | Tiếp tục tìm | Đóng menu → EXP |
| CHO-REG-READ | Đọc lại trang sổ đã chụp. | UI-READ → trở về menu sổ |
| CHO-REG-CLOSE | Đóng bìa sổ. | Chỉ đặt book_cover_closed=true; phát RE-CLOSE phù hợp → EXP |
| CHO-REG-BACK | Để sổ lại trong túi. | Chỉ khi Linh đang mang; EXP |
| CHO-OBJECT-READ | Xem lại tư liệu. | Mở giấy/ảnh tương ứng đã đọc |
| CHO-OBJECT-BACK | Quay lại khám phá. | EXP |

### 5.4. Bộ chọn tương tác và thứ tự ưu tiên

E chỉ lấy **một** mục tiêu gần nhất trong vùng nhìn của Linh; hòa khoảng cách ưu tiên vật đang có viền, rồi NPC, rồi đồ, rồi cửa. Khóa mục tiêu tới lúc hộp đóng; không phát hai hội thoại từ cùng một nhấn. Với mỗi hàng bên dưới, kiểm từ trái sang phải, lấy điều kiện đúng đầu tiên. Câu RE một lượt Enter xong mở menu đã nêu hoặc trả EXP. Dòng vật phẩm gốc vẫn ở đâu được giữ bằng bảng trạng thái.

| Đối tượng | Thứ tự điều kiện → hành vi | Vị trí / quay lại |
|---|---|---|
| Trang | warning_seen→RE-TRANG-READY; confessed thiếu ảnh→RE-TRANG-PHOTO; confessed thiếu records→RE-TRANG-RECORDS; confessed→RE-TRANG-SIGN; tape_heard→RE-TRANG-CONFESS; tape_owned→RE-TRANG-UNHEARD; investigate thiếu records→RE-TRANG-RECORDS; investigate→RE-TRANG-TAPE; nam_met chưa thử→RE-TRANG-LOCK; fire_out→RE-TRANG-DOWN; extinguisher_taken→RE-TRANG-SPRAY; register_read→RE-TRANG-FIRE; thiếu ảnh→RE-TRANG-START; còn lại→RE-TRANG-START2. | Chỉ nếu Trang cùng bản đồ; một câu rồi EXP. Không gọi từ xa; mục tiêu/ghi chú là chỉ dẫn khi vắng. |
| Đức | Chưa duc_met→C2-04 (chỉ ở phòng bảo vệ); warning_seen→RE-DUC-READY; tape_heard→RE-DUC-HEARD; family_seen→RE-DUC-FAMILY; còn lại→RE-DUC-START. Sau nhắc mở CHO-DUC-FAMILY nếu hợp lệ, CHO-DUC-LEAVE luôn có. | 304 trong INVESTIGATE; lớp trong CONFRONT/READY. C4-01 có cảnh chuyển cả chiều đi/về. |
| Bà Năm | Chưa nam_met→C3-01; warning_seen→RE-NAM-READY; tape_heard→RE-NAM-HEARD; batteries_owned→RE-NAM-BAT; battery_cabinet_known→RE-NAM-LOCK; records_read→RE-NAM-RECORDS; còn lại→RE-NAM-KEY. Sau nhắc mở menu giấy/pin/đi tiếp theo điều kiện. | MAP-GUARD sau quyết định; câu nhắc không tự cấp pin/giấy. |
| Hùng | Chưa hung_met→chỉ vào qua C3-03; sau đó C5-01, ưu tiên signed rồi confessed. | MAP-HUNG; ở chuỗi tập hợp không E thêm. |
| Ảnh lớp | photo_seen→RE-PHOTO + CHO-OBJECT-READ/BACK; chưa→C1-02. | 304, Trang chỉ nói khi có mặt. |
| Sổ đầu game | register_read=false→C1-04. | TEACHER_304. |
| Sổ mang theo | warning_seen→RE-REGISTER-WARN; confessed→RE-REGISTER-CONFESS; còn lại RE-REGISTER. Sau câu mở CHO-REG-READ/CLOSE/BACK. | Trong ghi chú có mục thao tác “Sổ đang mang theo” UI-BOOK-ITEM, chỉ khi register_location=LINH; không cho thao tác vật thật từ ảnh chụp khi sổ trong tủ. |
| Đóng bìa | nam_met và Trang cùng→RE-CLOSE-KNOWN-WITH; nam_met và Trang vắng→RE-CLOSE-KNOWN-ALONE; chưa nam_met và Trang cùng→RE-CLOSE-UNKNOWN-WITH; còn lại RE-CLOSE-UNKNOWN-ALONE. | Giữ mọi cờ hiện tượng; mở xem lại đặt book_cover_closed=false, không kích hoạt lại cảnh đầu. |
| Máy | tape_heard→RE-PLAYER-HEARD rồi CHO-OBJECT-READ mở TRANSCRIPT; tape_owned+batteries_owned→C4-05; tape_owned+power_known→RE-PLAYER-POWER; tape_owned→C4-03; chưa tape_owned và đã C1-03→RE-PLAYER-EMPTY; còn lại C1-03. | 304. Có pin chỉ đạt sau power_known. Lần nghe đầu Đức đã ở 304. |
| Thùng | chưa investigate→RE-CRATE-EARLY; tape_owned→RE-CRATE + CHO-OBJECT-READ mở nhãn/kiểm kê; còn lại→C4-02. | Không cần bóng chỉ; giấy gốc ở thùng, băng gốc theo trạng thái riêng. |
| Tủ dưới | Chưa register_read→RE-CABINET-LOCKED; chưa key_held→RE-CABINET-ASK; chưa lock_verified→C3-02; chưa investigate→C3-04 đúng menu quyết định; can_retreat→CHO-CAB-LEAVE/STAY. | Không có thao tác khóa rồi tự do tiếp tục trong giai đoạn điều tra: chọn khóa nghĩa là chủ động B. Chỉ lần thử là tạm khóa rồi quyết định. |
| Tủ trên | nam_met→RE-CAB-UPPER; còn lại RE-CAB-UPPER-EARLY. | Không cho cất sai rồi tính B. |
| Bàn giáo viên sau lấy sổ | investigate→C6-01; đang thử→RE-TEST-FIRST; còn lại→RE-DESK-EARLY. | Không làm sổ tự tái xuất trên bàn. |
| Bảng tin | Chưa register_read→WORLD-NOTICE; newsletter_read→RE-NEWS + menu đọc lại; còn lại→C2-03. | Tài liệu mở khóa theo giai đoạn, không hiện tượng trước sổ. |
| Cầu thang | Chưa register_read→C1-01-EXIT; lửa còn cháy, chưa extinguisher_taken→RE-FIRE-STAIRS; lửa còn cháy, đã extinguisher_taken→C2-02-AIM rồi minigame dập lửa; còn lại→xuống thẳng sảnh tầng trệt. | Không qua tầng hai. Lên lại hành lang trước duc_met vẫn thấy lửa (trừ cầu thang); sau duc_met hành lang bình thường. Không phát lại cảnh nào. |
| Tủ bình cứu hỏa | Lửa còn cháy, chưa extinguisher_taken→C2-01-TAKE; đã cầm bình, chưa duc_met→không có tương tác (tủ trống); fire_disproved→RE-FIRE-CABINET. | MAP-HALL, cạnh chỗ Trang. |
| Cửa bảo vệ | Sảnh tầng trệt→sang MAP-GUARD; chưa duc_met→C2-04 (Đức đang nói chuyện với bà Năm, nối C3-01). | Lối thật luôn qua cầu thang; không còn cửa bất thường trên hành lang. |
| Cổng khi điều tra | ACTIVE→chuyển 0,35 giây về 304 và RE-GATE-LOOP; không ending. | Linh tự đi; không kéo NPC đang ở nơi khác theo. NPC theo bảng stage. |
| Cửa lớp Hùng | Chưa register_read→RE-HUNG-EARLY; chưa lock_verified→RE-HUNG-LOOP; trong chuỗi→C3-03; investigate→vào lớp tự do. | Không tự nói vọng lời Hùng chưa gặp. |
| Bàn giấy bà Năm | investigate chưa records_read→C3-05; đã records_read→UI-READ các giấy; trước quyết định không khám phá tự do ở đây. | Bản gốc còn bàn tới lúc bà mang đi. |
| Ngăn kéo bàn bà Năm | Chỉ sau battery_cabinet_known: chưa cầm→C4-04-DRAWER; đang cầm→RE-GDRAWER-TAKEN; có pin→RE-GDRAWER-DONE. | MAP-GUARD, ngăn phải của bàn. |
| Hộp kẹp tóc | Chỉ sau battery_cabinet_known: chưa cầm→C4-04-HAIRPIN; đang cầm→RE-GTABLE-TAKEN; có pin→RE-GTABLE-DONE. Kẹp gãy thì lấy lại được. | MAP-GUARD, bàn nhỏ cạnh phích nước. |
| Tủ hồ sơ bà Năm | Chỉ sau battery_cabinet_known: thiếu đồ→RE-GCAB-NEED-*; đủ tua vít và kẹp→C4-04-PICK rồi minigame; có pin→RE-GCAB-DONE. | MAP-GUARD, tủ xanh góc phải. |
| Bàn cuối | Chưa register_read→RE-ENDDESK-NORMAL; sau→RE-ENDDESK-HAUNT. | Không tương tác trực tiếp bóng để mở tiến độ. |
| Cửa sổ | ACTIVE→RE-WINDOW-HAUNT; còn lại RE-WINDOW-NORMAL. | Chỉ quan sát, không nhảy qua cửa sổ. |

Các đồ tương tác trong C3-02 ngoài tủ đúng chỉ hiện RE-TEST-FIRST; đây là ngoại lệ ưu tiên trước mọi hàng để không mở cuộc điều tra trước lần thử. Các cảnh khóa di chuyển không xử lý E vào thế giới. C0, kết thúc, bảng chọn cuối không có khám phá tự do.

### Hai chuỗi bổ sung cho thao tác sổ và bàn

| Mã chuỗi | Nội dung nguyên văn | Dùng khi |
| --- | --- | --- |
| UI-BOOK-ITEM | Sổ đang mang theo | Mục thao tác trong ghi chú khi register_location=LINH |
| RE-DESK-EARLY | Linh: Sổ đang nằm trong tay tớ. Phải tìm bà Năm với đường ra trước đã. | Bàn trống sau đọc, trước investigate |

## 6. Trạng thái, vật phẩm, sự kiện và điều kiện kết thúc

### 6.1. Cờ kiến thức: chỉ chuyển false → true trong một phiên

Khởi tạo toàn bộ cờ bảng này là false. Mở màn bỏ qua chỉ đặt message_available=true; không đặt các cờ chứng cứ. “Khi đạt” nghĩa là người chơi đọc hết phần cần đọc và cảnh hoàn thành, không chỉ tới gần đồ vật. Các câu thiếu là phản hồi đã có mã, không nội dung để người dựng tự viết.

| Biến | Khi đạt | Dùng ở đâu | Phản hồi khi thiếu |
| --- | --- | --- | --- |
| message_available | Khởi tạo phiên hoặc C0-02 | Tin giao việc trong ghi chú | Luôn có; không chặn |
| photo_seen | C1-02-SAVE hoặc C4-01-COUNT | Bộ tư liệu A, đối chiếu ảnh | C5-05-MISSINGPHOTO / C6-01-MISS-PHOTO |
| register_read | C1-04 sau chụp trang | Bật hiện tượng; A; hỏi dòng sửa | C1-01-EXIT |
| fire_woke | C2-01-MAIN-E06 | Bật ảo giác cháy trên hành lang; mở tủ bình cứu hỏa | — (C2-01 tự chạy sau C1-04) |
| extinguisher_taken | C2-01-TAKE-E03 | Mở C2-02-AIM ở cầu thang | RE-FIRE-STAIRS |
| fire_out | C2-02-MAIN-E04 sau minigame | Tắt đám lửa ở cầu thang; cầu thang xuống sảnh (phần còn lại của hành lang cháy tới duc_met) | RE-TRANG-SPRAY |
| duc_met | C2-04-MAIN-E14 | Đức tham gia, nối C3-01 | RE-TRANG-DOWN |
| fire_disproved | C3-01-HALL-E10 | Đã thấy hành lang không cháy, tủ còn bình; mở OBJ-05 | OBJ-05A |
| nam_met | C3-01 nhận chìa | Biết thao tác khóa | RE-CABINET-ASK |
| lock_verified | C3-02 sau thấy cổng thật | can_retreat; quyết định sớm | RE-TEST-FIRST |
| hung_met | C3-03 hoàn thành | C3-04; hub Hùng; B | RE-HUNG-EARLY / RE-HUNG-LOOP |
| investigate | C3-04-CONFIRM lấy và mở sổ | Tự do điều tra, thùng, giấy, chuẩn bị | RE-CRATE-EARLY |
| records_read | C3-05 đọc và chụp cả hai giấy | C5-03, ký, A | C5-05-MISSINGRECORDS / C6-01-MISS-RECORDS |
| family_seen | C4-01-PLACE | Ghi chú Đức, nhắc lại | RE-DUC-START; không chặn A |
| nga_identified | C4-01 nhận diện bằng ảnh gia đình | Thông tin ảnh gia đình | Không chặn A; không suy từ ảnh vắng chú thích |
| newsletter_read | C2-03 đọc hết | Ghi chú nội san | Không chặn; C5-06 vẫn chạy |
| tape_owned | C4-02 lấy băng | Thử máy, kiểm kê và nhắc đồ | RE-PLAYER-EMPTY |
| power_known | C4-03 đọc nhãn khay | Mở nút xin đúng pin | Nút xin pin không hiện; máy đưa C4-03 |
| batteries_owned | C4-04 nhận bộ pin | C4-05 | RE-PLAYER-POWER |
| tape_heard | C4-05 kết thúc, lưu bản thu | Đối chất, bản chép, A | C6-01-MISS-TAPE; nút đối chất ẩn |
| confessed | C5-04-CONFESS kết thúc | Viết bổ sung, ưu tiên lời nhận | C6-01-MISS-CONFESS |
| signed | C5-05 đọc giấy đã ký và chụp | Chuẩn bị cuối, biến thể B đầy đủ | C6-01-MISS-SIGNED |
| warning_seen | C5-06 hết; tên Linh đã mờ | A và C cuối | Tự chạy C5-06 liền sau ký, không thêm việc tìm cảnh báo |
| resolved | Nga tự trả lời ở A-01 | Tắt vòng lặp vĩnh viễn trong phiên A | Không đạt từ khóa tủ hoặc Hùng thú nhận |

### 6.2. Trạng thái vật lý và giao diện

| Biến | Giá trị đầu / miền giá trị | Thay đổi và bất biến |
|---|---|---|
| register_location | TEACHER_304; miền TEACHER_304, LINH, CABINET, DESK_HUNG, FINAL_TABLE | Đúng **một** giá trị. C1-04→LINH; C3-02→CABINET; C3-04 xác nhận→LINH; C5-05→DESK_HUNG; C5-06 cuối→LINH; C6 đủ→FINAL_TABLE; A→LINH; B→CABINET. C vẫn FINAL_TABLE. |
| cabinet_locked | true; ngăn ban đầu khóa nhưng trống | true không đủ tắt hiện tượng nếu sổ chưa trong ngăn. Khi đặt CABINET phải đóng và khóa thật. Mở lại đổi false rồi lấy sổ. Không nhân sổ ở bàn và tủ. |
| book_cover_closed | true; bool | C1-04 mở→false; nút đóng bìa→true. Không tham gia công thức hiện tượng. Cất tủ đặt true; lấy và mở lại false. |
| key_held | false; bool | C3-01 true, không tiêu hao khi dùng. A-02/B-02 trả sau ra ngoài→false. C giữ chìa ở Linh; không có giao dịch trả chìa. |
| key_location | Suy ra | key_held thì LINH; trước nhận và sau trả là BOARD/NAM trong động tác trao một lần. Không lưu thêm cờ mâu thuẫn. |
| tape_location | CRATE; miền CRATE, LINH, PLAYER, FINAL_TABLE | C4-02→LINH; thử→PLAYER→LINH; phát→PLAYER→LINH; C6→FINAL_TABLE; A/B→LINH; C giữ trên bàn. tape_owned là đã thu nhận, không mất khi đặt lên bàn. |
| battery_location | GUARD; miền GUARD, LINH, PLAYER | Nhận→LINH; phát lần đầu→PLAYER và giữ tới cuối. Không cần tháo pin để mang chứng cứ. |
| records_location | GUARD; miền GUARD, FINAL_TABLE, NAM, LINH | Bản gốc luôn ở bảo vệ tới C6 tập hợp; bản chụp đi cùng điện thoại. Bà mang tới bàn cuối; A bà cầm rồi giao Linh, B bà thu lại nếu đã mang tới bàn. B sớm giấy vẫn GUARD. |
| supplement_location | NONE; miền NONE, DESK_HUNG, LINH, FINAL_TABLE | Tạo khi signed ở bàn Hùng; C5-06 lấy→LINH; C6→FINAL_TABLE; A/B→LINH; C giữ trên bàn. Không sinh giấy khi thiếu tư liệu. |
| family_photo_location | DUC; miền DUC, LAST_DESK | Tạm đặt C4-01 rồi trả Đức trong cùng cảnh. Không chiếm ảnh cá nhân làm vật bắt buộc A. |
| npc_stage | INTRO | Các miền và vị trí ở mục 2. C4-01 là ngoại lệ tạm thời có khôi phục. Chuyển Linh tự do không kéo theo NPC ở INVESTIGATE/CONFRONT/READY. |
| overlay_name | NONE; miền NONE, FAINT_LINH | C5-06 mờ rồi NONE. Không thay bản chụp. |
| final_prepared | false | C6-01-GATHER cuối→true. Hủy C giữ true, quay FINALMENU. Không dùng để thay full_ready. |
| outside_all | false | B-01 khi cả nhóm qua ngưỡng→true; A-02 đầu khung ngoài→true. C không đặt true vì Linh ở lại. |
| ending_requested | NONE; miền NONE, A, B, C | Chọn chờ→A; chọn rút→B; chỉ sau “Đặt sổ lên bàn cuối.” →C. “Quay lại.” giữ NONE. |
| ending | NONE; miền NONE, A, B, C | Chỉ đặt tại đoạn chữ kết sau toàn bộ diễn tiến tương ứng. Không đặt khi chỉ hover/chọn ở lại. |
| side_b_heard / hung_denied_side_b | false; sự kiện | Chỉ ở lượt đã đạt A và B. side_b_heard khi nghe trọn mặt B ở C4-05; hung_denied_side_b khi hết C5-05-DENY. Hai mốc cùng với A, B mở nút C ở C6-01. Bản lưu cũ không có hai mốc thì đọc là false. |
| replay_available | false khi mở ứng dụng | Mỗi ending hoàn tất đặt true. Cờ ngoài truyện trong RAM, không là save/checkpoint. |
| once | Tập mã cảnh/khối đã hoàn tất, ban đầu rỗng | Dùng các mã hiện có: C0-01…C1-01, C1-03, C1-04, C2-01, C2-02, C2-04, C3-01…C3-03, C3-04-MAIN/STAY, C4-01, C4-03, C4-05, C5-01-OPEN, C5-04, C5-06. Mỗi lần vào chỉ nhịp chưa hoàn tất hoặc lời nhắc, không phát cả cảnh cũ. |
| asked_register, asked_register_photo, asked_count | false | Chọn nhắc lại ngắn; confessed ưu tiên cao hơn các cờ hỏi. |
| ui_mode, return_context | EXP / vị trí gọi | Chỉ một trong EXP, DIALOG, DOCUMENT, CHOICE, NOTES, PAUSE, END. Pause lưu mode/nhịp hiện tại; trở lại không đọc lại hàng đã xong. |

**Các giá trị suy ra, không lưu thành cờ độc lập:**

- phenomenon = RESOLVED nếu resolved; nếu chưa register_read thì NORMAL; nếu register_location=CABINET và cabinet_locked thì SUSPENDED; còn lại ACTIVE. Các hàng dàn cảnh ghi “phenomenon=…” chỉ diễn tả kết quả công thức, không gán một biến thứ hai.
- loop_active = phenomenon=ACTIVE. Cửa 304 luôn thông trong EXP. Cổng/cầu thang có lối thật khi NORMAL/SUSPENDED/RESOLVED, riêng trước chụp sổ bị Linh chủ động hoãn bằng thoại. Ở B-02 lời gọi kết không thay công thức trong phiên đã đóng.
- can_retreat = key_held AND nam_met AND lock_verified AND hung_met AND ending=NONE. Như vậy đã thử khóa nhưng chưa gặp Hùng vẫn chưa có B sớm ngoài thứ tự chốt.
- evidence_complete = photo_seen AND register_read AND records_read AND tape_heard AND confessed. tape_heard kéo theo tape_owned và batteries_owned; không dùng tape_owned thay tape_heard.
- full_ready = evidence_complete AND signed AND warning_seen AND investigate AND key_held. Tất cả cờ này được giữ sau khóa; không “reset kiến thức” để chọn B.

### 6.3. Sự kiện và điều kiện kết thúc

| Sự kiện | Tiền điều kiện | Giao dịch trạng thái / kết quả |
|---|---|---|
| EV-OPEN-FIRST | Chưa register_read; sổ trên bàn | Hoàn tất đọc/chụp rồi mới trình hiện tượng theo thứ tự C1-04; mang sổ. |
| EV-LOCK-TEST | Có chìa; sổ Linh | Cất đúng ngăn và khóa; chỉ sau kiểm chứng cầu thang/cổng mới lock_verified. Không ending_requested. |
| EV-REOPEN | Menu xác nhận C3-04; sổ trong tủ khóa | Xác nhận mới mở; hủy không có ghi trạng thái. Cấp tự do điều tra, không cấp chứng cứ. |
| EV-TAKE-TAPE | investigate; chưa tape_owned | Đọc nhãn/kiểm kê, lấy băng, chụp kiểm kê. Không mở đối chất. |
| EV-PLAY | Có băng và pin; chưa tape_heard | Hoàn tất cảnh băng, bản thu và bản chép mới có. |
| EV-CONFESS | tape_heard; chưa confessed | Tập hợp Đức, nghe đoạn giao việc, thú nhận; không cấp ảnh/bản ghi. |
| EV-SIGN-WARN | evidence_complete; chưa signed | Đặt sổ trên bàn, đọc giấy ký, chụp, chạy C5-06 trước khi trả di chuyển. Việc kết hợp không bỏ cảnh báo. |
| EV-PREPARE | full_ready | Tập hợp NPC và giấy gốc, đặt sổ/băng/bản ký. Nếu thiếu chỉ lời nhắc, không di chuyển NPC. |
| EV-END-A | full_ready; final_prepared; ending_requested=A | Nga tự nói “Có”; resolved=true; nhóm ra cổng, giữ bằng chứng; ending=A cuối A-02. |
| EV-END-B | can_retreat; ending_requested=B | Tập hợp, kiểm tra/cất sổ thực tế; yêu cầu CABINET+khóa+outside_all; ending=B cuối B-02. |
| EV-END-C | Đã đạt A và B; side_b_heard; hung_denied_side_b; full_ready; final_prepared; đặt sổ lên bàn cuối | Nga tự đọc sổ, gọi tên thầy; trường bốc cháy; Linh dẫn Trang, Đức, bà Năm qua C-04 ra cổng (outside_all); ending=C chỉ ở cuối C-05. Không nói rõ thầy sống hay chết. |

**Vật phẩm và quyền sở hữu cuối:** điện thoại luôn theo Linh, ảnh và thu âm không mất khi chuyển phòng. Sổ/ảnh sổ là hai thứ khác nhau. Băng gốc/đoạn thu điện thoại cũng khác. Bản ghi và báo cáo có bản gốc và bản chụp; giữ đủ nguồn để đối chiếu, không coi chụp là xóa giấy. A mang bộ gốc/bản sao ra để đính chính; B giữ mọi chứng cứ đã tìm nhưng sổ ở tủ; C giấy/băng ở bàn cuối, không thêm kết luận về việc ai mang đi sau màn kết.

## 7. Tài nguyên, thứ tự dựng và kiểm chứng

### 7.1. Danh mục tài nguyên

Các mã dưới là yêu cầu tạo, không phải khẳng định có sẵn file hình/âm. Dựng bằng hình tạm trước. Các mã ALL-CHAR/PROP-EVIDENCE là nhóm tài nguyên được giải nghĩa ngay trong bảng; không phải tài sản mới.

| Mã tài nguyên | Loại | Mô tả | Cảnh dùng | Bắt buộc/A-B hoặc bổ sung C | Có thể tái sử dụng |
| --- | --- | --- | --- | --- | --- |
| MAP-304 | Bản đồ | 304 với lớp nắng bình thường/lạnh; bàn cuối/cửa sổ | C1–C6, A/B/C | A/B | Mọi kết |
| MAP-HALL | Bản đồ | Hành lang, cầu thang, cửa 304, tường/cửa bảo vệ | C0, C2, chuyển cảnh | A/B | Lặp cùng bố cục |
| MAP-GUARD | Bản đồ | Phòng bảo vệ và hai phía ngưỡng cổng trong một màn | C3, C4-04, A-02, B-02 | A/B | Kết thúc |
| MAP-HUNG | Bản đồ | Lớp hiện tại, sách đóng thùng, bàn tư liệu | C3-03, C5 | A/B | Đối chất/ký |
| CHAR-LINH | Nhân vật | Đi bốn hướng, đứng, cầm điện thoại/sổ | Tất cả | A/B | C dùng ngồi bàn cuối |
| CHAR-TRANG | Nhân vật | Đứng/đi, hướng nhìn | Tất cả nhóm | A/B | C chuyển góc nhìn |
| CHAR-DUC | Nhân vật | Đứng/đi, đưa ảnh | C2 trở đi | A/B | Kết thúc |
| CHAR-NAM | Nhân vật | Đứng/đi, đưa chìa, mở cổng | C3 trở đi | A/B | Kết thúc |
| CHAR-HUNG | Nhân vật | Đứng/đi, nhìn bàn, viết | C3/C5/C6 | A/B | Kết thúc |
| CHAR-NGA | Bóng | Ngồi trên tường, chỉ thùng, đứng sau kính/Hùng, đi ra | C1-04, C4, C5-04, C6, A | A/B | Tái dùng bóng, không quái vật đuổi |
| ALL-CHAR | Nhóm tham chiếu | Sáu tài nguyên nhân vật trên | C6 | A/B | Không cần file riêng |
| FX-MEMORY | Hình ký ức | Vài bóng học sinh trong suốt đi ra; không chân dung/tên riêng | A-01 | A/B | Một sprite với biến thể độ mờ |
| PROP-DESKS | Đồ nền | Bàn, ghế, bàn phụ, cửa sổ | 304/hành lang | A/B | Ghế dịch theo sự kiện |
| PROP-BOOKS | Đồ nền | Sách và thùng đóng ở lớp Hùng | C3/C5 | A/B | Không tương tác giả |
| PROP-REGISTER | Đồ + giấy | Sổ với trang 11/09, hai lớp mực, overlay tên Linh | C1/C3/C5/C6/B/C | A/B | C thêm overlay rõ |
| PROP-CABINET | Đồ | Ngăn dưới mở/đóng/khóa, ngăn trên | C3/B | A/B | Mọi lần rút lui |
| PROP-PHOTO | Ảnh | 33 học sinh đếm được; chú thích bong; không thêm tên phụ | C1/C4/A | A/B | Ảnh kết A thêm chú thích ngoài ảnh |
| PROP-FAMILY | Ảnh | Nga và Đức lúc nhỏ | C4-01 | A/B tùy chọn | Không bắt buộc A |
| PROP-PLAYER | Đồ | Cassette, khay pin trống, đèn nguồn, nắp mở | C1/C4 | A/B | Các trạng thái chung |
| PROP-TAPE | Đồ | Băng cassette đúng nhãn, không bản ma thuật | C4/C5/C6 | A/B | Dùng cùng sprite khi mang/đặt |
| PROP-BATTERY | Đồ | Bộ 4 AA 1,5 V; nhãn cực | C4-03/04/05 | A/B | Icon ghi chú |
| PROP-CRATE | Đồ | Thùng buộc dây/mở, nhãn thiết bị | C1/C4 | A/B | Không xóa giấy kiểm kê |
| PROP-INVENTORY | Tài liệu | Phiếu nguồn gốc băng | C4-02 | A/B | Xem lại |
| PROP-PAPERS | Tài liệu | Bản ghi, báo cáo, giấy bổ sung có chữ ký | C3-05/C5/C6 | A/B | UI tài liệu chung |
| PROP-EVIDENCE | Nhóm | Sổ, băng, giấy bổ sung, bản ghi, báo cáo, điện thoại ảnh | C6 | A/B | Các PROP trên; không thêm chứng cứ |
| PROP-KEY | Đồ | Một chìa có thẻ ngăn dưới | C3/B/A | A/B | Không tiêu hao |
| PROP-KEYBOARD | Đồ | Bảng treo chìa, móc rung nhẹ | C3/B-02 | A/B | Cùng bản đồ bảo vệ |
| PROP-BOARD | Đồ + giấy | Bảng tin và nội san, thông báo sửa chữa | C0/C2 | A/B | Cùng vị trí |
| PROP-FIRE | Đồ/hiệu ứng | Tủ bình cứu hỏa (đầy/trống), bình cứu hỏa, lửa nhỏ và đám lửa lớn có animation | C2-01/C2-02 | A/B | Ảo giác trên MAP-HALL; tạm thời PROPOSED |
| AUD-SCHOOL | Âm nền | Chim và nói xa không rõ lời | C0/C1 trước sổ | A/B | Trở lại sau khóa |
| AUD-WIND | Âm nền | Gió nhỏ của không gian bất thường | Sau C1-04 | A/B | Một vòng nền |
| AUD-MESSAGE | Hiệu ứng | Báo tin ngắn | C0-02 | A/B | C dùng âm cùng loại |
| AUD-DOOR | Hiệu ứng | Bản lề cửa nhỏ | C0/chuyển phòng | A/B | Dùng nhiều lần |
| AUD-STEP | Hiệu ứng | Bước chân theo di chuyển | Khám phá/chuyển | A/B | Không bước chân thứ ba trước sổ |
| AUD-PAGE | Hiệu ứng | Giấy lật và dừng lật | Tài liệu/C6/A | A/B | Không lặp trên mỗi chữ |
| AUD-CAMERA | Hiệu ứng | Chụp ảnh nhỏ | Nhận chứng cứ | A/B | Icon thay âm |
| AUD-BELL | Hiệu ứng | Chuông bất thường vừa mức | C1-04 | A/B | Một lần |
| AUD-BELL-NORMAL | Hiệu ứng | Chuông trường thường | A-02 | A/B | Âm nối khung ảnh |
| AUD-CHAIR | Hiệu ứng | Ghế cọ sàn | C1-04/C4-05 | A/B | Đồng bộ ghế |
| AUD-CALL | Giọng | Nguyễn Thu Nga | C1/C5-06/C6/B | A/B | Cùng clip, ngữ cảnh khác |
| AUD-KNOCK | Hiệu ứng | Một gõ tủ | C3-04 | A/B | — |
| AUD-FIRE | Hiệu ứng | Lửa cháy lách tách (lặp), tiếng xịt bình | C2-01/C2-02 | A/B | Chỉ khi lửa ảo giác còn cháy |
| AUD-LOCK | Hiệu ứng | Mở/khép khóa, chìa móc | C3/B/A | A/B | Dùng lại |
| AUD-TAPE | Giọng + máy | Ba câu giao việc, hai câu Nga cầu cứu, rè và dừng | C4-05/C5-04 | A/B | Đối chất cắt đoạn đầu; đủ phụ đề |
| AUD-ALARM | Hiệu ứng | Còi báo động trong băng | C4-05 | A/B | Đám cháy C2 là ảo giác: không còi, bảng báo cháy vẫn xanh |
| AUD-RUN | Hiệu ứng | Người chạy ngoài hành lang trên băng | C4-05 | A/B | Không thêm người có tên |
| AUD-WRITE | Hiệu ứng | Bút viết giấy | C5-05 | A/B | Chữ ký nhìn thấy |
| UI-DIALOG | Giao diện | Hộp thoại, tên người nói, nút tiếp | Tất cả | A/B | Chung |
| UI-DOC | Giao diện | Giấy, ảnh, tin nhắn nhiều trang | Tất cả tài liệu | A/B | Chung |
| UI-CHOICE | Giao diện | Chọn câu hỏi, quyết định, xác nhận | C2/C3/C5/C6 | A/B | Chung |
| UI-HINT | Giao diện | Viền E, mục tiêu, hướng dẫn phím | Khám phá | A/B | Chung |
| UI-SUB | Giao diện | Phụ đề âm và vị trí | Hiện tượng/băng | A/B | Luôn bật |
| UI-RECORD | Giao diện | Icon điện thoại đang ghi | C4-05 | A/B | Không minigame |
| UI-NAMEFX | Giao diện | Linh hiện mờ trên sổ | C5-06 | A/B + C | Một overlay |
| UI-TITLE | Giao diện | Tên game và menu chính | C0/UI-MAIN | A/B | Chung |
| UI-NOTES | Giao diện | Ghi chú/bản chép, tài liệu đã đọc | Khám phá | A/B | Chung |
| UI-PAUSE | Giao diện | Tạm dừng/hướng dẫn/âm/thông báo mất phiên | Mọi cảnh | A/B | Chung |
| UI-END | Giao diện | Tên kết, câu kết, ba nút | A/B/C | A/B + C | Chung |
| C-VOICE | Giọng | Lời Nga, thầy Hùng và mặt B có chỉ dẫn giọng | C4-05, C5-05, C-01–C-05 | C | Chưa có file; hiện phụ đề |
| C-OUTSIDE | Hình | Mặt tiền trường nhìn từ ngoài cổng, cửa sổ 304 cháy, bóng Nga | C-05 | C | Tạm dùng ảnh menu tới khi có ảnh duyệt |

### 7.2. Thứ tự dựng và tiêu chí hoàn thành

| Bước | Phạm vi | Tiêu chí xong để đi bước kế |
|---|---|---|
| 1 | Bốn khu vực bằng hình tạm, Linh, E, Enter, N, Esc; UI-MAIN/PAUSE/READ | Đi qua cửa đúng; một nhấn chỉ làm một việc; tài liệu không tự tắt; menu không lưu phiên. |
| 2 | C0-01…C2-04, thoại, âm/phụ đề, sự kiện một lần | Trước sổ bình thường; sau sổ đúng thứ tự âm/bóng, ngất rồi tỉnh giữa lửa; cầu thang bị chặn tới khi dập lửa; Đức chỉ xuất hiện ở phòng bảo vệ. |
| 3 | Biến kiến thức/vật lý, ghi chú, mục tiêu và bộ chọn tương tác | Nhặt/đọc/nghe tách bạch; chuyển phòng không mất đồ; không gọi NPC vắng. |
| 4 | C3-01…04 và B-01/B-02 | Kiểm chứng lối ra trước B; hủy mở lại không thay sổ; B sớm không diễn cất lại; kiểm tra invariant sổ/tủ. |
| 5 | C3-05, C4-01…05, C5-01…06, C6-01, A-01/A-02 | Đường thường và đảo thứ tự đều tới A; thiếu chứng cứ không có giấy; chữ ký→cảnh báo liên tục; sau thú nhận không chối. |
| 6 | Toàn bộ câu nhắc, bản chép, menu tài liệu, ba biến thể B; rà tắt âm | Đọc lại không ép tiếng cầu cứu; không có chuỗi chưa viết; mọi tín hiệu hiểu bằng hình/chữ. |
| 7 | Mỹ thuật/âm và đo thời lượng | Thử đường A 15–20 phút theo mục tiêu; đo riêng đọc/di chuyển; nếu dài giảm quãng đi/hiệu ứng, không bỏ cảnh bắt buộc. |
| 8 | C-01–C-05 | Nút C chỉ khi đủ A, B, mặt B, thầy chối; “Quay lại.” không đổi chỗ sổ; hết oxi ở C-04 chơi lại từ đầu C-04; ending C chỉ ở cuối C-05. |

### 7.3. Lần theo các lượt chơi — kiểm chứng logic tài liệu

Đây là kiểm chứng trên các điều kiện được mô tả, **không phải đã chạy hoặc chơi thử game**. Với mỗi đường, các tương tác không ghi là bị bỏ qua. “Đạt” trong bảng nghĩa là quy tắc tài liệu có đường hợp lệ và kết quả thống nhất; vẫn cần người dựng chạy kiểm thử trên bản game.

| # | Đường đi cụ thể | Kết quả mong đợi và kiểm tra |
|---|---|---|
| 1 | Menu→C0→C1-01→ảnh→máy→sổ→C2-01 lấy bình→C2-02 dập lửa→phòng bảo vệ C2-04→C3-01/02/03→ở lại+xác nhận→C3-05→C4-01→băng→máy→pin→nghe→C5-04→C5-05→C5-06→C6 chờ→A | Đạt: đủ chứng cứ, chữ ký, cảnh báo; Nga tự đáp, việc đính chính còn tiếp. |
| 2 | C1-01→sổ trước ảnh→mạch chính→C4-02/03/04/05→đối chất→C5-05 thiếu ảnh→304 ảnh một mình→quay ký→A | Đạt: không cấp ảnh từ sổ/băng; không có thoại Trang ở 304. |
| 3 | Sau mở lại→thùng C4-02 trước C4-01→máy/pin/nghe | Đạt: băng mở bằng investigate, không cần bóng. C4-01 muộn dùng HEARD. |
| 4 | Sau mở lại→Hùng hỏi dòng sửa→đọc bản ghi→Hùng hỏi đủ→nghe băng→Hùng đối chất | Đạt: câu né chưa mở signed; băng mở đối chất; không bắt hỏi lại câu cũ. |
| 5 | Sau mở lại→nhặt băng→Hùng | Đạt: tape_owned=true, tape_heard=false; nút cho nghe băng ẩn; không có lời dẫn nội dung băng. |
| 6a | Không ảnh→nghe→đối chất→C5-05 | Đạt: MISSINGPHOTO, không signed; C6 không A. Ảnh ở tường mở được. |
| 6b | Có ảnh, bỏ C3-05→nghe→đối chất→C5-05 | Đạt: MISSINGRECORDS; Hùng thú nhận không tự cấp giấy; đọc ở bảo vệ rồi quay ký. |
| 7 | Bỏ nội san và ảnh gia đình; xem ảnh lớp trực tiếp, đủ chứng cứ→ký | Đạt: C5-06 luôn chạy; warning_seen=true; A mở bình thường. |
| 8 | Thử khóa→gặp Hùng→rời ở C3-04 | Đạt: B EARLY, không nói Hùng sửa sổ; sổ đã khóa, ALREADY; ra cổng rồi trả chìa. |
| 9 | Nghe băng→chưa ký→E tủ chọn rời | Đạt: B HEARD; giữ bản thu/băng; không phát thoại bản xác nhận. |
| 10a | Có signed/warning→tủ rời | Đạt: B FULL, sổ từ LINH vào tủ; không mất ký/ảnh. |
| 10b | Có signed/warning→C6 tập hợp→chọn khóa | Đạt: B FULL, lấy sổ từ FINAL_TABLE vào tủ, không tạo hai sổ. |
| 11 | C3-02 khóa→C3-03→C3-04 rời ngay | Đạt: bà chỉ kiểm tra ổ; không đưa sổ từ tay khi sổ trong tủ. |
| 12 | Sau hiện tượng→ghi chú “Sổ đang mang theo”→đóng bìa | Đạt: hiện tượng vẫn ACTIVE, phản hồi đúng đã/chưa biết cách; không B. |
| 13 | C3-04 ở lại→“Chưa mở. Xem lại quyết định.” | Đạt: sổ CABINET, khóa true, key_held true, investigate false, hiện tượng SUSPENDED. |
| 14 | Đủ điều kiện C→đủ C6→Đưa sổ cho Nga→Quay lại | Đạt: FINALMENU, final_prepared giữ, sổ ở FINAL_TABLE, không mất đồ, không gọi tên lại. |
| 15 | Chưa đạt A và B, đi đủ A/B | Đạt: không có mặt B, C5-05/C5-06 như cũ, không tạo nút C. |
| 16 | Đọc ảnh/thùng nhiều lần; chuyển phòng; hỏi sổ/đủ sau confessed | Đạt: nhắc ngắn; không đồ trùng; CONFIRMED ưu tiên, không lời chối cũ. |
| 17 | INVESTIGATE→ảnh/máy ở 304, Trang tại lớp; sau đối chất→thùng/ảnh tại 304 khi Đức ở lớp | Đạt: Linh tự nói; C4-01 có chuyển Đức riêng nếu chọn ảnh. Không thoại xuyên bản đồ. |
| 18 | Âm lượng tổng 0 từ menu→đường #1 | Đạt logic: chuông/ghế/gõ/còi/tiếng chạy/lời băng đều có chữ và hình; không thông tin chỉ nghe. |
| 19 | C1-01 chưa đọc sổ→ra hành lang→cầu thang→trở về | Đạt: nhắc chụp trang, không lặp/Đức/cửa ma; không B. |
| 20 | Hoàn tất ending→Chơi lại→Bỏ qua mở màn | Đạt: C1-01, nhiệm vụ còn; tin nhắn đọc lại; cờ ảnh/sổ/hiện tượng đều false. |
| 21 | Hùng thú nhận trước bản ghi→đọc bản ghi sau đó | Đạt: C3-05 dùng biến thể đã nghe; ghi chú tách lời nhận với giấy, ưu tiên OBJ ký/ảnh còn thiếu. |
| 22 | C4-01 sau đối chất khi còn thiếu ảnh | Đạt: Đức từ lớp sang 304 rồi về lớp; COUNT cấp ảnh; Linh ở 304; không làm Đức xuất hiện hai nơi. |
| 23 | Giữ E khi mở giấy; giữ Enter khi đóng lựa chọn | Đạt thiết kế: chờ nhả phím, không bỏ nhịp/đáp thay hoặc mở lại đồ. Cần kiểm chứng ở engine. |
| 24 | Esc giữa băng→Tiếp tục; Esc giữa lựa chọn→Hướng dẫn→Quay lại→Tiếp tục | Đạt thiết kế: khôi phục đúng nhịp, không chạy băng nền vượt chữ; không cấp tape_heard sớm. |

### 7.4. Checklist nghiệm thu bản dựng

- [ ] Bốn khu vực và mọi đường tới đồ đều nhìn rõ, không cần âm để tìm vật.
- [ ] Mỗi tài liệu và lượt thoại khớp đúng mã; không có lời mặc định chưa thay.
- [ ] Lần đầu và tương tác lại dùng đúng bộ chọn; các cờ chỉ cập nhật tại nhịp chốt.
- [ ] Sổ có đúng một vị trí ở mọi khung; khóa ngăn trống hoặc đóng bìa không tắt hiện tượng.
- [ ] Băng gốc còn được giữ sau phát; bản chép không tự chạy âm; chưa nghe không đối chất.
- [ ] Hùng không gây cháy cố ý; nguồn điện ở hành lang; không dựng Nga quay lại lấy đồ.
- [ ] Không kết luận cả 33 đi học chỉ từ ảnh; Hùng xác nhận riêng khi ký.
- [ ] Bà Năm chỉ xác nhận người bà đếm; không biết hết lớp hoặc cả chiều.
- [ ] Cảnh báo luôn sau giấy ký, trước lựa chọn cuối; không cho đáp thay ở cảnh minh họa.
- [ ] A/B đúng tiến độ, C ẩn hoàn toàn khi tắt; Đức không bị viết thành tha thứ ngay.
- [ ] Không save/checkpoint/tải lượt cũ; “Tiếp tục” chỉ trở lại phiên tạm dừng.
- [ ] Đo thời lượng thực tế và thử đủ 24 đường ở bảng trên trước khi gọi bản game hoàn tất.

## 8. Phụ lục C — Điểm danh ngược

Kết thúc C mở ở lượt chơi đã đạt A và B, khi đã nghe mặt B (C4-05-SIDEB) và thầy Hùng đã chối mặt B (C5-05-DENY). Lựa chọn cũ “Trả lời ‘Có’ thay Nga” đã bỏ. Nga tự đọc sổ, gọi tên thầy Hùng, làm cả trường bốc cháy như mười năm trước và giữ thầy ở bàn cuối; người chơi điều khiển Linh dẫn Trang, Đức và bà Năm ra khỏi trường. Truyện không nói rõ thầy sống hay chết. Lời Nga, thầy Hùng và mặt B có chỉ dẫn giọng ở cột âm thanh; chưa có file thì chỉ hiện phụ đề.

### C-01 — Nga tự đọc sổ

**Điều kiện vào:** C6-01-GIVE-CHOICE01. ending_requested=C; sổ ở LAST_DESK (bàn cuối).

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Esc tạm dừng và trở lại đúng nhịp.

**Khối C-01-MAIN**

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C-01-MAIN-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh đặt sổ lên bàn cuối. Bóng Nga đứng dậy cạnh bàn, cầm sổ. | `C-01-MAIN-SFX01`: [Linh đặt sổ lên bàn cuối. Giọng điểm danh tắt. Bóng Nga đứng dậy, cầm sổ lên.] | Enter giữ phụ đề | register_location=LAST_DESK; ending_requested=C | C-01-MAIN-D02 |
| C-01-MAIN-D02 | Thoại | Linh: Sổ của chị đây ạ. Lần này không ai đáp thay chị nữa, chị hãy đọc đi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C-01-MAIN-D03 |
| C-01-MAIN-D03 | Thoại | Nga: Lớp 12A3, buổi điểm danh ngày 11 tháng 9. Sĩ số lớp là ba mươi ba. | Giữ khung; người nói hướng về người nghe. | Lồng tiếng (chưa có file, hiện phụ đề): giọng bình thản đến lạnh người, đều đều như lớp trưởng đọc sổ, hơi vang như trong phòng trống. | Enter | Không đổi. | C-01-MAIN-D04 |
| C-01-MAIN-D04 | Thoại | Nga: Nguyễn Thu Nga. Có mặt. Suốt mười năm nay em vẫn ngồi ở đây, chưa đi đâu cả, thầy ạ. | Giữ khung; người nói hướng về người nghe. | Lồng tiếng (chưa có file, hiện phụ đề): vẫn đều giọng; riêng chữ "Có mặt" nói chậm, rõ từng tiếng; câu sau run nhẹ lần đầu. | Enter | Không đổi. | C-01-MAIN-D05 |
| C-01-MAIN-D05 | Thoại | Nga: Giáo viên phụ trách lớp. Thầy Hùng. | Giữ khung; người nói hướng về người nghe. | Lồng tiếng (chưa có file, hiện phụ đề): ngừng một nhịp trước tên thầy; đọc tên chậm, lạnh, như gọi một học sinh vắng mặt. | Enter | Không đổi. | C-01-MAIN-E06 |
| C-01-MAIN-E06 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Thầy Hùng nhìn quanh; cả nhóm đứng yên. | `C-01-MAIN-SFX06`: [Thầy Hùng nhìn quanh. Không ai lên tiếng.] | Enter giữ phụ đề | Không đổi. | C-01-MAIN-D07 |
| C-01-MAIN-D07 | Thoại | Thầy Hùng: …Có. | Giữ khung; người nói hướng về người nghe. | Lồng tiếng (chưa có file, hiện phụ đề): khàn, gần như không thành tiếng, như bị ép phải đáp. | Enter | Không đổi. | C-01-MAIN-D08 |
| C-01-MAIN-D08 | Thoại | Nga: Hôm ấy lúc đứng ngoài sân, thầy đếm được bao nhiêu người? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C-01-MAIN-D09 |
| C-01-MAIN-D09 | Thoại | Thầy Hùng: Ba mươi hai. | Giữ khung; người nói hướng về người nghe. | Lồng tiếng (chưa có file, hiện phụ đề): nhỏ, rời rạc, không dám nhìn lên. | Enter | Không đổi. | C-01-MAIN-D10 |
| C-01-MAIN-D10 | Thoại | Nga: Thế mà lúc báo với nhà trường, thầy nói là bao nhiêu? | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C-01-MAIN-D11 |
| C-01-MAIN-D11 | Thoại | Thầy Hùng: …Thầy báo đủ. | Giữ khung; người nói hướng về người nghe. | Lồng tiếng (chưa có file, hiện phụ đề): thều thào, vỡ giọng ở giữa chữ, xấu hổ tột cùng. | Enter | Không đổi. | C-02-MAIN |

### C-02 — Lý do của Nga

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Esc tạm dừng và trở lại đúng nhịp.

**Khối C-02-MAIN**

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C-02-MAIN-D01 | Thoại | Nga: Hôm ấy thầy bảo em ở lại cất tư liệu, nên em ở lại. | Giữ khung; người nói hướng về người nghe. | Lồng tiếng (chưa có file, hiện phụ đề): kể lại chậm rãi, giọng trầm, còn kiềm chế. | Enter | Không đổi. | C-02-MAIN-D02 |
| C-02-MAIN-D02 | Thoại | Nga: Lúc lửa bùng lên, thầy chạy lên tới nơi và nghe thấy em gọi. Thầy bảo em cứ ngồi yên để thầy xuống gọi người lên cứu, nên em tin thầy và ngồi yên ở đó. | Giữ khung; người nói hướng về người nghe. | Lồng tiếng (chưa có file, hiện phụ đề): giọng bắt đầu run; "Em tin thầy" nghẹn lại, đầy tổn thương. | Enter | Không đổi. | C-02-MAIN-D03 |
| C-02-MAIN-D03 | Thoại | Nga: Nhưng thầy đã không gọi ai cả! Thầy báo với trường là lớp đủ, rồi còn ghi vào hồ sơ là em đã về, để suốt mười năm mẹ em phải khóc vì tin rằng con mình dại dột tự chạy vào chỗ cháy. | Giữ khung; người nói hướng về người nghe. | Lồng tiếng (chưa có file, hiện phụ đề): giận dữ dội dâng lên, to dần từng câu; câu về mẹ vỡ ra thành tiếng nấc, bi thương nhất cả cảnh. | Enter | Không đổi. | C-02-MAIN-D04 |
| C-02-MAIN-D04 | Thoại | Nga: Thầy thấy cái ổ cắm kéo dài của thầy bốc cháy ngay cửa lớp, nên thầy sợ người ta lên tới đây sẽ hỏi vì sao em còn ở lại. Vì thế thầy đã bỏ em lại, chỉ để giữ cho cái tên của thầy được sạch sẽ! | Giữ khung; người nói hướng về người nghe. | Lồng tiếng (chưa có file, hiện phụ đề): gằn từng chữ rồi gào lên, phẫn uất như muốn xé toạc lời nói dối; câu cuối hét đến vỡ giọng. | Enter | Không đổi. | C-02-MAIN-D05 |
| C-02-MAIN-D05 | Thoại | Nga: Đến hôm nay thầy đã nhận hết rồi, vậy mà vẫn không chịu ghi vào giấy. Mười năm rồi mà thầy vẫn chỉ lo giữ cho thân mình thôi sao? | Giữ khung; đèn và lửa chớp theo từng câu. | Lồng tiếng (chưa có file, hiện phụ đề): phẫn nộ lên tới đỉnh, giọng run bần bật vì giận, vừa gào vừa nghẹn. | Enter | Không đổi. | C-02-MAIN-D06 |
| C-02-MAIN-D06 | Thoại | Thầy Hùng: Nga, thầy… thầy đã định gọi người. Thầy chỉ sợ… | Giữ khung; người nói hướng về người nghe. | Lồng tiếng (chưa có file, hiện phụ đề): lắp bắp, van nài, bị cắt ngang giữa câu. | Enter | Không đổi. | C-02-MAIN-D07 |
| C-02-MAIN-D07 | Thoại | Nga: Thầy im đi! Năm đó thầy đã trả lời thay em, nên bây giờ chỗ ngồi này phải là của thầy! | Giữ khung; người nói hướng về người nghe. | Lồng tiếng (chưa có file, hiện phụ đề): dứt khoát, vang dội khắp phòng, như một lời phán quyết. | Enter | Không đổi. | C-03-MAIN |

### C-03 — Ngọn lửa của mười năm trước

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Esc tạm dừng và trở lại đúng nhịp. Lửa và khói dùng lại hiệu ứng C2, lần này cháy ở 304, hành lang tầng ba và sảnh. Hết E15 thì trả điều khiển cho Linh ở 304.

**Khối C-03-MAIN**

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C-03-MAIN-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Đèn tắt; lửa và khói của C2 hiện trong 304, hành lang và sảnh. | `C-03-MAIN-SFX01`: [Nga khép sổ. Đèn tắt phụt. Ngoài hành lang, tia lửa bắn ra từ đúng chỗ cái ổ cắm kéo dài năm ấy. Lửa liếm vào khung cửa rồi lan lên trần. Qua cửa sổ, các tầng dưới cũng đỏ rực.] Dùng lại tiếng lửa của C2. | Enter giữ phụ đề | Không đổi. | C-03-MAIN-D02 |
| C-03-MAIN-D02 | Thoại | Nga: Thầy có muốn biết hôm ấy em đã phải trải qua những gì không? | Giữ khung; người nói hướng về người nghe. | Lồng tiếng (chưa có file, hiện phụ đề): thì thầm sát tai thầy, giọng ngọt nhưng rợn người. | Enter | Không đổi. | C-03-MAIN-D03 |
| C-03-MAIN-D03 | Thoại | Nga: Thầy bây giờ hãy nhìn cho kỹ đi! | Giữ khung; người nói hướng về người nghe. | Lồng tiếng (chưa có file, hiện phụ đề): hét lên, giọng méo đi và chồng nhiều lớp như tiếng vọng, đúng lúc lửa bùng lên. | Enter | Không đổi. | C-03-MAIN-D04 |
| C-03-MAIN-D04 | Thoại | Bà Năm: Cháy, cháy rồi… y hệt năm ấy. Cả phòng học cháy rồi! | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C-03-MAIN-D05 |
| C-03-MAIN-D05 | Thoại | Trang: Linh ơi, lần này không phải ảo giác đâu, lửa nóng thật đấy! | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C-03-MAIN-D06 |
| C-03-MAIN-D06 | Thoại | Linh: Thầy ơi, thầy đứng dậy đi, thầy phải ra cùng bọn em chứ! | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C-03-MAIN-E07 |
| C-03-MAIN-E07 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh kéo thầy Hùng về phía cửa; thầy đứng yên. Ghế bàn cuối tự kéo ra. | `C-03-MAIN-SFX07`: [Linh nắm tay thầy Hùng kéo về phía cửa. Thầy không nhúc nhích được, như bị ghim xuống sàn. Ghế ở bàn cuối tự kéo ra.] | Enter giữ phụ đề | Không đổi. | C-03-MAIN-D08 |
| C-03-MAIN-D08 | Thoại | Thầy Hùng: Nga… thầy xin em… | Giữ khung; người nói hướng về người nghe. | Lồng tiếng (chưa có file, hiện phụ đề): khóc, van xin, giọng nghẹt vì khói. | Enter | Không đổi. | C-03-MAIN-D09 |
| C-03-MAIN-D09 | Thoại | Nga: Ngày ấy thầy bảo em ở yên, thì bây giờ đến lượt thầy ở yên đấy. | Giữ khung; người nói hướng về người nghe. | Lồng tiếng (chưa có file, hiện phụ đề): êm, chậm, không chút thương xót; lặp lại đúng nhịp câu thầy nói trên băng. | Enter | Không đổi. | C-03-MAIN-E10 |
| C-03-MAIN-E10 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Thầy Hùng bị kéo về ngồi ở bàn cuối. | `C-03-MAIN-SFX10`: [Thầy Hùng bị kéo ngồi xuống bàn cuối, đúng chỗ của Nga năm đó.] | Enter giữ phụ đề | Không đổi. | C-03-MAIN-D11 |
| C-03-MAIN-D11 | Thoại | Linh: Thầy ơi! | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C-03-MAIN-D12 |
| C-03-MAIN-D12 | Thoại | Đức: Linh, buông ra đi! Chị tớ giữ thầy lại rồi, cậu có kéo thế nào cũng không được đâu! | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C-03-MAIN-D13 |
| C-03-MAIN-D13 | Thoại | Bà Năm: Đi thôi con! Thầy bị giữ lại rồi. Mình còn đứng đây thì ở lại hết cả lũ mất! | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C-03-MAIN-D14 |
| C-03-MAIN-D14 | Thoại | Trang: Linh, nhìn tớ này! Bọn mình phải ra khỏi đây ngay, không thì chẳng ai thoát được đâu. Đi thôi!! | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C-03-MAIN-E15 |
| C-03-MAIN-E15 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Linh buông tay thầy Hùng; Trang, Đức và bà Năm đứng sau Linh. | `C-03-MAIN-SFX15`: [Linh buông tay.] | Enter | npc_stage=ESCAPE; trả điều khiển; OBJ-18 | EXP: C-04 |

### C-04 — Thoát khỏi trường (người chơi điều khiển)

**Khu vực:** 304 → hành lang tầng ba → cầu thang → sảnh → cổng, dùng bản đồ hiện có.

**Nhân vật:** Trang, Đức và bà Năm bám vệt chân Linh suốt C-04 (`world/FollowerTrail`, chỉ phục vụ phần vẽ). Thầy Hùng ngồi ở bàn cuối 304, bóng Nga đứng trong 304.

**Quyền điều khiển:** Linh tự đi; chỉ cửa, tủ bình cứu hỏa, cầu thang và cổng phản hồi. Thanh oxi của C2 dùng lại: 60 giây, giảm chậm khi đang thoại. Hết oxi hiện “Ngạt khói” và chơi lại từ đầu C-04 ở 304: cầu thang cháy lại, bình về tủ, cổng khóa. Lưu giữa C-04 rồi tải lại thì giữ các mốc đã đạt.

**Giọng nền:** `C-04-VOICE` hiện lặp lại như phụ đề ở nền trong suốt C-04; chưa có file giọng.

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C-04-VOICE | Thoại | Giọng điểm danh: Giáo viên phụ trách lớp 12A3. | Phụ đề nền, không khóa di chuyển. | Lồng tiếng (chưa có file, hiện phụ đề): giọng Nga, lặp đi lặp lại ở nền. | Tự lặp | Không đổi. | Lặp tới cổng |

**Khối C-04-HALL** — Lần đầu ra hành lang trong mỗi lượt thử

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C-04-HALL-D01 | Thoại | Trang: Mọi người cúi thấp xuống, vì khói đã tràn xuống tới đầu rồi! | Lần đầu ra hành lang tầng ba trong lượt thoát. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | EXP |

**Khối C-04-STAIRS** — Tới cầu thang khi chưa có bình

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C-04-STAIRS-D01 | Thoại | Linh: Lửa chặn mất cầu thang rồi, để tớ chạy lấy bình cứu hỏa ở đầu hành lang! | Linh dừng trước lửa ở cầu thang khi chưa có bình. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | OBJ-03 | EXP |

**Dập lửa cầu thang:** E tủ bình cứu hỏa ở đầu hành lang để lấy bình (escape_extinguisher_taken), rồi E cầu thang mở lại minigame dập lửa của C2-02 với hai đám lửa thay vì ba, oxi giảm nhanh gấp rưỡi. Dập xong ghi escape_stairs_clear và cầu thang thông xuống sảnh.

**Khối C-04-LOBBY** — Lần đầu xuống sảnh trong mỗi lượt thử

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C-04-LOBBY-D01 | Thoại | Đức: Phòng bảo vệ cũng cháy rồi, nên mình chạy thẳng ra cổng thôi! | Lần đầu xuống sảnh trong lượt thoát. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | EXP |

**Khối C-04-GATE** — E cổng

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C-04-GATE-D01 | Thoại | Bà Năm: Đúng chìa rồi mà cổng kẹt cứng, Linh thử xoay giúp bà xem! | Bà Năm tháo chùm chìa ở thắt lưng, tay run. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | KEY-RING |

**Minigame KEY-RING — Ổ khoá cổng trường.** Linh dùng A/D chỉnh chìa trên và W/S chỉnh chìa dưới. Đưa cả hai cán đến vạch cùng màu rồi thả phím. Mỗi nấc phát một tiếng cạch và bật một đèn. Đủ ba đèn thì cổng mở. Oxi vẫn giảm trong lúc thử.

### C-05 — Ngoài cổng

**Quyền điều khiển:** Khóa di chuyển trong bảng nhịp; Enter chuyển từng lượt. Esc tạm dừng và trở lại đúng nhịp.

**Khối C-05-MAIN**

| Mã nhịp | Loại sự kiện | Nội dung/thoại nguyên văn | Hình ảnh/hành động | Âm thanh/phụ đề | Cách tiếp tục | Thay đổi trạng thái | Nhịp tiếp theo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C-05-MAIN-E01 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Mặt tiền trường nhìn từ ngoài cổng; cửa sổ 304 đỏ lửa. | `C-05-MAIN-SFX01`: [Cổng bật mở. Cả nhóm lao ra ngoài. Nhìn lên tầng ba, cửa sổ 304 đỏ lửa. Tiếng còi báo động y hệt đoạn trên băng.] | Enter giữ phụ đề | outside_all=true | C-05-MAIN-D02 |
| C-05-MAIN-D02 | Thoại | Bà Năm: Bà đếm rồi. Bốn người. Thiếu thầy Hùng. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C-05-MAIN-D03 |
| C-05-MAIN-D03 | Thoại | Bà Năm: Năm ấy bà cũng đếm thiếu một đứa, rồi tin lời người ta bảo là đủ. Lần này bà đã báo đúng. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C-05-MAIN-D04 |
| C-05-MAIN-D04 | Thoại | Đức: Tớ chỉ mong thầy tự đến nói với mẹ tớ một lần thôi. Vậy mà giờ thì… chẳng còn ai để nói nữa rồi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C-05-MAIN-D05 |
| C-05-MAIN-D05 | Thoại | Trang: Sổ gốc, bản xác nhận và cả cuộn băng đều để lại trên đấy, nên chắc giờ đã cháy hết rồi. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C-05-MAIN-D06 |
| C-05-MAIN-D06 | Thoại | Linh: Nhưng ảnh chụp và bản ghi âm cả hai mặt băng vẫn còn trong điện thoại tớ. Phần thầy không chịu ký, giờ chỉ còn giọng thầy trên băng kể lại thay thầy. | Giữ khung; người nói hướng về người nghe. | Nền giảm theo MIX-01; chữ luôn hiển thị. | Enter | Không đổi. | C-05-MAIN-E07 |
| C-05-MAIN-E07 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Bóng Nga hiện ở cửa sổ 304 giữa ánh lửa rồi khuất. | `C-05-MAIN-SFX07`: [Bóng Nga đứng ở cửa sổ tầng ba giữa ánh lửa, nhìn xuống một nhịp rồi quay đi.] | Enter giữ phụ đề | Không đổi. | C-05-MAIN-E08 |
| C-05-MAIN-E08 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Cắt vào 304 đang cháy; thầy Hùng ngồi ở bàn cuối, không có Linh. | `C-05-MAIN-SFX08`: [Cắt về 304 đang cháy. Thầy Hùng ngồi ở bàn cuối giữa khói.] | Enter giữ phụ đề | Không đổi. | C-05-MAIN-D09 |
| C-05-MAIN-D09 | Thoại | Giọng điểm danh: Giáo viên phụ trách lớp 12A3. | Giữ khung; người nói hướng về người nghe. | Lồng tiếng (chưa có file, hiện phụ đề): giọng Nga; xa xăm, vọng qua tiếng lửa, đều đều vô cảm như sẽ còn gọi mãi. | Enter | Không đổi. | C-05-MAIN-E10 |
| C-05-MAIN-E10 | Dàn cảnh | Không thêm chữ ngoài phụ đề đã ghi. | Giữ khung thầy Hùng ở bàn cuối. | `C-05-MAIN-SFX10`: [Không có tiếng trả lời.] | Enter giữ phụ đề | Không đổi. | C-05-MAIN-TXT11 |
| C-05-MAIN-TXT11 | Chữ màn hình | ĐIỂM DANH NGƯỢC | Chữ giữa khung, đủ tương phản. | Giữ nền hiện tại. | Enter | Không đổi. | C-05-MAIN-TXT12 |
| C-05-MAIN-TXT12 | Chữ màn hình | Lần này Nga tự cầm sổ điểm danh, và người vắng mặt bây giờ là thầy. | Chữ giữa khung, đủ tương phản. | Giữ nền hiện tại. | Enter | ending=C; replay_available=true | UI-END |

**Kết quả:** ending C. Bốn người ra ngoài an toàn; thành tựu C vẫn cần đã đạt A và B.

### Đối chiếu đủ 34 mã cảnh, nhánh, chuỗi, trạng thái và flow

Giữ nguyên 34 mã nguồn. Mã khối, nhịp, menu, OBJ, DOC, NOTE và RE là bổ sung triển khai; không thay tên mã cảnh gốc. C1/C4 có thể đi khác thứ tự như flow; bảng là đối chiếu, không ép thứ tự chơi. Mỗi tiền tố chuỗi chỉ tới toàn bộ các hàng đã viết trong cảnh cùng mã và chuỗi dùng chung được cảnh tham chiếu.

| Mã nguồn → mã bản này | Tên giữ theo nội dung nguồn | Nhánh đã viết | Trạng thái chính | Đích có thật | Chuỗi |
| --- | --- | --- | --- | --- | --- |
| C0-01 → C0-01 | Màn đen và địa điểm | Xem/bỏ mở màn qua UI-REPLAY | Không manh mối | C0-02 | C0-01-*; DOC/NOTE/RE theo mục 5 |
| C0-02 → C0-02 | Vì sao hai bạn còn ở trường? | Tin nhắn đã nhận | message_available | C0-03 | C0-02-*; DOC/NOTE/RE theo mục 5 |
| C0-03 → C0-03 | Hành lang trước cửa 304 | Vào cửa bình thường | npc_stage INITIAL | C1-01 | C0-03-*; DOC/NOTE/RE theo mục 5 |
| C1-01 → C1-01 | Vào phòng 304 | Khám phá; thử ra trước chụp | Chưa hiện tượng | C1-02/03/04, EXP | C1-01-*; DOC/NOTE/RE theo mục 5 |
| C1-02 → C1-02 | Ảnh lớp | Trang có/vắng; sổ đã/chưa đọc | photo_seen | EXP theo giai đoạn | C1-02-*; DOC/NOTE/RE theo mục 5 |
| C1-03 → C1-03 | Máy ghi âm chưa dùng được | Trang có/vắng; máy có băng chuyển bộ chọn | once máy; không power_known | EXP hoặc C4-03/05 | C1-03-*; DOC/NOTE/RE theo mục 5 |
| C1-04 → C1-04 | Dòng tên bị sửa | Đã/chưa xem ảnh; hiện tượng một lần, ngất khi thấy bóng | register_read; sổ LINH | C2-01 | C1-04-*; DOC/NOTE/RE theo mục 5 |
| C2-01 → C2-01 | Hành lang cháy | Tỉnh giữa lửa; lấy bình ở tủ cạnh Trang | fire_woke, extinguisher_taken | EXP→C2-02 | C2-01-*; DOC/NOTE/RE theo mục 5 |
| C2-02 → C2-02 | Dập lửa ở cầu thang | Minigame rút chốt, nhắm gốc, xịt quét ba cụm lửa | fire_out | EXP→C2-04 | C2-02-*; DOC/NOTE/RE theo mục 5 |
| C2-03 → C2-03 | Mẩu nội san | Trang/Đức có/vắng; đọc lại | newsletter_read, không warning_seen | EXP | C2-03-*; DOC/NOTE/RE theo mục 5 |
| C2-04 → C2-04 | Không có đám cháy nào | Vào phòng bảo vệ lần đầu; Đức đang ở đó | duc_met | C3-01 | C2-04-*; DOC/NOTE/RE theo mục 5 |
| C3-01 → C3-01 | Bà Năm nhận ra cuốn sổ | Trao chìa một lần | nam_met,key_held | C3-02 | C3-01-*; DOC/NOTE/RE theo mục 5 |
| C3-02 → C3-02 | Thử cất sổ và kiểm chứng lối thoát | Đúng ngăn; kiểm chứng cổng | CABINET+khóa; lock_verified | C3-03 | C3-02-*; DOC/NOTE/RE theo mục 5 |
| C3-03 → C3-03 | Gặp thầy Hùng | Hùng né, chưa thú nhận | hung_met | C3-04 | C3-03-*; DOC/NOTE/RE theo mục 5 |
| C3-04 → C3-04 | Có thể ra về | B; ở lại; xác nhận; hủy | investigate chỉ khi mở | B-01 hoặc EXP | C3-04-*; DOC/NOTE/RE theo mục 5 |
| C3-05 → C3-05 | Ba mươi hai người ở cổng | Đã/chưa nghe băng | records_read | EXP→băng/đối chất/ký | C3-05-*; DOC/NOTE/RE theo mục 5 |
| C4-01 → C4-01 | Ảnh gia đình của Đức | Ảnh đã/chưa; băng chưa/có/đã nghe; Đức ở lớp | family_seen; photo_seen nếu cần | EXP; trả vị trí Đức | C4-01-*; DOC/NOTE/RE theo mục 5 |
| C4-02 → C4-02 | Hộp băng đúng ngày | Trước/sau bóng; Đức có/vắng | tape_owned | EXP→C4-03 | C4-02-*; DOC/NOTE/RE theo mục 5 |
| C4-03 → C4-03 | Máy hết pin | Đức có/vắng; ghi đúng pin | power_known | EXP→C4-04 | C4-03-*; DOC/NOTE/RE theo mục 5 |
| C4-04 → C4-04 | Xin pin ở phòng bảo vệ | Xin pin; lần sau nhắc | batteries_owned | EXP→C4-05 | C4-04-*; DOC/NOTE/RE theo mục 5 |
| C4-05 → C4-05 | Phát băng | Đã/chưa bản ghi; đọc lại bản chép | tape_heard | EXP→C5-01 | C4-05-*; DOC/NOTE/RE theo mục 5 |
| C5-01 → C5-01 | Chọn điều muốn hỏi thầy | Nút theo chứng cứ; mở lời theo thú nhận | Không cấp chứng cứ | C5-02/03/04/05 hoặc EXP | C5-01-*; DOC/NOTE/RE theo mục 5 |
| C5-02 → C5-02 | Dòng tên Nga | Trước/sau thú nhận; ảnh; nhắc lại | asked_register; không tự confessed | C5-01-MENU | C5-02-*; DOC/NOTE/RE theo mục 5 |
| C5-03 → C5-03 | “Đủ” là bao nhiêu người? | Trước/sau thú nhận; đã/chưa băng | asked_count | C5-01-MENU | C5-03-*; DOC/NOTE/RE theo mục 5 |
| C5-04 → C5-04 | Không thể nói là “đã về” | Đã/chưa báo cáo; gọi Đức | confessed; npc_stage CONFRONT | C5-01-MENU | C5-04-*; DOC/NOTE/RE theo mục 5 |
| C5-05 → C5-05 | Bản bổ sung, không xóa trang cũ | Thiếu ảnh/records hoặc đủ | signed khi đủ; sổ DESK_HUNG | EXP hoặc C5-06 | C5-05-*; DOC/NOTE/RE theo mục 5 |
| C5-06 → C5-06 | Cái tên không phải của Linh | Bắt buộc không phụ thuộc nội san | warning_seen; sổ LINH | EXP→C6-01 | C5-06-*; DOC/NOTE/RE theo mục 5 |
| C6-01 → C6-01 | Chuẩn bị buổi điểm danh | Thiếu; đủ; A/B; C có điều kiện | final_prepared | EXP/B-01/A-01/C-01 | C6-01-*; DOC/NOTE/RE theo mục 5 |
| A-01 → A-01 | Nga tự trả lời | Chờ, Nga tự đáp | resolved | A-02 | A-01-*; DOC/NOTE/RE theo mục 5 |
| A-02 → A-02 | Sau cánh cổng | Giữ tư liệu; đính chính còn tiếp | ending A | UI-END | A-02-*; DOC/NOTE/RE theo mục 5 |
| B-01 → B-01 | Quyết định rút lui | Ba mức tiến độ; đã khóa/chưa khóa | CABINET+khóa+outside_all | B-02 | B-01-*; DOC/NOTE/RE theo mục 5 |
| B-02 → B-02 | Chìa khóa trên bảng | Trả chìa sau ra ngoài; gọi không đáp | ending B | UI-END | B-02-*; DOC/NOTE/RE theo mục 5 |
| C-01 → C-01 | Nga tự đọc sổ | Đặt sổ lên bàn cuối; Nga gọi tên thầy | ending_requested=C; sổ LAST_DESK | C-02 | C-01-* |
| C-02 → C-02 | Lý do của Nga | Nga kể năm lý do | Không đổi | C-03 | C-02-* |
| C-03 → C-03 | Ngọn lửa của mười năm trước | Trường cháy, thầy bị giữ ở bàn cuối | npc_stage=ESCAPE | EXP (C-04) | C-03-* |
| C-04 → C-04 | Thoát khỏi trường | Oxi, dập lửa cầu thang, ổ khoá cổng (hai chìa), ngạt khói chơi lại | escape_extinguisher_taken, escape_stairs_clear, outside_all | C-05 | C-04-*; SPLICE/KEY-UI |
| C-05 → C-05 | Ngoài cổng | Đếm người, cắt về 304, chữ kết | ending C | UI-END | C-05-* |

### Những bổ sung và điều chỉnh có ý nghĩa so với nguồn

1. Chốt bố cục 2D, phím Enter/N/Esc, khóa đầu vào theo cạnh nhấn, bốn vùng và vị trí NPC. Không thêm bản đồ sân hoặc văn phòng năm 2015.
2. Chốt 4 pin AA 1,5 V; mở thùng sau quyết định tiếp tục và lời bà Năm cho xem; vẫn lấy trước bóng và trước bản ghi được. Nội san mở sau hiện tượng để phần trước sổ giữ bình thường.
3. Tin nhắn, ảnh lớp, sổ, nội san và đoạn băng giữ lời quan trọng; các giấy chưa có toàn văn trong nguồn được trình bày thành phần trích liên quan và cấp mã. Không đặt tên học sinh phụ, người báo Nga về, ngày hiện tại hay người kiểm kê không có nguồn.
4. C3-04 sau xác nhận trả khám phá và gợi tới C3-05, không ép tự đọc giấy ngay. Nhờ vậy nhánh “đã nghe băng rồi mới đọc báo cáo” có đường đạt thật.
5. C5-04 khi chưa đọc báo cáo đổi câu hỏi thành “Vậy sao thầy lại bảo hồ sơ ghi chị ấy đã về trước?” để chỉ dựa điều Linh đã nghe ở C3-03. Sau đó chính Hùng mới thú nhận đã viết tường trình sai.
6. C5-05 câu về “ngày hôm nay” đổi thành ghi năm 2025; giấy thêm việc thầy kiểm tra lớp trước buổi tập, việc bỏ sót và để lời đồn tồn tại. Đây là làm rõ lời thầy đã nhận trong nguồn, không lấy con số 33 có mặt từ riêng ảnh. Giữ tên ký Hùng, không tự thêm họ.
7. Khi sổ đã khóa, B-01 dùng lời bà Năm kiểm tra khóa thay lời yêu cầu Linh cất cuốn sổ đang nằm trong tủ. Giữ đủ ba biến thể mức điều tra.
8. Trước khi bà Năm chỉ cách khóa, lời nhắc đóng bìa chỉ nói tiếng gọi còn; sau khi đã biết mới chỉ ngăn dưới/khóa. Tránh Trang biết quy luật chưa được kể.
9. C6 mang bản gốc từ bảo vệ bằng cảnh tập hợp rõ; đầu A/B thu lại đồ đúng vị trí. Bổ sung các thao tác vận chuyển, không sinh chứng cứ chưa đọc.
10. Âm các tên trước Nga ở buổi điểm danh cuối được thay bằng tiếng lật sổ có phụ đề rồi dừng tên Nga. Không cần tạo 32 tên mới hoặc để âm mơ hồ làm thông tin bắt buộc. Bóng rời lớp ở A là ký ức, không phải 32 nạn nhân.
11. B-02 phân biệt cảnh kết với trạng thái điều khiển: tiếng gọi còn lại không kéo nhóm đã ra ngoài quay vào vòng lặp. C là “điểm danh ngược”: Nga tự đáp tên mình và gọi tên thầy; không nói rõ thầy sống hay chết.
12. Tách các lượt dài thành những đơn vị chữ có mã, thêm các câu nối/nhắc lại. Chuẩn hóa chữ giao diện “khóa”; lời thoại nguồn có “khoá” được giữ khi trích nguyên văn. Các cách viết đều cùng nghĩa, không hai cơ chế khác nhau.

**Phạm vi tài liệu đã khép:** 34 cảnh gốc; A/B đầy đủ; C đầy đủ trong phụ lục, mở khi đã đạt A và B, nghe mặt B và thầy chối; menu, tài liệu, ghi chú, tương tác lại, điều kiện, trạng thái, tài nguyên và đường kiểm chứng đã có nội dung. Bước kế tiếp của nhóm dựng là triển khai bằng hình tạm theo mục 7.2 rồi kiểm thử; tài liệu không khẳng định thời lượng hoặc hành vi engine đã được đo.

