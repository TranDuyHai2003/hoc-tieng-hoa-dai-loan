/* Giai đoạn 1 · phần mở rộng tuần 10–18 + hai tuần mới (trái cây – so sánh, sinh nhật – tặng quà) */
window.EXTRA = window.EXTRA || {};
Object.assign(EXTRA, {
  p1s10: {
    dialog2: [
      ['A Hương', '不好意思，請問附近有郵局嗎？', 'bu4 hao3 yi4 si5 qing3 wen4 fu4 jin4 you3 you2 ju2 ma5', 'Xin lỗi, gần đây có bưu điện không?'],
      ['Người đi đường', '有，在前面的路口左轉，就在銀行旁邊。', 'you3 zai4 qian2 mian4 de5 lu4 kou3 zuo3 zhuan3 jiu4 zai4 yin2 hang2 pang2 bian1', 'Có, rẽ trái ở ngã tư phía trước, ngay cạnh ngân hàng.'],
      ['A Hương', '走路要多久？', 'zou3 lu4 yao4 duo1 jiu3', 'Đi bộ mất bao lâu?'],
      ['Người đi đường', '大概三分鐘，很近。', 'da4 gai4 san1 fen1 zhong1 hen3 jin4', 'Khoảng 3 phút, rất gần.'],
      ['A Hương', '謝謝你！', 'xie4 xie5 ni3', 'Cảm ơn bạn!'],
      ['Người đi đường', '不客氣。', 'bu4 ke4 qi4', 'Không có gì.']
    ],
    drills: [
      ['請問{}在哪裡？', 'qing3 wen4 {} zai4 na3 li3', 'Xin hỏi ___ ở đâu?', [['廁所', 'ce4 suo3', 'nhà vệ sinh'], ['車站', 'che1 zhan4', 'nhà ga'], ['便利商店', 'bian4 li4 shang1 dian4', 'cửa hàng tiện lợi']]],
      ['銀行在超市{}。', 'yin2 hang2 zai4 chao1 shi4 {}', 'Ngân hàng ở ___ siêu thị', [['旁邊', 'pang2 bian1', 'bên cạnh'], ['對面', 'dui4 mian4', 'đối diện'], ['後面', 'hou4 mian4', 'phía sau']]],
      ['往前走，然後{}。', 'wang3 qian2 zou3 ran2 hou4 {}', 'Đi thẳng, rồi ___', [['左轉', 'zuo3 zhuan3', 'rẽ trái'], ['右轉', 'you4 zhuan3', 'rẽ phải'], ['過馬路', 'guo4 ma3 lu4', 'qua đường']]]
    ]
  },
  p1s11: {
    dialog2: [
      ['A Minh', '請問到台中車站，坐哪一班公車？', 'qing3 wen4 dao4 tai2 zhong1 che1 zhan4 zuo4 na3 yi1 ban1 gong1 che1', 'Xin hỏi đến ga Đài Trung đi xe buýt số mấy?'],
      ['Tài xế', '三百路，上車刷卡。', 'san1 bai3 lu4 shang4 che1 shua1 ka3', 'Tuyến 300, lên xe quẹt thẻ.'],
      ['A Minh', '要多久？', 'yao4 duo1 jiu3', 'Mất bao lâu?'],
      ['Tài xế', '大概二十五分鐘。到站我叫你。', 'da4 gai4 er4 shi2 wu3 fen1 zhong1 dao4 zhan4 wo3 jiao4 ni3', 'Khoảng 25 phút. Đến ga tôi gọi.'],
      ['A Minh', '謝謝！下車也要刷卡嗎？', 'xie4 xie5 xia4 che1 ye3 yao4 shua1 ka3 ma5', 'Cảm ơn! Xuống xe cũng phải quẹt thẻ à?'],
      ['Tài xế', '對，上下車都要刷。', 'dui4 shang4 xia4 che1 dou1 yao4 shua1', 'Đúng, lên xuống đều quẹt.']
    ],
    reading: { title: 'Đi làm bằng gì', text: [
      ['在台灣，很多人騎機車上班，因為很方便。', 'zai4 tai2 wan1 hen3 duo1 ren2 qi2 ji1 che1 shang4 ban1 yin1 wei4 hen3 fang1 bian4', 'Ở Đài Loan nhiều người đi làm bằng xe máy vì rất tiện.'],
      ['台北有捷運，從我家到公司只要二十分鐘。', 'tai2 bei3 you3 jie2 yun4 cong2 wo3 jia1 dao4 gong1 si1 zhi3 yao4 er4 shi2 fen1 zhong1', 'Đài Bắc có MRT, từ nhà tôi đến công ty chỉ 20 phút.'],
      ['坐公車和捷運都可以用悠遊卡，很方便。', 'zuo4 gong1 che1 han4 jie2 yun4 dou1 ke3 yi3 yong4 you1 you2 ka3 hen3 fang1 bian4', 'Xe buýt và MRT đều dùng được thẻ EasyCard, rất tiện.'],
      ['週末我常常坐火車去別的城市玩。', 'zhou1 mo4 wo3 chang2 chang2 zuo4 huo3 che1 qu4 bie2 de5 cheng2 shi4 wan2', 'Cuối tuần tôi hay đi tàu đến thành phố khác chơi.']
    ] },
    drills: [
      ['我{}上班。', 'wo3 {} shang4 ban1', 'Tôi đi làm bằng ___', [['坐公車', 'zuo4 gong1 che1', 'xe buýt'], ['騎機車', 'qi2 ji1 che1', 'xe máy'], ['走路', 'zou3 lu4', 'đi bộ']]],
      ['從{}到{}要多久？', 'cong2 {} dao4 {} yao4 duo1 jiu3', 'Từ ___ đến ___ mất bao lâu?', [['這裡，車站', 'zhe4 li3，che1 zhan4', 'đây, nhà ga'], ['台北，台中', 'tai2 bei3，tai2 zhong1', 'Đài Bắc, Đài Trung'], ['我家，公司', 'wo3 jia1，gong1 si1', 'nhà tôi, công ty']]],
      ['大概{}。', 'da4 gai4 {}', 'Khoảng ___', [['十分鐘', 'shi2 fen1 zhong1', '10 phút'], ['一個小時', 'yi1 ge5 xiao3 shi2', '1 tiếng'], ['兩個小時', 'liang3 ge5 xiao3 shi2', '2 tiếng']]]
    ]
  },
  p1s12: {
    dialog2: [
      ['Tiểu Lâm', '阿明，你有什麼興趣？', 'a1 ming2 ni3 you3 shen2 me5 xing4 qu4', 'A Minh, bạn có sở thích gì?'],
      ['A Minh', '我喜歡打羽毛球，你呢？', 'wo3 xi3 huan1 da3 yu3 mao2 qiu2 ni3 ne5', 'Tôi thích chơi cầu lông, còn bạn?'],
      ['Tiểu Lâm', '我也喜歡！我們星期六一起打，好不好？', 'wo3 ye3 xi3 huan1 wo3 men5 xing1 qi2 liu4 yi1 qi3 da3 hao3 bu4 hao3', 'Tôi cũng thích! Thứ Bảy mình chơi cùng nhé?'],
      ['A Minh', '好啊！在哪裡打？', 'hao3 a5 zai4 na3 li3 da3', 'Được! Chơi ở đâu?'],
      ['Tiểu Lâm', '公司附近有一個運動中心，很便宜。', 'gong1 si1 fu4 jin4 you3 yi1 ge5 yun4 dong4 zhong1 xin1 hen3 pian2 yi2', 'Gần công ty có một trung tâm thể thao, rất rẻ.'],
      ['A Minh', '太好了，我也常常去那裡游泳。', 'tai4 hao3 le5 wo3 ye3 chang2 chang2 qu4 na4 li3 you2 yong3', 'Tốt quá, tôi cũng hay đi bơi ở đó.']
    ],
    reading: { title: 'Sở thích của tôi', text: [
      ['我有很多興趣。', 'wo3 you3 hen3 duo1 xing4 qu4', 'Tôi có nhiều sở thích.'],
      ['我喜歡聽音樂，特別是越南的流行音樂。', 'wo3 xi3 huan1 ting1 yin1 yue4 te4 bie2 shi4 yue4 nan2 de5 liu2 xing2 yin1 yue4', 'Tôi thích nghe nhạc, đặc biệt là nhạc trẻ Việt Nam.'],
      ['週末我常常跟朋友去打球，有時候去看電影。', 'zhou1 mo4 wo3 chang2 chang2 gen1 peng2 you3 qu4 da3 qiu2 you3 shi2 hou4 qu4 kan4 dian4 ying3', 'Cuối tuần tôi hay đi chơi bóng với bạn, thỉnh thoảng đi xem phim.'],
      ['我不太喜歡跑步，因為太累了。', 'wo3 bu4 tai4 xi3 huan1 pao3 bu4 yin1 wei4 tai4 lei4 le5', 'Tôi không thích chạy bộ lắm, vì mệt quá.']
    ] },
    drills: [
      ['我喜歡{}。', 'wo3 xi3 huan1 {}', 'Tôi thích ___', [['看電影', 'kan4 dian4 ying3', 'xem phim'], ['唱歌', 'chang4 ge1', 'hát'], ['做菜', 'zuo4 cai4', 'nấu ăn']]],
      ['我們都喜歡{}。', 'wo3 men5 dou1 xi3 huan1 {}', 'Chúng tôi đều thích ___', [['運動', 'yun4 dong4', 'thể thao'], ['旅行', 'lv3 xing2', 'du lịch'], ['聽音樂', 'ting1 yin1 yue4', 'nghe nhạc']]],
      ['你喜歡{}還是{}？', 'ni3 xi3 huan1 {} hai2 shi4 {}', 'Bạn thích ___ hay ___?', [['唱歌，跳舞', 'chang4 ge1，tiao4 wu3', 'hát, nhảy'], ['游泳，跑步', 'you2 yong3，pao3 bu4', 'bơi, chạy'], ['看書，看電視', 'kan4 shu1，kan4 dian4 shi4', 'đọc sách, xem tivi']]]
    ]
  },
  p1s13: {
    dialog2: [
      ['A Hương', '明天我們要去海邊，天氣怎麼樣？', 'ming2 tian1 wo3 men5 yao4 qu4 hai3 bian1 tian1 qi4 zen3 me5 yang4', 'Mai mình đi biển, thời tiết thế nào?'],
      ['Tiểu Linh', '我看一下……明天晴天，三十三度。', 'wo3 kan4 yi1 xia4 ming2 tian1 qing2 tian1 san1 shi2 san1 du4', 'Để xem... mai nắng, 33 độ.'],
      ['A Hương', '太熱了！要帶帽子和水。', 'tai4 re4 le5 yao4 dai4 mao4 zi5 han4 shui3', 'Nóng quá! Phải mang mũ và nước.'],
      ['Tiểu Linh', '下午可能會下雨，也帶雨傘吧。', 'xia4 wu3 ke3 neng2 hui4 xia4 yu3 ye3 dai4 yu3 san3 ba5', 'Chiều có thể mưa, mang ô luôn nhé.'],
      ['A Hương', '好。台灣的夏天真的很熱。', 'hao3 tai2 wan1 de5 xia4 tian1 zhen1 de5 hen3 re4', 'Ừ. Mùa hè Đài Loan thật sự rất nóng.'],
      ['Tiểu Linh', '對啊，跟越南差不多吧？', 'dui4 a5 gen1 yue4 nan2 cha4 bu4 duo1 ba5', 'Ừ, cũng gần giống Việt Nam nhỉ?']
    ],
    drills: [
      ['今天很{}。', 'jin1 tian1 hen3 {}', 'Hôm nay rất ___', [['熱', 're4', 'nóng'], ['冷', 'leng3', 'lạnh'], ['舒服', 'shu1 fu2', 'dễ chịu']]],
      ['明天會{}嗎？', 'ming2 tian1 hui4 {} ma5', 'Mai có ___ không?', [['下雨', 'xia4 yu3', 'mưa'], ['很冷', 'hen3 leng3', 'rất lạnh'], ['放假', 'fang4 jia4', 'được nghỉ']]],
      ['記得帶{}。', 'ji4 de5 dai4 {}', 'Nhớ mang ___', [['雨傘', 'yu3 san3', 'ô'], ['外套', 'wai4 tao4', 'áo khoác'], ['水', 'shui3', 'nước']]]
    ]
  },
  p1s14: {
    dialog2: [
      ['A Minh', '班長，我今天肚子很痛，想請假去看醫生。', 'ban1 zhang3 wo3 jin1 tian1 du4 zi5 hen3 tong4 xiang3 qing3 jia4 qu4 kan4 yi1 sheng1', 'Tổ trưởng, hôm nay tôi đau bụng lắm, muốn xin nghỉ đi khám.'],
      ['Tổ trưởng', '好，你去吧。有健保卡嗎？', 'hao3 ni3 qu4 ba5 you3 jian4 bao3 ka3 ma5', 'Được, đi đi. Có thẻ bảo hiểm không?'],
      ['A Minh', '有。附近哪裡有診所？', 'you3 fu4 jin4 na3 li3 you3 zhen3 suo3', 'Có. Gần đây có phòng khám ở đâu?'],
      ['Tổ trưởng', '出門右轉，走五分鐘就有一家。', 'chu1 men2 you4 zhuan3 zou3 wu3 fen1 zhong1 jiu4 you3 yi1 jia1', 'Ra cửa rẽ phải, đi 5 phút có một tiệm.'],
      ['A Minh', '謝謝。明天我可以上班。', 'xie4 xie5 ming2 tian1 wo3 ke3 yi3 shang4 ban1', 'Cảm ơn. Mai tôi đi làm được.'],
      ['Tổ trưởng', '好好休息，不用急。', 'hao3 hao3 xiu1 xi2 bu4 yong4 ji2', 'Nghỉ cho khoẻ, không cần vội.']
    ],
    reading: { title: 'Đi khám bệnh', text: [
      ['昨天我發燒了，頭很痛，所以去診所看醫生。', 'zuo2 tian1 wo3 fa1 shao1 le5 tou2 hen3 tong4 suo3 yi3 qu4 zhen3 suo3 kan4 yi1 sheng1', 'Hôm qua tôi bị sốt, đau đầu, nên đi phòng khám.'],
      ['我先掛號，給護士健保卡，然後等了二十分鐘。', 'wo3 xian1 gua4 hao4 gei3 hu4 shi4 jian4 bao3 ka3 ran2 hou4 deng3 le5 er4 shi2 fen1 zhong1', 'Tôi đăng ký trước, đưa y tá thẻ bảo hiểm, rồi đợi 20 phút.'],
      ['醫生說我感冒了，要多喝水，多休息。', 'yi1 sheng1 shuo1 wo3 gan3 mao4 le5 yao4 duo1 he1 shui3 duo1 xiu1 xi2', 'Bác sĩ nói tôi bị cảm, phải uống nhiều nước, nghỉ nhiều.'],
      ['藥一天吃三次，飯後吃。看病只要一百五十塊，很便宜。', 'yao4 yi1 tian1 chi1 san1 ci4 fan4 hou4 chi1 kan4 bing4 zhi3 yao4 yi1 bai3 wu3 shi2 kuai4 hen3 pian2 yi2', 'Thuốc ngày uống 3 lần sau ăn. Khám chỉ 150 đồng, rất rẻ.']
    ] },
    drills: [
      ['我{}。', 'wo3 {}', 'Tôi ___', [['頭痛', 'tou2 tong4', 'đau đầu'], ['肚子痛', 'du4 zi5 tong4', 'đau bụng'], ['發燒了', 'fa1 shao1 le5', 'bị sốt']]],
      ['一天吃{}次藥。', 'yi1 tian1 chi1 {} ci4 yao4', 'Ngày uống thuốc ___ lần', [['一', 'yi1', '1'], ['兩', 'liang3', '2'], ['三', 'san1', '3']]],
      ['我想{}。', 'wo3 xiang3 {}', 'Tôi muốn ___', [['請假', 'qing3 jia4', 'xin nghỉ'], ['看醫生', 'kan4 yi1 sheng1', 'đi khám'], ['休息', 'xiu1 xi2', 'nghỉ ngơi']]]
    ]
  },
  p1s15: {
    dialog2: [
      ['A Hương', '喂，小玲，星期天你有空嗎？', 'wei2 xiao3 ling2 xing1 qi2 tian1 ni3 you3 kong4 ma5', 'Alô, Tiểu Linh, Chủ nhật bạn rảnh không?'],
      ['Tiểu Linh', '星期天早上要加班，下午有空。', 'xing1 qi2 tian1 zao3 shang4 yao4 jia1 ban1 xia4 wu3 you3 kong4', 'Sáng Chủ nhật phải tăng ca, chiều rảnh.'],
      ['A Hương', '那下午一起去逛街，怎麼樣？', 'na4 xia4 wu3 yi1 qi3 qu4 guang4 jie1 zen3 me5 yang4', 'Vậy chiều cùng đi dạo phố nhé?'],
      ['Tiểu Linh', '好啊，三點在捷運站見面？', 'hao3 a5 san1 dian3 zai4 jie2 yun4 zhan4 jian4 mian4', 'Được, 3 giờ gặp ở ga MRT?'],
      ['A Hương', '沒問題。到了我傳訊息給你。', 'mei2 wen4 ti2 dao4 le5 wo3 chuan2 xun4 xi2 gei3 ni3', 'OK. Đến nơi tôi nhắn cho bạn.'],
      ['Tiểu Linh', '好，星期天見！', 'hao3 xing1 qi2 tian1 jian4', 'Ừ, Chủ nhật gặp!']
    ],
    drills: [
      ['{}你有空嗎？', '{} ni3 you3 kong4 ma5', '___ bạn rảnh không?', [['明天晚上', 'ming2 tian1 wan3 shang4', 'tối mai'], ['星期六', 'xing1 qi2 liu4', 'thứ Bảy'], ['下午三點', 'xia4 wu3 san1 dian3', '3 giờ chiều']]],
      ['我們一起{}，怎麼樣？', 'wo3 men5 yi1 qi3 {} zen3 me5 yang4', 'Chúng ta cùng ___ nhé?', [['吃飯', 'chi1 fan4', 'ăn cơm'], ['看電影', 'kan4 dian4 ying3', 'xem phim'], ['去夜市', 'qu4 ye4 shi4', 'đi chợ đêm']]],
      ['不好意思，我{}。', 'bu4 hao3 yi4 si5 wo3 {}', 'Ngại quá, tôi ___', [['要加班', 'yao4 jia1 ban1', 'phải tăng ca'], ['沒有空', 'mei2 you3 kong4', 'không rảnh'], ['要上課', 'yao4 shang4 ke4', 'phải đi học']]]
    ]
  },
  p1s16: {
    dialog2: [
      ['A Minh', '你好，我在網路上看到你的房間。', 'ni3 hao3 wo3 zai4 wang3 lu4 shang4 kan4 dao4 ni3 de5 fang2 jian1', 'Chào, tôi thấy phòng của anh trên mạng.'],
      ['Chủ nhà', '你好，房間在三樓，有冷氣和洗衣機。', 'ni3 hao3 fang2 jian1 zai4 san1 lou2 you3 leng3 qi4 han4 xi3 yi1 ji1', 'Chào, phòng ở tầng 3, có máy lạnh và máy giặt.'],
      ['A Minh', '房租多少？', 'fang2 zu1 duo1 shao3', 'Tiền thuê bao nhiêu?'],
      ['Chủ nhà', '一個月七千五，水費包，電費另外算。', 'yi1 ge5 yue4 qi1 qian1 wu3 shui3 fei4 bao1 dian4 fei4 ling4 wai4 suan4', 'Một tháng 7.500, bao nước, điện tính riêng.'],
      ['A Minh', '我可以今天去看房間嗎？', 'wo3 ke3 yi3 jin1 tian1 qu4 kan4 fang2 jian1 ma5', 'Hôm nay tôi đến xem phòng được không?'],
      ['Chủ nhà', '可以，晚上七點以後都可以。', 'ke3 yi3 wan3 shang4 qi1 dian3 yi3 hou4 dou1 ke3 yi3', 'Được, sau 7 giờ tối lúc nào cũng được.']
    ],
    drills: [
      ['我住在{}。', 'wo3 zhu4 zai4 {}', 'Tôi sống ở ___', [['台北', 'tai2 bei3', 'Đài Bắc'], ['公司宿舍', 'gong1 si1 su4 she4', 'ký túc xá công ty'], ['車站附近', 'che1 zhan4 fu4 jin4', 'gần nhà ga']]],
      ['房間裡有{}。', 'fang2 jian1 li3 you3 {}', 'Trong phòng có ___', [['床和桌子', 'chuang2 han4 zhuo1 zi5', 'giường và bàn'], ['冷氣', 'leng3 qi4', 'máy lạnh'], ['冰箱', 'bing1 xiang1', 'tủ lạnh']]],
      ['我的手機在{}。', 'wo3 de5 shou3 ji1 zai4 {}', 'Điện thoại tôi ở ___', [['桌子上', 'zhuo1 zi5 shang4', 'trên bàn'], ['床上', 'chuang2 shang4', 'trên giường'], ['包包裡', 'bao1 bao1 li3', 'trong túi']]]
    ]
  },
  p1s17: {
    dialog2: [
      ['Tiểu Lâm', '阿香，你去過九份嗎？', 'a1 xiang1 ni3 qu4 guo4 jiu3 fen4 ma5', 'A Hương, bạn đi Cửu Phần chưa?'],
      ['A Hương', '去過一次，去年跟朋友去的。', 'qu4 guo4 yi1 ci4 qu4 nian2 gen1 peng2 you3 qu4 de5', 'Đi một lần rồi, năm ngoái đi với bạn.'],
      ['Tiểu Lâm', '好玩嗎？', 'hao3 wan2 ma5', 'Vui không?'],
      ['A Hương', '很好玩，可是人太多了。你呢？', 'hen3 hao3 wan2 ke3 shi4 ren2 tai4 duo1 le5 ni3 ne5', 'Rất vui, nhưng đông quá. Còn bạn?'],
      ['Tiểu Lâm', '我還沒去過，下個月想去。', 'wo3 hai2 mei2 qu4 guo4 xia4 ge5 yue4 xiang3 qu4', 'Tôi chưa đi, tháng sau muốn đi.'],
      ['A Hương', '那我們一起去吧！', 'na4 wo3 men5 yi1 qi3 qu4 ba5', 'Vậy mình đi cùng nhé!']
    ],
    reading: { title: 'Ba năm ở Đài Loan', text: [
      ['我來台灣三年了。', 'wo3 lai2 tai2 wan1 san1 nian2 le5', 'Tôi đến Đài Loan ba năm rồi.'],
      ['我去過台北、台中和高雄，還沒去過花蓮。', 'wo3 qu4 guo4 tai2 bei3 tai2 zhong1 han4 gao1 xiong2 hai2 mei2 qu4 guo4 hua1 lian2', 'Tôi đã đi Đài Bắc, Đài Trung và Cao Hùng, chưa đi Hoa Liên.'],
      ['我吃過很多台灣菜，最喜歡牛肉麵和小籠包。', 'wo3 chi1 guo4 hen3 duo1 tai2 wan1 cai4 zui4 xi3 huan1 niu2 rou4 mian4 han4 xiao3 long2 bao1', 'Tôi đã ăn nhiều món Đài, thích nhất mì bò và tiểu long bao.'],
      ['去年我回越南一次，今年過年也想回去。', 'qu4 nian2 wo3 hui2 yue4 nan2 yi1 ci4 jin1 nian2 guo4 nian2 ye3 xiang3 hui2 qu4', 'Năm ngoái tôi về Việt Nam một lần, Tết năm nay cũng muốn về.']
    ] },
    drills: [
      ['你{}過嗎？', 'ni3 {} guo4 ma5', 'Bạn đã từng ___ chưa?', [['去台北', 'qu4 tai2 bei3', 'đi Đài Bắc'], ['吃臭豆腐', 'chi1 chou4 dou4 fu3', 'ăn đậu phụ thối'], ['坐高鐵', 'zuo4 gao1 tie3', 'đi tàu cao tốc']]],
      ['我已經{}了。', 'wo3 yi3 jing1 {} le5', 'Tôi đã ___ rồi', [['吃飯', 'chi1 fan4', 'ăn cơm'], ['下班', 'xia4 ban1', 'tan làm'], ['做完', 'zuo4 wan2', 'làm xong']]],
      ['我來台灣{}了。', 'wo3 lai2 tai2 wan1 {} le5', 'Tôi đến Đài Loan ___ rồi', [['一年', 'yi1 nian2', '1 năm'], ['兩年半', 'liang3 nian2 ban4', '2 năm rưỡi'], ['三個月', 'san1 ge5 yue4', '3 tháng']]]
    ]
  },
  p1s18: {
    drills: [
      ['我來自{}。', 'wo3 lai2 zi4 {}', 'Tôi đến từ ___', [['越南', 'yue4 nan2', 'Việt Nam'], ['河內', 'he2 nei4', 'Hà Nội'], ['胡志明市', 'hu2 zhi4 ming2 shi4', 'TP. Hồ Chí Minh']]],
      ['我在{}工作，我喜歡{}。', 'wo3 zai4 {} gong1 zuo4 wo3 xi3 huan1 {}', 'Tôi làm ở ___, tôi thích ___', [['工廠，聽音樂', 'gong1 chang3，ting1 yin1 yue4', 'nhà máy, nghe nhạc'], ['醫院，做菜', 'yi1 yuan4，zuo4 cai4', 'bệnh viện, nấu ăn'], ['餐廳，運動', 'can1 ting1，yun4 dong4', 'nhà hàng, thể thao']]],
      ['我希望{}。', 'wo3 xi1 wang4 {}', 'Tôi hy vọng ___', [['中文說得更好', 'zhong1 wen2 shuo1 de5 geng4 hao3', 'nói tiếng Trung tốt hơn'], ['認識更多朋友', 'ren4 shi4 geng4 duo1 peng2 you3', 'quen nhiều bạn hơn'], ['找到好工作', 'zhao3 dao4 hao3 gong1 zuo4', 'tìm được việc tốt']]]
    ]
  }
});
/* Hai tuần mới cho Giai đoạn 1 */
(function () {
  var p1 = COURSE.filter(function (p) { return p.id === 'p1'; })[0];
  var idx = p1.sessions.findIndex(function (s) { return s.id === 'p1s18'; });
  p1.sessions.splice(idx, 0,
    {
      id: 'p1s19', title: 'Trái cây và so sánh', mins: 30,
      goal: 'Mua trái cây, nói thích loại nào hơn; dùng 比, 一樣, 最 ở mức cơ bản.',
      focus: '水果 shuǐguǒ: ui = uây, uo = uô. 比 bǐ thanh 3.',
      theory: [
        { t: 'A 比 B + tính từ', b: '芒果比蘋果甜 (Xoài ngọt hơn táo). Không nói 比…很甜. Muốn nói "hơn nhiều": 比…甜多了; "hơn một chút": 比…甜一點.' },
        { t: 'A 跟 B 一樣 + tính từ', b: '西瓜跟木瓜一樣便宜 (Dưa hấu rẻ như đu đủ). Phủ định: 不一樣 hoặc A 沒有 B 那麼 + tính từ.' },
        { t: '最 = nhất', b: '我最喜歡芒果 (Tôi thích xoài nhất). 最 đứng trước tính từ hoặc 喜歡.' },
        { t: 'Trái cây Đài Loan', b: 'Đài Loan nổi tiếng là 水果王國 (vương quốc trái cây). Mùa hè: 芒果, 荔枝, 西瓜, 鳳梨; mùa đông: 柳丁, 草莓. Chợ bán theo 斤 (600g).' }
      ],
      vocab: [
        ['水果', 'shui3 guo3', 'trái cây', 'thủy quả'],
        ['芒果', 'mang2 guo3', 'xoài', 'mang quả'],
        ['西瓜', 'xi1 gua1', 'dưa hấu', 'tây qua'],
        ['鳳梨', 'feng4 li2', 'dứa (thơm)', 'phượng lê', 'đại lục nói 菠蘿'],
        ['荔枝', 'li4 zhi1', 'vải', 'lệ chi'],
        ['葡萄', 'pu2 tao2', 'nho', 'bồ đào'],
        ['木瓜', 'mu4 gua1', 'đu đủ', 'mộc qua'],
        ['柳丁', 'liu3 ding1', 'cam', 'liễu đinh', 'cách gọi Đài Loan'],
        ['草莓', 'cao3 mei2', 'dâu tây', 'thảo môi'],
        ['甜', 'tian2', 'ngọt', 'điềm'],
        ['酸', 'suan1', 'chua', 'toan'],
        ['新鮮', 'xin1 xian1', 'tươi', 'tân tiên'],
        ['比', 'bi3', 'hơn (so sánh)', 'tỷ'],
        ['一樣', 'yi1 yang4', 'giống nhau', 'nhất dạng'],
        ['最', 'zui4', 'nhất', 'tối'],
        ['比較', 'bi3 jiao4', 'tương đối, hơn', 'tỷ giảo']
      ],
      sentences: [
        ['芒果比蘋果甜。', 'mang2 guo3 bi3 ping2 guo3 tian2', 'Xoài ngọt hơn táo.'],
        ['西瓜跟木瓜一樣便宜。', 'xi1 gua1 gen1 mu4 gua1 yi1 yang4 pian2 yi2', 'Dưa hấu rẻ như đu đủ.'],
        ['我最喜歡吃荔枝。', 'wo3 zui4 xi3 huan1 chi1 li4 zhi1', 'Tôi thích ăn vải nhất.'],
        ['台灣的水果比越南的貴一點。', 'tai2 wan1 de5 shui3 guo3 bi3 yue4 nan2 de5 gui4 yi1 dian3', 'Trái cây Đài Loan đắt hơn Việt Nam một chút.'],
        ['這個鳳梨很新鮮，但是有一點酸。', 'zhe4 ge5 feng4 li2 hen3 xin1 xian1 dan4 shi4 you3 yi1 dian3 suan1', 'Quả dứa này rất tươi, nhưng hơi chua.'],
        ['草莓比較貴，冬天才有。', 'cao3 mei2 bi3 jiao4 gui4 dong1 tian1 cai2 you3', 'Dâu tây tương đối đắt, mùa đông mới có.'],
        ['哪一種水果最好吃？', 'na3 yi1 zhong3 shui3 guo3 zui4 hao3 chi1', 'Loại trái cây nào ngon nhất?']
      ],
      dialog: [
        ['Chủ sạp', '小姐，要買什麼水果？今天芒果很甜。', 'xiao3 jie3 yao4 mai3 shen2 me5 shui3 guo3 jin1 tian1 mang2 guo3 hen3 tian2', 'Cô ơi, mua trái cây gì? Hôm nay xoài rất ngọt.'],
        ['A Hương', '芒果一斤多少？', 'mang2 guo3 yi1 jin1 duo1 shao3', 'Xoài một cân bao nhiêu?'],
        ['Chủ sạp', '八十塊。荔枝比較便宜，一斤六十。', 'ba1 shi2 kuai4 li4 zhi1 bi3 jiao4 pian2 yi2 yi1 jin1 liu4 shi2', '80 đồng. Vải rẻ hơn, một cân 60.'],
        ['A Hương', '荔枝甜嗎？', 'li4 zhi1 tian2 ma5', 'Vải ngọt không?'],
        ['Chủ sạp', '跟芒果一樣甜，你試試看。', 'gen1 mang2 guo3 yi1 yang4 tian2 ni3 shi4 shi4 kan4', 'Ngọt như xoài, cô thử xem.'],
        ['A Hương', '真的很甜！那我要兩斤荔枝、一斤芒果。', 'zhen1 de5 hen3 tian2 na4 wo3 yao4 liang3 jin1 li4 zhi1 yi1 jin1 mang2 guo3', 'Ngọt thật! Vậy lấy 2 cân vải, 1 cân xoài.']
      ],
      selfUse: 'Nói 3 loại trái cây bạn thích theo thứ tự, so sánh chúng bằng 比 và 最; nói trái cây Việt Nam và Đài Loan khác nhau thế nào.'
    },
    {
      id: 'p1s20', title: 'Sinh nhật, chúc mừng và tặng quà', mins: 30,
      goal: 'Chúc mừng sinh nhật, tặng và nhận quà, mời dự tiệc; dùng 祝, 送, 給.',
      focus: '祝 zhù: zh cong lưỡi + u. 送 sòng: ong = ung.',
      theory: [
        { t: '祝 + người + lời chúc', b: '祝你生日快樂 (Chúc bạn sinh nhật vui vẻ). 祝你身體健康. Lời chúc ngắn gọn: 生日快樂！ 恭喜！' },
        { t: '送 / 給', b: '送 + người + quà = tặng ai cái gì: 我送你一個蛋糕. 給 + người + vật = đưa/cho: 給你. Nhận quà nói: 謝謝，你太客氣了.' },
        { t: 'Mời', b: '請你來我家吃飯 (mời bạn đến nhà tôi ăn cơm). 歡迎 = hoan nghênh. 一定要來喔！ (nhất định phải đến nhé).' },
        { t: 'Văn hoá', b: 'Người Đài tổ chức sinh nhật đơn giản: ăn cùng nhau, cắt bánh 蛋糕, hát 生日快樂歌. Mừng tuổi hoặc tiền thưởng đựng trong 紅包. Không tặng đồng hồ (送鐘 nghe như 送終).' }
      ],
      vocab: [
        ['生日快樂', 'sheng1 ri4 kuai4 le4', 'sinh nhật vui vẻ', 'sinh nhật khoái lạc'],
        ['祝', 'zhu4', 'chúc', 'chúc'],
        ['恭喜', 'gong1 xi3', 'chúc mừng', 'cung hỷ'],
        ['禮物', 'li3 wu4', 'quà', 'lễ vật'],
        ['送', 'song4', 'tặng', 'tống'],
        ['蛋糕', 'dan4 gao1', 'bánh kem', 'đản cao'],
        ['蠟燭', 'la4 zhu2', 'nến', 'lạp chúc'],
        ['派對', 'pai4 dui4', 'tiệc', 'phái đối'],
        ['請客', 'qing3 ke4', 'mời (bao ăn)', 'thỉnh khách'],
        ['慶祝', 'qing4 zhu4', 'chúc mừng, kỷ niệm', 'khánh chúc'],
        ['許願', 'xu3 yuan4', 'ước', 'hứa nguyện'],
        ['客氣', 'ke4 qi4', 'khách sáo', 'khách khí'],
        ['喜歡', 'xi3 huan1', 'thích', 'hỉ hoan'],
        ['唱生日歌', 'chang4 sheng1 ri4 ge1', 'hát bài sinh nhật', 'xướng sinh nhật ca'],
        ['歲', 'sui4', 'tuổi', 'tuế'],
        ['卡片', 'ka3 pian4', 'thiệp', 'tạp phiến']
      ],
      sentences: [
        ['祝你生日快樂！', 'zhu4 ni3 sheng1 ri4 kuai4 le4', 'Chúc bạn sinh nhật vui vẻ!'],
        ['這是送你的禮物，希望你喜歡。', 'zhe4 shi4 song4 ni3 de5 li3 wu4 xi1 wang4 ni3 xi3 huan1', 'Đây là quà tặng bạn, mong bạn thích.'],
        ['謝謝，你太客氣了！', 'xie4 xie5 ni3 tai4 ke4 qi4 le5', 'Cảm ơn, bạn khách sáo quá!'],
        ['星期六我生日，請你來我家吃蛋糕。', 'xing1 qi2 liu4 wo3 sheng1 ri4 qing3 ni3 lai2 wo3 jia1 chi1 dan4 gao1', 'Thứ Bảy sinh nhật tôi, mời bạn đến nhà ăn bánh.'],
        ['今天老闆請客！', 'jin1 tian1 lao3 ban3 qing3 ke4', 'Hôm nay sếp bao!'],
        ['先許願，再吹蠟燭。', 'xian1 xu3 yuan4 zai4 chui1 la4 zhu2', 'Ước trước, rồi thổi nến.'],
        ['恭喜你找到新工作！', 'gong1 xi3 ni3 zhao3 dao4 xin1 gong1 zuo4', 'Chúc mừng bạn tìm được việc mới!']
      ],
      dialog: [
        ['Mọi người', '阿香，生日快樂！', 'a1 xiang1 sheng1 ri4 kuai4 le4', 'A Hương, sinh nhật vui vẻ!'],
        ['A Hương', '謝謝大家！你們怎麼知道今天是我生日？', 'xie4 xie5 da4 jia1 ni3 men5 zen3 me5 zhi1 dao4 jin1 tian1 shi4 wo3 sheng1 ri4', 'Cảm ơn mọi người! Sao biết hôm nay sinh nhật tôi?'],
        ['Tiểu Linh', '班長說的。這是我們送你的禮物。', 'ban1 zhang3 shuo1 de5 zhe4 shi4 wo3 men5 song4 ni3 de5 li3 wu4', 'Tổ trưởng nói. Đây là quà chúng tôi tặng bạn.'],
        ['A Hương', '哇，太客氣了！我可以打開嗎？', 'wa1 tai4 ke4 qi4 le5 wo3 ke3 yi3 da3 kai1 ma5', 'Ôi, khách sáo quá! Tôi mở được không?'],
        ['Tiểu Linh', '當然可以。先吹蠟燭，許個願吧！', 'dang1 ran2 ke3 yi3 xian1 chui1 la4 zhu2 xu3 ge5 yuan4 ba5', 'Tất nhiên. Thổi nến trước, ước một điều đi!'],
        ['A Hương', '我希望大家身體健康，工作順利！', 'wo3 xi1 wang4 da4 jia1 shen1 ti3 jian4 kang1 gong1 zuo4 shun4 li4', 'Tôi mong mọi người khoẻ mạnh, công việc thuận lợi!']
      ],
      selfUse: 'Nói lời chúc sinh nhật cho một người bạn, nói bạn tặng gì và mời họ đi đâu ăn mừng.'
    }
  );
})();
EXTRA.p1s19 = {
  dialog2: [
    ['Tiểu Lâm', '你覺得台灣的水果怎麼樣？', 'ni3 jue2 de5 tai2 wan1 de5 shui3 guo3 zen3 me5 yang4', 'Bạn thấy trái cây Đài Loan thế nào?'],
    ['A Minh', '很好吃，特別是芒果，比越南的大。', 'hen3 hao3 chi1 te4 bie2 shi4 mang2 guo3 bi3 yue4 nan2 de5 da4', 'Rất ngon, nhất là xoài, to hơn ở Việt Nam.'],
    ['Tiểu Lâm', '越南有什麼水果？', 'yue4 nan2 you3 shen2 me5 shui3 guo3', 'Việt Nam có trái cây gì?'],
    ['A Minh', '很多，跟台灣差不多，但是比較便宜。', 'hen3 duo1 gen1 tai2 wan1 cha4 bu4 duo1 dan4 shi4 bi3 jiao4 pian2 yi2', 'Nhiều, gần giống Đài Loan, nhưng rẻ hơn.'],
    ['Tiểu Lâm', '你最喜歡哪一種？', 'ni3 zui4 xi3 huan1 na3 yi1 zhong3', 'Bạn thích loại nào nhất?'],
    ['A Minh', '榴槤！可是很多台灣人不喜歡。', 'liu2 lian2 ke3 shi4 hen3 duo1 tai2 wan1 ren2 bu4 xi3 huan1', 'Sầu riêng! Nhưng nhiều người Đài không thích.']
  ],
  reading: { title: 'Vương quốc trái cây', text: [
    ['台灣是水果王國，一年四季都有水果。', 'tai2 wan1 shi4 shui3 guo3 wang2 guo2 yi1 nian2 si4 ji4 dou1 you3 shui3 guo3', 'Đài Loan là vương quốc trái cây, bốn mùa đều có.'],
    ['夏天有芒果、荔枝和西瓜；冬天有柳丁和草莓。', 'xia4 tian1 you3 mang2 guo3 li4 zhi1 han4 xi1 gua1 dong1 tian1 you3 liu3 ding1 han4 cao3 mei2', 'Hè có xoài, vải, dưa hấu; đông có cam và dâu.'],
    ['我覺得台灣的鳳梨最好吃，又甜又新鮮。', 'wo3 jue2 de5 tai2 wan1 de5 feng4 li2 zui4 hao3 chi1 you4 tian2 you4 xin1 xian1', 'Tôi thấy dứa Đài Loan ngon nhất, vừa ngọt vừa tươi.'],
    ['水果在市場買比在超市買便宜。', 'shui3 guo3 zai4 shi4 chang3 mai3 bi3 zai4 chao1 shi4 mai3 pian2 yi2', 'Mua trái cây ở chợ rẻ hơn ở siêu thị.']
  ] },
  drills: [
    ['{}比{}甜。', '{} bi3 {} tian2', '___ ngọt hơn ___', [['芒果，蘋果', 'mang2 guo3，ping2 guo3', 'xoài, táo'], ['西瓜，木瓜', 'xi1 gua1，mu4 gua1', 'dưa hấu, đu đủ'], ['荔枝，葡萄', 'li4 zhi1，pu2 tao2', 'vải, nho']]],
    ['我最喜歡{}。', 'wo3 zui4 xi3 huan1 {}', 'Tôi thích ___ nhất', [['芒果', 'mang2 guo3', 'xoài'], ['草莓', 'cao3 mei2', 'dâu tây'], ['鳳梨', 'feng4 li2', 'dứa']]],
    ['{}跟{}一樣貴。', '{} gen1 {} yi1 yang4 gui4', '___ đắt như ___', [['草莓，葡萄', 'cao3 mei2，pu2 tao2', 'dâu, nho'], ['牛肉，魚', 'niu2 rou4，yu2', 'thịt bò, cá'], ['咖啡，奶茶', 'ka1 fei1，nai3 cha2', 'cà phê, trà sữa']]]
  ]
};
EXTRA.p1s20 = {
  dialog2: [
    ['A Minh', '小林，下星期五是我生日，我請大家吃飯。', 'xiao3 lin2 xia4 xing1 qi2 wu3 shi4 wo3 sheng1 ri4 wo3 qing3 da4 jia1 chi1 fan4', 'Tiểu Lâm, thứ Sáu tuần sau sinh nhật tôi, tôi mời mọi người ăn.'],
    ['Tiểu Lâm', '太好了！在哪裡吃？', 'tai4 hao3 le5 zai4 na3 li3 chi1', 'Tuyệt! Ăn ở đâu?'],
    ['A Minh', '公司附近的越南餐廳，晚上七點。', 'gong1 si1 fu4 jin4 de5 yue4 nan2 can1 ting1 wan3 shang4 qi1 dian3', 'Nhà hàng Việt gần công ty, 7 giờ tối.'],
    ['Tiểu Lâm', '我一定去。你想要什麼禮物？', 'wo3 yi1 ding4 qu4 ni3 xiang3 yao4 shen2 me5 li3 wu4', 'Tôi nhất định đến. Bạn muốn quà gì?'],
    ['A Minh', '不用送禮物，人來就好！', 'bu4 yong4 song4 li3 wu4 ren2 lai2 jiu4 hao3', 'Không cần quà, đến là được!'],
    ['Tiểu Lâm', '那我帶一個蛋糕去。', 'na4 wo3 dai4 yi1 ge5 dan4 gao1 qu4', 'Vậy tôi mang một cái bánh kem.']
  ],
  reading: { title: 'Sinh nhật ở nhà máy', text: [
    ['上個星期五是阿香的生日。', 'shang4 ge5 xing1 qi2 wu3 shi4 a1 xiang1 de5 sheng1 ri4', 'Thứ Sáu tuần trước là sinh nhật A Hương.'],
    ['同事們買了一個蛋糕，還送她一張卡片。', 'tong2 shi4 men5 mai3 le5 yi1 ge5 dan4 gao1 hai2 song4 ta1 yi1 zhang1 ka3 pian4', 'Đồng nghiệp mua một bánh kem, còn tặng cô một tấm thiệp.'],
    ['大家一起唱生日歌，阿香許了願，然後吹蠟燭。', 'da4 jia1 yi1 qi3 chang4 sheng1 ri4 ge1 a1 xiang1 xu3 le5 yuan4 ran2 hou4 chui1 la4 zhu2', 'Mọi người cùng hát, A Hương ước rồi thổi nến.'],
    ['她說：「謝謝大家，這是我在台灣最難忘的生日。」', 'ta1 shuo1 xie4 xie5 da4 jia1 zhe4 shi4 wo3 zai4 tai2 wan1 zui4 nan2 wang4 de5 sheng1 ri4', 'Cô nói: "Cảm ơn mọi người, đây là sinh nhật khó quên nhất của tôi ở Đài Loan."']
  ] },
  drills: [
    ['祝你{}！', 'zhu4 ni3 {}', 'Chúc bạn ___!', [['生日快樂', 'sheng1 ri4 kuai4 le4', 'sinh nhật vui vẻ'], ['身體健康', 'shen1 ti3 jian4 kang1', 'sức khoẻ'], ['工作順利', 'gong1 zuo4 shun4 li4', 'công việc thuận lợi']]],
    ['這是送你的{}。', 'zhe4 shi4 song4 ni3 de5 {}', 'Đây là ___ tặng bạn', [['禮物', 'li3 wu4', 'quà'], ['蛋糕', 'dan4 gao1', 'bánh kem'], ['卡片', 'ka3 pian4', 'thiệp']]],
    ['請你來{}。', 'qing3 ni3 lai2 {}', 'Mời bạn đến ___', [['我家吃飯', 'wo3 jia1 chi1 fan4', 'nhà tôi ăn cơm'], ['我的生日派對', 'wo3 de5 sheng1 ri4 pai4 dui4', 'tiệc sinh nhật tôi'], ['喝咖啡', 'he1 ka1 fei1', 'uống cà phê']]]
  ]
};
