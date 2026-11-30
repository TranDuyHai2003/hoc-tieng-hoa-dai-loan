/* Giai đoạn 1 (A1) · buổi 10–18 */
(function () {
  var p1 = COURSE.filter(function (p) { return p.id === 'p1'; })[0];
  p1.sessions.push(
    {
      id: 'p1s10', title: 'Địa điểm và hỏi đường', mins: 30,
      goal: 'Hỏi "ở đâu", chỉ đường cơ bản với 前面/後面/旁邊/左/右.',
      focus: '廁所 cèsuǒ: c bật hơi "ts". 左 zuǒ / 右 yòu.',
      theory: [
        { t: 'A 在 B = A ở B', b: '廁所在哪裡？ → 廁所在那裡。 Từ chỉ vị trí đứng sau danh từ: 車站旁邊 (cạnh ga), 超市對面 (đối diện siêu thị).' },
        { t: 'Nơi + 有 + vật = ở đâu có gì', b: '我家附近有超市 (Gần nhà tôi có siêu thị). So sánh: 超市在我家附近 (Siêu thị ở gần nhà tôi).' },
        { t: 'Chỉ đường', b: '往前走 (đi thẳng), 左轉 (rẽ trái), 右轉 (rẽ phải), 然後 (rồi). Hỏi: …怎麼走？ (đi thế nào?)' }
      ],
      vocab: [
        ['這裡', 'zhe4 li3', 'ở đây', 'giá lý'],
        ['那裡', 'na4 li3', 'ở đó', 'na lý'],
        ['前面', 'qian2 mian4', 'phía trước', 'tiền diện'],
        ['後面', 'hou4 mian4', 'phía sau', 'hậu diện'],
        ['旁邊', 'pang2 bian1', 'bên cạnh', 'bàng biên'],
        ['左邊', 'zuo3 bian1', 'bên trái', 'tả biên'],
        ['右邊', 'you4 bian1', 'bên phải', 'hữu biên'],
        ['對面', 'dui4 mian4', 'đối diện', 'đối diện'],
        ['附近', 'fu4 jin4', 'gần đây, lân cận', 'phụ cận'],
        ['車站', 'che1 zhan4', 'nhà ga, bến xe', 'xa trạm'],
        ['廁所', 'ce4 suo3', 'nhà vệ sinh', 'xí sở'],
        ['醫院', 'yi1 yuan4', 'bệnh viện', 'y viện'],
        ['銀行', 'yin2 hang2', 'ngân hàng', 'ngân hàng'],
        ['超市', 'chao1 shi4', 'siêu thị', 'siêu thị'],
        ['便利商店', 'bian4 li4 shang1 dian4', 'cửa hàng tiện lợi', 'tiện lợi thương điếm', '7-ELEVEN, 全家'],
        ['怎麼走', 'zen3 me5 zou3', 'đi thế nào', 'chẩm ma tẩu'],
        ['往前走', 'wang3 qian2 zou3', 'đi thẳng', 'vãng tiền tẩu'],
        ['轉', 'zhuan3', 'rẽ', 'chuyển', '左轉 / 右轉'],
        ['遠', 'yuan3', 'xa', 'viễn'],
        ['近', 'jin4', 'gần', 'cận']
      ],
      sentences: [
        ['請問廁所在哪裡？', 'qing3 wen4 ce4 suo3 zai4 na3 li3', 'Xin hỏi nhà vệ sinh ở đâu?'],
        ['在那裡，右邊。', 'zai4 na4 li3 you4 bian1', 'Ở đằng kia, bên phải.'],
        ['便利商店在車站旁邊。', 'bian4 li4 shang1 dian4 zai4 che1 zhan4 pang2 bian1', 'Cửa hàng tiện lợi ở cạnh ga.'],
        ['醫院怎麼走？', 'yi1 yuan4 zen3 me5 zou3', 'Bệnh viện đi thế nào?'],
        ['往前走，然後左轉。', 'wang3 qian2 zou3 ran2 hou4 zuo3 zhuan3', 'Đi thẳng, rồi rẽ trái.'],
        ['銀行在超市對面。', 'yin2 hang2 zai4 chao1 shi4 dui4 mian4', 'Ngân hàng ở đối diện siêu thị.'],
        ['我家附近有超市。', 'wo3 jia1 fu4 jin4 you3 chao1 shi4', 'Gần nhà tôi có siêu thị.'],
        ['遠嗎？不遠，很近。', 'yuan3 ma5 bu4 yuan3 hen3 jin4', 'Xa không? Không xa, rất gần.']
      ],
      dialog: [
        ['A', '不好意思，請問車站怎麼走？', 'bu4 hao3 yi4 si5 qing3 wen4 che1 zhan4 zen3 me5 zou3', 'Xin lỗi, cho hỏi ga đi thế nào?'],
        ['B', '往前走，到銀行右轉。', 'wang3 qian2 zou3 dao4 yin2 hang2 you4 zhuan3', 'Đi thẳng, đến ngân hàng rẽ phải.'],
        ['A', '遠嗎？', 'yuan3 ma5', 'Xa không?'],
        ['B', '不遠，五分鐘。車站在超市對面。', 'bu4 yuan3 wu3 fen1 zhong1 che1 zhan4 zai4 chao1 shi4 dui4 mian4', 'Không xa, 5 phút. Ga ở đối diện siêu thị.'],
        ['A', '謝謝你！', 'xie4 xie5 ni3', 'Cảm ơn bạn!']
      ],
      selfUse: 'Mô tả quanh nhà bạn: gần nhà có gì, cái gì ở bên cạnh / đối diện cái gì.'
    },
    {
      id: 'p1s11', title: 'Đi lại: xe buýt, MRT, xe máy', mins: 30,
      goal: 'Nói đi bằng gì, mất bao lâu; dùng 從…到…, 坐/騎/開.',
      focus: '捷運 jiéyùn: ün chu môi. 騎 qí / 機 jī: q bật hơi, j không.',
      theory: [
        { t: 'Động từ theo phương tiện', b: '坐/搭 + xe buýt, MRT, tàu, taxi (ngồi). 騎 + 機車/腳踏車 (cưỡi). 開車 = lái ô tô. 走路 = đi bộ.' },
        { t: '從 A 到 B', b: '從我家到公司要三十分鐘 (Từ nhà đến công ty mất 30 phút). 要 ở đây = mất (thời gian).' },
        { t: 'Hỏi thời lượng', b: '要多久？ (mất bao lâu?) 大概 = khoảng: 大概二十分鐘.' },
        { t: 'Mẹo sống ở Đài Loan', b: '悠遊卡 (EasyCard) dùng được cho MRT, xe buýt, cửa hàng tiện lợi. Xe máy là 機車, bằng lái xe máy phải thi riêng.' }
      ],
      vocab: [
        ['坐', 'zuo4', 'ngồi; đi (xe)', 'tọa'],
        ['搭', 'da1', 'đi (xe), đáp', 'đáp'],
        ['捷運', 'jie2 yun4', 'tàu điện MRT', 'tiệp vận'],
        ['公車', 'gong1 che1', 'xe buýt', 'công xa'],
        ['火車', 'huo3 che1', 'tàu hoả', 'hoả xa'],
        ['高鐵', 'gao1 tie3', 'tàu cao tốc', 'cao thiết'],
        ['計程車', 'ji4 cheng2 che1', 'taxi', 'kế trình xa'],
        ['機車', 'ji1 che1', 'xe máy', 'cơ xa'],
        ['腳踏車', 'jiao3 ta4 che1', 'xe đạp', 'cước đạp xa'],
        ['騎', 'qi2', 'cưỡi, đi (xe máy/xe đạp)', 'kỵ'],
        ['開車', 'kai1 che1', 'lái xe', 'khai xa'],
        ['走路', 'zou3 lu4', 'đi bộ', 'tẩu lộ'],
        ['從', 'cong2', 'từ', 'tùng'],
        ['到', 'dao4', 'đến', 'đáo'],
        ['多久', 'duo1 jiu3', 'bao lâu', 'đa cửu'],
        ['分鐘', 'fen1 zhong1', 'phút (thời lượng)', 'phân chung'],
        ['小時', 'xiao3 shi2', 'giờ (thời lượng)', 'tiểu thời'],
        ['大概', 'da4 gai4', 'khoảng', 'đại khái'],
        ['站', 'zhan4', 'ga, trạm', 'trạm', '下一站 = ga tiếp theo'],
        ['票', 'piao4', 'vé', 'phiếu'],
        ['悠遊卡', 'you1 you2 ka3', 'thẻ EasyCard', 'du du tạp']
      ],
      sentences: [
        ['我坐捷運上班。', 'wo3 zuo4 jie2 yun4 shang4 ban1', 'Tôi đi làm bằng MRT.'],
        ['從我家到公司要三十分鐘。', 'cong2 wo3 jia1 dao4 gong1 si1 yao4 san1 shi2 fen1 zhong1', 'Từ nhà đến công ty mất 30 phút.'],
        ['你怎麼去？我騎機車去。', 'ni3 zen3 me5 qu4 wo3 qi2 ji1 che1 qu4', 'Bạn đi bằng gì? Tôi đi xe máy.'],
        ['坐公車要多久？大概二十分鐘。', 'zuo4 gong1 che1 yao4 duo1 jiu3 da4 gai4 er4 shi2 fen1 zhong1', 'Đi xe buýt mất bao lâu? Khoảng 20 phút.'],
        ['下一站是台北車站。', 'xia4 yi1 zhan4 shi4 tai2 bei3 che1 zhan4', 'Ga tiếp theo là ga Đài Bắc.'],
        ['請問在哪裡買票？', 'qing3 wen4 zai4 na3 li3 mai3 piao4', 'Xin hỏi mua vé ở đâu?'],
        ['我沒有悠遊卡。', 'wo3 mei2 you3 you1 you2 ka3', 'Tôi không có thẻ EasyCard.']
      ],
      dialog: [
        ['A', '你每天怎麼上班？', 'ni3 mei3 tian1 zen3 me5 shang4 ban1', 'Hằng ngày bạn đi làm bằng gì?'],
        ['B', '我騎機車。你呢？', 'wo3 qi2 ji1 che1 ni3 ne5', 'Tôi đi xe máy. Còn bạn?'],
        ['A', '我坐公車，然後坐捷運。', 'wo3 zuo4 gong1 che1 ran2 hou4 zuo4 jie2 yun4', 'Tôi đi xe buýt, rồi đi MRT.'],
        ['B', '要多久？', 'yao4 duo1 jiu3', 'Mất bao lâu?'],
        ['A', '大概一個小時。太遠了！', 'da4 gai4 yi1 ge5 xiao3 shi2 tai4 yuan3 le5', 'Khoảng 1 tiếng. Xa quá!']
      ],
      selfUse: 'Nói bạn đi làm bằng gì, từ nhà đến chỗ làm mất bao lâu.'
    },
    {
      id: 'p1s12', title: 'Sở thích', mins: 30,
      goal: 'Nói thích / không thích làm gì; dùng 都, 也, 還是.',
      focus: '喜歡 xǐhuān: x = "x" tiếng Việt, 歡 huān. 游泳 yóuyǒng.',
      theory: [
        { t: '喜歡 + động từ/danh từ', b: '我喜歡看電影 (thích xem phim). 不太喜歡 = không thích lắm (nhẹ nhàng hơn 不喜歡).' },
        { t: '都 = đều', b: '我們都喜歡運動 (Chúng tôi đều thích thể thao). 都 đứng sau chủ ngữ, trước động từ. 也都 = cũng đều.' },
        { t: 'Câu hỏi lựa chọn với 還是', b: '你喜歡唱歌還是跳舞？ Trả lời: 我喜歡唱歌。 hoặc 都喜歡。' }
      ],
      vocab: [
        ['喜歡', 'xi3 huan1', 'thích', 'hỉ hoan'],
        ['運動', 'yun4 dong4', 'thể thao, vận động', 'vận động'],
        ['打球', 'da3 qiu2', 'chơi bóng', 'đả cầu', '打籃球 bóng rổ, 打羽毛球 cầu lông'],
        ['游泳', 'you2 yong3', 'bơi', 'du vịnh'],
        ['跑步', 'pao3 bu4', 'chạy bộ', 'bào bộ'],
        ['看電影', 'kan4 dian4 ying3', 'xem phim', 'khán điện ảnh'],
        ['聽音樂', 'ting1 yin1 yue4', 'nghe nhạc', 'thính âm nhạc'],
        ['唱歌', 'chang4 ge1', 'hát', 'xướng ca'],
        ['跳舞', 'tiao4 wu3', 'nhảy múa', 'khiêu vũ'],
        ['看書', 'kan4 shu1', 'đọc sách', 'khán thư'],
        ['玩手機', 'wan2 shou3 ji1', 'chơi điện thoại', 'ngoạn thủ cơ'],
        ['旅行', 'lv3 xing2', 'du lịch', 'lữ hành'],
        ['做菜', 'zuo4 cai4', 'nấu ăn', 'tố thái'],
        ['都', 'dou1', 'đều', 'đô'],
        ['有空', 'you3 kong4', 'rảnh', 'hữu không'],
        ['週末', 'zhou1 mo4', 'cuối tuần', 'chu mạt'],
        ['不太', 'bu4 tai4', 'không … lắm', 'bất thái'],
        ['興趣', 'xing4 qu4', 'sở thích, hứng thú', 'hứng thú']
      ],
      sentences: [
        ['你喜歡做什麼？', 'ni3 xi3 huan1 zuo4 shen2 me5', 'Bạn thích làm gì?'],
        ['我喜歡看電影，也喜歡聽音樂。', 'wo3 xi3 huan1 kan4 dian4 ying3 ye3 xi3 huan1 ting1 yin1 yue4', 'Tôi thích xem phim, cũng thích nghe nhạc.'],
        ['我們都喜歡運動。', 'wo3 men5 dou1 xi3 huan1 yun4 dong4', 'Chúng tôi đều thích thể thao.'],
        ['你喜歡唱歌還是跳舞？', 'ni3 xi3 huan1 chang4 ge1 hai2 shi4 tiao4 wu3', 'Bạn thích hát hay nhảy?'],
        ['週末我常常去游泳。', 'zhou1 mo4 wo3 chang2 chang2 qu4 you2 yong3', 'Cuối tuần tôi hay đi bơi.'],
        ['我不太喜歡跑步。', 'wo3 bu4 tai4 xi3 huan1 pao3 bu4', 'Tôi không thích chạy bộ lắm.'],
        ['有空的時候，我喜歡做菜。', 'you3 kong4 de5 shi2 hou4 wo3 xi3 huan1 zuo4 cai4', 'Khi rảnh, tôi thích nấu ăn.']
      ],
      dialog: [
        ['A', '週末你喜歡做什麼？', 'zhou1 mo4 ni3 xi3 huan1 zuo4 shen2 me5', 'Cuối tuần bạn thích làm gì?'],
        ['B', '我喜歡看電影。你呢？', 'wo3 xi3 huan1 kan4 dian4 ying3 ni3 ne5', 'Tôi thích xem phim. Bạn thì sao?'],
        ['A', '我喜歡運動，常常去打球。', 'wo3 xi3 huan1 yun4 dong4 chang2 chang2 qu4 da3 qiu2', 'Tôi thích thể thao, hay đi chơi bóng.'],
        ['B', '你喜歡游泳還是跑步？', 'ni3 xi3 huan1 you2 yong3 hai2 shi4 pao3 bu4', 'Bạn thích bơi hay chạy?'],
        ['A', '都喜歡！', 'dou1 xi3 huan1', 'Đều thích!']
      ],
      selfUse: 'Nói 3 sở thích thật của bạn và 1 việc bạn không thích lắm.'
    },
    {
      id: 'p1s13', title: 'Thời tiết và mùa', mins: 30,
      goal: 'Nói về thời tiết, nhiệt độ, bão; dùng 太…了, 會 (sẽ).',
      focus: '熱 rè: r cong lưỡi + e = ơ. 颱風 táifēng.',
      theory: [
        { t: '會 = sẽ (khả năng xảy ra)', b: '明天會下雨嗎？ (Mai có mưa không?) 會 / 不會. Khác 會 = biết (buổi 2).' },
        { t: '了 cuối câu = đã xảy ra / thay đổi', b: '颱風來了 (Bão đến rồi). 下雨了 (Mưa rồi).' },
        { t: '但是 = nhưng', b: '冬天不太冷，但是很濕。 Vế sau bắt đầu bằng 但是.' },
        { t: 'Khí hậu Đài Loan', b: 'Hè rất nóng ẩm (33–36 độ), mùa bão tháng 7–9. Đông ở phía bắc ẩm lạnh, nhiệt độ 10–15 độ nhưng cảm giác lạnh hơn.' }
      ],
      vocab: [
        ['天氣', 'tian1 qi4', 'thời tiết', 'thiên khí'],
        ['熱', 're4', 'nóng', 'nhiệt'],
        ['冷', 'leng3', 'lạnh', 'lãnh'],
        ['下雨', 'xia4 yu3', 'mưa', 'hạ vũ'],
        ['晴天', 'qing2 tian1', 'trời nắng', 'tình thiên'],
        ['颱風', 'tai2 feng1', 'bão', 'đài phong'],
        ['雨傘', 'yu3 san3', 'ô, dù', 'vũ tản'],
        ['帶', 'dai4', 'mang theo', 'đới'],
        ['春天', 'chun1 tian1', 'mùa xuân', 'xuân thiên'],
        ['夏天', 'xia4 tian1', 'mùa hè', 'hạ thiên'],
        ['秋天', 'qiu1 tian1', 'mùa thu', 'thu thiên'],
        ['冬天', 'dong1 tian1', 'mùa đông', 'đông thiên'],
        ['度', 'du4', 'độ', 'độ'],
        ['舒服', 'shu1 fu2', 'dễ chịu', 'thư phục'],
        ['冷氣', 'leng3 qi4', 'máy lạnh', 'lãnh khí'],
        ['濕', 'shi1', 'ẩm', 'thấp'],
        ['但是', 'dan4 shi4', 'nhưng', 'đãn thị'],
        ['怎麼樣', 'zen3 me5 yang4', 'thế nào', 'chẩm ma dạng'],
        ['記得', 'ji4 de5', 'nhớ (đừng quên)', 'ký đắc']
      ],
      sentences: [
        ['今天天氣怎麼樣？', 'jin1 tian1 tian1 qi4 zen3 me5 yang4', 'Hôm nay thời tiết thế nào?'],
        ['今天很熱，三十五度。', 'jin1 tian1 hen3 re4 san1 shi2 wu3 du4', 'Hôm nay rất nóng, 35 độ.'],
        ['明天會下雨嗎？會，記得帶雨傘。', 'ming2 tian1 hui4 xia4 yu3 ma5 hui4 ji4 de5 dai4 yu3 san3', 'Mai có mưa không? Có, nhớ mang ô.'],
        ['台灣的夏天太熱了。', 'tai2 wan1 de5 xia4 tian1 tai4 re4 le5', 'Mùa hè Đài Loan nóng quá.'],
        ['冬天不太冷，但是很濕。', 'dong1 tian1 bu4 tai4 leng3 dan4 shi4 hen3 shi1', 'Mùa đông không lạnh lắm, nhưng rất ẩm.'],
        ['颱風來了，明天不用上班。', 'tai2 feng1 lai2 le5 ming2 tian1 bu4 yong4 shang4 ban1', 'Bão đến rồi, mai không phải đi làm.'],
        ['請開冷氣，好嗎？', 'qing3 kai1 leng3 qi4 hao3 ma5', 'Bật máy lạnh được không?']
      ],
      dialog: [
        ['A', '今天好熱！', 'jin1 tian1 hao3 re4', 'Hôm nay nóng quá!'],
        ['B', '對啊，三十六度。', 'dui4 a5 san1 shi2 liu4 du4', 'Ừ, 36 độ.'],
        ['A', '明天會下雨嗎？', 'ming2 tian1 hui4 xia4 yu3 ma5', 'Mai có mưa không?'],
        ['B', '會，颱風要來了。', 'hui4 tai2 feng1 yao4 lai2 le5', 'Có, bão sắp đến rồi.'],
        ['A', '那我記得帶雨傘。', 'na4 wo3 ji4 de5 dai4 yu3 san3', 'Vậy tôi nhớ mang ô.']
      ],
      selfUse: 'Nói thời tiết hôm nay ở chỗ bạn và so sánh mùa hè Việt Nam với Đài Loan.'
    },
    {
      id: 'p1s14', title: 'Sức khỏe và đi khám bệnh', mins: 30,
      goal: 'Nói triệu chứng, đi khám, hiểu hướng dẫn uống thuốc, xin nghỉ.',
      focus: '痛 tòng, 燒 shāo: cong lưỡi. 藥 yào.',
      theory: [
        { t: '了 chỉ thay đổi trạng thái', b: '我感冒了 (Tôi bị cảm rồi). 你發燒了 (Bạn bị sốt rồi). Khác với 了 kết thúc hành động (buổi 17).' },
        { t: 'Bộ phận + 痛', b: '頭痛 (đau đầu), 肚子痛 (đau bụng), 喉嚨痛 (đau họng). Hoặc: 我的頭很痛.' },
        { t: 'Số lần: 一天 + số + 次', b: '一天吃三次藥 (Một ngày uống thuốc 3 lần). 飯後吃 (uống sau ăn).' },
        { t: 'Khám bệnh ở Đài Loan', b: 'Mang 健保卡 (thẻ bảo hiểm y tế). 掛號 = đăng ký khám (phí 150–200 元). Bệnh nhẹ đi 診所 (phòng khám), nặng đi 醫院.' }
      ],
      vocab: [
        ['不舒服', 'bu4 shu1 fu2', 'không khỏe, khó chịu', 'bất thư phục'],
        ['痛', 'tong4', 'đau', 'thống'],
        ['頭痛', 'tou2 tong4', 'đau đầu', 'đầu thống'],
        ['肚子痛', 'du4 zi5 tong4', 'đau bụng', 'đỗ tử thống'],
        ['發燒', 'fa1 shao1', 'sốt', 'phát thiêu'],
        ['感冒', 'gan3 mao4', 'cảm', 'cảm mạo'],
        ['咳嗽', 'ke2 sou4', 'ho', 'khái thấu'],
        ['生病', 'sheng1 bing4', 'ốm, bị bệnh', 'sinh bệnh'],
        ['看醫生', 'kan4 yi1 sheng1', 'đi khám bác sĩ', 'khán y sinh'],
        ['診所', 'zhen3 suo3', 'phòng khám', 'chẩn sở'],
        ['藥', 'yao4', 'thuốc', 'dược'],
        ['吃藥', 'chi1 yao4', 'uống thuốc', 'cật dược', 'tiếng Trung nói "ăn thuốc"'],
        ['休息', 'xiu1 xi2', 'nghỉ ngơi', 'hưu tức'],
        ['請假', 'qing3 jia4', 'xin nghỉ', 'thỉnh giả'],
        ['健保卡', 'jian4 bao3 ka3', 'thẻ bảo hiểm y tế', 'kiện bảo tạp'],
        ['掛號', 'gua4 hao4', 'đăng ký khám', 'quải hiệu'],
        ['怎麼了', 'zen3 me5 le5', 'sao vậy', 'chẩm ma liễu'],
        ['次', 'ci4', 'lần', 'thứ'],
        ['飯後', 'fan4 hou4', 'sau bữa ăn', 'phạn hậu']
      ],
      sentences: [
        ['你怎麼了？', 'ni3 zen3 me5 le5', 'Bạn sao vậy?'],
        ['我不舒服，頭很痛。', 'wo3 bu4 shu1 fu2 tou2 hen3 tong4', 'Tôi không khỏe, đầu rất đau.'],
        ['我感冒了，還咳嗽。', 'wo3 gan3 mao4 le5 hai2 ke2 sou4', 'Tôi bị cảm rồi, còn ho nữa.'],
        ['你發燒了，要去看醫生。', 'ni3 fa1 shao1 le5 yao4 qu4 kan4 yi1 sheng1', 'Bạn bị sốt rồi, phải đi khám.'],
        ['請帶健保卡掛號。', 'qing3 dai4 jian4 bao3 ka3 gua4 hao4', 'Mang thẻ bảo hiểm để đăng ký khám.'],
        ['一天吃三次藥，飯後吃。', 'yi1 tian1 chi1 san1 ci4 yao4 fan4 hou4 chi1', 'Một ngày uống thuốc 3 lần, sau ăn.'],
        ['好好休息。', 'hao3 hao3 xiu1 xi2', 'Nghỉ ngơi cho tốt.'],
        ['我今天想請假。', 'wo3 jin1 tian1 xiang3 qing3 jia4', 'Hôm nay tôi muốn xin nghỉ.']
      ],
      dialog: [
        ['Bác sĩ', '你哪裡不舒服？', 'ni3 na3 li3 bu4 shu1 fu2', 'Bạn thấy khó chịu ở đâu?'],
        ['Bệnh nhân', '我頭痛，也有一點發燒。', 'wo3 tou2 tong4 ye3 you3 yi1 dian3 fa1 shao1', 'Tôi đau đầu, cũng hơi sốt.'],
        ['Bác sĩ', '咳嗽嗎？', 'ke2 sou4 ma5', 'Có ho không?'],
        ['Bệnh nhân', '有，從昨天開始。', 'you3 cong2 zuo2 tian1 kai1 shi3', 'Có, từ hôm qua.'],
        ['Bác sĩ', '你感冒了。這個藥一天吃三次，飯後吃，好好休息。', 'ni3 gan3 mao4 le5 zhe4 ge5 yao4 yi1 tian1 chi1 san1 ci4 fan4 hou4 chi1 hao3 hao3 xiu1 xi2', 'Bạn bị cảm. Thuốc này ngày uống 3 lần sau ăn, nghỉ ngơi nhé.'],
        ['Bệnh nhân', '謝謝醫生。', 'xie4 xie5 yi1 sheng1', 'Cảm ơn bác sĩ.']
      ],
      selfUse: 'Tưởng tượng bạn bị cảm: nói với sếp bạn không khỏe, triệu chứng gì, muốn xin nghỉ.'
    },
    {
      id: 'p1s15', title: 'Gọi điện và hẹn gặp', mins: 30,
      goal: 'Nghe máy, hỏi ai, hẹn giờ và địa điểm; nhận lời / từ chối lịch sự.',
      focus: '喂 wéi (nghe máy đọc thanh 2). 約 yuē.',
      theory: [
        { t: 'Nghe máy', b: '喂，請問阿明在嗎？ (Alô, A Minh có đó không?) → 我是 (Tôi đây) / 他不在 (Anh ấy không có đây). 你是哪位？ = Ai đấy ạ?' },
        { t: 'Rủ rê: 一起…，怎麼樣？', b: '我們一起吃飯，怎麼樣？ Nhận: 好啊 / 沒問題. Từ chối lịch sự: 不好意思，我明天要加班。 rồi 下次吧 (để lần sau).' },
        { t: '要 = phải / sắp', b: '我明天要加班 (mai tôi phải tăng ca). 要…了 = sắp: 要下雨了.' }
      ],
      vocab: [
        ['打電話', 'da3 dian4 hua4', 'gọi điện', 'đả điện thoại'],
        ['喂', 'wei2', 'alô', 'uy'],
        ['在嗎', 'zai4 ma5', 'có đó không', 'tại ma'],
        ['哪位', 'na3 wei4', 'ai đấy (lịch sự)', 'na vị'],
        ['找', 'zhao3', 'tìm', 'trảo', '找你 = tìm bạn'],
        ['一起', 'yi1 qi3', 'cùng nhau', 'nhất khởi'],
        ['吃飯', 'chi1 fan4', 'ăn cơm', 'cật phạn'],
        ['好啊', 'hao3 a5', 'được đấy', 'hảo a'],
        ['沒問題', 'mei2 wen4 ti2', 'không vấn đề', 'một vấn đề'],
        ['不好意思', 'bu4 hao3 yi4 si5', 'ngại quá, xin lỗi', 'bất hảo ý tứ'],
        ['等一下', 'deng3 yi1 xia4', 'đợi chút', 'đẳng nhất hạ'],
        ['手機', 'shou3 ji1', 'điện thoại di động', 'thủ cơ'],
        ['約', 'yue1', 'hẹn', 'ước'],
        ['見面', 'jian4 mian4', 'gặp mặt', 'kiến diện'],
        ['加班', 'jia1 ban1', 'tăng ca', 'gia ban'],
        ['下次', 'xia4 ci4', 'lần sau', 'hạ thứ'],
        ['傳', 'chuan2', 'gửi (tin nhắn)', 'truyền', '傳 LINE 給我'],
        ['訊息', 'xun4 xi2', 'tin nhắn', 'tấn tức']
      ],
      sentences: [
        ['喂，請問阿明在嗎？', 'wei2 qing3 wen4 a1 ming2 zai4 ma5', 'Alô, cho hỏi A Minh có đó không?'],
        ['我是，你是哪位？', 'wo3 shi4 ni3 shi4 na3 wei4', 'Tôi đây, ai đấy ạ?'],
        ['明天晚上你有空嗎？', 'ming2 tian1 wan3 shang4 ni3 you3 kong4 ma5', 'Tối mai bạn rảnh không?'],
        ['我們一起吃飯，怎麼樣？', 'wo3 men5 yi1 qi3 chi1 fan4 zen3 me5 yang4', 'Chúng ta cùng đi ăn, thế nào?'],
        ['好啊，幾點？七點，在車站見面。', 'hao3 a5 ji3 dian3 qi1 dian3 zai4 che1 zhan4 jian4 mian4', 'Được đấy, mấy giờ? 7 giờ, gặp ở ga.'],
        ['不好意思，我明天要加班。', 'bu4 hao3 yi4 si5 wo3 ming2 tian1 yao4 jia1 ban1', 'Ngại quá, mai tôi phải tăng ca.'],
        ['沒問題，下次吧。', 'mei2 wen4 ti2 xia4 ci4 ba5', 'Không sao, để lần sau.'],
        ['等一下，我傳訊息給你。', 'deng3 yi1 xia4 wo3 chuan2 xun4 xi2 gei3 ni3', 'Đợi chút, tôi gửi tin nhắn cho bạn.']
      ],
      dialog: [
        ['A', '喂，阿香，我是阿明。', 'wei2 a1 xiang1 wo3 shi4 a1 ming2', 'Alô, A Hương, A Minh đây.'],
        ['B', '阿明，你好！有什麼事？', 'a1 ming2 ni3 hao3 you3 shen2 me5 shi4', 'A Minh, chào! Có việc gì không?'],
        ['A', '星期六你有空嗎？一起去看電影？', 'xing1 qi2 liu4 ni3 you3 kong4 ma5 yi1 qi3 qu4 kan4 dian4 ying3', 'Thứ Bảy bạn rảnh không? Cùng đi xem phim?'],
        ['B', '好啊！幾點？', 'hao3 a5 ji3 dian3', 'Được! Mấy giờ?'],
        ['A', '下午兩點，捷運站見面。', 'xia4 wu3 liang3 dian3 jie2 yun4 zhan4 jian4 mian4', '2 giờ chiều, gặp ở ga MRT.'],
        ['B', '沒問題，星期六見！', 'mei2 wen4 ti2 xing1 qi2 liu4 jian4', 'OK, thứ Bảy gặp!']
      ],
      selfUse: 'Gọi điện tưởng tượng rủ bạn đi ăn: nói giờ, địa điểm; rồi đóng vai người từ chối lịch sự.'
    },
    {
      id: 'p1s16', title: 'Nhà ở và đồ đạc', mins: 30,
      goal: 'Mô tả nơi ở, phòng, tiền thuê; dùng 有 tồn tại và từ vị trí 上/下/裡.',
      focus: '房租 fángzū: z lưỡi phẳng. 樓 lóu: ou = âu.',
      theory: [
        { t: 'Nơi + 有 + vật', b: '房間裡有床 (Trong phòng có giường). 桌子上有手機 (Trên bàn có điện thoại).' },
        { t: 'Từ vị trí ghép sau danh từ', b: '桌子上 (trên bàn), 床下 (dưới giường), 房間裡 (trong phòng), 冰箱裡面 (trong tủ lạnh). Đứng SAU danh từ, ngược với tiếng Việt.' },
        { t: '住在 + nơi', b: '我住在台中 / 我住五樓 (tầng 5). Hỏi: 你住在哪裡？' },
        { t: 'Thuê nhà', b: '房租 tiền thuê, 房東 chủ nhà, 押金 tiền cọc, 水電費 tiền điện nước. 套房 = phòng có toilet riêng, 雅房 = dùng chung.' }
      ],
      vocab: [
        ['房子', 'fang2 zi5', 'nhà (căn nhà)', 'phòng tử'],
        ['房間', 'fang2 jian1', 'phòng', 'phòng gian'],
        ['住', 'zhu4', 'ở, sống', 'trú'],
        ['樓', 'lou2', 'tầng, lầu', 'lâu'],
        ['租', 'zu1', 'thuê', 'tô'],
        ['房租', 'fang2 zu1', 'tiền thuê nhà', 'phòng tô'],
        ['房東', 'fang2 dong1', 'chủ nhà', 'phòng đông'],
        ['客廳', 'ke4 ting1', 'phòng khách', 'khách sảnh'],
        ['廚房', 'chu2 fang2', 'nhà bếp', 'trù phòng'],
        ['浴室', 'yu4 shi4', 'phòng tắm', 'dục thất'],
        ['床', 'chuang2', 'giường', 'sàng'],
        ['桌子', 'zhuo1 zi5', 'bàn', 'trác tử'],
        ['椅子', 'yi3 zi5', 'ghế', 'ỷ tử'],
        ['冰箱', 'bing1 xiang1', 'tủ lạnh', 'băng tương'],
        ['洗衣機', 'xi3 yi1 ji1', 'máy giặt', 'tẩy y cơ'],
        ['上面', 'shang4 mian4', 'phía trên', 'thượng diện'],
        ['下面', 'xia4 mian4', 'phía dưới', 'hạ diện'],
        ['裡面', 'li3 mian4', 'bên trong', 'lý diện'],
        ['乾淨', 'gan1 jing4', 'sạch', 'can tịnh'],
        ['安靜', 'an1 jing4', 'yên tĩnh', 'an tĩnh']
      ],
      sentences: [
        ['你住在哪裡？我住在台中。', 'ni3 zhu4 zai4 na3 li3 wo3 zhu4 zai4 tai2 zhong1', 'Bạn sống ở đâu? Tôi sống ở Đài Trung.'],
        ['我住五樓。', 'wo3 zhu4 wu3 lou2', 'Tôi ở tầng 5.'],
        ['房租一個月八千塊。', 'fang2 zu1 yi1 ge5 yue4 ba1 qian1 kuai4', 'Tiền thuê một tháng 8.000 đồng.'],
        ['房間裡面有床、桌子和冷氣。', 'fang2 jian1 li3 mian4 you3 chuang2 zhuo1 zi5 han4 leng3 qi4', 'Trong phòng có giường, bàn và máy lạnh.'],
        ['我的手機在桌子上面。', 'wo3 de5 shou3 ji1 zai4 zhuo1 zi5 shang4 mian4', 'Điện thoại tôi ở trên bàn.'],
        ['房間很乾淨，也很安靜。', 'fang2 jian1 hen3 gan1 jing4 ye3 hen3 an1 jing4', 'Phòng rất sạch, cũng rất yên tĩnh.'],
        ['冰箱裡面沒有東西。', 'bing1 xiang1 li3 mian4 mei2 you3 dong1 xi5', 'Trong tủ lạnh không có gì.']
      ],
      dialog: [
        ['A', '你住在哪裡？', 'ni3 zhu4 zai4 na3 li3', 'Bạn sống ở đâu?'],
        ['B', '我住在公司附近，六樓。', 'wo3 zhu4 zai4 gong1 si1 fu4 jin4 liu4 lou2', 'Tôi ở gần công ty, tầng 6.'],
        ['A', '房租貴嗎？', 'fang2 zu1 gui4 ma5', 'Tiền thuê đắt không?'],
        ['B', '一個月七千塊，不太貴。', 'yi1 ge5 yue4 qi1 qian1 kuai4 bu4 tai4 gui4', 'Một tháng 7.000, không đắt lắm.'],
        ['A', '房間裡有冷氣嗎？', 'fang2 jian1 li3 you3 leng3 qi4 ma5', 'Trong phòng có máy lạnh không?'],
        ['B', '有，還有洗衣機。很乾淨。', 'you3 hai2 you3 xi3 yi1 ji1 hen3 gan1 jing4', 'Có, còn có máy giặt. Rất sạch.']
      ],
      selfUse: 'Mô tả phòng của bạn: ở tầng mấy, trong phòng có gì, tiền thuê bao nhiêu.'
    },
    {
      id: 'p1s17', title: 'Quá khứ và kinh nghiệm: 了 và 過', mins: 30,
      goal: 'Kể việc đã làm, đã từng làm; nói đã ở Đài Loan bao lâu.',
      focus: '過 guò (thanh 4 khi là động từ; sau động từ đọc nhẹ guo). 臭豆腐 chòudòufǔ.',
      theory: [
        { t: 'Động từ + 了 = đã làm xong', b: '我昨天去了台北 (Hôm qua tôi đã đi Đài Bắc). 我吃飯了 (Tôi ăn rồi). Phủ định: 我沒(有)吃飯 — KHÔNG dùng 了.' },
        { t: 'Động từ + 過 = đã từng', b: '我吃過臭豆腐 (Tôi từng ăn đậu phụ thối). Phủ định: 沒吃過. Hỏi: 你去過台南嗎？' },
        { t: '已經…了 / 還沒', b: '我已經吃了 (tôi đã ăn rồi) ↔ 我還沒吃 (tôi vẫn chưa ăn).' },
        { t: 'Thời lượng + 了', b: '我來台灣兩年了 (Tôi đến Đài Loan 2 năm rồi). Hỏi: 你來台灣多久了？' }
      ],
      vocab: [
        ['了', 'le5', '(đã, rồi)', 'liễu'],
        ['過', 'guo4', '(đã từng)', 'quá'],
        ['上個星期', 'shang4 ge5 xing1 qi2', 'tuần trước', 'thượng cá tinh kỳ'],
        ['去年', 'qu4 nian2', 'năm ngoái', 'khứ niên'],
        ['第一次', 'di4 yi1 ci4', 'lần đầu tiên', 'đệ nhất thứ'],
        ['已經', 'yi3 jing1', 'đã, rồi', 'dĩ kinh'],
        ['還沒', 'hai2 mei2', 'vẫn chưa', 'hoàn một'],
        ['剛', 'gang1', 'vừa mới', 'cương'],
        ['個月', 'ge5 yue4', 'tháng (thời lượng)', 'cá nguyệt', '三個月 = ba tháng'],
        ['臭豆腐', 'chou4 dou4 fu3', 'đậu phụ thối', 'xú đậu hủ'],
        ['台北', 'tai2 bei3', 'Đài Bắc', 'Đài Bắc'],
        ['台南', 'tai2 nan2', 'Đài Nam', 'Đài Nam'],
        ['高雄', 'gao1 xiong2', 'Cao Hùng', 'Cao Hùng'],
        ['夜市', 'ye4 shi4', 'chợ đêm', 'dạ thị'],
        ['玩', 'wan2', 'chơi', 'ngoạn'],
        ['回國', 'hui2 guo2', 'về nước', 'hồi quốc'],
        ['來', 'lai2', 'đến', 'lai']
      ],
      sentences: [
        ['你來台灣多久了？', 'ni3 lai2 tai2 wan1 duo1 jiu3 le5', 'Bạn đến Đài Loan bao lâu rồi?'],
        ['我來台灣兩年了。', 'wo3 lai2 tai2 wan1 liang3 nian2 le5', 'Tôi đến Đài Loan hai năm rồi.'],
        ['我昨天去了台北。', 'wo3 zuo2 tian1 qu4 le5 tai2 bei3', 'Hôm qua tôi đã đi Đài Bắc.'],
        ['你吃過臭豆腐嗎？吃過，很好吃。', 'ni3 chi1 guo4 chou4 dou4 fu3 ma5 chi1 guo4 hen3 hao3 chi1', 'Bạn ăn đậu phụ thối chưa? Rồi, rất ngon.'],
        ['我還沒去過台南。', 'wo3 hai2 mei2 qu4 guo4 tai2 nan2', 'Tôi vẫn chưa từng đi Đài Nam.'],
        ['我已經吃飯了。', 'wo3 yi3 jing1 chi1 fan4 le5', 'Tôi đã ăn cơm rồi.'],
        ['這是我第一次來台灣。', 'zhe4 shi4 wo3 di4 yi1 ci4 lai2 tai2 wan1', 'Đây là lần đầu tôi đến Đài Loan.'],
        ['我去年回國了一次。', 'wo3 qu4 nian2 hui2 guo2 le5 yi1 ci4', 'Năm ngoái tôi về nước một lần.']
      ],
      dialog: [
        ['A', '你來台灣多久了？', 'ni3 lai2 tai2 wan1 duo1 jiu3 le5', 'Bạn ở Đài Loan bao lâu rồi?'],
        ['B', '一年半了。', 'yi1 nian2 ban4 le5', 'Một năm rưỡi rồi.'],
        ['A', '你去過高雄嗎？', 'ni3 qu4 guo4 gao1 xiong2 ma5', 'Bạn đi Cao Hùng chưa?'],
        ['B', '還沒。上個星期我去了台南。', 'hai2 mei2 shang4 ge5 xing1 qi2 wo3 qu4 le5 tai2 nan2', 'Chưa. Tuần trước tôi đi Đài Nam.'],
        ['A', '好玩嗎？', 'hao3 wan2 ma5', 'Vui không?'],
        ['B', '很好玩，我吃了很多東西。', 'hen3 hao3 wan2 wo3 chi1 le5 hen3 duo1 dong1 xi5', 'Rất vui, tôi ăn rất nhiều thứ.']
      ],
      selfUse: 'Kể 3 việc bạn đã làm tuần trước (dùng 了) và 2 nơi ở Đài Loan bạn đã/chưa từng đến (dùng 過).'
    },
    {
      id: 'p1s18', title: 'Tự giới thiệu 1 phút · Tổng kết A1', mins: 30,
      goal: 'Tự giới thiệu 1 phút không cần chuẩn bị; đọc hội thoại không cần pinyin.',
      focus: 'Nói trôi chảy, giữ đúng thanh điệu cả câu dài. Đọc bài mẫu bên dưới rồi thay bằng thông tin thật của bạn.',
      theory: [
        { t: 'Khung tự giới thiệu', b: '1) 大家好，我叫… 2) 我是越南人，今年…歲 3) 我來台灣…了，現在住在… 4) 我在…工作 5) 我喜歡… 6) 我正在學中文，希望… 7) 很高興認識大家.' },
        { t: '正在 = đang', b: '我正在學中文 (Tôi đang học tiếng Trung). 希望 = hy vọng: 希望可以說得更好.' },
        { t: 'Tiêu chí qua giai đoạn 1', b: 'Tự giới thiệu 1 phút không chuẩn bị · Đọc hội thoại ngắn không pinyin · Thẻ nhớ đạt ≥ 85% nhớ.' }
      ],
      vocab: [
        ['大家好', 'da4 jia1 hao3', 'chào mọi người', 'đại gia hảo'],
        ['介紹', 'jie4 shao4', 'giới thiệu', 'giới thiệu'],
        ['自己', 'zi4 ji3', 'bản thân', 'tự kỷ'],
        ['來自', 'lai2 zi4', 'đến từ', 'lai tự'],
        ['現在', 'xian4 zai4', 'hiện nay', 'hiện tại'],
        ['正在', 'zheng4 zai4', 'đang', 'chính tại'],
        ['學習', 'xue2 xi2', 'học tập', 'học tập'],
        ['希望', 'xi1 wang4', 'hy vọng', 'hy vọng'],
        ['認識', 'ren4 shi4', 'quen biết', 'nhận thức'],
        ['高興', 'gao1 xing4', 'vui mừng', 'cao hứng'],
        ['努力', 'nu3 li4', 'cố gắng', 'nỗ lực'],
        ['更', 'geng4', 'hơn nữa', 'cánh'],
        ['謝謝大家', 'xie4 xie5 da4 jia1', 'cảm ơn mọi người', 'tạ tạ đại gia'],
        ['桃園', 'tao2 yuan2', 'Đào Viên', 'Đào Viên']
      ],
      sentences: [
        ['大家好，我來介紹一下自己。', 'da4 jia1 hao3 wo3 lai2 jie4 shao4 yi1 xia4 zi4 ji3', 'Chào mọi người, tôi xin giới thiệu bản thân.'],
        ['我來自越南，今年二十八歲。', 'wo3 lai2 zi4 yue4 nan2 jin1 nian2 er4 shi2 ba1 sui4', 'Tôi đến từ Việt Nam, năm nay 28 tuổi.'],
        ['我來台灣兩年了，現在住在桃園。', 'wo3 lai2 tai2 wan1 liang3 nian2 le5 xian4 zai4 zhu4 zai4 tao2 yuan2', 'Tôi đến Đài Loan 2 năm rồi, hiện sống ở Đào Viên.'],
        ['我正在學中文，希望可以說得更好。', 'wo3 zheng4 zai4 xue2 zhong1 wen2 xi1 wang4 ke3 yi3 shuo1 de5 geng4 hao3', 'Tôi đang học tiếng Trung, hy vọng nói tốt hơn.'],
        ['很高興認識大家，謝謝！', 'hen3 gao1 xing4 ren4 shi4 da4 jia1 xie4 xie5', 'Rất vui được quen mọi người, cảm ơn!'],
        ['我會努力學習。', 'wo3 hui4 nu3 li4 xue2 xi2', 'Tôi sẽ cố gắng học.']
      ],
      reading: {
        title: 'Bài mẫu: tự giới thiệu',
        text: [
          ['大家好，我叫阮氏香。', 'da4 jia1 hao3 wo3 jiao4 ruan3 shi4 xiang1', 'Chào mọi người, tôi tên Nguyễn Thị Hương.'],
          ['我是越南人，今年二十八歲。', 'wo3 shi4 yue4 nan2 ren2 jin1 nian2 er4 shi2 ba1 sui4', 'Tôi là người Việt Nam, năm nay 28 tuổi.'],
          ['我來台灣兩年了，現在住在桃園。', 'wo3 lai2 tai2 wan1 liang3 nian2 le5 xian4 zai4 zhu4 zai4 tao2 yuan2', 'Tôi đến Đài Loan 2 năm, hiện ở Đào Viên.'],
          ['我在工廠工作，工作很忙，但是老闆和同事都很好。', 'wo3 zai4 gong1 chang3 gong1 zuo4 gong1 zuo4 hen3 mang2 dan4 shi4 lao3 ban3 han4 tong2 shi4 dou1 hen3 hao3', 'Tôi làm ở nhà máy, công việc bận nhưng sếp và đồng nghiệp đều tốt.'],
          ['我喜歡聽音樂和做菜，週末常常去夜市。', 'wo3 xi3 huan1 ting1 yin1 yue4 han4 zuo4 cai4 zhou1 mo4 chang2 chang2 qu4 ye4 shi4', 'Tôi thích nghe nhạc và nấu ăn, cuối tuần hay đi chợ đêm.'],
          ['我正在學中文，希望可以說得更好。', 'wo3 zheng4 zai4 xue2 zhong1 wen2 xi1 wang4 ke3 yi3 shuo1 de5 geng4 hao3', 'Tôi đang học tiếng Trung, hy vọng nói tốt hơn.'],
          ['很高興認識大家，謝謝！', 'hen3 gao1 xing4 ren4 shi4 da4 jia1 xie4 xie5', 'Rất vui được quen mọi người, cảm ơn!']
        ]
      },
      selfUse: 'MỐC QUAN TRỌNG: bấm ghi âm và tự giới thiệu 1 phút bằng thông tin thật, không nhìn bài mẫu. Lưu lại để 3 tháng sau nghe lại.',
      milestone: true
    }
  );
})();
