# Học tiếng Hoa Đài Loan (phồn thể) cho người Việt

Ứng dụng web (PWA) tự học tiếng Hoa chuẩn Đài Loan theo lộ trình TOCFL, viết riêng cho người Việt.
Lộ trình đầy đủ (xem [ROADMAP.md](ROADMAP.md)): 140 tuần, ~490 giờ với 30 phút mỗi tối, bám giáo trình 當代中文課程; mỗi bài học 2–3 tuần.
App chứa 49 **tuần học**, mỗi tuần 7 ngày; mỗi ngày là một danh sách nhiệm vụ cụ thể (ôn X thẻ đến hạn, học N từ mới, nhại M câu đạt ≥70 điểm, kiểm tra 10 câu ≥80%, nghe hiểu, tự dùng...) với tiến độ và nút Làm cho từng việc. Xong hết nhiệm vụ mới mở ngày sau; xong 7 ngày mới mở tuần sau. Thẻ nhớ dùng chung cho từ trong app lẫn từ bạn tự thêm từ sách.
Có phát âm mẫu (giọng hệ thống), chấm điểm phát âm bằng nhận dạng giọng nói, thẻ nhớ lặp lại ngắt quãng, chú âm ㄅㄆㄇㄈ, âm Hán Việt cho từng từ, điều kiện pass từng buổi.

Một tuần học: **Ngày 1** mở bài (mẹo cho người Việt, lý thuyết) rồi học từ phần 1 theo từng thẻ: nghe → Hán Việt → mặt chữ của chữ mới (bộ thủ, phần gợi âm, thứ tự nét) → đọc to → nhớ lại ngay bằng thẻ; nhại mẫu câu. **Ngày 2** từ phần 2, hội thoại (nghe cả đoạn khi chữ còn làm mờ, rồi nhại từng câu). **Ngày 3** kiểm tra từ, luyện mẫu câu thay thế, sắp xếp từ thành câu. **Ngày 4** nghe hiểu, hội thoại 2, bài đọc, kiểm tra mặt chữ. **Ngày 5** kiểm tra tổng hợp, dịch nói (nhìn nghĩa tiếng Việt, tự nói câu tiếng Hoa), tự dùng. **Thứ 7** ôn cả tuần. **Chủ nhật** nghe nhẹ.

Chấm điểm nói: bấm 🎤, đợi "Đang nghe", đọc, bấm ⏹ Xong; thấy được chữ máy đang nghe ra theo thời gian thực, im lặng thì máy tự nghe lại tới ~12 giây. Máy không nhận dạng được (trình duyệt không hỗ trợ, mất mạng) thì dùng **⏺ Ghi & tự chấm**. Tab Thêm có **Kiểm tra micro** (đo âm lượng, thử nhận dạng, cách khắc phục).

## App Android gốc (thư mục `android/`)

App viết bằng Kotlin và Jetpack Compose, dùng chung nội dung với bản web. Những điểm bản web không làm được:
- **Ghi âm trực tiếp bằng micro của máy (AudioRecord 16 kHz).** Đường cao độ vẽ theo thời gian thực.
- **Đường mẫu thật.** App đọc mẫu bằng giọng tiếng Hoa của máy, rồi đo cao độ của chính bản đọc đó. Đồ thị nhờ vậy so giọng bạn với giọng mẫu thật, không chỉ với hình thanh lý thuyết. Câu dài được so bằng thuật toán DTW và cho điểm giống mẫu.
- **Nhận dạng giọng nói zh-TW không cần mạng** nếu máy có gói tiếng Hoa offline. App xem chữ máy nghe ra theo thời gian thực.
- **Tab Phát âm** có đủ thanh điệu, thanh mẫu, vận mẫu, biến điệu và lỗi người Việt hay mắc. Mỗi âm có:
  - hình mặt cắt khoang miệng, chỉ chỗ lưỡi chạm;
  - hình môi nhìn thẳng có hoạt ảnh;
  - mẹo thử bằng mẩu giấy;
  - so sánh với tiếng Việt;
  - phần luyện có đồ thị và chấm điểm.
- **Thứ tự nét và tập viết bằng ngón tay**, chạy offline cho 946 chữ của khoá.
- **Thông báo nhắc học hằng ngày** (WorkManager), rung phản hồi, chuỗi ngày, XP và mục tiêu ngày.
- **Sao lưu và khôi phục tiến độ** ra file JSON.

Build, cần JDK 17+ và Android SDK 37:
```bash
cd android
./gradlew :app:assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:testDebugUnitTest    # kiểm thử pinyin, SRS, lộ trình, chấm thanh, DTW
```
Sửa nội dung bài học ở `app/data_*.js` rồi chạy `node tools/export_android.js` để cập nhật `android/app/src/main/assets/content/`.
Nội dung tab Phát âm sinh từ `tools/gen_pronunciation.py`. Kiến trúc và hợp đồng giữa các module xem `android/ARCHITECTURE.md`.

## Chạy thử trên máy tính

```bash
cd app
python3 -m http.server 8080
# mở http://localhost:8080 bằng Chrome
```

## Đưa lên điện thoại Android (khuyên dùng)

Micro và cài đặt app chỉ hoạt động qua **https** (hoặc localhost). Cách đơn giản nhất là đưa thư mục `app/` lên GitHub Pages:

