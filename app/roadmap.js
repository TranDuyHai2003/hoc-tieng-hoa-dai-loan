/* Lộ trình đầy đủ theo tuần (xem ROADMAP.md). Mỗi "bài" = 2–3 tuần; buổi trong app là buổi mở đầu của bài. */
window.PLAN = {
  weeklyHours: 3.5,
  week: [
    ['Ngày 1', 'Buổi mở đầu bài trong app: lý thuyết, từ lõi, hội thoại, chấm điểm nói.'],
    ['Ngày 2', 'Ôn thẻ · nhại lại hội thoại ở tốc độ thật · học hội thoại 1 của sách, thêm từ mới vào "Thẻ của tôi".'],
    ['Ngày 3', 'Ôn thẻ · ngữ pháp của bài trong sách, làm bài tập · dán 3 câu mẫu vào "Luyện âm" để chấm điểm.'],
    ['Ngày 4', 'Ôn thẻ · hội thoại 2 của sách: nghe không nhìn chữ rồi nhại · viết 10 chữ mới.'],
    ['Ngày 5', 'Ôn thẻ · tự dùng: nói hoặc viết 3–5 câu về đời mình · làm lại bài kiểm tra trong app.'],
    ['Thứ 7', 'Ôn cả tuần: đọc to toàn bộ hội thoại, ôn 15 thẻ hay quên nhất, ghi âm 1 phút.'],
    ['Chủ nhật', 'Ôn thẻ 5 phút rồi nghe nhạc, xem video tiếng Hoa cho vui.']
  ],
  phases: [
    { id: 'p0', weeks: 4, hours: 14, level: 'Nền tảng', words: '80 từ mẫu · 50 bộ thủ', textbook: 'Bảng pinyin có audio (Yoyo Chinese) · phần phát âm của 當代中文課程 1',
      milestone: 'Đọc đúng từ pinyin lạ · đoán thanh điệu 8/10 · gọi tên 50 bộ thủ',
      units: [
        { t: 'Tuần 1 · Thanh điệu', weeks: 1, s: ['p0s1', 'p0s2'], extra: 'Ngày 3–5: bảng pinyin, ghi âm so sánh, bài nghe thanh điệu trong app.' },
        { t: 'Tuần 2 · Thanh mẫu', weeks: 1, s: ['p0s3', 'p0s4'], extra: 'Ngày 3–5: cặp bật hơi b/p d/t g/k, ba nhóm j q x · zh ch sh r · z c s.' },
        { t: 'Tuần 3 · Vận mẫu', weeks: 1, s: ['p0s5', 'p0s6'], extra: 'Ngày 3–5: an/ang, en/eng, u/ü; đọc 10 từ lạ mỗi ngày.' },
        { t: 'Tuần 4 · Bộ thủ và tổng kết', weeks: 1, s: ['p0s7', 'p0s8'], extra: 'Ngày 3–5: ôn 50 bộ thủ bằng thẻ, thử đọc biển hiệu quanh bạn.' }
      ] },
    { id: 'p1', weeks: 32, hours: 112, level: 'TOCFL Level 1 (A1)', words: '500 từ · 300 chữ', textbook: '當代中文課程 quyển 1 (15 bài) hoặc HelloChinese',
      milestone: 'Tự giới thiệu 1 phút · đọc hội thoại không pinyin · thẻ ~300 chữ nhớ > 85% · đề thử Band A đạt Level 1',
      units: [
        { t: 'Bài 1 · Chào hỏi, giới thiệu, quốc tịch', book: '當代1 第一課', weeks: 2, s: ['p1s1', 'p1s2'] },
        { t: 'Bài 2 · Gia đình, nghề nghiệp', book: '當代1 第二課', weeks: 2, s: ['p1s4', 'p1s5'] },
        { t: 'Bài 3 · Cuối tuần làm gì, sở thích', book: '當代1 第三課', weeks: 2, s: ['p1s12'] },
        { t: 'Bài 4 · Hỏi giá, mua sắm, số đếm', book: '當代1 第四課', weeks: 2, s: ['p1s3', 'p1s9'] },
        { t: 'Bài 5 · Ăn uống, gọi món', book: '當代1 第五課', weeks: 2, s: ['p1s8'] },
        { t: 'Bài 6 · Vị trí, hỏi đường', book: '當代1 第六課', weeks: 2, s: ['p1s10'] },
        { t: 'Bài 7 · Giờ giấc, sinh hoạt hằng ngày', book: '當代1 第七課', weeks: 2, s: ['p1s6', 'p1s7'] },
        { t: 'Bài 8 · Đi lại, phương tiện', book: '當代1 第八課', weeks: 2, s: ['p1s11'] },
        { t: 'Bài 9 · Nghỉ lễ, hẹn hò, kế hoạch', book: '當代1 第九課', weeks: 2, s: ['p1s15'] },
        { t: 'Bài 10 · Trái cây, so sánh (比, 一樣, 最)', book: '當代1 第十課', weeks: 2, s: [], note: 'Buổi app sắp có. Ngữ pháp so sánh đã có ở Giai đoạn 2 bài 7.' },
        { t: 'Bài 11 · Thuê nhà', book: '當代1 第十一課', weeks: 2, s: ['p1s16'] },
        { t: 'Bài 12 · Học bao lâu, kinh nghiệm (了, 過)', book: '當代1 第十二課', weeks: 2, s: ['p1s17'] },
        { t: 'Bài 13 · Sinh nhật, chúc mừng, tặng quà', book: '當代1 第十三課', weeks: 2, s: [], note: 'Buổi app sắp có.' },
        { t: 'Bài 14 · Thời tiết', book: '當代1 第十四課', weeks: 2, s: ['p1s13'] },
        { t: 'Bài 15 · Ốm đau, khám bệnh', book: '當代1 第十五課', weeks: 2, s: ['p1s14'] },
        { t: 'Ôn tổng · Tự giới thiệu 1 phút, thi thử Band A', weeks: 2, s: ['p1s18'] }
      ] },
    { id: 'p2', weeks: 32, hours: 112, level: 'TOCFL Level 2 (A2)', words: '1.000 từ · 700 chữ', textbook: '當代中文課程 quyển 2 (15 bài) · Du Chinese (bài đọc phồn thể) · gia sư online 25 phút/tuần',
      milestone: 'Đọc bài 200 chữ hiểu ý chính · nói 10 phút với gia sư · đề thử Band A đạt Level 2',
      units: [
        { t: 'Bài 1 · Công việc: ca làm, tăng ca, nghỉ phép', weeks: 2, s: ['p2s1'] },
        { t: 'Bài 2 · Giấy tờ, ngân hàng, chuyển tiền', weeks: 2, s: ['p2s2'] },
        { t: 'Bài 3 · Điện thoại, mạng, cửa hàng tiện lợi', weeks: 2, s: ['p2s3'] },
        { t: 'Bài 4 · Bổ ngữ kết quả', weeks: 2, s: ['p2s4'] },
        { t: 'Bài 5 · Bổ ngữ xu hướng', weeks: 2, s: ['p2s5'] },
        { t: 'Bài 6 · Câu 把 và 被', weeks: 2, s: ['p2s6'] },
        { t: 'Bài 7 · So sánh', weeks: 2, s: ['p2s7'] },
        { t: 'Bài 8 · Liên từ', weeks: 2, s: ['p2s8'] },
        { t: 'Bài 9 · Đang làm, trạng thái 著', weeks: 2, s: ['p2s9'] },
        { t: 'Bài 10 · Chợ đêm, ẩm thực', weeks: 2, s: ['p2s10'] },
        { t: 'Bài 11 · Lễ tết, văn hoá', weeks: 2, s: ['p2s11'] },
        { t: 'Bài 12 · Mua sắm online, đổi trả hàng', weeks: 2, s: [], note: 'Buổi app sắp có.' },
        { t: 'Bài 13 · Tai nạn, báo cảnh sát, bảo hiểm', weeks: 2, s: [], note: 'Buổi app sắp có.' },
        { t: 'Bài 14 · Kể chuyện quá khứ (的時候, 先…再…, 後來)', weeks: 2, s: [], note: 'Buổi app sắp có.' },
        { t: 'Bài 15 · Đọc bài 200 chữ, ôn tổng', weeks: 2, s: ['p2s12'] }
      ] },
    { id: 'p3', weeks: 72, hours: 252, level: 'TOCFL Level 3 (B1)', words: '2.500 từ · 1.200 chữ', textbook: '當代中文課程 quyển 3 và 4 (mỗi quyển 12 bài, 3 tuần/bài) · phim Đài Loan phụ đề tiếng Trung · viết 100 chữ/tuần nhờ gia sư sửa',
      milestone: 'Xem một tập phim phụ đề tiếng Trung hiểu cốt truyện · viết 150 chữ trong 15 phút · thi TOCFL Band B đạt Level 3',
      units: [
        { t: 'Quyển 3 · Bài 1 · Trình bày ý kiến', weeks: 3, s: ['p3s1'] },
        { t: 'Quyển 3 · Bài 2 · Đọc tin ngắn', weeks: 3, s: ['p3s2'] },
        { t: 'Quyển 3 · Bài 3 · Thuê nhà và hợp đồng', weeks: 3, s: ['p3s3'] },
        { t: 'Quyển 3 · Bài 4 · Khám bệnh nâng cao', weeks: 3, s: ['p3s4'] },
        { t: 'Quyển 3 · Bài 5 · Phỏng vấn xin việc', weeks: 3, s: ['p3s5'] },
        { t: 'Quyển 3 · Bài 6 · Viết đoạn 150 chữ', weeks: 3, s: ['p3s6'] },
        { t: 'Quyển 3 · Bài 7–12 · Gia đình, giáo dục, kinh tế mạng, y tế, lịch sử, xã hội', weeks: 18, s: [], note: 'Học theo sách; dùng app cho thẻ nhớ và luyện âm.' },
        { t: 'Quyển 4 · Bài 1–12', weeks: 36, s: [], note: 'Học theo sách và nội dung thật; dùng app cho thẻ nhớ và luyện âm.' }
      ] }
  ]
};
