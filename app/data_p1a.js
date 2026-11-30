/* Giai đoạn 1 (A1) · buổi 1–9 */
window.COURSE = window.COURSE || [];
COURSE.push({
  id: 'p1', short: 'GĐ 1', title: 'Giai đoạn 1 · Sơ cấp 1, hướng tới TOCFL Level 1 (32 tuần)',
  desc: 'Theo 當代中文課程 quyển 1, 15 bài, mỗi bài 2 tuần. Mỗi buổi trong app là buổi MỞ ĐẦU của một bài: từ lõi, hội thoại, chấm điểm nói. Các ngày còn lại trong tuần học theo kế hoạch tuần và sách. Từ bài 4 nên bật ẩn pinyin.',
  sessions: [
    {
      id: 'p1s1', title: 'Chào hỏi và giới thiệu tên', mins: 30,
      goal: 'Chào, hỏi tên, trả lời tên; dùng 是, 嗎, 呢, 也.',
      focus: '你好 đọc ní hǎo (3+3). 嗎 và 呢 đọc nhẹ ở cuối câu.',
      theory: [
        { t: 'Trật tự câu giống tiếng Việt', b: 'Chủ ngữ + động từ + tân ngữ: 我是學生 = Tôi là học sinh. Khác tiếng Việt: tính từ và từ sở hữu đứng TRƯỚC danh từ: 我的名字 (tên của tôi), 好朋友 (bạn tốt).' },
        { t: 'Câu hỏi với 嗎 và 呢', b: 'Thêm 嗎 vào cuối câu kể để thành câu hỏi: 你是學生嗎？\n呢 dùng hỏi lại ngắn: 我很好，你呢？ (Tôi khỏe, còn bạn?)' },
        { t: '也 = cũng', b: '也 đứng sau chủ ngữ, trước động từ: 我也是學生。 Không nói 我是學生也.' },
        { t: 'Hán Việt', b: '學生 học sinh · 老師 lão sư · 名字 danh tự · 朋友 bằng hữu. Tận dụng để nhớ nhanh.' }
      ],
      vocab: [
        ['你好', 'ni3 hao3', 'xin chào', 'nễ hảo'],
        ['您好', 'nin2 hao3', 'chào (kính trọng)', 'nâm hảo', '您 dùng với người lớn tuổi, khách hàng'],
        ['早安', 'zao3 an1', 'chào buổi sáng', 'tảo an', 'rất thông dụng ở Đài Loan'],
        ['晚安', 'wan3 an1', 'chúc ngủ ngon', 'vãn an'],
        ['我', 'wo3', 'tôi', 'ngã'],
        ['你', 'ni3', 'bạn', 'nễ'],
        ['他', 'ta1', 'anh ấy', 'tha', '她 = cô ấy, đọc giống'],
        ['叫', 'jiao4', 'gọi, tên là', 'khiếu'],
        ['名字', 'ming2 zi5', 'tên', 'danh tự'],
        ['什麼', 'shen2 me5', 'gì, cái gì', 'thập ma'],
        ['是', 'shi4', 'là', 'thị'],
        ['朋友', 'peng2 you3', 'bạn bè', 'bằng hữu'],
        ['老師', 'lao3 shi1', 'giáo viên', 'lão sư'],
        ['學生', 'xue2 sheng1', 'học sinh', 'học sinh'],
        ['請問', 'qing3 wen4', 'xin hỏi', 'thỉnh vấn'],
        ['的', 'de5', 'của (sở hữu)', 'đích', '我的 = của tôi']
      ],
      sentences: [
        ['你好，我叫阿明。', 'ni3 hao3 wo3 jiao4 a1 ming2', 'Chào bạn, tôi tên là A Minh.'],
        ['你叫什麼名字？', 'ni3 jiao4 shen2 me5 ming2 zi5', 'Bạn tên là gì?'],
        ['我姓陳，叫陳美玲。', 'wo3 xing4 chen2 jiao4 chen2 mei3 ling2', 'Tôi họ Trần, tên Trần Mỹ Linh.', '姓 = họ'],
        ['你好嗎？', 'ni3 hao3 ma5', 'Bạn khỏe không?'],
        ['我很好，你呢？', 'wo3 hen3 hao3 ni3 ne5', 'Tôi khỏe, còn bạn?'],
        ['我也很好。', 'wo3 ye3 hen3 hao3', 'Tôi cũng khỏe.'],
        ['他是我的朋友。', 'ta1 shi4 wo3 de5 peng2 you3', 'Anh ấy là bạn của tôi.'],
        ['你是老師嗎？不是，我是學生。', 'ni3 shi4 lao3 shi1 ma5 bu4 shi4 wo3 shi4 xue2 sheng1', 'Bạn là giáo viên à? Không, tôi là học sinh.']
      ],
      dialog: [
        ['A', '早安！你好嗎？', 'zao3 an1 ni3 hao3 ma5', 'Chào buổi sáng! Bạn khỏe không?'],
        ['B', '我很好，你呢？', 'wo3 hen3 hao3 ni3 ne5', 'Tôi khỏe, còn bạn?'],
        ['A', '我也很好。請問你叫什麼名字？', 'wo3 ye3 hen3 hao3 qing3 wen4 ni3 jiao4 shen2 me5 ming2 zi5', 'Tôi cũng khỏe. Xin hỏi bạn tên gì?'],
        ['B', '我叫阿香。你呢？', 'wo3 jiao4 a1 xiang1 ni3 ne5', 'Tôi tên A Hương. Còn bạn?'],
        ['A', '我叫阿明。他是我的朋友，小王。', 'wo3 jiao4 a1 ming2 ta1 shi4 wo3 de5 peng2 you3 xiao3 wang2', 'Tôi tên A Minh. Đây là bạn tôi, Tiểu Vương.'],
        ['B', '你好，小王！', 'ni3 hao3 xiao3 wang2', 'Chào Tiểu Vương!']
      ],
      selfUse: 'Nói to: "你好，我叫 [tên bạn]。" và hỏi một người tưởng tượng tên gì. Dùng tên tiếng Việt của bạn cũng được.'
    },
    {
      id: 'p1s2', title: 'Quốc tịch và ngôn ngữ', mins: 30,
      goal: 'Nói mình là người Việt Nam, hỏi quốc tịch, nói biết/không biết tiếng; nhờ nói chậm.',
      focus: '越南 yuè nán: ü chu môi. 會 huì: ui = uây.',
      theory: [
        { t: 'Nước + 人 = người nước đó', b: '越南 + 人 = 越南人 (người Việt Nam); 台灣人 (người Đài Loan); 美國人 (người Mỹ). Nước + 文/話 = tiếng: 中文, 越南文, 英文; 台語 = tiếng Đài (Mân Nam).' },
        { t: '會 = biết (kỹ năng)', b: '會 + động từ: 我會說中文 (tôi biết nói tiếng Trung). Phủ định: 不會. Hỏi: 你會說中文嗎？ hoặc 你會不會說中文？' },
        { t: '一點 = một chút', b: 'Đứng sau động từ/tính từ: 說一點 (nói một chút), 慢一點 (chậm một chút). 請 + câu = làm ơn.' },
        { t: '聽不懂 / 聽得懂', b: '聽不懂 = nghe không hiểu; 聽得懂 = nghe hiểu. Cấu trúc này gặp rất nhiều ở giai đoạn sau.' }
      ],
      vocab: [
        ['越南', 'yue4 nan2', 'Việt Nam', 'Việt Nam'],
        ['越南人', 'yue4 nan2 ren2', 'người Việt Nam', 'Việt Nam nhân'],
        ['台灣', 'tai2 wan1', 'Đài Loan', 'Đài Loan'],
        ['台灣人', 'tai2 wan1 ren2', 'người Đài Loan', 'Đài Loan nhân'],
        ['哪', 'na3', 'nào', 'na'],
        ['國', 'guo2', 'nước, quốc gia', 'quốc', '哪國人 = người nước nào'],
        ['會', 'hui4', 'biết (làm)', 'hội'],
        ['說', 'shuo1', 'nói', 'thuyết'],
        ['中文', 'zhong1 wen2', 'tiếng Trung', 'Trung văn'],
        ['越南文', 'yue4 nan2 wen2', 'tiếng Việt', 'Việt Nam văn', 'cũng nói 越南話'],
        ['英文', 'ying1 wen2', 'tiếng Anh', 'Anh văn'],
        ['台語', 'tai2 yu3', 'tiếng Đài (Mân Nam)', 'Đài ngữ'],
        ['一點', 'yi1 dian3', 'một chút', 'nhất điểm'],
        ['懂', 'dong3', 'hiểu', 'đổng'],
        ['聽', 'ting1', 'nghe', 'thính'],
        ['慢', 'man4', 'chậm', 'mạn'],
        ['再', 'zai4', 'lại, nữa', 'tái'],
        ['一次', 'yi1 ci4', 'một lần', 'nhất thứ']
      ],
      sentences: [
        ['我是越南人。', 'wo3 shi4 yue4 nan2 ren2', 'Tôi là người Việt Nam.'],
        ['你是哪國人？', 'ni3 shi4 na3 guo2 ren2', 'Bạn là người nước nào?'],
        ['你會說中文嗎？', 'ni3 hui4 shuo1 zhong1 wen2 ma5', 'Bạn biết nói tiếng Trung không?'],
        ['我會說一點。', 'wo3 hui4 shuo1 yi1 dian3', 'Tôi biết nói một chút.'],
        ['請說慢一點。', 'qing3 shuo1 man4 yi1 dian3', 'Làm ơn nói chậm một chút.'],
        ['請再說一次。', 'qing3 zai4 shuo1 yi1 ci4', 'Làm ơn nói lại một lần.'],
        ['我聽不懂。', 'wo3 ting1 bu4 dong3', 'Tôi nghe không hiểu.'],
        ['他不會說越南文。', 'ta1 bu4 hui4 shuo1 yue4 nan2 wen2', 'Anh ấy không biết nói tiếng Việt.']
      ],
      dialog: [
        ['A', '你是台灣人嗎？', 'ni3 shi4 tai2 wan1 ren2 ma5', 'Bạn là người Đài Loan à?'],
        ['B', '不是，我是越南人。', 'bu4 shi4 wo3 shi4 yue4 nan2 ren2', 'Không, tôi là người Việt Nam.'],
        ['A', '你會說中文嗎？', 'ni3 hui4 shuo1 zhong1 wen2 ma5', 'Bạn biết nói tiếng Trung không?'],
        ['B', '會一點。請說慢一點。', 'hui4 yi1 dian3 qing3 shuo1 man4 yi1 dian3', 'Biết một chút. Làm ơn nói chậm thôi.'],
        ['A', '好。你會說台語嗎？', 'hao3 ni3 hui4 shuo1 tai2 yu3 ma5', 'Được. Bạn biết nói tiếng Đài không?'],
        ['B', '不會，我聽不懂。', 'bu4 hui4 wo3 ting1 bu4 dong3', 'Không, tôi nghe không hiểu.']
      ],
      selfUse: 'Nói 3 câu về bạn: là người nước nào, biết nói tiếng gì, không biết tiếng gì.'
    },
    {
      id: 'p1s3', title: 'Số đếm, tuổi và số điện thoại', mins: 30,
      goal: 'Đếm 0–100, hỏi tuổi, đọc số điện thoại.',
      focus: '四 sì (s lưỡi phẳng) ≠ 十 shí (cong lưỡi, thanh 2). 二 èr cong lưỡi.',
      theory: [
        { t: 'Số từ 11 đến 99', b: 'Ghép như tiếng Việt: 11 = 十一, 20 = 二十, 25 = 二十五, 99 = 九十九. 100 = 一百. Không có "mươi, lăm, mốt".' },
        { t: '二 và 兩', b: 'Đếm số, số điện thoại dùng 二 (èr). Khi đi với lượng từ dùng 兩 (liǎng): 兩個人 (hai người), 兩點 (2 giờ). Trong điện thoại, 1 thường đọc yāo.' },
        { t: 'Hỏi tuổi', b: 'Trẻ em: 你幾歲？ Người lớn: 你今年多大？ hoặc 你幾歲？ (thân mật). Trả lời: 我二十五歲。' },
        { t: '幾 và 多少', b: '幾 hỏi số nhỏ (dưới 10, phải có lượng từ): 幾個？幾歲？ 多少 hỏi số lớn hoặc không rõ: 多少錢？ 電話號碼是多少？' }
      ],
      vocab: [
        ['零', 'ling2', 'không (0)', 'linh'],
        ['一', 'yi1', 'một', 'nhất'],
        ['二', 'er4', 'hai', 'nhị'],
        ['三', 'san1', 'ba', 'tam'],
        ['四', 'si4', 'bốn', 'tứ'],
        ['五', 'wu3', 'năm', 'ngũ'],
        ['六', 'liu4', 'sáu', 'lục'],
        ['七', 'qi1', 'bảy', 'thất'],
        ['八', 'ba1', 'tám', 'bát'],
        ['九', 'jiu3', 'chín', 'cửu'],
        ['十', 'shi2', 'mười', 'thập'],
        ['百', 'bai3', 'trăm', 'bách'],
        ['兩', 'liang3', 'hai (trước lượng từ)', 'lưỡng'],
        ['幾', 'ji3', 'mấy', 'kỷ'],
        ['歲', 'sui4', 'tuổi', 'tuế'],
        ['多少', 'duo1 shao3', 'bao nhiêu', 'đa thiểu'],
        ['電話', 'dian4 hua4', 'điện thoại', 'điện thoại'],
        ['號碼', 'hao4 ma3', 'số (mã số)', 'hiệu mã'],
        ['今年', 'jin1 nian2', 'năm nay', 'kim niên']
      ],
      sentences: [
        ['你今年幾歲？', 'ni3 jin1 nian2 ji3 sui4', 'Năm nay bạn bao nhiêu tuổi?'],
        ['我二十五歲。', 'wo3 er4 shi2 wu3 sui4', 'Tôi 25 tuổi.'],
        ['你的電話號碼是多少？', 'ni3 de5 dian4 hua4 hao4 ma3 shi4 duo1 shao3', 'Số điện thoại của bạn là bao nhiêu?'],
        ['零九一二，三四五，六七八。', 'ling2 jiu3 yi1 er4 san1 si4 wu3 liu4 qi1 ba1', '0912-345-678.', 'số 1 trong điện thoại có thể đọc yāo'],
        ['我家有兩個人。', 'wo3 jia1 you3 liang3 ge5 ren2', 'Nhà tôi có hai người.'],
        ['四十四，十四，十。', 'si4 shi2 si4 shi2 si4 shi2', '44, 14, 10.', 'luyện s / sh'],
        ['一百塊。', 'yi1 bai3 kuai4', 'Một trăm đồng.']
      ],
      dialog: [
        ['A', '你今年幾歲？', 'ni3 jin1 nian2 ji3 sui4', 'Năm nay bạn bao nhiêu tuổi?'],
        ['B', '我二十八歲。你呢？', 'wo3 er4 shi2 ba1 sui4 ni3 ne5', 'Tôi 28 tuổi. Còn bạn?'],
        ['A', '我三十歲。你的電話號碼是多少？', 'wo3 san1 shi2 sui4 ni3 de5 dian4 hua4 hao4 ma3 shi4 duo1 shao3', 'Tôi 30. Số điện thoại bạn là gì?'],
        ['B', '零九八七，六五四，三二一。', 'ling2 jiu3 ba1 qi1 liu4 wu3 si4 san1 er4 yi1', '0987-654-321.']
      ],
      selfUse: 'Đọc to số điện thoại thật của bạn và tuổi của bạn bằng tiếng Trung.'
    },
    {
      id: 'p1s4', title: 'Gia đình', mins: 30,
      goal: 'Giới thiệu người trong gia đình; dùng 有/沒有, lượng từ 個, 和, 誰.',
      focus: '姐姐 jiějie, 弟弟 dìdi: âm thứ hai đọc nhẹ. 誰 shéi.',
      theory: [
        { t: '有 / 沒有', b: '有 = có; phủ định là 沒有 (KHÔNG dùng 不有). 我有一個哥哥。我沒有孩子。 Hỏi: 你有孩子嗎？' },
        { t: 'Lượng từ', b: 'Số + lượng từ + danh từ. 個 (ge) là lượng từ chung cho người và vật: 三個人, 一個弟弟. Đếm người trong nhà dùng 口: 我家有四口人。' },
        { t: '和 = và', b: '和 (hàn, cũng đọc hé) nối danh từ: 爸爸和媽媽. Không nối hai câu như "và" tiếng Việt.' },
        { t: 'Bỏ 的 với người thân', b: '我媽媽 = 我的媽媽. Với người thân và nơi quen thuộc (我家, 我們公司), 的 thường bỏ.' }
      ],
      vocab: [
        ['家', 'jia1', 'nhà, gia đình', 'gia'],
        ['家人', 'jia1 ren2', 'người nhà', 'gia nhân'],
        ['爸爸', 'ba4 ba5', 'bố', 'ba'],
        ['媽媽', 'ma1 ma5', 'mẹ', 'ma'],
        ['哥哥', 'ge1 ge5', 'anh trai', 'ca'],
        ['姐姐', 'jie3 jie5', 'chị gái', 'tỷ'],
        ['弟弟', 'di4 di5', 'em trai', 'đệ'],
        ['妹妹', 'mei4 mei5', 'em gái', 'muội'],
        ['先生', 'xian1 sheng1', 'chồng; ông, ngài', 'tiên sinh', '陳先生 = ông Trần'],
        ['太太', 'tai4 tai5', 'vợ; bà', 'thái thái'],
        ['孩子', 'hai2 zi5', 'con cái', 'hài tử'],
        ['兒子', 'er2 zi5', 'con trai', 'nhi tử'],
        ['女兒', 'nv3 er2', 'con gái', 'nữ nhi'],
        ['有', 'you3', 'có', 'hữu'],
        ['沒有', 'mei2 you3', 'không có', 'một hữu'],
        ['個', 'ge5', 'cái, người (lượng từ)', 'cá'],
        ['和', 'han4', 'và', 'hòa', 'Đài Loan đọc hàn, đại lục hé'],
        ['誰', 'shei2', 'ai', 'thùy'],
        ['這', 'zhe4', 'này, đây', 'giá'],
        ['那', 'na4', 'kia, đó', 'na']
      ],
      sentences: [
        ['你家有幾個人？', 'ni3 jia1 you3 ji3 ge5 ren2', 'Nhà bạn có mấy người?'],
        ['我家有四口人：爸爸、媽媽、哥哥和我。', 'wo3 jia1 you3 si4 kou3 ren2 ba4 ba5 ma1 ma5 ge1 ge5 han4 wo3', 'Nhà tôi có bốn người: bố, mẹ, anh trai và tôi.'],
        ['我有一個女兒。', 'wo3 you3 yi1 ge5 nv3 er2', 'Tôi có một con gái.'],
        ['我沒有孩子。', 'wo3 mei2 you3 hai2 zi5', 'Tôi không có con.'],
        ['這是我媽媽。', 'zhe4 shi4 wo3 ma1 ma5', 'Đây là mẹ tôi.'],
        ['他是誰？他是我先生。', 'ta1 shi4 shei2 ta1 shi4 wo3 xian1 sheng1', 'Anh ấy là ai? Là chồng tôi.'],
        ['你有哥哥嗎？沒有，我有一個弟弟。', 'ni3 you3 ge1 ge5 ma5 mei2 you3 wo3 you3 yi1 ge5 di4 di5', 'Bạn có anh trai không? Không, tôi có một em trai.']
      ],
      dialog: [
        ['A', '這是你的家人嗎？', 'zhe4 shi4 ni3 de5 jia1 ren2 ma5', 'Đây là gia đình bạn à?'],
        ['B', '對。這是我爸爸和媽媽。', 'dui4 zhe4 shi4 wo3 ba4 ba5 han4 ma1 ma5', 'Đúng. Đây là bố và mẹ tôi.'],
        ['A', '那是誰？', 'na4 shi4 shei2', 'Kia là ai?'],
        ['B', '那是我妹妹。她今年十八歲。', 'na4 shi4 wo3 mei4 mei5 ta1 jin1 nian2 shi2 ba1 sui4', 'Đó là em gái tôi. Năm nay em 18 tuổi.'],
        ['A', '你有孩子嗎？', 'ni3 you3 hai2 zi5 ma5', 'Bạn có con chưa?'],
        ['B', '有，我有一個兒子。', 'you3 wo3 you3 yi1 ge5 er2 zi5', 'Có, tôi có một con trai.']
      ],
      selfUse: 'Giới thiệu gia đình thật của bạn: nhà có mấy người, gồm ai.'
    },
    {
      id: 'p1s5', title: 'Nghề nghiệp và nơi làm việc', mins: 30,
      goal: 'Nói nghề nghiệp, nơi làm; dùng 在 + địa điểm + động từ.',
      focus: '工作 gōngzuò: ong = ung, uo = uô. 廠 chǎng cong lưỡi.',
      theory: [
        { t: '在 + nơi + động từ', b: 'Nơi chốn đứng TRƯỚC động từ: 我在工廠工作 (Tôi làm việc ở nhà máy). Tiếng Việt nói ngược: làm việc ở nhà máy.' },
        { t: 'Hỏi nghề', b: '你做什麼工作？ (Bạn làm nghề gì?) Trả lời: 我是看護 / 我在公司上班.' },
        { t: '上班 / 下班', b: '上班 = đi làm, 下班 = tan làm. 上 và 下 còn dùng cho 上課/下課 (vào/tan học).' }
      ],
      vocab: [
        ['工作', 'gong1 zuo4', 'công việc; làm việc', 'công tác'],
        ['做', 'zuo4', 'làm', 'tố'],
        ['公司', 'gong1 si1', 'công ty', 'công ty'],
        ['工廠', 'gong1 chang3', 'nhà máy, xưởng', 'công xưởng'],
        ['老闆', 'lao3 ban3', 'ông chủ, sếp', 'lão bản'],
        ['員工', 'yuan2 gong1', 'nhân viên', 'viên công'],
        ['工人', 'gong1 ren2', 'công nhân', 'công nhân'],
        ['醫生', 'yi1 sheng1', 'bác sĩ', 'y sinh'],
        ['護士', 'hu4 shi4', 'y tá', 'hộ sĩ'],
        ['看護', 'kan1 hu4', 'người chăm sóc (hộ lý)', 'khán hộ', '看 đọc kān (thanh 1)'],
        ['上班', 'shang4 ban1', 'đi làm', 'thượng ban'],
        ['下班', 'xia4 ban1', 'tan làm', 'hạ ban'],
        ['在', 'zai4', 'ở, tại', 'tại'],
        ['哪裡', 'na3 li3', 'ở đâu', 'na lý'],
        ['忙', 'mang2', 'bận', 'mang'],
        ['累', 'lei4', 'mệt', 'luy'],
        ['同事', 'tong2 shi4', 'đồng nghiệp', 'đồng sự']
      ],
      sentences: [
        ['你做什麼工作？', 'ni3 zuo4 shen2 me5 gong1 zuo4', 'Bạn làm nghề gì?'],
        ['我在工廠工作。', 'wo3 zai4 gong1 chang3 gong1 zuo4', 'Tôi làm việc ở nhà máy.'],
        ['我是看護。', 'wo3 shi4 kan1 hu4', 'Tôi là người chăm sóc.'],
        ['你在哪裡上班？', 'ni3 zai4 na3 li3 shang4 ban1', 'Bạn đi làm ở đâu?'],
        ['我的老闆很好。', 'wo3 de5 lao3 ban3 hen3 hao3', 'Sếp tôi rất tốt.'],
        ['工作很忙，我很累。', 'gong1 zuo4 hen3 mang2 wo3 hen3 lei4', 'Công việc bận, tôi rất mệt.'],
        ['我的同事是台灣人。', 'wo3 de5 tong2 shi4 shi4 tai2 wan1 ren2', 'Đồng nghiệp tôi là người Đài Loan.']
      ],
      dialog: [
        ['A', '你做什麼工作？', 'ni3 zuo4 shen2 me5 gong1 zuo4', 'Bạn làm nghề gì?'],
        ['B', '我在工廠工作。你呢？', 'wo3 zai4 gong1 chang3 gong1 zuo4 ni3 ne5', 'Tôi làm ở nhà máy. Còn bạn?'],
        ['A', '我是看護，在醫院上班。', 'wo3 shi4 kan1 hu4 zai4 yi1 yuan4 shang4 ban1', 'Tôi là hộ lý, làm ở bệnh viện.'],
        ['B', '工作忙嗎？', 'gong1 zuo4 mang2 ma5', 'Công việc bận không?'],
        ['A', '很忙，但是老闆很好。', 'hen3 mang2 dan4 shi4 lao3 ban3 hen3 hao3', 'Rất bận, nhưng sếp tốt.']
      ],
      selfUse: 'Nói 3 câu về công việc thật của bạn: làm gì, ở đâu, có bận không.'
    },
    {
      id: 'p1s6', title: 'Giờ, ngày, thứ', mins: 30,
      goal: 'Hỏi và nói giờ, thứ, ngày tháng, sinh nhật.',
      focus: '點 diǎn: ian = iên. 星期 xīngqí (Đài Loan đọc qí, thanh 2).',
      theory: [
        { t: 'Giờ', b: 'Số + 點 (giờ) + số + 分 (phút): 三點十分 (3:10). 半 = rưỡi: 三點半. 2 giờ = 兩點. Hỏi: 現在幾點？' },
        { t: 'Thứ', b: '星期一 (thứ Hai) … 星期六 (thứ Bảy), 星期日/星期天 (Chủ nhật). Hỏi: 今天星期幾？ Đài Loan cũng hay dùng 禮拜一, 禮拜天.' },
        { t: 'Ngày tháng', b: 'Thứ tự lớn → nhỏ: năm 年 → tháng 月 → ngày 號/日: 二〇二六年八月十五號. Hỏi: 幾月幾號？' },
        { t: 'Trật tự thời gian', b: 'Thời gian đứng trước động từ hoặc đầu câu: 我明天去台北 / 明天我去台北. Không đặt cuối câu như tiếng Việt.' }
      ],
      vocab: [
        ['現在', 'xian4 zai4', 'bây giờ', 'hiện tại'],
        ['點', 'dian3', 'giờ', 'điểm'],
        ['分', 'fen1', 'phút', 'phân'],
        ['半', 'ban4', 'rưỡi, nửa', 'bán'],
        ['早上', 'zao3 shang4', 'buổi sáng', 'tảo thượng'],
        ['中午', 'zhong1 wu3', 'buổi trưa', 'trung ngọ'],
        ['下午', 'xia4 wu3', 'buổi chiều', 'hạ ngọ'],
        ['晚上', 'wan3 shang4', 'buổi tối', 'vãn thượng'],
        ['今天', 'jin1 tian1', 'hôm nay', 'kim thiên'],
        ['明天', 'ming2 tian1', 'ngày mai', 'minh thiên'],
        ['昨天', 'zuo2 tian1', 'hôm qua', 'tạc thiên'],
        ['星期', 'xing1 qi2', 'tuần; thứ', 'tinh kỳ'],
        ['星期一', 'xing1 qi2 yi1', 'thứ Hai', 'tinh kỳ nhất'],
        ['星期天', 'xing1 qi2 tian1', 'Chủ nhật', 'tinh kỳ thiên'],
        ['月', 'yue4', 'tháng', 'nguyệt'],
        ['號', 'hao4', 'ngày (mùng)', 'hiệu'],
        ['年', 'nian2', 'năm', 'niên'],
        ['生日', 'sheng1 ri4', 'sinh nhật', 'sinh nhật'],
        ['時候', 'shi2 hou4', 'lúc, khi', 'thời hậu', '什麼時候 = khi nào']
      ],
      sentences: [
        ['現在幾點？', 'xian4 zai4 ji3 dian3', 'Bây giờ mấy giờ?'],
        ['現在三點半。', 'xian4 zai4 san1 dian3 ban4', 'Bây giờ 3 giờ rưỡi.'],
        ['今天星期幾？今天星期五。', 'jin1 tian1 xing1 qi2 ji3 jin1 tian1 xing1 qi2 wu3', 'Hôm nay thứ mấy? Hôm nay thứ Sáu.'],
        ['你的生日是幾月幾號？', 'ni3 de5 sheng1 ri4 shi4 ji3 yue4 ji3 hao4', 'Sinh nhật bạn ngày mấy tháng mấy?'],
        ['我的生日是八月十五號。', 'wo3 de5 sheng1 ri4 shi4 ba1 yue4 shi2 wu3 hao4', 'Sinh nhật tôi là 15 tháng 8.'],
        ['我早上八點上班，晚上六點下班。', 'wo3 zao3 shang4 ba1 dian3 shang4 ban1 wan3 shang4 liu4 dian3 xia4 ban1', 'Tôi đi làm 8 giờ sáng, tan làm 6 giờ tối.'],
        ['你什麼時候有空？', 'ni3 shen2 me5 shi2 hou4 you3 kong4', 'Khi nào bạn rảnh?', '空 ở đây đọc kòng'],
        ['明天見！', 'ming2 tian1 jian4', 'Mai gặp!']
      ],
      dialog: [
        ['A', '請問現在幾點？', 'qing3 wen4 xian4 zai4 ji3 dian3', 'Xin hỏi bây giờ mấy giờ?'],
        ['B', '兩點十分。', 'liang3 dian3 shi2 fen1', '2 giờ 10.'],
        ['A', '今天星期幾？', 'jin1 tian1 xing1 qi2 ji3', 'Hôm nay thứ mấy?'],
        ['B', '星期三。明天是我的生日！', 'xing1 qi2 san1 ming2 tian1 shi4 wo3 de5 sheng1 ri4', 'Thứ Tư. Mai là sinh nhật tôi!'],
        ['A', '生日快樂！', 'sheng1 ri4 kuai4 le4', 'Chúc mừng sinh nhật!']
      ],
      selfUse: 'Nói giờ hiện tại, hôm nay thứ mấy, ngày mấy, và sinh nhật của bạn.'
    },
    {
      id: 'p1s7', title: 'Một ngày của tôi', mins: 30,
      goal: 'Kể lịch sinh hoạt hằng ngày với 每天, 然後, 以後.',
      focus: '睡覺 shuìjiào: ui = uây, iao. 起床 qǐchuáng: ch cong lưỡi + uang.',
      theory: [
        { t: 'Thời gian + động từ', b: '我每天六點起床 = Mỗi ngày tôi dậy lúc 6 giờ. Thời gian luôn đứng trước động từ.' },
        { t: '然後 = sau đó; 以後 = sau khi', b: '我吃早餐，然後去上班。 (ăn sáng, sau đó đi làm)\n下班以後，我回家。 (Sau khi tan làm, tôi về nhà) → 以後 đứng SAU mệnh đề.' },
        { t: '常常 / 有時候', b: '常常 = thường, 有時候 = thỉnh thoảng, 每天 = mỗi ngày. Đều đứng trước động từ.' }
      ],
      vocab: [
        ['起床', 'qi3 chuang2', 'thức dậy', 'khởi sàng'],
        ['刷牙', 'shua1 ya2', 'đánh răng', 'xoát nha'],
        ['洗澡', 'xi3 zao3', 'tắm', 'tẩy tảo'],
        ['早餐', 'zao3 can1', 'bữa sáng', 'tảo xan'],
        ['午餐', 'wu3 can1', 'bữa trưa', 'ngọ xan'],
        ['晚餐', 'wan3 can1', 'bữa tối', 'vãn xan'],
        ['回家', 'hui2 jia1', 'về nhà', 'hồi gia'],
        ['睡覺', 'shui4 jiao4', 'ngủ', 'thụy giác'],
        ['每天', 'mei3 tian1', 'mỗi ngày', 'mỗi thiên'],
        ['常常', 'chang2 chang2', 'thường xuyên', 'thường thường'],
        ['有時候', 'you3 shi2 hou4', 'thỉnh thoảng', 'hữu thời hậu'],
        ['然後', 'ran2 hou4', 'sau đó', 'nhiên hậu'],
        ['以後', 'yi3 hou4', 'sau khi; sau này', 'dĩ hậu'],
        ['以前', 'yi3 qian2', 'trước khi; trước đây', 'dĩ tiền'],
        ['去', 'qu4', 'đi', 'khứ'],
        ['吃', 'chi1', 'ăn', 'cật'],
        ['看電視', 'kan4 dian4 shi4', 'xem ti vi', 'khán điện thị']
      ],
      sentences: [
        ['我每天六點起床。', 'wo3 mei3 tian1 liu4 dian3 qi3 chuang2', 'Mỗi ngày tôi dậy lúc 6 giờ.'],
        ['我七點吃早餐，然後去上班。', 'wo3 qi1 dian3 chi1 zao3 can1 ran2 hou4 qu4 shang4 ban1', 'Tôi ăn sáng lúc 7 giờ, sau đó đi làm.'],
        ['我下午五點下班。', 'wo3 xia4 wu3 wu3 dian3 xia4 ban1', 'Tôi tan làm 5 giờ chiều.'],
        ['下班以後，我回家吃晚餐。', 'xia4 ban1 yi3 hou4 wo3 hui2 jia1 chi1 wan3 can1', 'Sau khi tan làm, tôi về nhà ăn tối.'],
        ['我晚上十一點睡覺。', 'wo3 wan3 shang4 shi2 yi1 dian3 shui4 jiao4', 'Tôi ngủ lúc 11 giờ tối.'],
        ['睡覺以前，我常常看電視。', 'shui4 jiao4 yi3 qian2 wo3 chang2 chang2 kan4 dian4 shi4', 'Trước khi ngủ, tôi thường xem ti vi.'],
        ['你每天幾點起床？', 'ni3 mei3 tian1 ji3 dian3 qi3 chuang2', 'Mỗi ngày bạn dậy lúc mấy giờ?']
      ],
      dialog: [
        ['A', '你每天幾點起床？', 'ni3 mei3 tian1 ji3 dian3 qi3 chuang2', 'Mỗi ngày bạn dậy mấy giờ?'],
        ['B', '五點半。我六點半要上班。', 'wu3 dian3 ban4 wo3 liu4 dian3 ban4 yao4 shang4 ban1', '5 rưỡi. 6 rưỡi tôi phải đi làm.'],
        ['A', '這麼早！你幾點下班？', 'zhe4 me5 zao3 ni3 ji3 dian3 xia4 ban1', 'Sớm thế! Mấy giờ bạn tan làm?'],
        ['B', '六點。下班以後我回家做晚餐。', 'liu4 dian3 xia4 ban1 yi3 hou4 wo3 hui2 jia1 zuo4 wan3 can1', '6 giờ. Tan làm tôi về nấu bữa tối.'],
        ['A', '晚上你做什麼？', 'wan3 shang4 ni3 zuo4 shen2 me5', 'Buổi tối bạn làm gì?'],
        ['B', '學中文，然後十一點睡覺。', 'xue2 zhong1 wen2 ran2 hou4 shi2 yi1 dian3 shui4 jiao4', 'Học tiếng Trung, rồi 11 giờ ngủ.']
      ],
      selfUse: 'Kể một ngày thật của bạn bằng 4–5 câu, dùng 然後 ít nhất một lần.'
    },
    {
      id: 'p1s8', title: 'Ăn uống và gọi món', mins: 30,
      goal: 'Gọi món ở quán, trả lời 內用/外帶, nói ngon/dở.',
      focus: '珍珠奶茶 zhēnzhū nǎichá: zh cong lưỡi, 奶 nǎi thanh 3. 便當 biàndāng.',
      theory: [
        { t: '要 = muốn / lấy (gọi món)', b: '我要一杯珍珠奶茶 = Cho tôi một ly trà sữa. 想 = muốn (mong muốn): 我想喝水. Phủ định: 不要 / 不想.' },
        { t: 'Lượng từ đồ ăn', b: '杯 ly (奶茶, 咖啡), 碗 bát (飯, 麵), 份 phần/suất (便當, 炒飯), 個 cái. 這個/那個 = cái này/cái kia.' },
        { t: '還是 = hay là (câu hỏi lựa chọn)', b: '內用還是外帶？ (Ăn tại chỗ hay mang đi?) Trả lời chọn một vế, không dùng 嗎.' },
        { t: 'Văn hoá quán ăn Đài Loan', b: 'Gọi chủ quán là 老闆 / 老闆娘. Nhiều quán có phiếu gọi món (菜單) để tích vào. 便當 (cơm hộp) rất phổ biến, giá 80–120 元.' }
      ],
      vocab: [
        ['要', 'yao4', 'muốn, cần; lấy', 'yếu'],
        ['想', 'xiang3', 'muốn, nghĩ', 'tưởng'],
        ['喝', 'he1', 'uống', 'hát'],
        ['飯', 'fan4', 'cơm', 'phạn'],
        ['麵', 'mian4', 'mì', 'miến'],
        ['水', 'shui3', 'nước', 'thủy'],
        ['茶', 'cha2', 'trà', 'trà'],
        ['咖啡', 'ka1 fei1', 'cà phê', 'ca phi'],
        ['珍珠奶茶', 'zhen1 zhu1 nai3 cha2', 'trà sữa trân châu', 'trân châu nãi trà'],
        ['便當', 'bian4 dang1', 'cơm hộp', 'tiện đương'],
        ['好吃', 'hao3 chi1', 'ngon (đồ ăn)', 'hảo cật'],
        ['好喝', 'hao3 he1', 'ngon (đồ uống)', 'hảo hát'],
        ['杯', 'bei1', 'ly, cốc', 'bôi'],
        ['碗', 'wan3', 'bát', 'oản'],
        ['份', 'fen4', 'phần, suất', 'phần'],
        ['內用', 'nei4 yong4', 'dùng tại chỗ', 'nội dụng'],
        ['外帶', 'wai4 dai4', 'mang đi', 'ngoại đới'],
        ['還是', 'hai2 shi4', 'hay là', 'hoàn thị'],
        ['菜單', 'cai4 dan1', 'thực đơn', 'thái đơn']
      ],
      sentences: [
        ['我要一杯珍珠奶茶。', 'wo3 yao4 yi1 bei1 zhen1 zhu1 nai3 cha2', 'Cho tôi một ly trà sữa trân châu.'],
        ['老闆，我要一個便當。', 'lao3 ban3 wo3 yao4 yi1 ge5 bian4 dang1', 'Ông chủ, cho tôi một hộp cơm.'],
        ['內用還是外帶？外帶，謝謝。', 'nei4 yong4 hai2 shi4 wai4 dai4 wai4 dai4 xie4 xie5', 'Ăn tại chỗ hay mang đi? Mang đi, cảm ơn.'],
        ['這個很好吃。', 'zhe4 ge5 hen3 hao3 chi1', 'Cái này rất ngon.'],
        ['你想喝什麼？我想喝水。', 'ni3 xiang3 he1 shen2 me5 wo3 xiang3 he1 shui3', 'Bạn muốn uống gì? Tôi muốn uống nước.'],
        ['我要一碗牛肉麵。', 'wo3 yao4 yi1 wan3 niu2 rou4 mian4', 'Cho tôi một bát mì bò.'],
        ['請給我菜單。', 'qing3 gei3 wo3 cai4 dan1', 'Cho tôi xin thực đơn.']
      ],
      dialog: [
        ['Chủ quán', '你好，要吃什麼？', 'ni3 hao3 yao4 chi1 shen2 me5', 'Chào, muốn ăn gì?'],
        ['Khách', '我要一個雞腿便當。', 'wo3 yao4 yi1 ge5 ji1 tui3 bian4 dang1', 'Cho tôi một cơm hộp đùi gà.'],
        ['Chủ quán', '內用還是外帶？', 'nei4 yong4 hai2 shi4 wai4 dai4', 'Ăn ở đây hay mang đi?'],
        ['Khách', '內用。還要一杯紅茶。', 'nei4 yong4 hai2 yao4 yi1 bei1 hong2 cha2', 'Ăn ở đây. Thêm một ly hồng trà.'],
        ['Chủ quán', '好，一百二十塊。', 'hao3 yi1 bai3 er4 shi2 kuai4', 'Được, 120 đồng.']
      ],
      selfUse: 'Gọi món bạn thích nhất ở Đài Loan bằng 2 câu (món + đồ uống), rồi nói 內用 hay 外帶.'
    },
    {
      id: 'p1s9', title: 'Mua sắm và tiền', mins: 30,
      goal: 'Hỏi giá, mặc cả, trả tiền, hiểu "có cần túi/hoá đơn không".',
      focus: '錢 qián: q bật hơi, ian = iên. 便宜 piányí (便 đọc pián ở đây).',
      theory: [
        { t: 'Hỏi giá', b: '這個多少錢？ (Cái này bao nhiêu tiền?) Đài Loan dùng 塊 (khẩu ngữ) hoặc 元 (viết): 五十塊 = 50 元 (NT$).' },
        { t: '太…了 = quá', b: '太貴了 (đắt quá), 太好了 (tốt quá). 一點 sau tính từ = hơn một chút: 便宜一點.' },
        { t: '可以…嗎？ = có thể… không?', b: '可以便宜一點嗎？ (Bớt chút được không?) 可以刷卡嗎？ (Quẹt thẻ được không?)' },
        { t: 'Ở cửa hàng tiện lợi', b: 'Nhân viên hay hỏi: 要袋子嗎？ (cần túi không?), 發票要嗎？/ 有載具嗎？ (hoá đơn/mã lưu hoá đơn), 要加熱嗎？ (hâm nóng không?).' }
      ],
      vocab: [
        ['買', 'mai3', 'mua', 'mãi'],
        ['賣', 'mai4', 'bán', 'mại'],
        ['錢', 'qian2', 'tiền', 'tiền'],
        ['多少錢', 'duo1 shao3 qian2', 'bao nhiêu tiền', 'đa thiểu tiền'],
        ['塊', 'kuai4', 'đồng (khẩu ngữ)', 'khối'],
        ['元', 'yuan2', 'đồng (NT$)', 'nguyên'],
        ['貴', 'gui4', 'đắt', 'quý'],
        ['便宜', 'pian2 yi2', 'rẻ', 'tiện nghi'],
        ['太', 'tai4', 'quá', 'thái'],
        ['可以', 'ke3 yi3', 'có thể', 'khả dĩ'],
        ['東西', 'dong1 xi5', 'đồ vật', 'đông tây'],
        ['水果', 'shui3 guo3', 'trái cây', 'thủy quả'],
        ['蘋果', 'ping2 guo3', 'táo', 'tần quả'],
        ['香蕉', 'xiang1 jiao1', 'chuối', 'hương tiêu'],
        ['斤', 'jin1', 'cân (600g ở Đài Loan)', 'cân'],
        ['給', 'gei3', 'đưa, cho', 'cấp'],
        ['找', 'zhao3', 'tìm; trả lại tiền thừa', 'trảo'],
        ['發票', 'fa1 piao4', 'hoá đơn', 'phát phiếu'],
        ['袋子', 'dai4 zi5', 'túi', 'đại tử'],
        ['刷卡', 'shua1 ka3', 'quẹt thẻ', 'xoát tạp'],
        ['現金', 'xian4 jin1', 'tiền mặt', 'hiện kim']
      ],
      sentences: [
        ['這個多少錢？', 'zhe4 ge5 duo1 shao3 qian2', 'Cái này bao nhiêu tiền?'],
        ['一斤五十塊。', 'yi1 jin1 wu3 shi2 kuai4', 'Một cân 50 đồng.'],
        ['太貴了，可以便宜一點嗎？', 'tai4 gui4 le5 ke3 yi3 pian2 yi2 yi1 dian3 ma5', 'Đắt quá, bớt chút được không?'],
        ['我要三個蘋果。', 'wo3 yao4 san1 ge5 ping2 guo3', 'Tôi lấy ba quả táo.'],
        ['給你一百塊。找你二十塊。', 'gei3 ni3 yi1 bai3 kuai4 zhao3 ni3 er4 shi2 kuai4', 'Gửi bạn 100. Trả lại bạn 20.'],
        ['要袋子嗎？不要，謝謝。', 'yao4 dai4 zi5 ma5 bu4 yao4 xie4 xie5', 'Cần túi không? Không, cảm ơn.'],
        ['可以刷卡嗎？', 'ke3 yi3 shua1 ka3 ma5', 'Quẹt thẻ được không?'],
        ['我只有現金。', 'wo3 zhi3 you3 xian4 jin1', 'Tôi chỉ có tiền mặt.']
      ],
      dialog: [
        ['Khách', '老闆，香蕉多少錢？', 'lao3 ban3 xiang1 jiao1 duo1 shao3 qian2', 'Ông chủ, chuối bao nhiêu tiền?'],
        ['Chủ', '一斤四十塊。', 'yi1 jin1 si4 shi2 kuai4', 'Một cân 40 đồng.'],
        ['Khách', '太貴了！可以便宜一點嗎？', 'tai4 gui4 le5 ke3 yi3 pian2 yi2 yi1 dian3 ma5', 'Đắt quá! Bớt chút được không?'],
        ['Chủ', '好，三十五塊。要幾斤？', 'hao3 san1 shi2 wu3 kuai4 yao4 ji3 jin1', 'Được, 35. Lấy mấy cân?'],
        ['Khách', '兩斤。給你一百塊。', 'liang3 jin1 gei3 ni3 yi1 bai3 kuai4', 'Hai cân. Gửi ông 100.'],
        ['Chủ', '找你三十塊，謝謝。', 'zhao3 ni3 san1 shi2 kuai4 xie4 xie5', 'Trả lại 30, cảm ơn.']
      ],
      selfUse: 'Đóng vai đi chợ: hỏi giá một loại trái cây, mặc cả, trả tiền. Nói to cả hai vai.'
    }
  ]
});