1. Tạo repo trên GitHub, đẩy nội dung thư mục `app/` lên nhánh `main`.
2. Settings → Pages → Source: `main` / root → Save. Sau 1–2 phút có địa chỉ `https://<user>.github.io/<repo>/`.
3. Trên điện thoại mở địa chỉ đó bằng **Chrome** → menu ⋮ → **Thêm vào màn hình chính** (hoặc "Cài đặt ứng dụng").
4. Lần đầu bấm 🎤 Chrome sẽ xin quyền micro: chọn Cho phép.

Nếu muốn nhúng vào app Android WebView riêng: nhận dạng giọng nói (Web Speech API) **không** có trong WebView thường. Hãy dùng Chrome Custom Tabs / TWA (Trusted Web Activity) để giữ nguyên tính năng, hoặc tự bắc cầu SpeechRecognizer của Android.

## Yêu cầu để mọi tính năng hoạt động

| Tính năng | Cần gì |
|---|---|
| Nghe phát âm | Giọng tiếng Hoa trong máy. Android: cài giọng "中文 (台灣)" cho Google Text-to-speech |
| Chấm điểm nói | Chrome + internet (nhận dạng giọng nói Google, tiếng Hoa Đài Loan) + cho phép micro |
| Ghi âm, nghe lại | Cho phép micro |
| Dùng offline | Mở app ít nhất một lần qua https để service worker cache |

## Cấu trúc

```
app/
  index.html            giao diện
  style.css
  app.js                logic: lộ trình, buổi học, chấm điểm, thẻ nhớ SRS, kiểm tra, cài đặt
  pinyin.js             chuyển pinyin số → dấu thanh, → chú âm; thuật toán chấm điểm
  charmap.js            bảng ~21.000 chữ Hán → pinyin (sinh bằng pypinyin, chỉnh cách đọc Đài Loan)
  roadmap.js            lộ trình theo tuần: giai đoạn, bài, tuần, giờ, sách, buổi app tương ứng
  tips.js               mẹo cho người Việt: đối chiếu phát âm, cặp âm dễ lẫn, quy luật Hán Việt, bạn giả, từ Đài Loan, cách học, mẹo của ngày
  chardecomp.js         phân tích mặt chữ: 214 bộ thủ (tên Hán Việt), 278 thành phần, 864 chữ của giáo trình (bộ thủ, cách ghép, phần gợi âm, gợi ý nhớ)
  data_p0.js            Giai đoạn 0: phát âm & bộ thủ (8 tuần)
  data_p1a.js/p1b.js    Giai đoạn 1: A1 (18 tuần + 2 tuần mới trong data_p1y.js)
  data_p1x.js/p1y.js    Giai đoạn 1 mở rộng: hội thoại 2, bài đọc, luyện mẫu câu thay thế cho từng tuần
  data_p2.js            Giai đoạn 2: A2 (12 tuần + 3 tuần mới trong data_p2x.js)
  data_p2x.js           Giai đoạn 2 mở rộng: hội thoại 2, bài đọc, luyện mẫu câu; tuần bài 12–14 (mua online, tai nạn, kể chuyện)
  data_p3.js            Giai đoạn 3: B1 (6 tuần)
  manifest.webmanifest, sw.js, icon-*.png   PWA
tools/
  validate.js           kiểm tra số chữ = số âm tiết, chú âm hợp lệ, id trùng
  decomp/               bảng nguồn viết tay của chardecomp.js; sửa *.txt rồi chạy: cd tools/decomp && node build_decomp.js ../../app/chardecomp.js
  check_pinyin.py       đối chiếu pinyin với pypinyin (có danh sách ngoại lệ Đài Loan)
```

Kiểm tra dữ liệu sau khi sửa nội dung:

```bash
node tools/validate.js && python3 tools/check_pinyin.py   # cần pip install pypinyin
```

## Thêm / sửa bài

Mỗi buổi là một object trong `data_*.js`:

```js
{ id: 'p1s19', title: '...', mins: 30, goal: '...', focus: '...',
  theory: [{ t: 'Tiêu đề', b: 'Nội dung\nxuống dòng được' }],
  vocab: [['漢字', 'han4 zi4', 'nghĩa', 'Hán Việt', 'ghi chú (tuỳ chọn)']],
  sentences: [['我是學生。', 'wo3 shi4 xue2 sheng1', 'Tôi là học sinh.', 'ghi chú']],
  dialog: [['A', '你好！', 'ni3 hao3', 'Chào!']],
  reading: { title: '...', text: [['...', 'pinyin', 'dịch']] },
  radicals: [['人 / 亻', 'ren2', 'nhân', 'người', '你 他 們']],
  toneDrill: true, selfUse: 'Gợi ý khối tự dùng', milestone: true }
```

Phần mở rộng (`EXTRA[id] = { dialog2, reading, drills }`) nằm trong data_p1x.js/data_p1y.js; mẫu câu thay thế viết dạng `['我叫{}。', 'wo3 jiao4 {}', 'Tôi tên là ___', [['阿明','a1 ming2','A Minh'], ...]]`, hai chỗ trống thì tách bằng dấu `，` ở cả chữ và pinyin.

Pinyin ghi bằng số thanh (1–5), mỗi âm tiết cách nhau một dấu cách, ü viết là `v`. Số âm tiết phải bằng số chữ Hán (dấu câu không tính).
Sau khi sửa file, tăng `CACHE` trong `sw.js` (v1 → v2) để điện thoại tải bản mới.
