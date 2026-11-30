/* Giai đoạn 3 (B1, nhập môn) */
window.COURSE = window.COURSE || [];
COURSE.push({
  id: 'p3', short: 'GĐ 3', title: 'Giai đoạn 3 · Trung cấp, hướng tới TOCFL Level 3 (72 tuần)',
  desc: 'Theo 當代中文課程 quyển 3–4, mỗi bài 3 tuần. Sáu buổi trong app là buổi mở đầu của 6 bài đầu quyển 3; phần lớn thời gian giai đoạn này dành cho nội dung thật: phim có phụ đề tiếng Trung, tin ngắn, viết 100 chữ/tuần.',
  sessions: [
    {
      id: 'p3s1', title: 'Trình bày ý kiến: 我覺得, 我認為, 其實', mins: 30,
      goal: 'Nêu ý kiến, đồng ý/phản đối lịch sự, đưa lý do.',
      focus: '覺得 juéde (得 nhẹ), 認為 rènwéi, 其實 qíshí.',
      theory: [
        { t: 'Mở đầu ý kiến', b: '我覺得… (tôi thấy), 我認為… (tôi cho rằng, trang trọng hơn), 在我看來… (theo tôi), 對我來說… (đối với tôi).' },
        { t: 'Đồng ý / không đồng ý', b: '我同意 · 我也這麼想 · 你說得對 · 我不太同意 · 我覺得不一定 · 可是你有沒有想過…' },
        { t: 'Nối ý', b: '首先 (trước hết), 其次 (thứ hai), 另外 (ngoài ra), 其實 (thật ra), 總之 (tóm lại), 比方說 (ví dụ như).' }
      ],
      vocab: [
        ['覺得', 'jue2 de5', 'cảm thấy', 'giác đắc'],
        ['認為', 'ren4 wei2', 'cho rằng', 'nhận vi'],
        ['同意', 'tong2 yi4', 'đồng ý', 'đồng ý'],
        ['反對', 'fan3 dui4', 'phản đối', 'phản đối'],
        ['其實', 'qi2 shi2', 'thật ra', 'kỳ thực'],
        ['首先', 'shou3 xian1', 'trước hết', 'thủ tiên'],
        ['另外', 'ling4 wai4', 'ngoài ra', 'lánh ngoại'],
        ['總之', 'zong3 zhi1', 'tóm lại', 'tổng chi'],
        ['比方說', 'bi3 fang1 shuo1', 'ví dụ như', 'tỷ phương thuyết'],
        ['意見', 'yi4 jian4', 'ý kiến', 'ý kiến'],
        ['想法', 'xiang3 fa3', 'suy nghĩ', 'tưởng pháp'],
        ['理由', 'li3 you2', 'lý do', 'lý do'],
        ['重要', 'zhong4 yao4', 'quan trọng', 'trọng yếu'],
        ['不一定', 'bu4 yi1 ding4', 'chưa chắc', 'bất nhất định'],
        ['對…來說', 'dui4 lai2 shuo1', 'đối với … mà nói', 'đối lai thuyết'],
        ['討論', 'tao3 lun4', 'thảo luận', 'thảo luận']
      ],
      sentences: [
        ['我覺得學中文最重要的是每天練習。', 'wo3 jue2 de5 xue2 zhong1 wen2 zui4 zhong4 yao4 de5 shi4 mei3 tian1 lian4 xi2', 'Tôi thấy học tiếng Trung quan trọng nhất là luyện mỗi ngày.'],
        ['我認為加班太多對身體不好。', 'wo3 ren4 wei2 jia1 ban1 tai4 duo1 dui4 shen1 ti3 bu4 hao3', 'Tôi cho rằng tăng ca quá nhiều không tốt cho sức khoẻ.'],
        ['你說得對，我同意。', 'ni3 shuo1 de5 dui4 wo3 tong2 yi4', 'Bạn nói đúng, tôi đồng ý.'],
        ['我不太同意，其實不一定。', 'wo3 bu4 tai4 tong2 yi4 qi2 shi2 bu4 yi1 ding4', 'Tôi không đồng ý lắm, thật ra chưa chắc.'],
        ['對我來說，家人比錢重要。', 'dui4 wo3 lai2 shuo1 jia1 ren2 bi3 qian2 zhong4 yao4', 'Đối với tôi, gia đình quan trọng hơn tiền.'],
        ['首先要有目標，另外要有時間，總之要努力。', 'shou3 xian1 yao4 you3 mu4 biao1 ling4 wai4 yao4 you3 shi2 jian1 zong3 zhi1 yao4 nu3 li4', 'Trước hết phải có mục tiêu, ngoài ra cần thời gian, tóm lại phải cố gắng.'],
        ['你的想法是什麼？我們討論一下。', 'ni3 de5 xiang3 fa3 shi4 shen2 me5 wo3 men5 tao3 lun4 yi1 xia4', 'Suy nghĩ của bạn là gì? Chúng ta thảo luận chút.']
      ],
      dialog: [
        ['A', '你覺得住在台北好，還是住在高雄好？', 'ni3 jue2 de5 zhu4 zai4 tai2 bei3 hao3 hai2 shi4 zhu4 zai4 gao1 xiong2 hao3', 'Bạn thấy sống ở Đài Bắc hay Cao Hùng tốt hơn?'],
        ['B', '我認為高雄比較好。首先，房租便宜；另外，天氣也比較好。', 'wo3 ren4 wei2 gao1 xiong2 bi3 jiao4 hao3 shou3 xian1 fang2 zu1 pian2 yi2 ling4 wai4 tian1 qi4 ye3 bi3 jiao4 hao3', 'Tôi cho rằng Cao Hùng tốt hơn. Trước hết, tiền thuê rẻ; ngoài ra thời tiết cũng đẹp hơn.'],
        ['A', '我不太同意。台北工作機會比較多。', 'wo3 bu4 tai4 tong2 yi4 tai2 bei3 gong1 zuo4 ji1 hui4 bi3 jiao4 duo1', 'Tôi không đồng ý lắm. Đài Bắc nhiều cơ hội việc làm hơn.'],
        ['B', '你說得也對。其實要看每個人的需要。', 'ni3 shuo1 de5 ye3 dui4 qi2 shi2 yao4 kan4 mei3 ge5 ren2 de5 xu1 yao4', 'Bạn nói cũng đúng. Thật ra tuỳ nhu cầu mỗi người.']
      ],
      selfUse: 'Nêu ý kiến 1 phút về câu hỏi: "Nên về Việt Nam hay tiếp tục làm việc ở Đài Loan?" dùng 首先 / 另外 / 總之.'
    },
    {
      id: 'p3s2', title: 'Đọc tin ngắn', mins: 30,
      goal: 'Hiểu ý chính một bản tin ngắn: chính phủ, kinh tế, giao thông, thời tiết.',
      focus: 'Từ Hán Việt chiếm phần lớn: 政府 chính phủ, 經濟 kinh tế, 宣布 tuyên bố.',
      theory: [
        { t: 'Mẫu câu tin tức', b: '據報導 (theo báo cáo), 政府宣布 (chính phủ tuyên bố), 從…起 (kể từ), 預計 (dự kiến), 因為…造成… (vì… gây ra…).' },
        { t: 'Đọc tin bằng Hán Việt', b: 'Tin tức dùng nhiều từ hai âm tiết gốc Hán: 增加 tăng gia, 減少 giảm thiểu, 影響 ảnh hưởng, 提高 đề cao, 建議 kiến nghị. Đọc Hán Việt trước, nghĩa thường gần.' }
      ],
      vocab: [
        ['新聞', 'xin1 wen2', 'tin tức', 'tân văn'],
        ['政府', 'zheng4 fu3', 'chính phủ', 'chính phủ'],
        ['宣布', 'xuan1 bu4', 'tuyên bố', 'tuyên bố'],
        ['經濟', 'jing1 ji4', 'kinh tế', 'kinh tế'],
        ['公司', 'gong1 si1', 'công ty', 'công ty'],
        ['增加', 'zeng1 jia1', 'tăng', 'tăng gia'],
        ['減少', 'jian3 shao3', 'giảm', 'giảm thiểu'],
        ['影響', 'ying3 xiang3', 'ảnh hưởng', 'ảnh hưởng'],
        ['基本工資', 'ji1 ben3 gong1 zi1', 'lương cơ bản', 'cơ bản công tư'],
        ['預計', 'yu4 ji4', 'dự kiến', 'dự kế'],
        ['據報導', 'ju4 bao4 dao3', 'theo báo cáo', 'cứ báo đạo'],
        ['造成', 'zao4 cheng2', 'gây ra', 'tạo thành'],
        ['交通', 'jiao1 tong1', 'giao thông', 'giao thông'],
        ['停班停課', 'ting2 ban1 ting2 ke4', 'nghỉ làm nghỉ học (do bão)', 'đình ban đình khoá'],
        ['外籍移工', 'wai4 ji2 yi2 gong1', 'lao động nước ngoài', 'ngoại tịch di công'],
        ['建議', 'jian4 yi4', 'kiến nghị, khuyên', 'kiến nghị'],
        ['民眾', 'min2 zhong4', 'người dân', 'dân chúng']
      ],
      sentences: [
        ['政府宣布，明年基本工資將增加百分之四。', 'zheng4 fu3 xuan1 bu4 ming2 nian2 ji1 ben3 gong1 zi1 jiang1 zeng1 jia1 bai3 fen1 zhi1 si4', 'Chính phủ tuyên bố lương cơ bản năm sau tăng 4%.', '將 = sẽ (văn viết); 百分之四 = 4%'],
        ['據報導，颱風預計明天上午到台灣。', 'ju4 bao4 dao3 tai2 feng1 yu4 ji4 ming2 tian1 shang4 wu3 dao4 tai2 wan1', 'Theo báo cáo, bão dự kiến đến Đài Loan sáng mai.'],
        ['台北市明天停班停課。', 'tai2 bei3 shi4 ming2 tian1 ting2 ban1 ting2 ke4', 'Thành phố Đài Bắc mai nghỉ làm nghỉ học.'],
        ['大雨造成交通問題。', 'da4 yu3 zao4 cheng2 jiao1 tong1 wen4 ti2', 'Mưa lớn gây ra vấn đề giao thông.'],
        ['外籍移工的人數每年增加。', 'wai4 ji2 yi2 gong1 de5 ren2 shu4 mei3 nian2 zeng1 jia1', 'Số lao động nước ngoài tăng mỗi năm.'],
        ['政府建議民眾不要出門。', 'zheng4 fu3 jian4 yi4 min2 zhong4 bu4 yao4 chu1 men2', 'Chính phủ khuyên người dân không ra ngoài.']
      ],
      reading: {
        title: 'Bản tin: Bão đến',
        text: [
          ['中央氣象署今天宣布，颱風預計明天上午到台灣。', 'zhong1 yang1 qi4 xiang4 shu3 jin1 tian1 xuan1 bu4 tai2 feng1 yu4 ji4 ming2 tian1 shang4 wu3 dao4 tai2 wan1', 'Cục Khí tượng Trung ương hôm nay tuyên bố, bão dự kiến đến Đài Loan sáng mai.'],
          ['北部和東部會有大雨，可能造成交通問題。', 'bei3 bu4 han4 dong1 bu4 hui4 you3 da4 yu3 ke3 neng2 zao4 cheng2 jiao1 tong1 wen4 ti2', 'Miền Bắc và Đông sẽ có mưa lớn, có thể gây vấn đề giao thông.'],
          ['台北市、新北市和桃園市明天停班停課。', 'tai2 bei3 shi4 xin1 bei3 shi4 han4 tao2 yuan2 shi4 ming2 tian1 ting2 ban1 ting2 ke4', 'Đài Bắc, Tân Bắc và Đào Viên mai nghỉ làm nghỉ học.'],
          ['政府建議民眾準備食物和水，不要出門。', 'zheng4 fu3 jian4 yi4 min2 zhong4 zhun3 bei4 shi2 wu4 han4 shui3 bu4 yao4 chu1 men2', 'Chính phủ khuyên người dân chuẩn bị thức ăn và nước, không ra ngoài.'],
          ['工廠的外籍移工如果需要幫助，可以打一九五五專線。', 'gong1 chang3 de5 wai4 ji2 yi2 gong1 ru2 guo3 xu1 yao4 bang1 zhu4 ke3 yi3 da3 yi1 jiu3 wu3 wu3 zhuan1 xian4', 'Lao động nước ngoài ở nhà máy nếu cần giúp đỡ, có thể gọi đường dây 1955.']
        ]
      },
      selfUse: 'Tóm tắt bản tin trên bằng 3 câu của bạn, rồi nói bạn sẽ chuẩn bị gì khi có bão.'
    },
    {
      id: 'p3s3', title: 'Thuê nhà và hợp đồng', mins: 30,
      goal: 'Xem nhà, hỏi điều kiện, hiểu hợp đồng thuê cơ bản.',
      focus: '押金 yājīn, 合約 héyuē, 簽 qiān.',
      theory: [
        { t: 'Từ khoá hợp đồng', b: '租期 thời hạn thuê, 押金 cọc (thường 2 tháng), 租金 tiền thuê, 水電費 điện nước, 管理費 phí quản lý, 提前解約 chấm dứt sớm, 房東/房客 chủ nhà/người thuê.' },
        { t: 'Hỏi khi xem nhà', b: '包水電嗎？ (bao điện nước không?) 可以開伙嗎？ (nấu ăn được không?) 可以養寵物嗎？ 附近有捷運嗎？' },
        { t: 'Điện tính thế nào', b: 'Nhiều phòng trọ tính 一度電 5–6 元 (cao hơn giá nhà nước). Hỏi: 電費一度多少？' }
      ],
      vocab: [
        ['合約', 'he2 yue1', 'hợp đồng', 'hợp ước'],
        ['簽約', 'qian1 yue1', 'ký hợp đồng', 'thiêm ước'],
        ['押金', 'ya1 jin1', 'tiền cọc', 'áp kim'],
        ['租金', 'zu1 jin1', 'tiền thuê', 'tô kim'],
        ['租期', 'zu1 qi2', 'thời hạn thuê', 'tô kỳ'],
        ['房客', 'fang2 ke4', 'người thuê', 'phòng khách'],
        ['水電費', 'shui3 dian4 fei4', 'tiền điện nước', 'thủy điện phí'],
        ['管理費', 'guan3 li3 fei4', 'phí quản lý', 'quản lý phí'],
        ['包', 'bao1', 'bao gồm', 'bao'],
        ['開伙', 'kai1 huo3', 'nấu ăn (trong phòng)', 'khai hoả'],
        ['套房', 'tao4 fang2', 'phòng có vệ sinh riêng', 'sáo phòng'],
        ['雅房', 'ya3 fang2', 'phòng dùng vệ sinh chung', 'nhã phòng'],
        ['搬家', 'ban1 jia1', 'chuyển nhà', 'ban gia'],
        ['提前', 'ti2 qian2', 'trước thời hạn', 'đề tiền'],
        ['解約', 'jie3 yue1', 'huỷ hợp đồng', 'giải ước'],
        ['退', 'tui4', 'trả lại', 'thoái'],
        ['修理', 'xiu1 li3', 'sửa chữa', 'tu lý'],
        ['壞了', 'huai4 le5', 'hỏng rồi', 'hoại liễu']
      ],
      sentences: [
        ['租金一個月多少？包水電費嗎？', 'zu1 jin1 yi1 ge5 yue4 duo1 shao3 bao1 shui3 dian4 fei4 ma5', 'Tiền thuê một tháng bao nhiêu? Bao điện nước không?'],
        ['押金是兩個月的租金。', 'ya1 jin1 shi4 liang3 ge5 yue4 de5 zu1 jin1', 'Cọc bằng hai tháng tiền thuê.'],
        ['租期一年，提前解約押金不退。', 'zu1 qi2 yi1 nian2 ti2 qian2 jie3 yue1 ya1 jin1 bu4 tui4', 'Thời hạn một năm, huỷ sớm không trả cọc.'],
        ['房間可以開伙嗎？', 'fang2 jian1 ke3 yi3 kai1 huo3 ma5', 'Phòng nấu ăn được không?'],
        ['電費一度多少錢？', 'dian4 fei4 yi1 du4 duo1 shao3 qian2', 'Tiền điện một số bao nhiêu?'],
        ['冷氣壞了，請房東找人修理。', 'leng3 qi4 huai4 le5 qing3 fang2 dong1 zhao3 ren2 xiu1 li3', 'Máy lạnh hỏng rồi, nhờ chủ nhà tìm người sửa.'],
        ['簽約以前，請把合約看清楚。', 'qian1 yue1 yi3 qian2 qing3 ba3 he2 yue1 kan4 qing1 chu3', 'Trước khi ký, hãy đọc kỹ hợp đồng.']
      ],
      dialog: [
        ['Người thuê', '請問這間套房租金多少？', 'qing3 wen4 zhe4 jian1 tao4 fang2 zu1 jin1 duo1 shao3', 'Cho hỏi phòng này tiền thuê bao nhiêu?'],
        ['Chủ nhà', '一個月八千，押金兩個月。', 'yi1 ge5 yue4 ba1 qian1 ya1 jin1 liang3 ge5 yue4', 'Một tháng 8.000, cọc hai tháng.'],
        ['Người thuê', '包水電費嗎？可以開伙嗎？', 'bao1 shui3 dian4 fei4 ma5 ke3 yi3 kai1 huo3 ma5', 'Bao điện nước không? Nấu ăn được không?'],
        ['Chủ nhà', '包水，電費一度五塊。可以用電鍋，不能用瓦斯。', 'bao1 shui3 dian4 fei4 yi1 du4 wu3 kuai4 ke3 yi3 yong4 dian4 guo1 bu4 neng2 yong4 wa3 si1', 'Bao nước, điện 5 đồng một số. Dùng nồi điện được, không dùng gas.'],
        ['Người thuê', '租期多久？', 'zu1 qi2 duo1 jiu3', 'Thời hạn bao lâu?'],
        ['Chủ nhà', '至少一年。你考慮一下，要的話我們簽約。', 'zhi4 shao3 yi1 nian2 ni3 kao3 lv4 yi1 xia4 yao4 de5 hua4 wo3 men5 qian1 yue1', 'Ít nhất một năm. Bạn cân nhắc, muốn thì ta ký.']
      ],
      reading: {
        title: 'Trích hợp đồng thuê nhà',
        text: [
          ['一、租期自二〇二七年一月一日起，至二〇二七年十二月三十一日止。', 'yi1 zu1 qi2 zi4 er4 ling2 er4 qi1 nian2 yi1 yue4 yi1 ri4 qi3 zhi4 er4 ling2 er4 qi1 nian2 shi2 er4 yue4 san1 shi2 yi1 ri4 zhi3', '1. Thời hạn thuê từ 1/1/2027 đến 31/12/2027.'],
          ['二、租金每月八千元，每月五日以前付款。', 'er4 zu1 jin1 mei3 yue4 ba1 qian1 yuan2 mei3 yue4 wu3 ri4 yi3 qian2 fu4 kuan3', '2. Tiền thuê mỗi tháng 8.000 đồng, trả trước ngày 5.'],
          ['三、押金一萬六千元，租期結束時無損壞即退還。', 'san1 ya1 jin1 yi1 wan4 liu4 qian1 yuan2 zu1 qi2 jie2 shu4 shi2 wu2 sun3 huai4 ji2 tui4 huan2', '3. Cọc 16.000 đồng, hết hạn không hư hỏng thì hoàn trả.'],
          ['四、房客不得轉租或飼養寵物。', 'si4 fang2 ke4 bu4 de2 zhuan3 zu1 huo4 si4 yang3 chong3 wu4', '4. Người thuê không được cho thuê lại hoặc nuôi thú cưng.']
        ]
      },
      selfUse: 'Đóng vai đi xem phòng: hỏi 5 câu về giá, cọc, điện nước, nấu ăn, thời hạn.'
    },
    {
      id: 'p3s4', title: 'Khám bệnh nâng cao: đăng ký, chuyên khoa, dị ứng', mins: 30,
      goal: 'Đăng ký khám đúng khoa, mô tả triệu chứng chi tiết, hiểu hướng dẫn của bác sĩ.',
      focus: '過敏 guòmǐn, 症狀 zhèngzhuàng, 檢查 jiǎnchá.',
      theory: [
        { t: 'Quy trình ở bệnh viện', b: '掛號 (đăng ký) → chọn 科 (khoa): 內科 nội, 外科 ngoại, 牙科 răng, 皮膚科 da liễu, 眼科 mắt, 婦產科 sản phụ → 門診 (phòng khám) → 檢查 (kiểm tra) → 領藥 (lấy thuốc) → 批價 (thanh toán).' },
        { t: 'Mô tả triệu chứng', b: '從什麼時候開始 (bắt đầu từ khi nào), 痛了三天 (đau 3 ngày), 越來越 (càng ngày càng): 越來越痛. 有時候 / 一直 (liên tục).' },
        { t: 'Dị ứng', b: '我對…過敏 (tôi dị ứng với …): 我對海鮮過敏, 對這個藥過敏.' }
      ],
      vocab: [
        ['掛號', 'gua4 hao4', 'đăng ký khám', 'quải hiệu'],
        ['門診', 'men2 zhen3', 'khám ngoại trú', 'môn chẩn'],
        ['內科', 'nei4 ke1', 'khoa nội', 'nội khoa'],
        ['外科', 'wai4 ke1', 'khoa ngoại', 'ngoại khoa'],
        ['牙科', 'ya2 ke1', 'nha khoa', 'nha khoa'],
        ['皮膚科', 'pi2 fu1 ke1', 'da liễu', 'bì phu khoa'],
        ['症狀', 'zheng4 zhuang4', 'triệu chứng', 'chứng trạng'],
        ['檢查', 'jian3 cha2', 'kiểm tra, xét nghiệm', 'kiểm tra'],
        ['過敏', 'guo4 min3', 'dị ứng', 'quá mẫn'],
        ['抽血', 'chou1 xie3', 'lấy máu', 'trừu huyết'],
        ['打針', 'da3 zhen1', 'tiêm', 'đả châm'],
        ['開藥', 'kai1 yao4', 'kê thuốc', 'khai dược'],
        ['領藥', 'ling3 yao4', 'lấy thuốc', 'lĩnh dược'],
        ['住院', 'zhu4 yuan4', 'nằm viện', 'trú viện'],
        ['越來越', 'yue4 lai2 yue4', 'càng ngày càng', 'việt lai việt'],
        ['一直', 'yi1 zhi2', 'liên tục', 'nhất trực'],
        ['拉肚子', 'la1 du4 zi5', 'tiêu chảy', 'lạp đỗ tử'],
        ['喉嚨', 'hou2 long2', 'cổ họng', 'hầu lung']
      ],
      sentences: [
        ['我要掛內科。', 'wo3 yao4 gua4 nei4 ke1', 'Tôi muốn đăng ký khoa nội.'],
        ['從三天前開始，我一直拉肚子。', 'cong2 san1 tian1 qian2 kai1 shi3 wo3 yi1 zhi2 la1 du4 zi5', 'Từ ba ngày trước, tôi bị tiêu chảy liên tục.'],
        ['喉嚨越來越痛。', 'hou2 long2 yue4 lai2 yue4 tong4', 'Cổ họng càng ngày càng đau.'],
        ['我對海鮮過敏。', 'wo3 dui4 hai3 xian1 guo4 min3', 'Tôi dị ứng hải sản.'],
        ['醫生說要抽血檢查。', 'yi1 sheng1 shuo1 yao4 chou1 xie3 jian3 cha2', 'Bác sĩ nói phải lấy máu xét nghiệm.'],
        ['這個藥吃了會想睡覺，開車要小心。', 'zhe4 ge5 yao4 chi1 le5 hui4 xiang3 shui4 jiao4 kai1 che1 yao4 xiao3 xin1', 'Thuốc này uống sẽ buồn ngủ, lái xe phải cẩn thận.'],
        ['請到一樓領藥。', 'qing3 dao4 yi1 lou2 ling3 yao4', 'Mời xuống tầng 1 lấy thuốc.']
      ],
      dialog: [
        ['Bác sĩ', '哪裡不舒服？什麼時候開始的？', 'na3 li3 bu4 shu1 fu2 shen2 me5 shi2 hou4 kai1 shi3 de5', 'Khó chịu ở đâu? Bắt đầu từ khi nào?'],
        ['Bệnh nhân', '肚子痛，從昨天晚上開始，還拉肚子。', 'du4 zi5 tong4 cong2 zuo2 tian1 wan3 shang4 kai1 shi3 hai2 la1 du4 zi5', 'Đau bụng, từ tối qua, còn tiêu chảy.'],
        ['Bác sĩ', '昨天吃了什麼？有沒有對什麼過敏？', 'zuo2 tian1 chi1 le5 shen2 me5 you3 mei2 you3 dui4 shen2 me5 guo4 min3', 'Hôm qua ăn gì? Có dị ứng gì không?'],
        ['Bệnh nhân', '吃了夜市的海鮮。我沒有過敏。', 'chi1 le5 ye4 shi4 de5 hai3 xian1 wo3 mei2 you3 guo4 min3', 'Ăn hải sản ở chợ đêm. Tôi không dị ứng.'],
        ['Bác sĩ', '可能是吃壞肚子。我開三天的藥，這兩天只吃清淡的東西。', 'ke3 neng2 shi4 chi1 huai4 du4 zi5 wo3 kai1 san1 tian1 de5 yao4 zhe4 liang3 tian1 zhi3 chi1 qing1 dan4 de5 dong1 xi5', 'Có thể ăn phải đồ hỏng. Tôi kê 3 ngày thuốc, hai ngày này chỉ ăn đồ nhạt.']
      ],
      selfUse: 'Mô tả chi tiết một lần bạn bị ốm: bắt đầu khi nào, triệu chứng, bác sĩ nói gì.'
    },
    {
      id: 'p3s5', title: 'Phỏng vấn xin việc', mins: 30,
      goal: 'Trả lời các câu hỏi phỏng vấn cơ bản: kinh nghiệm, ưu nhược điểm, lý do ứng tuyển.',
      focus: '履歷 lǚlì, 經驗 jīngyàn, 優點 yōudiǎn / 缺點 quēdiǎn.',
      theory: [
        { t: 'Câu hỏi hay gặp', b: '請介紹一下你自己 · 你有什麼工作經驗？ · 你為什麼想來我們公司？ · 你的優點和缺點是什麼？ · 你可以加班/輪班嗎？ · 你希望的薪水是多少？' },
        { t: 'Mẫu trả lời', b: '我有三年的…經驗 · 我的優點是認真、負責 · 我的缺點是…，但是我正在改進 · 我希望可以學到更多.' },
        { t: '把 / 被 trong công việc', b: '把工作做好 (làm tốt công việc), 被錄取 (được nhận).' }
      ],
      vocab: [
        ['面試', 'mian4 shi4', 'phỏng vấn', 'diện thí'],
        ['履歷', 'lv3 li4', 'sơ yếu lý lịch, CV', 'lữ lịch'],
        ['應徵', 'ying4 zheng1', 'ứng tuyển', 'ứng trưng'],
        ['經驗', 'jing1 yan4', 'kinh nghiệm', 'kinh nghiệm'],
        ['優點', 'you1 dian3', 'ưu điểm', 'ưu điểm'],
        ['缺點', 'que1 dian3', 'nhược điểm', 'khuyết điểm'],
        ['認真', 'ren4 zhen1', 'nghiêm túc, chăm chỉ', 'nhận chân'],
        ['負責', 'fu4 ze2', 'có trách nhiệm', 'phụ trách'],
        ['改進', 'gai3 jin4', 'cải thiện', 'cải tiến'],
        ['能力', 'neng2 li4', 'năng lực', 'năng lực'],
        ['錄取', 'lu4 qu3', 'tuyển dụng, nhận', 'lục thủ'],
        ['待遇', 'dai4 yu4', 'đãi ngộ', 'đãi ngộ'],
        ['福利', 'fu2 li4', 'phúc lợi', 'phúc lợi'],
        ['勞保', 'lao2 bao3', 'bảo hiểm lao động', 'lao bảo'],
        ['試用期', 'shi4 yong4 qi2', 'thời gian thử việc', 'thí dụng kỳ'],
        ['配合', 'pei4 he2', 'phối hợp', 'phối hợp'],
        ['學到', 'xue2 dao4', 'học được', 'học đáo']
      ],
      sentences: [
        ['我來應徵作業員的工作。', 'wo3 lai2 ying4 zheng1 zuo4 ye4 yuan2 de5 gong1 zuo4', 'Tôi đến ứng tuyển vị trí công nhân vận hành.'],
        ['我有三年工廠的工作經驗。', 'wo3 you3 san1 nian2 gong1 chang3 de5 gong1 zuo4 jing1 yan4', 'Tôi có 3 năm kinh nghiệm làm nhà máy.'],
        ['我的優點是認真、負責，也可以配合加班。', 'wo3 de5 you1 dian3 shi4 ren4 zhen1 fu4 ze2 ye3 ke3 yi3 pei4 he2 jia1 ban1', 'Ưu điểm của tôi là chăm chỉ, trách nhiệm, có thể tăng ca.'],
        ['我的缺點是中文還不夠好，但是我每天都在學。', 'wo3 de5 que1 dian3 shi4 zhong1 wen2 hai2 bu4 gou4 hao3 dan4 shi4 wo3 mei3 tian1 dou1 zai4 xue2', 'Nhược điểm là tiếng Trung chưa đủ tốt, nhưng tôi học mỗi ngày.'],
        ['請問有勞保和健保嗎？', 'qing3 wen4 you3 lao2 bao3 han4 jian4 bao3 ma5', 'Xin hỏi có bảo hiểm lao động và y tế không?'],
        ['試用期多久？', 'shi4 yong4 qi2 duo1 jiu3', 'Thử việc bao lâu?'],
        ['我希望在這裡學到更多，把工作做好。', 'wo3 xi1 wang4 zai4 zhe4 li3 xue2 dao4 geng4 duo1 ba3 gong1 zuo4 zuo4 hao3', 'Tôi mong học được nhiều hơn ở đây và làm tốt công việc.']
      ],
      dialog: [
        ['Người PV', '請先介紹一下你自己。', 'qing3 xian1 jie4 shao4 yi1 xia4 ni3 zi4 ji3', 'Mời bạn giới thiệu bản thân trước.'],
        ['Ứng viên', '我叫阿強，越南人，來台灣四年了，有三年工廠經驗。', 'wo3 jiao4 a1 qiang2 yue4 nan2 ren2 lai2 tai2 wan1 si4 nian2 le5 you3 san1 nian2 gong1 chang3 jing1 yan4', 'Tôi tên A Cường, người Việt, ở Đài Loan 4 năm, có 3 năm kinh nghiệm nhà máy.'],
        ['Người PV', '為什麼想來我們公司？', 'wei4 shen2 me5 xiang3 lai2 wo3 men5 gong1 si1', 'Vì sao muốn vào công ty chúng tôi?'],
        ['Ứng viên', '因為貴公司的待遇和福利比較好，我也想學新的技術。', 'yin1 wei4 gui4 gong1 si1 de5 dai4 yu4 han4 fu2 li4 bi3 jiao4 hao3 wo3 ye3 xiang3 xue2 xin1 de5 ji4 shu4', 'Vì đãi ngộ và phúc lợi của quý công ty tốt hơn, tôi cũng muốn học kỹ thuật mới.'],
        ['Người PV', '可以輪班嗎？', 'ke3 yi3 lun2 ban1 ma5', 'Luân ca được không?'],
        ['Ứng viên', '可以，沒問題。', 'ke3 yi3 mei2 wen4 ti2', 'Được, không vấn đề.']
      ],
      selfUse: 'Trả lời 3 câu phỏng vấn về bản thân thật: kinh nghiệm, ưu điểm, lý do muốn công việc mới. Ghi âm và nghe lại.'
    },
    {
      id: 'p3s6', title: 'Viết đoạn 150 chữ: nhật ký và cảm nghĩ', mins: 30,
      goal: 'Viết (và nói) đoạn 150 chữ về chủ đề quen thuộc trong 15 phút; kết thúc lộ trình.',
      focus: 'Từ nối đoạn văn: 首先, 然後, 最後, 總之. Đọc bài mẫu đúng ngữ điệu.',
      theory: [
        { t: 'Khung đoạn văn 150 chữ', b: 'Mở (1–2 câu: khi nào, ở đâu, việc gì) → Thân (3–4 câu: 首先… 然後… 最後…, có lý do 因為) → Kết (1–2 câu: cảm nghĩ 我覺得…, 總之…).' },
        { t: 'Từ diễn đạt cảm xúc', b: '開心 vui, 感動 cảm động, 緊張 hồi hộp, 滿意 hài lòng, 可惜 tiếc, 難忘 khó quên, 值得 đáng.' },
        { t: 'Tiêu chí hoàn thành giai đoạn 3', b: 'Xem một tập phim có phụ đề tiếng Trung hiểu cốt truyện · Viết đoạn 150 chữ trong 15 phút · Đăng ký thi TOCFL Band B và đạt B1.' }
      ],
      vocab: [
        ['日記', 'ri4 ji4', 'nhật ký', 'nhật ký'],
        ['最後', 'zui4 hou4', 'cuối cùng', 'tối hậu'],
        ['感動', 'gan3 dong4', 'cảm động', 'cảm động'],
        ['緊張', 'jin3 zhang1', 'hồi hộp, căng thẳng', 'khẩn trương'],
        ['滿意', 'man3 yi4', 'hài lòng', 'mãn ý'],
        ['可惜', 'ke3 xi2', 'đáng tiếc', 'khả tích'],
        ['難忘', 'nan2 wang4', 'khó quên', 'nan vong'],
        ['值得', 'zhi2 de5', 'đáng', 'trị đắc'],
        ['回憶', 'hui2 yi4', 'kỷ niệm, hồi ức', 'hồi ức'],
        ['參加', 'can1 jia1', 'tham gia', 'tham gia'],
        ['活動', 'huo2 dong4', 'hoạt động, sự kiện', 'hoạt động'],
        ['風景', 'feng1 jing3', 'phong cảnh', 'phong cảnh'],
        ['記錄', 'ji4 lu4', 'ghi lại', 'ký lục'],
        ['心情', 'xin1 qing2', 'tâm trạng', 'tâm tình'],
        ['收穫', 'shou1 huo4', 'thu hoạch, điều học được', 'thu hoạch']
      ],
      sentences: [
        ['今天是難忘的一天。', 'jin1 tian1 shi4 nan2 wang4 de5 yi1 tian1', 'Hôm nay là một ngày khó quên.'],
        ['首先，我們坐火車去花蓮，風景很美。', 'shou3 xian1 wo3 men5 zuo4 huo3 che1 qu4 hua1 lian2 feng1 jing3 hen3 mei3', 'Trước hết, chúng tôi đi tàu đến Hoa Liên, phong cảnh rất đẹp.'],
        ['然後，我們參加了當地的活動。', 'ran2 hou4 wo3 men5 can1 jia1 le5 dang1 di4 de5 huo2 dong4', 'Sau đó, chúng tôi tham gia hoạt động địa phương.'],
        ['最後，我們一起吃晚餐，聊了很多。', 'zui4 hou4 wo3 men5 yi1 qi3 chi1 wan3 can1 liao2 le5 hen3 duo1', 'Cuối cùng, chúng tôi ăn tối cùng nhau, trò chuyện rất nhiều.'],
        ['雖然很累，但是很值得。', 'sui1 ran2 hen3 lei4 dan4 shi4 hen3 zhi2 de5', 'Tuy mệt nhưng rất đáng.'],
        ['總之，這是一個很好的回憶。', 'zong3 zhi1 zhe4 shi4 yi1 ge5 hen3 hao3 de5 hui2 yi4', 'Tóm lại, đây là một kỷ niệm đẹp.']
      ],
      reading: {
        title: 'Bài mẫu nhật ký (khoảng 150 chữ)',
        text: [
          ['十月十日，星期六，晴天。', 'shi2 yue4 shi2 ri4 xing1 qi2 liu4 qing2 tian1', '10 tháng 10, thứ Bảy, trời nắng.'],
          ['今天公司放假，我和三個越南朋友一起去花蓮玩。', 'jin1 tian1 gong1 si1 fang4 jia4 wo3 han4 san1 ge5 yue4 nan2 peng2 you3 yi1 qi3 qu4 hua1 lian2 wan2', 'Hôm nay công ty nghỉ, tôi cùng ba người bạn Việt Nam đi Hoa Liên chơi.'],
          ['首先，我們早上六點坐火車出發，路上的風景很美，可以看到山和海。', 'shou3 xian1 wo3 men5 zao3 shang4 liu4 dian3 zuo4 huo3 che1 chu1 fa1 lu4 shang4 de5 feng1 jing3 hen3 mei3 ke3 yi3 kan4 dao4 shan1 han4 hai3', 'Trước hết, 6 giờ sáng chúng tôi đi tàu, cảnh dọc đường rất đẹp, thấy cả núi và biển.'],
          ['然後，我們去了太魯閣，雖然走了很多路，很累，但是大家都很開心。', 'ran2 hou4 wo3 men5 qu4 le5 tai4 lu3 ge2 sui1 ran2 zou3 le5 hen3 duo1 lu4 hen3 lei4 dan4 shi4 da4 jia1 dou1 hen3 kai1 xin1', 'Sau đó, chúng tôi đến Taroko, tuy đi bộ nhiều, mệt, nhưng ai cũng vui.'],
          ['最後，我們在夜市吃晚餐，一邊吃一邊聊在台灣的生活。', 'zui4 hou4 wo3 men5 zai4 ye4 shi4 chi1 wan3 can1 yi1 bian1 chi1 yi1 bian1 liao2 zai4 tai2 wan1 de5 sheng1 huo2', 'Cuối cùng, chúng tôi ăn tối ở chợ đêm, vừa ăn vừa nói về cuộc sống ở Đài Loan.'],
          ['我覺得，離開家人雖然辛苦，但是有朋友在身邊，就不孤單。', 'wo3 jue2 de5 li2 kai1 jia1 ren2 sui1 ran2 xin1 ku3 dan4 shi4 you3 peng2 you3 zai4 shen1 bian1 jiu4 bu4 gu1 dan1', 'Tôi thấy, xa gia đình tuy vất vả, nhưng có bạn bè bên cạnh thì không cô đơn.'],
          ['總之，今天是一個難忘的回憶。', 'zong3 zhi1 jin1 tian1 shi4 yi1 ge5 nan2 wang4 de5 hui2 yi4', 'Tóm lại, hôm nay là một kỷ niệm khó quên.']
        ]
      },
      selfUse: 'MỐC CUỐI: viết (trên giấy hoặc điện thoại) đoạn 150 chữ về ngày hôm nay trong 15 phút, rồi đọc to và ghi âm. Sau đó đăng ký thi TOCFL.',
      milestone: true
    }
  ]
});
