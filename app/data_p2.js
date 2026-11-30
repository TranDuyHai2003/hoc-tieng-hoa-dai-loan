/* Giai đoạn 2 (A2) */
window.COURSE = window.COURSE || [];
COURSE.push({
  id: 'p2', short: 'GĐ 2', title: 'Giai đoạn 2 · Sơ cấp 2, hướng tới TOCFL Level 2 (32 tuần)',
  desc: 'Theo 當代中文課程 quyển 2, 15 bài, mỗi bài 2 tuần, kèm bài đọc phân cấp và 25 phút nói với gia sư mỗi tuần. Buổi trong app = buổi mở đầu của bài (ngữ pháp lõi, tình huống thật ở Đài Loan).',
  sessions: [
    {
      id: 'p2s1', title: 'Ở công ty và nhà máy: ca làm, tăng ca, nghỉ phép', mins: 30,
      goal: 'Nói về ca làm, tăng ca, lương, xin nghỉ; hiểu thông báo đơn giản của quản lý.',
      focus: '薪水 xīnshuǐ, 請假 qǐngjià. Phân biệt 班 bān / 半 bàn.',
      theory: [
        { t: 'Ca làm', b: '白班 ca ngày, 夜班 ca đêm, 輪班 luân ca. 上夜班 = làm ca đêm. 排班 = xếp ca.' },
        { t: 'Loại nghỉ phép', b: '事假 nghỉ việc riêng, 病假 nghỉ ốm, 特休 nghỉ phép năm, 年假 nghỉ Tết. 請一天假 = xin nghỉ một ngày (số ngày chen giữa 請 và 假).' },
        { t: '得 (děi) = phải', b: '我今天得加班 (Hôm nay tôi phải tăng ca). Khẩu ngữ hơn 必須. 不用 = không cần.' }
      ],
      vocab: [
        ['加班', 'jia1 ban1', 'tăng ca', 'gia ban'],
        ['夜班', 'ye4 ban1', 'ca đêm', 'dạ ban'],
        ['白班', 'bai2 ban1', 'ca ngày', 'bạch ban'],
        ['輪班', 'lun2 ban1', 'luân ca', 'luân ban'],
        ['薪水', 'xin1 shui3', 'lương', 'tân thủy'],
        ['加班費', 'jia1 ban1 fei4', 'tiền tăng ca', 'gia ban phí'],
        ['事假', 'shi4 jia4', 'nghỉ việc riêng', 'sự giả'],
        ['病假', 'bing4 jia4', 'nghỉ ốm', 'bệnh giả'],
        ['特休', 'te4 xiu1', 'nghỉ phép năm', 'đặc hưu'],
        ['主管', 'zhu3 guan3', 'quản lý, cấp trên', 'chủ quản'],
        ['班長', 'ban1 zhang3', 'tổ trưởng', 'ban trưởng'],
        ['得', 'dei3', 'phải', 'đắc', 'đọc děi khi nghĩa là "phải"'],
        ['不用', 'bu4 yong4', 'không cần', 'bất dụng'],
        ['遲到', 'chi2 dao4', 'đến muộn', 'trì đáo'],
        ['打卡', 'da3 ka3', 'chấm công', 'đả tạp'],
        ['休假', 'xiu1 jia4', 'nghỉ (ngày nghỉ)', 'hưu giả'],
        ['發薪水', 'fa1 xin1 shui3', 'phát lương', 'phát tân thủy']
      ],
      sentences: [
        ['這個星期我上夜班。', 'zhe4 ge5 xing1 qi2 wo3 shang4 ye4 ban1', 'Tuần này tôi làm ca đêm.'],
        ['今天得加班兩個小時。', 'jin1 tian1 dei3 jia1 ban1 liang3 ge5 xiao3 shi2', 'Hôm nay phải tăng ca hai tiếng.'],
        ['主管，我想請一天病假。', 'zhu3 guan3 wo3 xiang3 qing3 yi1 tian1 bing4 jia4', 'Sếp ơi, tôi muốn xin nghỉ ốm một ngày.'],
        ['每個月五號發薪水。', 'mei3 ge5 yue4 wu3 hao4 fa1 xin1 shui3', 'Mùng 5 hằng tháng phát lương.'],
        ['加班費怎麼算？', 'jia1 ban1 fei4 zen3 me5 suan4', 'Tiền tăng ca tính thế nào?'],
        ['上班以前記得打卡，不要遲到。', 'shang4 ban1 yi3 qian2 ji4 de5 da3 ka3 bu4 yao4 chi2 dao4', 'Trước khi làm nhớ chấm công, đừng đến muộn.'],
        ['明天休假，不用來。', 'ming2 tian1 xiu1 jia4 bu4 yong4 lai2', 'Mai nghỉ, không cần đến.']
      ],
      dialog: [
        ['Công nhân', '班長，下個星期一我可以請假嗎？', 'ban1 zhang3 xia4 ge5 xing1 qi2 yi1 wo3 ke3 yi3 qing3 jia4 ma5', 'Tổ trưởng, thứ Hai tuần sau tôi xin nghỉ được không?'],
        ['Tổ trưởng', '請什麼假？', 'qing3 shen2 me5 jia4', 'Nghỉ loại gì?'],
        ['Công nhân', '事假，我要去移民署辦居留證。', 'shi4 jia4 wo3 yao4 qu4 yi2 min2 shu3 ban4 ju1 liu2 zheng4', 'Nghỉ việc riêng, tôi đi Sở Di dân làm thẻ cư trú.'],
        ['Tổ trưởng', '好，那星期六要加班，可以嗎？', 'hao3 na4 xing1 qi2 liu4 yao4 jia1 ban1 ke3 yi3 ma5', 'Được, vậy thứ Bảy tăng ca, được không?'],
        ['Công nhân', '沒問題，謝謝班長。', 'mei2 wen4 ti2 xie4 xie5 ban1 zhang3', 'Không vấn đề, cảm ơn tổ trưởng.']
      ],
      reading: {
        title: 'Thông báo của công ty',
        text: [
          ['各位同事好：', 'ge4 wei4 tong2 shi4 hao3', 'Chào các đồng nghiệp:'],
          ['下星期一到星期三，工廠要加班，每天加班兩個小時。', 'xia4 xing1 qi2 yi1 dao4 xing1 qi2 san1 gong1 chang3 yao4 jia1 ban1 mei3 tian1 jia1 ban1 liang3 ge5 xiao3 shi2', 'Thứ Hai đến thứ Tư tuần sau, nhà máy tăng ca, mỗi ngày 2 tiếng.'],
          ['不能加班的人，請在星期五以前告訴班長。', 'bu4 neng2 jia1 ban1 de5 ren2 qing3 zai4 xing1 qi2 wu3 yi3 qian2 gao4 su5 ban1 zhang3', 'Ai không tăng ca được, báo tổ trưởng trước thứ Sáu.'],
          ['謝謝大家。', 'xie4 xie5 da4 jia1', 'Cảm ơn mọi người.']
        ]
      },
      selfUse: 'Nói lịch làm tuần này của bạn: ca gì, có tăng ca không, lương phát ngày nào.'
    },
    {
      id: 'p2s2', title: 'Giấy tờ, ngân hàng, chuyển tiền', mins: 30,
      goal: 'Xử lý việc giấy tờ: thẻ cư trú, mở tài khoản, chuyển tiền về nước.',
      focus: '居留證 jūliúzhèng, 匯款 huìkuǎn, 護照 hùzhào.',
      theory: [
        { t: '辦 = làm (thủ tục)', b: '辦居留證 (làm thẻ cư trú), 辦門號 (đăng ký số điện thoại), 開戶 (mở tài khoản).' },
        { t: '需要 = cần', b: '需要什麼文件？ (Cần giấy tờ gì?) 需要護照和居留證。' },
        { t: '填 / 簽名', b: '填表格 = điền mẫu đơn, 簽名 = ký tên. 這裡簽名 = ký ở đây.' },
        { t: 'Thực tế', b: '居留證 (ARC) có số thống nhất 統一證號 dùng như CMND. Chuyển tiền về Việt Nam: 匯款, cần 帳號 (số tài khoản) người nhận và 手續費 (phí).' }
      ],
      vocab: [
        ['居留證', 'ju1 liu2 zheng4', 'thẻ cư trú (ARC)', 'cư lưu chứng'],
        ['護照', 'hu4 zhao4', 'hộ chiếu', 'hộ chiếu'],
        ['證件', 'zheng4 jian4', 'giấy tờ tuỳ thân', 'chứng kiện'],
        ['辦', 'ban4', 'làm (thủ tục)', 'biện'],
        ['開戶', 'kai1 hu4', 'mở tài khoản', 'khai hộ'],
        ['帳號', 'zhang4 hao4', 'số tài khoản', 'trướng hiệu'],
        ['匯款', 'hui4 kuan3', 'chuyển tiền', 'hối khoản'],
        ['手續費', 'shou3 xu4 fei4', 'phí thủ tục', 'thủ tục phí'],
        ['存款', 'cun2 kuan3', 'gửi tiền', 'tồn khoản'],
        ['領錢', 'ling3 qian2', 'rút tiền', 'lĩnh tiền'],
        ['提款機', 'ti2 kuan3 ji1', 'máy ATM', 'đề khoản cơ'],
        ['密碼', 'mi4 ma3', 'mật khẩu', 'mật mã'],
        ['填', 'tian2', 'điền', 'điền'],
        ['表格', 'biao3 ge2', 'mẫu đơn', 'biểu cách'],
        ['簽名', 'qian1 ming2', 'ký tên', 'thiêm danh'],
        ['需要', 'xu1 yao4', 'cần', 'nhu yếu'],
        ['移民署', 'yi2 min2 shu3', 'Sở Di dân', 'di dân thự'],
        ['延期', 'yan2 qi2', 'gia hạn', 'diên kỳ']
      ],
      sentences: [
        ['我要開戶，需要什麼證件？', 'wo3 yao4 kai1 hu4 xu1 yao4 shen2 me5 zheng4 jian4', 'Tôi muốn mở tài khoản, cần giấy tờ gì?'],
        ['需要護照和居留證。', 'xu1 yao4 hu4 zhao4 han4 ju1 liu2 zheng4', 'Cần hộ chiếu và thẻ cư trú.'],
        ['請填這張表格，然後在這裡簽名。', 'qing3 tian2 zhe4 zhang1 biao3 ge2 ran2 hou4 zai4 zhe4 li3 qian1 ming2', 'Điền mẫu này, rồi ký ở đây.'],
        ['我想匯款到越南。', 'wo3 xiang3 hui4 kuan3 dao4 yue4 nan2', 'Tôi muốn chuyển tiền về Việt Nam.'],
        ['手續費多少錢？', 'shou3 xu4 fei4 duo1 shao3 qian2', 'Phí thủ tục bao nhiêu?'],
        ['我的居留證下個月到期，要去延期。', 'wo3 de5 ju1 liu2 zheng4 xia4 ge5 yue4 dao4 qi2 yao4 qu4 yan2 qi2', 'Thẻ cư trú của tôi tháng sau hết hạn, phải đi gia hạn.'],
        ['提款機不能領錢，怎麼辦？', 'ti2 kuan3 ji1 bu4 neng2 ling3 qian2 zen3 me5 ban4', 'ATM không rút được tiền, làm sao đây?']
      ],
      dialog: [
        ['Nhân viên', '您好，請問要辦什麼？', 'nin2 hao3 qing3 wen4 yao4 ban4 shen2 me5', 'Chào, anh chị cần làm gì?'],
        ['Khách', '我要匯款到越南。', 'wo3 yao4 hui4 kuan3 dao4 yue4 nan2', 'Tôi muốn chuyển tiền về Việt Nam.'],
        ['Nhân viên', '請給我您的居留證，還有對方的帳號。', 'qing3 gei3 wo3 nin2 de5 ju1 liu2 zheng4 hai2 you3 dui4 fang1 de5 zhang4 hao4', 'Cho tôi thẻ cư trú và số tài khoản người nhận.'],
        ['Khách', '好。匯三萬塊，手續費多少？', 'hao3 hui4 san1 wan4 kuai4 shou3 xu4 fei4 duo1 shao3', 'Đây. Chuyển 30.000, phí bao nhiêu?'],
        ['Nhân viên', '三百塊。請在這裡簽名。', 'san1 bai3 kuai4 qing3 zai4 zhe4 li3 qian1 ming2', '300. Ký vào đây giúp tôi.']
      ],
      reading: {
        title: 'Thông báo gia hạn thẻ cư trú',
        text: [
          ['居留證到期以前三十天，要到移民署辦延期。', 'ju1 liu2 zheng4 dao4 qi2 yi3 qian2 san1 shi2 tian1 yao4 dao4 yi2 min2 shu3 ban4 yan2 qi2', 'Trước khi thẻ hết hạn 30 ngày, phải đến Sở Di dân gia hạn.'],
          ['需要帶護照、居留證、照片和公司的文件。', 'xu1 yao4 dai4 hu4 zhao4 ju1 liu2 zheng4 zhao4 pian4 han4 gong1 si1 de5 wen2 jian4', 'Cần mang hộ chiếu, thẻ cư trú, ảnh và giấy tờ công ty.'],
          ['如果太晚辦，會被罰錢。', 'ru2 guo3 tai4 wan3 ban4 hui4 bei4 fa2 qian2', 'Nếu làm quá muộn sẽ bị phạt tiền.']
        ]
      },
      selfUse: 'Kể lần bạn đi ngân hàng hoặc Sở Di dân: làm gì, cần giấy tờ gì.'
    },
    {
      id: 'p2s3', title: 'Điện thoại, mạng và cửa hàng tiện lợi', mins: 30,
      goal: 'Đăng ký SIM, hỏi wifi, nạp tiền, gửi/nhận hàng ở cửa hàng tiện lợi.',
      focus: '網路 wǎnglù, 充電 chōngdiàn, 取貨 qǔhuò.',
      theory: [
        { t: 'Động từ + 不/得 + kết quả (giới thiệu)', b: '打不通 = gọi không được, 連不上 = kết nối không được, 聽得到 = nghe thấy. Buổi 4 sẽ học kỹ.' },
        { t: '幫 + người + động từ = giúp', b: '請幫我充電 (giúp tôi sạc), 幫我看一下 (xem giúp tôi).' },
        { t: 'Cửa hàng tiện lợi làm được gì', b: '取貨 nhận hàng online, 寄貨 gửi hàng, 繳費 nộp hoá đơn (điện, nước, điện thoại), 影印 photocopy, 加熱 hâm đồ ăn.' }
      ],
      vocab: [
        ['手機', 'shou3 ji1', 'điện thoại di động', 'thủ cơ'],
        ['門號', 'men2 hao4', 'số thuê bao', 'môn hiệu'],
        ['預付卡', 'yu4 fu4 ka3', 'SIM trả trước', 'dự phó tạp'],
        ['網路', 'wang3 lu4', 'mạng internet', 'võng lộ'],
        ['無線網路', 'wu2 xian4 wang3 lu4', 'wifi', 'vô tuyến võng lộ'],
        ['密碼', 'mi4 ma3', 'mật khẩu', 'mật mã'],
        ['充電', 'chong1 dian4', 'sạc pin', 'sung điện'],
        ['沒電', 'mei2 dian4', 'hết pin', 'một điện'],
        ['儲值', 'chu2 zhi2', 'nạp tiền', 'trữ trị'],
        ['取貨', 'qu3 huo4', 'nhận hàng', 'thủ hoá'],
        ['寄', 'ji4', 'gửi (bưu phẩm)', 'ký'],
        ['繳費', 'jiao3 fei4', 'nộp phí, trả hoá đơn', 'giảo phí'],
        ['帳單', 'zhang4 dan1', 'hoá đơn (định kỳ)', 'trướng đơn'],
        ['幫', 'bang1', 'giúp', 'bang'],
        ['打不通', 'da3 bu4 tong1', 'gọi không được', 'đả bất thông'],
        ['連不上', 'lian2 bu4 shang4', 'không kết nối được', 'liên bất thượng'],
        ['加熱', 'jia1 re4', 'hâm nóng', 'gia nhiệt']
      ],
      sentences: [
        ['我想辦一張預付卡。', 'wo3 xiang3 ban4 yi1 zhang1 yu4 fu4 ka3', 'Tôi muốn làm một SIM trả trước.'],
        ['請問無線網路的密碼是什麼？', 'qing3 wen4 wu2 xian4 wang3 lu4 de5 mi4 ma3 shi4 shen2 me5', 'Cho hỏi mật khẩu wifi là gì?'],
        ['我的手機沒電了，可以幫我充電嗎？', 'wo3 de5 shou3 ji1 mei2 dian4 le5 ke3 yi3 bang1 wo3 chong1 dian4 ma5', 'Điện thoại tôi hết pin, sạc giúp được không?'],
        ['網路連不上，怎麼辦？', 'wang3 lu4 lian2 bu4 shang4 zen3 me5 ban4', 'Mạng không kết nối được, làm sao?'],
        ['我來取貨，這是取貨號碼。', 'wo3 lai2 qu3 huo4 zhe4 shi4 qu3 huo4 hao4 ma3', 'Tôi đến nhận hàng, đây là mã nhận hàng.'],
        ['我要繳電話費。', 'wo3 yao4 jiao3 dian4 hua4 fei4', 'Tôi muốn nộp tiền điện thoại.'],
        ['這個要加熱嗎？要，謝謝。', 'zhe4 ge5 yao4 jia1 re4 ma5 yao4 xie4 xie5', 'Cái này hâm nóng không? Có, cảm ơn.']
      ],
      dialog: [
        ['Khách', '你好，我要儲值。', 'ni3 hao3 wo3 yao4 chu2 zhi2', 'Chào, tôi muốn nạp tiền.'],
        ['Nhân viên', '儲值多少？', 'chu2 zhi2 duo1 shao3', 'Nạp bao nhiêu?'],
        ['Khách', '五百塊。還有，我要取貨。', 'wu3 bai3 kuai4 hai2 you3 wo3 yao4 qu3 huo4', '500. Với lại tôi muốn nhận hàng.'],
        ['Nhân viên', '請給我取貨號碼和證件。', 'qing3 gei3 wo3 qu3 huo4 hao4 ma3 han4 zheng4 jian4', 'Cho tôi mã nhận hàng và giấy tờ.'],
        ['Khách', '好的，在這裡。', 'hao3 de5 zai4 zhe4 li3', 'Vâng, đây ạ.']
      ],
      reading: {
        title: 'Tin nhắn từ nhà mạng',
        text: [
          ['親愛的客戶，您的預付卡餘額不足。', 'qin1 ai4 de5 ke4 hu4 nin2 de5 yu4 fu4 ka3 yu2 e2 bu4 zu2', 'Khách hàng thân mến, SIM trả trước của bạn không đủ số dư.'],
          ['請在三天內儲值，才能繼續使用網路。', 'qing3 zai4 san1 tian1 nei4 chu2 zhi2 cai2 neng2 ji4 xu4 shi3 yong4 wang3 lu4', 'Nạp trong 3 ngày để tiếp tục dùng mạng.']
        ]
      },
      selfUse: 'Nói 3 việc bạn hay làm ở cửa hàng tiện lợi.'
    },
    {
      id: 'p2s4', title: 'Bổ ngữ kết quả: 看完, 聽懂, 找到, 做好', mins: 30,
      goal: 'Nói kết quả của hành động: xong, hiểu, thấy, đúng; dạng khả năng 得/不.',
      focus: '完 wán, 懂 dǒng, 到 dào, 錯 cuò: đọc rõ thanh 4 của 到 và 錯.',
      theory: [
        { t: 'Động từ + kết quả', b: '看完 xem xong · 聽懂 nghe hiểu · 找到 tìm thấy · 做好 làm xong/tốt · 寫錯 viết sai · 吃飽 ăn no · 學會 học được.' },
        { t: 'Phủ định với 沒', b: '我沒看完 (tôi chưa xem xong), 沒找到 (không tìm thấy). Không dùng 不.' },
        { t: 'Khả năng: 得 / 不 chen giữa', b: '聽得懂 (nghe hiểu được) ↔ 聽不懂 (không hiểu được). 做得完 ↔ 做不完. 買得到 ↔ 買不到.' }
      ],
      vocab: [
        ['完', 'wan2', 'xong', 'hoàn'],
        ['看完', 'kan4 wan2', 'xem xong', 'khán hoàn'],
        ['吃完', 'chi1 wan2', 'ăn xong', 'cật hoàn'],
        ['聽懂', 'ting1 dong3', 'nghe hiểu', 'thính đổng'],
        ['看懂', 'kan4 dong3', 'đọc hiểu', 'khán đổng'],
        ['找到', 'zhao3 dao4', 'tìm thấy', 'trảo đáo'],
        ['買到', 'mai3 dao4', 'mua được', 'mãi đáo'],
        ['做好', 'zuo4 hao3', 'làm xong, làm tốt', 'tố hảo'],
        ['寫錯', 'xie3 cuo4', 'viết sai', 'tả thác'],
        ['吃飽', 'chi1 bao3', 'ăn no', 'cật bão'],
        ['學會', 'xue2 hui4', 'học được', 'học hội'],
        ['記住', 'ji4 zhu4', 'nhớ kỹ', 'ký trụ'],
        ['鑰匙', 'yao4 shi5', 'chìa khoá', 'thược thi'],
        ['功課', 'gong1 ke4', 'bài tập', 'công khoá'],
        ['報告', 'bao4 gao4', 'báo cáo', 'báo cáo'],
        ['一定', 'yi1 ding4', 'nhất định', 'nhất định']
      ],
      sentences: [
        ['我看完了這本書。', 'wo3 kan4 wan2 le5 zhe4 ben3 shu1', 'Tôi đã xem xong cuốn sách này.'],
        ['老師說的話，你聽懂了嗎？', 'lao3 shi1 shuo1 de5 hua4 ni3 ting1 dong3 le5 ma5', 'Lời thầy nói, bạn nghe hiểu chưa?'],
        ['我找到鑰匙了！', 'wo3 zhao3 dao4 yao4 shi5 le5', 'Tôi tìm thấy chìa khoá rồi!'],
        ['報告還沒做好。', 'bao4 gao4 hai2 mei2 zuo4 hao3', 'Báo cáo vẫn chưa làm xong.'],
        ['這個字我寫錯了。', 'zhe4 ge5 zi4 wo3 xie3 cuo4 le5', 'Chữ này tôi viết sai rồi.'],
        ['太多了，我吃不完。', 'tai4 duo1 le5 wo3 chi1 bu4 wan2', 'Nhiều quá, tôi ăn không hết.'],
        ['這裡買不到越南咖啡。', 'zhe4 li3 mai3 bu4 dao4 yue4 nan2 ka1 fei1', 'Ở đây không mua được cà phê Việt Nam.'],
        ['你說慢一點，我聽得懂。', 'ni3 shuo1 man4 yi1 dian3 wo3 ting1 de5 dong3', 'Bạn nói chậm chút, tôi nghe hiểu được.']
      ],
      dialog: [
        ['A', '功課做完了嗎？', 'gong1 ke4 zuo4 wan2 le5 ma5', 'Bài tập làm xong chưa?'],
        ['B', '還沒。有一個字我看不懂。', 'hai2 mei2 you3 yi1 ge5 zi4 wo3 kan4 bu4 dong3', 'Chưa. Có một chữ tôi không hiểu.'],
        ['A', '哪個字？我幫你看。', 'na3 ge5 zi4 wo3 bang1 ni3 kan4', 'Chữ nào? Tôi xem giúp.'],
        ['B', '這個。我查了，但是找不到。', 'zhe4 ge5 wo3 cha2 le5 dan4 shi4 zhao3 bu4 dao4', 'Chữ này. Tôi tra rồi nhưng không tìm thấy.'],
        ['A', '喔，這個是「懂」，你寫錯了。', 'o5 zhe4 ge5 shi4 dong3 ni3 xie3 cuo4 le5', 'À, chữ này là 懂, bạn viết sai rồi.']
      ],
      selfUse: 'Nói 3 câu: một việc bạn đã làm xong hôm nay, một việc chưa làm xong, một thứ ở Đài Loan bạn không mua được.'
    },
    {
      id: 'p2s5', title: 'Bổ ngữ xu hướng: 進來, 出去, 回去, 上來', mins: 30,
      goal: 'Diễn đạt hướng di chuyển so với người nói; dùng 來/去 sau động từ.',
      focus: '進 jìn / 近 jìn đồng âm. 出 chū: ch cong lưỡi + u.',
      theory: [
        { t: '來 = về phía người nói, 去 = rời xa', b: '進來 vào đây (tôi ở trong) · 進去 vào đó (tôi ở ngoài) · 出來 / 出去 · 回來 / 回去 · 上來 / 上去 · 下來 / 下去 · 過來 / 過去.' },
        { t: 'Động từ + hướng', b: '拿來 mang đến, 拿去 mang đi, 帶回來 mang về, 走過去 đi qua đó, 跑進來 chạy vào.' },
        { t: 'Tân ngữ địa điểm chen giữa', b: '回台灣來 / 回越南去 (nơi chốn đứng trước 來/去). 進房間去.' }
      ],
      vocab: [
        ['進來', 'jin4 lai2', 'vào (đây)', 'tiến lai'],
        ['進去', 'jin4 qu4', 'vào (đó)', 'tiến khứ'],
        ['出來', 'chu1 lai2', 'ra (đây)', 'xuất lai'],
        ['出去', 'chu1 qu4', 'ra (ngoài)', 'xuất khứ'],
        ['回來', 'hui2 lai2', 'quay về (đây)', 'hồi lai'],
        ['回去', 'hui2 qu4', 'quay về (đó)', 'hồi khứ'],
        ['上來', 'shang4 lai2', 'lên (đây)', 'thượng lai'],
        ['下去', 'xia4 qu4', 'xuống (đó)', 'hạ khứ'],
        ['過來', 'guo4 lai2', 'qua đây', 'quá lai'],
        ['過去', 'guo4 qu4', 'qua đó', 'quá khứ'],
        ['拿', 'na2', 'cầm, lấy', 'nã'],
        ['帶', 'dai4', 'mang theo', 'đới'],
        ['送', 'song4', 'tặng; đưa (đi)', 'tống'],
        ['搬', 'ban1', 'chuyển, dọn', 'ban'],
        ['樓上', 'lou2 shang4', 'tầng trên', 'lâu thượng'],
        ['樓下', 'lou2 xia4', 'tầng dưới', 'lâu hạ']
      ],
      sentences: [
        ['請進來！', 'qing3 jin4 lai2', 'Mời vào!'],
        ['外面下雨了，快進去吧。', 'wai4 mian4 xia4 yu3 le5 kuai4 jin4 qu4 ba5', 'Ngoài trời mưa rồi, mau vào đi.'],
        ['你什麼時候回來？', 'ni3 shen2 me5 shi2 hou4 hui2 lai2', 'Khi nào bạn về (đây)?'],
        ['我明年要回越南去。', 'wo3 ming2 nian2 yao4 hui2 yue4 nan2 qu4', 'Năm sau tôi về Việt Nam.'],
        ['請把那個拿過來。', 'qing3 ba3 na4 ge5 na2 guo4 lai2', 'Mang cái kia qua đây.'],
        ['老闆在樓上，你上去找他。', 'lao3 ban3 zai4 lou2 shang4 ni3 shang4 qu4 zhao3 ta1', 'Sếp ở tầng trên, bạn lên tìm ông ấy.'],
        ['我從越南帶回來一些咖啡。', 'wo3 cong2 yue4 nan2 dai4 hui2 lai2 yi1 xie1 ka1 fei1', 'Tôi mang từ Việt Nam về một ít cà phê.']
      ],
      dialog: [
        ['A', '阿明在嗎？', 'a1 ming2 zai4 ma5', 'A Minh có đó không?'],
        ['B', '他出去了，等一下就回來。你先進來坐。', 'ta1 chu1 qu4 le5 deng3 yi1 xia4 jiu4 hui2 lai2 ni3 xian1 jin4 lai2 zuo4', 'Anh ấy ra ngoài rồi, lát về. Bạn vào ngồi trước.'],
        ['A', '謝謝。我帶了一些水果過來。', 'xie4 xie5 wo3 dai4 le5 yi1 xie1 shui3 guo3 guo4 lai2', 'Cảm ơn. Tôi mang ít trái cây qua.'],
        ['B', '太客氣了！我拿去廚房。', 'tai4 ke4 qi4 le5 wo3 na2 qu4 chu2 fang2', 'Khách sáo quá! Tôi mang vào bếp.']
      ],
      selfUse: 'Đứng ở cửa phòng, nói 5 câu mô tả người/vật đi vào, đi ra, lên, xuống so với bạn.'
    },
    {
      id: 'p2s6', title: 'Câu chữ 把 và câu bị động 被', mins: 30,
      goal: 'Nói "xử lý cái gì như thế nào" với 把; nói bị động với 被.',
      focus: '把 bǎ (thanh 3), 被 bèi (thanh 4). Không nhầm với 爸 bà.',
      theory: [
        { t: 'Chủ ngữ + 把 + vật + động từ + kết quả', b: '我把功課做完了 (Tôi làm xong bài tập rồi). 請把門關上 (Đóng cửa lại). Động từ không được đứng một mình, phải có 了/kết quả/hướng.' },
        { t: 'Khi nào dùng 把', b: 'Khi muốn nhấn mạnh "xử lý/di chuyển" một vật đã xác định: 把錢放在桌子上, 把衣服洗乾淨, 把東西拿走.' },
        { t: 'Bị động: A 被 B + động từ', b: '我的手機被偷了 (Điện thoại tôi bị trộm). 他被老闆罵了 (Anh ấy bị sếp mắng). Thường mang nghĩa không may.' }
      ],
      vocab: [
        ['把', 'ba3', '(đem, lấy … làm gì)', 'bả'],
        ['被', 'bei4', 'bị, được', 'bị'],
        ['放', 'fang4', 'đặt, để', 'phóng'],
        ['關上', 'guan1 shang4', 'đóng lại', 'quan thượng'],
        ['打開', 'da3 kai1', 'mở ra', 'đả khai'],
        ['洗', 'xi3', 'rửa, giặt', 'tẩy'],
        ['丟', 'diu1', 'vứt; làm mất', 'đâu'],
        ['偷', 'tou1', 'trộm', 'thâu'],
        ['罵', 'ma4', 'mắng', 'mạ'],
        ['弄壞', 'nong4 huai4', 'làm hỏng', 'lộng hoại'],
        ['忘', 'wang4', 'quên', 'vong'],
        ['垃圾', 'le4 se4', 'rác', 'lạp ngập', 'Đài Loan đọc lèsè'],
        ['倒', 'dao4', 'đổ (rác)', 'đảo'],
        ['收', 'shou1', 'thu, cất', 'thu'],
        ['搬走', 'ban1 zou3', 'chuyển đi', 'ban tẩu'],
        ['拿走', 'na2 zou3', 'lấy đi', 'nã tẩu']
      ],
      sentences: [
        ['請把門關上。', 'qing3 ba3 men2 guan1 shang4', 'Đóng cửa lại giúp.'],
        ['我把錢放在桌子上了。', 'wo3 ba3 qian2 fang4 zai4 zhuo1 zi5 shang4 le5', 'Tôi để tiền trên bàn rồi.'],
        ['請把垃圾倒了。', 'qing3 ba3 le4 se4 dao4 le5', 'Đổ rác đi nhé.'],
        ['我把居留證忘在家裡了。', 'wo3 ba3 ju1 liu2 zheng4 wang4 zai4 jia1 li3 le5', 'Tôi để quên thẻ cư trú ở nhà rồi.'],
        ['我的機車被偷了。', 'wo3 de5 ji1 che1 bei4 tou1 le5', 'Xe máy của tôi bị trộm rồi.'],
        ['他遲到，被主管罵了。', 'ta1 chi2 dao4 bei4 zhu3 guan3 ma4 le5', 'Anh ấy đến muộn, bị quản lý mắng.'],
        ['手機被弟弟弄壞了。', 'shou3 ji1 bei4 di4 di5 nong4 huai4 le5', 'Điện thoại bị em trai làm hỏng rồi.']
      ],
      dialog: [
        ['A', '你怎麼了？', 'ni3 zen3 me5 le5', 'Bạn sao thế?'],
        ['B', '我的錢包被偷了！', 'wo3 de5 qian2 bao1 bei4 tou1 le5', 'Ví của tôi bị trộm rồi!'],
        ['A', '什麼時候？你把錢包放在哪裡？', 'shen2 me5 shi2 hou4 ni3 ba3 qian2 bao1 fang4 zai4 na3 li3', 'Khi nào? Bạn để ví ở đâu?'],
        ['B', '剛剛在夜市，我把它放在背包裡。', 'gang1 gang1 zai4 ye4 shi4 wo3 ba3 ta1 fang4 zai4 bei1 bao1 li3', 'Vừa nãy ở chợ đêm, tôi để trong balo.'],
        ['A', '快去警察局吧。', 'kuai4 qu4 jing3 cha2 ju2 ba5', 'Mau đến đồn cảnh sát đi.']
      ],
      selfUse: 'Dùng 把 nói 3 việc nhà bạn làm hôm nay (đổ rác, giặt đồ, cất đồ). Dùng 被 kể 1 chuyện không may từng gặp.'
    },
    {
      id: 'p2s7', title: 'So sánh: 比, 一樣, 最', mins: 30,
      goal: 'So sánh hơn, bằng, nhất; nói sự khác biệt Việt Nam – Đài Loan.',
      focus: '比 bǐ thanh 3. 最 zuì: z lưỡi phẳng + ui.',
      theory: [
        { t: 'A 比 B + tính từ', b: '台北比高雄冷 (Đài Bắc lạnh hơn Cao Hùng). Mức độ: 比…冷一點 / 冷多了 / 冷得多. KHÔNG nói 比…很冷.' },
        { t: 'A 跟 B 一樣 + tính từ', b: '越南菜跟台灣菜一樣好吃. Phủ định: 不一樣 / A 沒有 B 那麼 + tính từ: 台中沒有台北那麼大.' },
        { t: '最 = nhất', b: '我最喜歡夏天. 這家最便宜. 最 đứng trước tính từ/động từ.' }
      ],
      vocab: [
        ['比', 'bi3', 'hơn (so sánh)', 'tỷ'],
        ['一樣', 'yi1 yang4', 'giống nhau', 'nhất dạng'],
        ['跟', 'gen1', 'với, và', 'cân'],
        ['最', 'zui4', 'nhất', 'tối'],
        ['那麼', 'na4 me5', 'như thế', 'na ma'],
        ['多了', 'duo1 le5', 'hơn nhiều', 'đa liễu'],
        ['大', 'da4', 'to, lớn', 'đại'],
        ['小', 'xiao3', 'nhỏ', 'tiểu'],
        ['多', 'duo1', 'nhiều', 'đa'],
        ['少', 'shao3', 'ít', 'thiểu'],
        ['高', 'gao1', 'cao', 'cao'],
        ['矮', 'ai3', 'thấp (người)', 'ải'],
        ['方便', 'fang1 bian4', 'tiện lợi', 'phương tiện'],
        ['物價', 'wu4 jia4', 'giá cả', 'vật giá'],
        ['人口', 'ren2 kou3', 'dân số', 'nhân khẩu'],
        ['差不多', 'cha4 bu4 duo1', 'gần như nhau', 'sai bất đa'],
        ['辣', 'la4', 'cay', 'lạt'],
        ['甜', 'tian2', 'ngọt', 'điềm']
      ],
      sentences: [
        ['台北比高雄冷。', 'tai2 bei3 bi3 gao1 xiong2 leng3', 'Đài Bắc lạnh hơn Cao Hùng.'],
        ['台灣的物價比越南高多了。', 'tai2 wan1 de5 wu4 jia4 bi3 yue4 nan2 gao1 duo1 le5', 'Giá cả Đài Loan cao hơn Việt Nam nhiều.'],
        ['越南菜跟台灣菜一樣好吃。', 'yue4 nan2 cai4 gen1 tai2 wan1 cai4 yi1 yang4 hao3 chi1', 'Món Việt ngon như món Đài.'],
        ['台中沒有台北那麼大。', 'tai2 zhong1 mei2 you3 tai2 bei3 na4 me5 da4', 'Đài Trung không lớn bằng Đài Bắc.'],
        ['我最喜歡夏天。', 'wo3 zui4 xi3 huan1 xia4 tian1', 'Tôi thích mùa hè nhất.'],
        ['這家店最便宜。', 'zhe4 jia1 dian4 zui4 pian2 yi2', 'Tiệm này rẻ nhất.'],
        ['越南菜比台灣菜辣一點。', 'yue4 nan2 cai4 bi3 tai2 wan1 cai4 la4 yi1 dian3', 'Món Việt cay hơn món Đài một chút.'],
        ['捷運比公車方便。', 'jie2 yun4 bi3 gong1 che1 fang1 bian4', 'MRT tiện hơn xe buýt.']
      ],
      dialog: [
        ['A', '你覺得台灣跟越南哪裡不一樣？', 'ni3 jue2 de5 tai2 wan1 gen1 yue4 nan2 na3 li3 bu4 yi1 yang4', 'Bạn thấy Đài Loan và Việt Nam khác nhau ở đâu?'],
        ['B', '台灣的物價比越南高多了，但是薪水也比較高。', 'tai2 wan1 de5 wu4 jia4 bi3 yue4 nan2 gao1 duo1 le5 dan4 shi4 xin1 shui3 ye3 bi3 jiao4 gao1', 'Giá cả Đài Loan cao hơn nhiều, nhưng lương cũng cao hơn.'],
        ['A', '天氣呢？', 'tian1 qi4 ne5', 'Thời tiết thì sao?'],
        ['B', '夏天差不多，冬天台灣比較冷。', 'xia4 tian1 cha4 bu4 duo1 dong1 tian1 tai2 wan1 bi3 jiao4 leng3', 'Mùa hè như nhau, mùa đông Đài Loan lạnh hơn.'],
        ['A', '你最喜歡台灣的什麼？', 'ni3 zui4 xi3 huan1 tai2 wan1 de5 shen2 me5', 'Bạn thích gì nhất ở Đài Loan?'],
        ['B', '最喜歡捷運，太方便了！', 'zui4 xi3 huan1 jie2 yun4 tai4 fang1 bian4 le5', 'Thích MRT nhất, tiện quá!']
      ],
      selfUse: 'So sánh 3 điểm giữa Việt Nam và Đài Loan (thời tiết, đồ ăn, giá cả) bằng 比 / 一樣 / 最.'
    },
    {
      id: 'p2s8', title: 'Liên từ: 因為…所以, 雖然…但是, 如果…就', mins: 30,
      goal: 'Nối ý nguyên nhân, nhượng bộ, điều kiện; kể chuyện có lý do.',
      focus: '所以 suǒyǐ, 雖然 suīrán, 如果 rúguǒ: r cong lưỡi.',
      theory: [
        { t: '因為 A，所以 B', b: '因為下雨，所以我沒去 (Vì mưa nên tôi không đi). Có thể bỏ một trong hai.' },
        { t: '雖然 A，但是 B', b: '雖然很累，但是很開心 (Tuy mệt nhưng vui). 但是 có thể thay bằng 可是 (khẩu ngữ hơn).' },
        { t: '如果 A，(就) B', b: '如果明天下雨，我就不去了 (Nếu mai mưa thì tôi không đi). 就 đứng sau chủ ngữ vế hai. Khẩu ngữ: 如果…的話.' },
        { t: '一…就… = vừa… là…', b: '我一下班就回家 (Vừa tan làm là tôi về nhà ngay).' }
      ],
      vocab: [
        ['因為', 'yin1 wei4', 'vì', 'nhân vị'],
        ['所以', 'suo3 yi3', 'cho nên', 'sở dĩ'],
        ['雖然', 'sui1 ran2', 'tuy', 'tuy nhiên'],
        ['可是', 'ke3 shi4', 'nhưng', 'khả thị'],
        ['如果', 'ru2 guo3', 'nếu', 'như quả'],
        ['就', 'jiu4', 'thì, liền', 'tựu'],
        ['的話', 'de5 hua4', '(nếu … thì)', 'đích thoại'],
        ['開心', 'kai1 xin1', 'vui', 'khai tâm'],
        ['難過', 'nan2 guo4', 'buồn', 'nan quá'],
        ['辛苦', 'xin1 ku3', 'vất vả', 'tân khổ'],
        ['存錢', 'cun2 qian2', 'tiết kiệm tiền', 'tồn tiền'],
        ['想念', 'xiang3 nian4', 'nhớ (người)', 'tưởng niệm'],
        ['放假', 'fang4 jia4', 'được nghỉ', 'phóng giả'],
        ['機票', 'ji1 piao4', 'vé máy bay', 'cơ phiếu'],
        ['原因', 'yuan2 yin1', 'nguyên nhân', 'nguyên nhân'],
        ['決定', 'jue2 ding4', 'quyết định', 'quyết định']
      ],
      sentences: [
        ['因為下雨，所以我沒去夜市。', 'yin1 wei4 xia4 yu3 suo3 yi3 wo3 mei2 qu4 ye4 shi4', 'Vì mưa nên tôi không đi chợ đêm.'],
        ['雖然工作很辛苦，但是我很開心。', 'sui1 ran2 gong1 zuo4 hen3 xin1 ku3 dan4 shi4 wo3 hen3 kai1 xin1', 'Tuy công việc vất vả nhưng tôi rất vui.'],
        ['如果明天放假，我就去台北玩。', 'ru2 guo3 ming2 tian1 fang4 jia4 wo3 jiu4 qu4 tai2 bei3 wan2', 'Nếu mai được nghỉ thì tôi đi Đài Bắc chơi.'],
        ['我來台灣是因為想存錢。', 'wo3 lai2 tai2 wan1 shi4 yin1 wei4 xiang3 cun2 qian2', 'Tôi đến Đài Loan là vì muốn tiết kiệm tiền.'],
        ['雖然我很想念家人，可是不能常常回去。', 'sui1 ran2 wo3 hen3 xiang3 nian4 jia1 ren2 ke3 shi4 bu4 neng2 chang2 chang2 hui2 qu4', 'Tuy rất nhớ gia đình nhưng không thể về thường xuyên.'],
        ['機票太貴的話，我就過年不回國。', 'ji1 piao4 tai4 gui4 de5 hua4 wo3 jiu4 guo4 nian2 bu4 hui2 guo2', 'Nếu vé máy bay đắt quá thì Tết tôi không về nước.'],
        ['我一下班就回家做飯。', 'wo3 yi1 xia4 ban1 jiu4 hui2 jia1 zuo4 fan4', 'Vừa tan làm là tôi về nấu cơm ngay.']
      ],
      dialog: [
        ['A', '過年你要回越南嗎？', 'guo4 nian2 ni3 yao4 hui2 yue4 nan2 ma5', 'Tết bạn về Việt Nam không?'],
        ['B', '還沒決定。如果機票不太貴，我就回去。', 'hai2 mei2 jue2 ding4 ru2 guo3 ji1 piao4 bu4 tai4 gui4 wo3 jiu4 hui2 qu4', 'Chưa quyết. Nếu vé không đắt quá thì về.'],
        ['A', '為什麼不一定回去？', 'wei4 shen2 me5 bu4 yi1 ding4 hui2 qu4', 'Sao chưa chắc về?'],
        ['B', '因為我想存錢，所以能省就省。', 'yin1 wei4 wo3 xiang3 cun2 qian2 suo3 yi3 neng2 sheng3 jiu4 sheng3', 'Vì tôi muốn tiết kiệm, nên tiết kiệm được là tiết kiệm.'],
        ['A', '雖然辛苦，但是很值得。', 'sui1 ran2 xin1 ku3 dan4 shi4 hen3 zhi2 de5', 'Tuy vất vả nhưng rất đáng.']
      ],
      reading: {
        title: 'Vì sao tôi đến Đài Loan',
        text: [
          ['我來台灣已經三年了。', 'wo3 lai2 tai2 wan1 yi3 jing1 san1 nian2 le5', 'Tôi đến Đài Loan đã ba năm.'],
          ['因為家裡需要錢，所以我決定來台灣工作。', 'yin1 wei4 jia1 li3 xu1 yao4 qian2 suo3 yi3 wo3 jue2 ding4 lai2 tai2 wan1 gong1 zuo4', 'Vì nhà cần tiền nên tôi quyết định sang Đài Loan làm việc.'],
          ['雖然工作很辛苦，常常要加班，但是同事都對我很好。', 'sui1 ran2 gong1 zuo4 hen3 xin1 ku3 chang2 chang2 yao4 jia1 ban1 dan4 shi4 tong2 shi4 dou1 dui4 wo3 hen3 hao3', 'Tuy công việc vất vả, hay tăng ca, nhưng đồng nghiệp đều tốt với tôi.'],
          ['如果中文說得更好，我就可以找到更好的工作。', 'ru2 guo3 zhong1 wen2 shuo1 de5 geng4 hao3 wo3 jiu4 ke3 yi3 zhao3 dao4 geng4 hao3 de5 gong1 zuo4', 'Nếu nói tiếng Trung tốt hơn, tôi có thể tìm việc tốt hơn.']
        ]
      },
      selfUse: 'Kể lý do bạn học tiếng Trung bằng 因為…所以, thêm một câu 雖然…但是 và một câu 如果…就.'
    },
    {
      id: 'p2s9', title: 'Đang làm gì: 在, 正在, 著', mins: 30,
      goal: 'Mô tả hành động đang diễn ra và trạng thái kéo dài.',
      focus: '著 zhe (nhẹ). 站 zhàn / 坐 zuò / 躺 tǎng.',
      theory: [
        { t: '(正)在 + động từ = đang', b: '我在吃飯 (tôi đang ăn). 他正在開會 (anh ấy đang họp). Phủ định: 沒在.' },
        { t: 'Động từ + 著 = trạng thái kéo dài', b: '門開著 (cửa đang mở), 他坐著 (anh ấy đang ngồi), 牆上掛著照片 (trên tường treo ảnh).' },
        { t: 'Động từ1 + 著 + Động từ2', b: '他笑著說 (anh ấy vừa cười vừa nói), 我站著吃 (tôi đứng ăn).' },
        { t: '一邊…一邊…', b: '我一邊聽音樂一邊做飯 (vừa nghe nhạc vừa nấu ăn).' }
      ],
      vocab: [
        ['在', 'zai4', 'đang', 'tại'],
        ['正在', 'zheng4 zai4', 'đang (nhấn mạnh)', 'chính tại'],
        ['著', 'zhe5', '(trạng thái kéo dài)', 'trước'],
        ['一邊', 'yi1 bian1', 'vừa … vừa', 'nhất biên'],
        ['開會', 'kai1 hui4', 'họp', 'khai hội'],
        ['站', 'zhan4', 'đứng', 'trạm'],
        ['躺', 'tang3', 'nằm', 'thảng'],
        ['笑', 'xiao4', 'cười', 'tiếu'],
        ['哭', 'ku1', 'khóc', 'khốc'],
        ['等', 'deng3', 'đợi', 'đẳng'],
        ['掛', 'gua4', 'treo', 'quải'],
        ['照片', 'zhao4 pian4', 'ảnh', 'chiếu phiến'],
        ['牆', 'qiang2', 'tường', 'tường'],
        ['開著', 'kai1 zhe5', 'đang mở', 'khai trước'],
        ['關著', 'guan1 zhe5', 'đang đóng', 'quan trước'],
        ['洗衣服', 'xi3 yi1 fu2', 'giặt quần áo', 'tẩy y phục']
      ],
      sentences: [
        ['你在做什麼？我在洗衣服。', 'ni3 zai4 zuo4 shen2 me5 wo3 zai4 xi3 yi1 fu2', 'Bạn đang làm gì? Tôi đang giặt đồ.'],
        ['主管正在開會，請等一下。', 'zhu3 guan3 zheng4 zai4 kai1 hui4 qing3 deng3 yi1 xia4', 'Quản lý đang họp, xin đợi chút.'],
        ['門開著，冷氣關著。', 'men2 kai1 zhe5 leng3 qi4 guan1 zhe5', 'Cửa đang mở, máy lạnh đang tắt.'],
        ['牆上掛著我們家的照片。', 'qiang2 shang4 gua4 zhe5 wo3 men5 jia1 de5 zhao4 pian4', 'Trên tường treo ảnh gia đình tôi.'],
        ['他笑著跟我說話。', 'ta1 xiao4 zhe5 gen1 wo3 shuo1 hua4', 'Anh ấy cười nói với tôi.'],
        ['我一邊聽音樂一邊做飯。', 'wo3 yi1 bian1 ting1 yin1 yue4 yi1 bian1 zuo4 fan4', 'Tôi vừa nghe nhạc vừa nấu cơm.'],
        ['孩子躺著看手機，不好。', 'hai2 zi5 tang3 zhe5 kan4 shou3 ji1 bu4 hao3', 'Trẻ nằm xem điện thoại, không tốt.']
      ],
      dialog: [
        ['A', '喂，你在哪裡？在做什麼？', 'wei2 ni3 zai4 na3 li3 zai4 zuo4 shen2 me5', 'Alô, bạn ở đâu? Đang làm gì?'],
        ['B', '我在家，正在洗衣服。', 'wo3 zai4 jia1 zheng4 zai4 xi3 yi1 fu2', 'Tôi ở nhà, đang giặt đồ.'],
        ['A', '阿香呢？', 'a1 xiang1 ne5', 'A Hương đâu?'],
        ['B', '她躺著看電視，一邊看一邊吃東西。', 'ta1 tang3 zhe5 kan4 dian4 shi4 yi1 bian1 kan4 yi1 bian1 chi1 dong1 xi5', 'Cô ấy nằm xem ti vi, vừa xem vừa ăn.'],
        ['A', '哈哈，我等一下過去找你們。', 'ha1 ha1 wo3 deng3 yi1 xia4 guo4 qu4 zhao3 ni3 men5', 'Haha, lát tôi qua tìm các bạn.']
      ],
      selfUse: 'Nhìn quanh phòng và mô tả 5 thứ: cái gì đang mở/đóng, ai đang làm gì.'
    },
    {
      id: 'p2s10', title: 'Chợ đêm và ẩm thực Đài Loan', mins: 30,
      goal: 'Gọi món đặc trưng, nói khẩu vị, yêu cầu ít đá/ít đường.',
      focus: '滷肉飯 lǔròufàn, 小籠包 xiǎolóngbāo, 去冰 qùbīng.',
      theory: [
        { t: 'Gọi trà sữa kiểu Đài', b: 'Lượng đường: 全糖 / 半糖 / 少糖 / 微糖 / 無糖. Đá: 正常冰 / 少冰 / 去冰 / 溫 / 熱. Ví dụ: 一杯珍奶，半糖少冰.' },
        { t: 'Khẩu vị', b: '太鹹 quá mặn, 太甜 quá ngọt, 不要辣 không cay, 小辣 cay nhẹ, 加辣 thêm cay.' },
        { t: '一點 / 一些 / 多一點', b: '加一點辣 (thêm chút cay), 給我多一點醬 (cho nhiều sốt hơn).' }
      ],
      vocab: [
        ['夜市', 'ye4 shi4', 'chợ đêm', 'dạ thị'],
        ['滷肉飯', 'lu3 rou4 fan4', 'cơm thịt kho', 'lỗ nhục phạn'],
        ['小籠包', 'xiao3 long2 bao1', 'tiểu long bao', 'tiểu lung bao'],
        ['牛肉麵', 'niu2 rou4 mian4', 'mì bò', 'ngưu nhục miến'],
        ['雞排', 'ji1 pai2', 'gà rán miếng lớn', 'kê bài'],
        ['蚵仔煎', 'e2 zai3 jian1', 'bánh xèo hàu', 'kha tử tiên', 'tên gốc tiếng Đài ô-á-chian'],
        ['珍奶', 'zhen1 nai3', 'trà sữa trân châu (gọi tắt)', 'trân nãi'],
        ['半糖', 'ban4 tang2', 'nửa đường', 'bán đường'],
        ['少冰', 'shao3 bing1', 'ít đá', 'thiểu băng'],
        ['去冰', 'qu4 bing1', 'không đá', 'khứ băng'],
        ['無糖', 'wu2 tang2', 'không đường', 'vô đường'],
        ['鹹', 'xian2', 'mặn', 'hàm'],
        ['酸', 'suan1', 'chua', 'toan'],
        ['不要辣', 'bu4 yao4 la4', 'không cay', 'bất yếu lạt'],
        ['小辣', 'xiao3 la4', 'cay nhẹ', 'tiểu lạt'],
        ['醬', 'jiang4', 'sốt, tương', 'tương'],
        ['香菜', 'xiang1 cai4', 'rau mùi', 'hương thái'],
        ['排隊', 'pai2 dui4', 'xếp hàng', 'bài đội']
      ],
      sentences: [
        ['一杯珍奶，半糖少冰。', 'yi1 bei1 zhen1 nai3 ban4 tang2 shao3 bing1', 'Một ly trà sữa, nửa đường ít đá.'],
        ['我要一碗滷肉飯，不要香菜。', 'wo3 yao4 yi1 wan3 lu3 rou4 fan4 bu4 yao4 xiang1 cai4', 'Cho tôi một bát cơm thịt kho, không rau mùi.'],
        ['雞排要辣嗎？小辣。', 'ji1 pai2 yao4 la4 ma5 xiao3 la4', 'Gà rán có cay không? Cay nhẹ.'],
        ['這家小籠包很有名，要排隊。', 'zhe4 jia1 xiao3 long2 bao1 hen3 you3 ming2 yao4 pai2 dui4', 'Tiệm tiểu long bao này nổi tiếng, phải xếp hàng.'],
        ['有一點太鹹了。', 'you3 yi1 dian3 tai4 xian2 le5', 'Hơi mặn quá.'],
        ['可以多給我一點醬嗎？', 'ke3 yi3 duo1 gei3 wo3 yi1 dian3 jiang4 ma5', 'Cho tôi thêm chút sốt được không?'],
        ['夜市的東西又便宜又好吃。', 'ye4 shi4 de5 dong1 xi5 you4 pian2 yi2 you4 hao3 chi1', 'Đồ ở chợ đêm vừa rẻ vừa ngon.', '又…又… = vừa… vừa…']
      ],
      dialog: [
        ['Chủ', '要喝什麼？', 'yao4 he1 shen2 me5', 'Uống gì?'],
        ['Khách', '一杯珍奶，中杯。', 'yi1 bei1 zhen1 nai3 zhong1 bei1', 'Một trà sữa trân châu, cỡ vừa.'],
        ['Chủ', '甜度冰塊？', 'tian2 du4 bing1 kuai4', 'Đường đá thế nào?'],
        ['Khách', '微糖去冰。', 'wei2 tang2 qu4 bing1', 'Ít đường không đá.'],
        ['Chủ', '好，五十五塊，等一下喔。', 'hao3 wu3 shi2 wu3 kuai4 deng3 yi1 xia4 o5', 'Được, 55 đồng, đợi chút nhé.']
      ],
      reading: {
        title: 'Đi chợ đêm',
        text: [
          ['台灣的夜市很有名，每個城市都有。', 'tai2 wan1 de5 ye4 shi4 hen3 you3 ming2 mei3 ge5 cheng2 shi4 dou1 you3', 'Chợ đêm Đài Loan rất nổi tiếng, thành phố nào cũng có.'],
          ['晚上六點以後，夜市就很熱鬧。', 'wan3 shang4 liu4 dian3 yi3 hou4 ye4 shi4 jiu4 hen3 re4 nao4', 'Sau 6 giờ tối, chợ đêm rất náo nhiệt.'],
          ['我最喜歡吃雞排和蚵仔煎，然後喝一杯珍珠奶茶。', 'wo3 zui4 xi3 huan1 chi1 ji1 pai2 han4 e2 zai3 jian1 ran2 hou4 he1 yi1 bei1 zhen1 zhu1 nai3 cha2', 'Tôi thích nhất gà rán và bánh hàu, rồi uống một ly trà sữa.'],
          ['雖然人很多，要排隊，但是東西又便宜又好吃。', 'sui1 ran2 ren2 hen3 duo1 yao4 pai2 dui4 dan4 shi4 dong1 xi5 you4 pian2 yi2 you4 hao3 chi1', 'Tuy đông, phải xếp hàng, nhưng đồ vừa rẻ vừa ngon.']
        ]
      },
      selfUse: 'Gọi món và đồ uống theo đúng khẩu vị của bạn (đường, đá, cay), rồi kể món Đài Loan bạn thích nhất.'
    },
    {
      id: 'p2s11', title: 'Lễ Tết và văn hoá Đài Loan', mins: 30,
      goal: 'Nói về Tết, lì xì, Trung thu, Đoan ngọ; chúc Tết đúng cách.',
      focus: '農曆 nónglì, 紅包 hóngbāo, 拜拜 bàibài.',
      theory: [
        { t: 'Lễ lớn trong năm', b: '農曆新年/過年 Tết âm (giống Việt Nam) · 元宵節 rằm tháng Giêng · 清明節 Thanh minh · 端午節 Đoan ngọ (ăn 粽子, đua thuyền rồng) · 中秋節 Trung thu (ăn 月餅, nướng BBQ) · 雙十節 Quốc khánh 10/10.' },
        { t: 'Câu chúc', b: '新年快樂 · 恭喜發財 · 身體健康 · 萬事如意 · 中秋節快樂 · 生日快樂.' },
        { t: '祝 + người + lời chúc', b: '祝你新年快樂！ 祝大家身體健康！' },
        { t: '拜拜', b: 'Người Đài hay 拜拜 (cúng, thắp hương) ở chùa miếu và trước cửa hàng vào mùng 2 và 16 âm (做牙).' }
      ],
      vocab: [
        ['農曆', 'nong2 li4', 'âm lịch', 'nông lịch'],
        ['過年', 'guo4 nian2', 'ăn Tết', 'quá niên'],
        ['新年快樂', 'xin1 nian2 kuai4 le4', 'chúc mừng năm mới', 'tân niên khoái lạc'],
        ['恭喜發財', 'gong1 xi3 fa1 cai2', 'cung hỷ phát tài', 'cung hỷ phát tài'],
        ['紅包', 'hong2 bao1', 'lì xì', 'hồng bao'],
        ['年夜飯', 'nian2 ye4 fan4', 'bữa tất niên', 'niên dạ phạn'],
        ['中秋節', 'zhong1 qiu1 jie2', 'Tết Trung thu', 'trung thu tiết'],
        ['月餅', 'yue4 bing3', 'bánh trung thu', 'nguyệt bính'],
        ['烤肉', 'kao3 rou4', 'nướng thịt', 'khảo nhục'],
        ['端午節', 'duan1 wu3 jie2', 'Tết Đoan ngọ', 'đoan ngọ tiết'],
        ['粽子', 'zong4 zi5', 'bánh ú (bánh chưng nhỏ)', 'tống tử'],
        ['拜拜', 'bai4 bai4', 'cúng, thắp hương', 'bái bái'],
        ['廟', 'miao4', 'miếu, chùa', 'miếu'],
        ['祝', 'zhu4', 'chúc', 'chúc'],
        ['身體健康', 'shen1 ti3 jian4 kang1', 'sức khoẻ dồi dào', 'thân thể kiện khang'],
        ['放鞭炮', 'fang4 bian1 pao4', 'đốt pháo', 'phóng tiên pháo'],
        ['習慣', 'xi2 guan4', 'thói quen; quen', 'tập quán']
      ],
      sentences: [
        ['祝你新年快樂，恭喜發財！', 'zhu4 ni3 xin1 nian2 kuai4 le4 gong1 xi3 fa1 cai2', 'Chúc bạn năm mới vui vẻ, phát tài!'],
        ['過年的時候，老闆會給我們紅包。', 'guo4 nian2 de5 shi2 hou4 lao3 ban3 hui4 gei3 wo3 men5 hong2 bao1', 'Dịp Tết, sếp sẽ lì xì cho chúng tôi.'],
        ['台灣人中秋節喜歡烤肉。', 'tai2 wan1 ren2 zhong1 qiu1 jie2 xi3 huan1 kao3 rou4', 'Người Đài Loan Trung thu thích nướng thịt.'],
        ['端午節要吃粽子。', 'duan1 wu3 jie2 yao4 chi1 zong4 zi5', 'Tết Đoan ngọ phải ăn bánh ú.'],
        ['越南也過農曆新年，跟台灣一樣。', 'yue4 nan2 ye3 guo4 nong2 li4 xin1 nian2 gen1 tai2 wan1 yi1 yang4', 'Việt Nam cũng ăn Tết âm, giống Đài Loan.'],
        ['很多台灣人初一會去廟裡拜拜。', 'hen3 duo1 tai2 wan1 ren2 chu1 yi1 hui4 qu4 miao4 li3 bai4 bai4', 'Nhiều người Đài mùng 1 đi chùa thắp hương.'],
        ['我已經習慣台灣的生活了。', 'wo3 yi3 jing1 xi2 guan4 tai2 wan1 de5 sheng1 huo2 le5', 'Tôi đã quen cuộc sống ở Đài Loan rồi.']
      ],
      dialog: [
        ['A', '過年你們公司放幾天假？', 'guo4 nian2 ni3 men5 gong1 si1 fang4 ji3 tian1 jia4', 'Tết công ty bạn nghỉ mấy ngày?'],
        ['B', '放五天。你呢？要回越南嗎？', 'fang4 wu3 tian1 ni3 ne5 yao4 hui2 yue4 nan2 ma5', 'Nghỉ 5 ngày. Bạn thì sao? Có về Việt Nam không?'],
        ['A', '不回去，機票太貴了。我跟朋友一起吃年夜飯。', 'bu4 hui2 qu4 ji1 piao4 tai4 gui4 le5 wo3 gen1 peng2 you3 yi1 qi3 chi1 nian2 ye4 fan4', 'Không, vé đắt quá. Tôi ăn tất niên với bạn bè.'],
        ['B', '那祝你新年快樂，恭喜發財！', 'na4 zhu4 ni3 xin1 nian2 kuai4 le4 gong1 xi3 fa1 cai2', 'Vậy chúc bạn năm mới vui vẻ, phát tài!'],
        ['A', '謝謝，也祝你身體健康！', 'xie4 xie5 ye3 zhu4 ni3 shen1 ti3 jian4 kang1', 'Cảm ơn, cũng chúc bạn sức khoẻ!']
      ],
      selfUse: 'Kể Tết ở Việt Nam có gì (3 câu) và so sánh với Tết ở Đài Loan (2 câu).'
    },
    {
      id: 'p2s12', title: 'Đọc hiểu 200 chữ · Tổng kết A2', mins: 30,
      goal: 'Đọc bài 200 chữ hiểu ý chính (tra từ không quá 5 lần); nói 10 phút về chủ đề quen thuộc.',
      focus: 'Đọc to cả bài giữ đúng thanh điệu, ngắt câu đúng dấu phẩy.',
      theory: [
        { t: 'Cách đọc bài dài', b: '1) Đọc lướt toàn bài, đoán ý chính. 2) Gạch từ không biết, chỉ tra nếu cản trở hiểu. 3) Nghe TTS rồi đọc nhại từng câu. 4) Tóm tắt lại bằng 3 câu của bạn.' },
        { t: 'Tiêu chí qua giai đoạn 2', b: 'Đọc bài 200 chữ hiểu ý chính · Nói chuyện 10 phút với người bản xứ/gia sư về chủ đề quen · Làm đề thử TOCFL Band A đạt A2.' }
      ],
      vocab: [
        ['生活', 'sheng1 huo2', 'cuộc sống', 'sinh hoạt'],
        ['適應', 'shi4 ying4', 'thích nghi', 'thích ứng'],
        ['語言', 'yu3 yan2', 'ngôn ngữ', 'ngữ ngôn'],
        ['困難', 'kun4 nan2', 'khó khăn', 'khốn nan'],
        ['幫助', 'bang1 zhu4', 'giúp đỡ', 'bang trợ'],
        ['進步', 'jin4 bu4', 'tiến bộ', 'tiến bộ'],
        ['機會', 'ji1 hui4', 'cơ hội', 'cơ hội'],
        ['經驗', 'jing1 yan4', 'kinh nghiệm', 'kinh nghiệm'],
        ['未來', 'wei4 lai2', 'tương lai', 'vị lai'],
        ['計畫', 'ji4 hua4', 'kế hoạch', 'kế hoạch'],
        ['目標', 'mu4 biao1', 'mục tiêu', 'mục tiêu'],
        ['相信', 'xiang1 xin4', 'tin tưởng', 'tương tín'],
        ['繼續', 'ji4 xu4', 'tiếp tục', 'kế tục'],
        ['成功', 'cheng2 gong1', 'thành công', 'thành công']
      ],
      sentences: [
        ['剛來台灣的時候，我什麼都聽不懂。', 'gang1 lai2 tai2 wan1 de5 shi2 hou4 wo3 shen2 me5 dou1 ting1 bu4 dong3', 'Lúc mới đến Đài Loan, tôi chẳng hiểu gì.'],
        ['語言是最大的困難。', 'yu3 yan2 shi4 zui4 da4 de5 kun4 nan2', 'Ngôn ngữ là khó khăn lớn nhất.'],
        ['同事常常幫助我，所以我進步很快。', 'tong2 shi4 chang2 chang2 bang1 zhu4 wo3 suo3 yi3 wo3 jin4 bu4 hen3 kuai4', 'Đồng nghiệp hay giúp tôi, nên tôi tiến bộ nhanh.'],
        ['我的目標是通過華語考試。', 'wo3 de5 mu4 biao1 shi4 tong1 guo4 hua2 yu3 kao3 shi4', 'Mục tiêu của tôi là đỗ kỳ thi TOCFL.'],
        ['我相信只要繼續努力，就會成功。', 'wo3 xiang1 xin4 zhi3 yao4 ji4 xu4 nu3 li4 jiu4 hui4 cheng2 gong1', 'Tôi tin chỉ cần tiếp tục cố gắng sẽ thành công.']
      ],
      reading: {
        title: 'Cuộc sống của tôi ở Đài Loan (khoảng 200 chữ)',
        text: [
          ['我叫阿強，來自越南河內。', 'wo3 jiao4 a1 qiang2 lai2 zi4 yue4 nan2 he2 nei4', 'Tôi tên A Cường, đến từ Hà Nội, Việt Nam.'],
          ['三年前，我來台灣工作，現在在桃園的一家工廠上班。', 'san1 nian2 qian2 wo3 lai2 tai2 wan1 gong1 zuo4 xian4 zai4 zai4 tao2 yuan2 de5 yi1 jia1 gong1 chang3 shang4 ban1', 'Ba năm trước tôi sang Đài Loan làm việc, nay làm ở một nhà máy tại Đào Viên.'],
          ['剛來的時候，我一句中文都不會說，什麼都聽不懂，覺得很困難。', 'gang1 lai2 de5 shi2 hou4 wo3 yi1 ju4 zhong1 wen2 dou1 bu4 hui4 shuo1 shen2 me5 dou1 ting1 bu4 dong3 jue2 de5 hen3 kun4 nan2', 'Lúc mới đến, tôi không nói được câu tiếng Trung nào, chẳng hiểu gì, thấy rất khó.'],
          ['後來，我每天晚上學三十分鐘，同事也常常幫助我。', 'hou4 lai2 wo3 mei3 tian1 wan3 shang4 xue2 san1 shi2 fen1 zhong1 tong2 shi4 ye3 chang2 chang2 bang1 zhu4 wo3', 'Sau đó, mỗi tối tôi học 30 phút, đồng nghiệp cũng hay giúp.'],
          ['現在我已經可以自己去銀行、看醫生，也可以跟老闆聊天了。', 'xian4 zai4 wo3 yi3 jing1 ke3 yi3 zi4 ji3 qu4 yin2 hang2 kan4 yi1 sheng1 ye3 ke3 yi3 gen1 lao3 ban3 liao2 tian1 le5', 'Giờ tôi đã tự đi ngân hàng, khám bệnh, và nói chuyện với sếp được.'],
          ['雖然工作很辛苦，但是我覺得很值得，因為我可以存錢給家人。', 'sui1 ran2 gong1 zuo4 hen3 xin1 ku3 dan4 shi4 wo3 jue2 de5 hen3 zhi2 de5 yin1 wei4 wo3 ke3 yi3 cun2 qian2 gei3 jia1 ren2', 'Tuy công việc vất vả nhưng tôi thấy đáng, vì có thể tiết kiệm tiền cho gia đình.'],
          ['我的目標是通過華語考試，以後找一個更好的工作。', 'wo3 de5 mu4 biao1 shi4 tong1 guo4 hua2 yu3 kao3 shi4 yi3 hou4 zhao3 yi1 ge5 geng4 hao3 de5 gong1 zuo4', 'Mục tiêu của tôi là đỗ TOCFL A2, sau này tìm việc tốt hơn.'],
          ['我相信，只要繼續努力，未來一定會更好。', 'wo3 xiang1 xin4 zhi3 yao4 ji4 xu4 nu3 li4 wei4 lai2 yi1 ding4 hui4 geng4 hao3', 'Tôi tin chỉ cần tiếp tục cố gắng, tương lai nhất định tốt hơn.']
        ]
      },
      selfUse: 'MỐC QUAN TRỌNG: ghi âm 2 phút kể về cuộc sống của bạn ở Đài Loan, không nhìn bài. So với bản ghi ở cuối giai đoạn 1.',
      milestone: true
    }
  ]
});
