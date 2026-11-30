/* Giai đoạn 0: Phát âm & bộ thủ */
window.COURSE = window.COURSE || [];
COURSE.push({
  id: 'p0', short: 'GĐ 0', title: 'Giai đoạn 0 · Nền tảng phát âm và bộ thủ (4 tuần)',
  desc: 'Tháng đầu sửa gốc rễ: đọc đúng mọi âm tiết pinyin, nghe ra thanh điệu, nhận diện 50 bộ thủ. Mỗi buổi 20–30 phút.',
  sessions: [
    {
      id: 'p0s1', title: 'Thanh điệu (1): 4 thanh cơ bản', mins: 25,
      goal: 'Phân biệt và đọc đúng 4 thanh; nghe đoán đúng thanh 7/10 lần.',
      focus: 'Thanh 1 phải CAO và PHẲNG (cao hơn dấu ngang tiếng Việt). Thanh 4 rơi mạnh, dứt khoát.',
      theory: [
        { t: 'So với dấu tiếng Việt', b: 'Thanh 1 (ā): cao, đều như hát nốt dài, cao hơn "ngang" của tiếng Việt.\nThanh 2 (á): đi lên như dấu SẮC, nhưng bắt đầu từ giữa.\nThanh 3 (ǎ): xuống thấp rồi lên nhẹ, gần dấu HỎI. Trong câu thường chỉ đọc nửa đầu (thấp, hơi kéo).\nThanh 4 (à): từ cao rơi xuống thấp, mạnh và ngắn, như dấu NẶNG nhưng bắt đầu cao.\nThanh nhẹ: ngắn, nhẹ, không dấu (ma).' },
        { t: 'Lỗi người Việt hay mắc', b: 'Thanh 1 đọc chưa đủ cao → nghe như thanh nhẹ.\nThanh 4 rơi chưa đủ mạnh → nghe như thanh 1.\nThanh 2 bắt đầu quá thấp → lẫn với thanh 3.' },
        { t: 'Cách luyện', b: 'Bấm loa nghe mẫu, đọc theo, rồi bấm mic để chấm. Đọc to, cường điệu thanh điệu hơn bình thường một chút.' }
      ],
      vocab: [
        ['媽', 'ma1', 'mẹ', 'ma', 'thanh 1 cao đều'],
        ['麻', 'ma2', 'cây gai; tê', 'ma', 'thanh 2 đi lên'],
        ['馬', 'ma3', 'con ngựa', 'mã', 'thanh 3 xuống rồi lên'],
        ['罵', 'ma4', 'mắng', 'mạ', 'thanh 4 rơi mạnh'],
        ['八', 'ba1', 'tám', 'bát'],
        ['拔', 'ba2', 'nhổ', 'bạt'],
        ['把', 'ba3', 'cầm, nắm', 'bả'],
        ['爸', 'ba4', 'bố', 'ba'],
        ['屋', 'wu1', 'nhà, phòng', 'ốc'],
        ['無', 'wu2', 'không có', 'vô'],
        ['五', 'wu3', 'năm (số 5)', 'ngũ'],
        ['物', 'wu4', 'vật, đồ', 'vật'],
        ['他', 'ta1', 'anh ấy', 'tha'],
        ['塔', 'ta3', 'tháp', 'tháp'],
        ['踏', 'ta4', 'giẫm', 'đạp']
      ],
      sentences: [
        ['你好！', 'ni3 hao3', 'Xin chào!', '3+3 → đọc ní hǎo'],
        ['謝謝！', 'xie4 xie5', 'Cảm ơn!', 'âm thứ hai đọc nhẹ'],
        ['再見！', 'zai4 jian4', 'Tạm biệt!', 'hai thanh 4 liên tiếp, rơi mạnh cả hai'],
        ['對不起。', 'dui4 bu4 qi3', 'Xin lỗi.'],
        ['沒關係。', 'mei2 guan1 xi5', 'Không sao.'],
        ['不客氣。', 'bu4 ke4 qi4', 'Không có gì.', '不 trước thanh 4 đọc thành bú']
      ],
      toneDrill: true,
      selfUse: 'Chọn 3 từ bất kỳ trong bài, đọc to mỗi từ với đủ 4 thanh (ma1 ma2 ma3 ma4) rồi ghi âm và nghe lại.'
    },
    {
      id: 'p0s2', title: 'Thanh điệu (2): biến điệu và thanh nhẹ', mins: 25,
      goal: 'Áp dụng đúng quy tắc 3+3, biến điệu của 不 và 一, đọc thanh nhẹ.',
      focus: 'Hai thanh 3 liền nhau → âm đầu đọc thành thanh 2. 不 và 一 đổi thanh theo âm phía sau.',
      theory: [
        { t: 'Quy tắc 3 + 3', b: 'Khi hai âm tiết thanh 3 đứng cạnh nhau, âm đầu đọc thành thanh 2: 你好 nǐ hǎo → ní hǎo; 很好 hěn hǎo → hén hǎo; 可以 kě yǐ → ké yǐ. Pinyin vẫn viết thanh 3, chỉ đọc đổi.' },
        { t: 'Biến điệu của 不 (bù)', b: 'Trước thanh 4 đọc thành bú: 不是 bú shì, 不對 bú duì, 不要 bú yào. Trước thanh 1, 2, 3 giữ nguyên bù: 不吃 bù chī, 不來 bù lái, 不好 bù hǎo.' },
        { t: 'Biến điệu của 一 (yī)', b: 'Đứng một mình hoặc đọc số: yī. Trước thanh 4 → yí: 一個 yí ge, 一樣 yí yàng. Trước thanh 1, 2, 3 → yì: 一天 yì tiān, 一年 yì nián, 一起 yì qǐ.' },
        { t: 'Thanh nhẹ', b: 'Âm tiết thứ hai của nhiều từ lặp và hậu tố đọc nhẹ, ngắn: 媽媽 māma, 謝謝 xièxie, 我們 wǒmen, 什麼 shénme. Tiếng Đài Loan dùng thanh nhẹ ít hơn đại lục, nhưng các từ trên vẫn đọc nhẹ.' }
      ],
      vocab: [
        ['不是', 'bu4 shi4', 'không phải', 'bất thị', 'đọc bú shì'],
        ['不對', 'bu4 dui4', 'không đúng', 'bất đối', 'đọc bú duì'],
        ['不要', 'bu4 yao4', 'không muốn, đừng', 'bất yếu', 'đọc bú yào'],
        ['不好', 'bu4 hao3', 'không tốt', 'bất hảo', 'giữ bù'],
        ['一個', 'yi1 ge5', 'một cái', 'nhất cá', 'đọc yí ge'],
        ['一天', 'yi1 tian1', 'một ngày', 'nhất thiên', 'đọc yì tiān'],
        ['一年', 'yi1 nian2', 'một năm', 'nhất niên', 'đọc yì nián'],
        ['一起', 'yi1 qi3', 'cùng nhau', 'nhất khởi', 'đọc yì qǐ'],
        ['我們', 'wo3 men5', 'chúng tôi', 'ngã môn', 'men đọc nhẹ'],
        ['你們', 'ni3 men5', 'các bạn', 'nễ môn'],
        ['他們', 'ta1 men5', 'họ', 'tha môn'],
        ['媽媽', 'ma1 ma5', 'mẹ', 'ma ma'],
        ['爸爸', 'ba4 ba5', 'bố', 'ba ba'],
        ['很好', 'hen3 hao3', 'rất tốt', 'ngận hảo', '3+3 → hén hǎo'],
        ['可以', 'ke3 yi3', 'có thể', 'khả dĩ', '3+3 → ké yǐ']
      ],
      sentences: [
        ['我很好。', 'wo3 hen3 hao3', 'Tôi rất khỏe.', '3+3+3: đọc wó hén hǎo hoặc wǒ hén hǎo'],
        ['不是我。', 'bu4 shi4 wo3', 'Không phải tôi.'],
        ['我不要。', 'wo3 bu4 yao4', 'Tôi không muốn.'],
        ['一個人一天。', 'yi1 ge5 ren2 yi1 tian1', 'Một người một ngày.', 'yí ge, yì tiān'],
        ['我們一起去。', 'wo3 men5 yi1 qi3 qu4', 'Chúng ta cùng đi.'],
        ['可以嗎？', 'ke3 yi3 ma5', 'Được không?']
      ],
      toneDrill: true,
      selfUse: 'Đọc to 5 từ có 不 hoặc 一 mà bạn tự nghĩ ra, chú ý đổi thanh đúng.'
    },
    {
      id: 'p0s3', title: 'Thanh mẫu (1): b p m f, d t n l, g k h', mins: 25,
      goal: 'Phân biệt cặp bật hơi / không bật hơi: b–p, d–t, g–k. Đọc đúng h.',
      focus: 'b, d, g pinyin KHÔNG phải b, đ tiếng Việt: đọc như p, t, c tiếng Việt (không bật hơi). p, t, k = bật hơi mạnh (như "th" của tiếng Việt với t).',
      theory: [
        { t: 'Mẹo kiểm tra bật hơi', b: 'Để tờ giấy trước miệng: đọc p, t, k giấy phải bay; đọc b, d, g giấy đứng yên.\nb ≈ "p" tiếng Việt (ba = pa). p ≈ "p" + luồng hơi mạnh.\nd ≈ "t" tiếng Việt (da = ta). t ≈ "th" tiếng Việt (ta = tha).\ng ≈ "c/k" tiếng Việt (ge = cơ). k ≈ "c" + bật hơi.' },
        { t: 'm, f, n, l, h', b: 'm, n, l giống tiếng Việt.\nf giống "ph" tiếng Việt: 飯 fàn.\nh gần "kh" nhẹ của tiếng Việt, hơi thoát từ cổ: 好 hǎo, 喝 hē.' },
        { t: 'Lỗi hay mắc', b: 'Đọc 爸 bà thành "bà" tiếng Việt (giọng rung) → người Đài nghe lạ. Hãy đọc "pà" không rung.\nĐọc 大 dà thành "đà" → phải đọc "tà".' }
      ],
      vocab: [
        ['爸爸', 'ba4 ba5', 'bố', 'ba', 'b = p tiếng Việt'],
        ['怕', 'pa4', 'sợ', 'phạ', 'p bật hơi'],
        ['媽媽', 'ma1 ma5', 'mẹ', 'ma'],
        ['飯', 'fan4', 'cơm', 'phạn', 'f = ph'],
        ['大', 'da4', 'to, lớn', 'đại', 'd = t tiếng Việt'],
        ['他', 'ta1', 'anh ấy', 'tha', 't = th tiếng Việt'],
        ['你', 'ni3', 'bạn', 'nễ'],
        ['來', 'lai2', 'đến', 'lai'],
        ['哥哥', 'ge1 ge5', 'anh trai', 'ca', 'g = c/k tiếng Việt'],
        ['可', 'ke3', 'có thể', 'khả', 'k bật hơi'],
        ['好', 'hao3', 'tốt', 'hảo'],
        ['喝', 'he1', 'uống', 'hát'],
        ['肚子', 'du4 zi5', 'bụng', 'đỗ tử', 'so với 兔子'],
        ['兔子', 'tu4 zi5', 'con thỏ', 'thố tử'],
        ['高', 'gao1', 'cao', 'cao', 'so với 考'],
        ['考', 'kao3', 'thi', 'khảo']
      ],
      sentences: [
        ['爸爸怕媽媽。', 'ba4 ba5 pa4 ma1 ma5', 'Bố sợ mẹ.', 'b–p'],
        ['他大，你不大。', 'ta1 da4 ni3 bu4 da4', 'Anh ấy lớn, bạn không lớn.', 'd–t'],
        ['哥哥可以來。', 'ge1 ge5 ke3 yi3 lai2', 'Anh trai có thể đến.', 'g–k'],
        ['我喝、我吃飯。', 'wo3 he1 wo3 chi1 fan4', 'Tôi uống, tôi ăn cơm.'],
        ['肚子不好。', 'du4 zi5 bu4 hao3', 'Bụng không khỏe.'],
        ['他很高。', 'ta1 hen3 gao1', 'Anh ấy rất cao.']
      ],
      toneDrill: true,
      selfUse: 'Đọc cặp: bà–pà, dà–tà, gē–kē, mỗi cặp 3 lần, giấy trước miệng để kiểm tra bật hơi.'
    },
    {
      id: 'p0s4', title: 'Thanh mẫu (2): j q x, zh ch sh r, z c s', mins: 30,
      goal: 'Phân biệt ba nhóm âm dễ lẫn nhất với người Việt.',
      focus: 'shi ≠ si, zhi ≠ zi, chi ≠ ci. Nhóm zh ch sh r phải cong lưỡi lên (giống tr/s miền Nam uốn lưỡi).',
      theory: [
        { t: 'Nhóm j q x (đầu lưỡi chạm răng dưới, lưỡi phẳng)', b: 'j ≈ "ch" tiếng Việt nhưng mềm: 雞 jī.\nq ≈ "ch" + bật hơi: 七 qī.\nx ≈ "x" tiếng Việt (xì): 西 xī.\nSau j q x, chữ u luôn đọc là ü: 去 qù = "chuy".' },
        { t: 'Nhóm zh ch sh r (cong lưỡi)', b: 'zh ≈ "tr" miền Nam: 知 zhī.\nch ≈ "tr" + bật hơi: 吃 chī.\nsh ≈ "s" miền Nam uốn lưỡi: 是 shì.\nr ≈ "r" miền Nam, rung nhẹ, lưỡi cong: 日 rì.\nÂm "i" sau nhóm này đọc như "ư" ngắn: shì ≈ "sư".' },
        { t: 'Nhóm z c s (lưỡi phẳng, răng khép)', b: 'z ≈ "ch" lưỡi phẳng, gần "tz": 字 zì.\nc ≈ "ts" bật hơi: 次 cì.\ns ≈ "x" tiếng Việt: 四 sì.\nÂm "i" sau z c s cũng đọc như "ư": sì ≈ "sư" (lưỡi phẳng).' },
        { t: 'Ghi chú về giọng Đài Loan', b: 'Người Đài Loan nói hằng ngày thường cong lưỡi nhẹ hơn (shi nghe gần si). Khi học, bạn vẫn nên phân biệt rõ để nghe hiểu và thi TOCFL tốt.' }
      ],
      vocab: [
        ['雞', 'ji1', 'gà', 'kê'],
        ['七', 'qi1', 'bảy', 'thất'],
        ['西', 'xi1', 'tây', 'tây'],
        ['去', 'qu4', 'đi', 'khứ', 'u = ü'],
        ['知道', 'zhi1 dao4', 'biết', 'tri đạo'],
        ['吃', 'chi1', 'ăn', 'cật'],
        ['是', 'shi4', 'là', 'thị'],
        ['日', 'ri4', 'ngày; mặt trời', 'nhật'],
        ['字', 'zi4', 'chữ', 'tự'],
        ['次', 'ci4', 'lần', 'thứ'],
        ['四', 'si4', 'bốn', 'tứ'],
        ['十', 'shi2', 'mười', 'thập', 'so với 四 sì'],
        ['中', 'zhong1', 'giữa; Trung', 'trung'],
        ['中文', 'zhong1 wen2', 'tiếng Trung', 'trung văn'],
        ['老師', 'lao3 shi1', 'giáo viên', 'lão sư'],
        ['學生', 'xue2 sheng1', 'học sinh', 'học sinh']
      ],
      sentences: [
        ['四十四。', 'si4 shi2 si4', 'Bốn mươi bốn.', 'sì shí sì: s – sh – s'],
        ['十四。', 'shi2 si4', 'Mười bốn.'],
        ['我是老師。', 'wo3 shi4 lao3 shi1', 'Tôi là giáo viên.'],
        ['我吃雞。', 'wo3 chi1 ji1', 'Tôi ăn gà.'],
        ['七個字。', 'qi1 ge5 zi4', 'Bảy chữ.'],
        ['我知道。', 'wo3 zhi1 dao4', 'Tôi biết.']
      ],
      toneDrill: true,
      selfUse: 'Đọc dãy: zhī chī shī rì, zī cī sī, jī qī xī. Ghi âm và tự nghe xem ba nhóm có khác nhau rõ không.'
    },
    {
      id: 'p0s5', title: 'Vận mẫu (1): nguyên âm đơn, vần kép a-o-e', mins: 25,
      goal: 'Đọc đúng a o e i u ü, ai ei ao ou, an en ang eng, er.',
      focus: 'e đọc như "ơ/ưa" (không phải "e" tiếng Việt). ü = "uy" tròn môi. -ng phải có đuôi mũi rõ (ang ≠ an).',
      theory: [
        { t: 'Nguyên âm đơn', b: 'a = a. o = ô (sau b p m f: 我 wǒ có "u" nhẹ phía trước).\ne = ơ/ưa: 餓 è, 喝 hē, 哥 gē.\ni = i (nhưng sau z c s zh ch sh r = ư).\nu = u. ü = "uy" tròn môi, chu môi như huýt sáo: 魚 yú, 女 nǚ.' },
        { t: 'Vần kép', b: 'ai = ai, ei = ây, ao = ao, ou = âu.\nan = an, en = ân, ang = ang, eng = âng (môi không tròn).\ner = "ơ" cong lưỡi: 二 èr, 兒 ér.' },
        { t: 'Lỗi hay mắc', b: 'Đọc hěn thành "hen" tiếng Việt → phải là "hân".\nĐọc lěng thành "leng" → phải là "lâng".\nKhông chu môi khi đọc ü → nghe thành u.' }
      ],
      vocab: [
        ['八', 'ba1', 'tám', 'bát'],
        ['我', 'wo3', 'tôi', 'ngã'],
        ['餓', 'e4', 'đói', 'ngạ', 'e = ơ'],
        ['衣服', 'yi1 fu2', 'quần áo', 'y phục'],
        ['五', 'wu3', 'năm', 'ngũ'],
        ['魚', 'yu2', 'cá', 'ngư', 'ü chu môi'],
        ['女', 'nv3', 'nữ', 'nữ', 'ü'],
        ['愛', 'ai4', 'yêu', 'ái'],
        ['黑', 'hei1', 'đen', 'hắc', 'ei = ây'],
        ['好', 'hao3', 'tốt', 'hảo'],
        ['口', 'kou3', 'miệng', 'khẩu', 'ou = âu'],
        ['安', 'an1', 'an, yên', 'an'],
        ['很', 'hen3', 'rất', 'ngận', 'en = ân'],
        ['忙', 'mang2', 'bận', 'mang', 'ang'],
        ['冷', 'leng3', 'lạnh', 'lãnh', 'eng = âng'],
        ['二', 'er4', 'hai', 'nhị', 'er cong lưỡi']
      ],
      sentences: [
        ['我很餓。', 'wo3 hen3 e4', 'Tôi rất đói.'],
        ['我愛你。', 'wo3 ai4 ni3', 'Tôi yêu bạn.'],
        ['魚很好吃。', 'yu2 hen3 hao3 chi1', 'Cá rất ngon.'],
        ['我很忙。', 'wo3 hen3 mang2', 'Tôi rất bận.'],
        ['今天很冷。', 'jin1 tian1 hen3 leng3', 'Hôm nay rất lạnh.'],
        ['一、二、三、四、五。', 'yi1 er4 san1 si4 wu3', 'Một, hai, ba, bốn, năm.']
      ],
      toneDrill: true,
      selfUse: 'Đọc to các cặp: an–ang, en–eng, u–ü (wǔ–yǔ), mỗi cặp 3 lần.'
    },
    {
      id: 'p0s6', title: 'Vận mẫu (2): vần bắt đầu bằng i, u, ü', mins: 30,
      goal: 'Đọc đúng ia ie iao iu ian in iang ing iong; ua uo uai ui uan un uang; üe üan ün.',
      focus: 'Vần viết tắt: iu = iou, ui = uei, un = uen. ian đọc "iên", không phải "ian".',
      theory: [
        { t: 'Vần với i', b: 'ia = ia, ie = iê, iao = iao, iu = iâu (六 liù), ian = iên (天 tiān), in = in, iang = iang, ing = inh, iong = iung (用 yòng).' },
        { t: 'Vần với u', b: 'ua = oa, uo = uô (說 shuō), uai = oai, ui = uây (對 duì), uan = oan, un = uân (春 chūn), uang = oang, ong = ung (中 zhōng).' },
        { t: 'Vần với ü', b: 'üe = uyê (月 yuè), üan = uyen (遠 yuǎn), ün = uyn (雲 yún). Sau j q x y viết u nhưng đọc ü: 去 qù, 學 xué, 元 yuán.' },
        { t: 'Cách viết y / w', b: 'Khi không có phụ âm đầu: i → yi, ia → ya, ie → ye, iu → you, u → wu, ua → wa, ui → wei, un → wen, ü → yu, üe → yue. Chỉ là cách viết, cách đọc không đổi.' }
      ],
      vocab: [
        ['家', 'jia1', 'nhà, gia đình', 'gia'],
        ['謝謝', 'xie4 xie5', 'cảm ơn', 'tạ tạ'],
        ['小', 'xiao3', 'nhỏ', 'tiểu'],
        ['六', 'liu4', 'sáu', 'lục', 'iu = iâu'],
        ['天', 'tian1', 'trời; ngày', 'thiên', 'ian = iên'],
        ['新', 'xin1', 'mới', 'tân'],
        ['想', 'xiang3', 'muốn; nghĩ', 'tưởng'],
        ['英文', 'ying1 wen2', 'tiếng Anh', 'anh văn'],
        ['用', 'yong4', 'dùng', 'dụng'],
        ['花', 'hua1', 'hoa', 'hoa'],
        ['說', 'shuo1', 'nói', 'thuyết', 'uo = uô'],
        ['快', 'kuai4', 'nhanh', 'khoái'],
        ['對', 'dui4', 'đúng', 'đối', 'ui = uây'],
        ['關', 'guan1', 'đóng', 'quan'],
        ['春天', 'chun1 tian1', 'mùa xuân', 'xuân thiên', 'un = uân'],
        ['黃', 'huang2', 'vàng', 'hoàng'],
        ['月', 'yue4', 'tháng; trăng', 'nguyệt'],
        ['遠', 'yuan3', 'xa', 'viễn'],
        ['雲', 'yun2', 'mây', 'vân'],
        ['學', 'xue2', 'học', 'học', 'u = ü']
      ],
      sentences: [
        ['我想學中文。', 'wo3 xiang3 xue2 zhong1 wen2', 'Tôi muốn học tiếng Trung.'],
        ['謝謝你！', 'xie4 xie5 ni3', 'Cảm ơn bạn!'],
        ['對，很快。', 'dui4 hen3 kuai4', 'Đúng, rất nhanh.'],
        ['六月很熱。', 'liu4 yue4 hen3 re4', 'Tháng sáu rất nóng.'],
        ['我家很遠。', 'wo3 jia1 hen3 yuan3', 'Nhà tôi rất xa.'],
        ['你說英文嗎？', 'ni3 shuo1 ying1 wen2 ma5', 'Bạn nói tiếng Anh không?']
      ],
      toneDrill: true,
      selfUse: 'Mở một từ tiếng Trung bất kỳ (ví dụ trên bao bì), đọc pinyin của nó mà không nghe mẫu, rồi kiểm tra bằng loa.'
    },
    {
      id: 'p0s7', title: 'Bộ thủ (1): 25 bộ thủ thường gặp nhất', mins: 30,
      goal: 'Nhận ra và gọi tên Hán Việt 25 bộ thủ đầu tiên.',
      focus: 'Bộ thủ là "phần chỉ nghĩa" của chữ. Biết bộ, bạn đoán được nghĩa và nhớ chữ như ghép hình thay vì nhớ từng nét.',
      theory: [
        { t: 'Vì sao học bộ thủ', b: 'Phần lớn chữ Hán là chữ hình thanh: một bộ chỉ nghĩa + một phần chỉ âm. Ví dụ 媽 嗎 罵 đều có 馬 (mǎ) nên đều đọc gần "ma"; 媽 có bộ 女 (nữ) → liên quan phụ nữ; 嗎 có bộ 口 (khẩu) → trợ từ nói.' },
        { t: 'Cách học', b: 'Mỗi bộ thủ nhớ 3 thứ: hình, tên Hán Việt, nghĩa. Nhìn chữ ví dụ, tìm bộ thủ trong chữ. Thẻ nhớ sẽ hỏi lại bạn bộ thủ theo lịch.' }
      ],
      radicals: [
        ['人 / 亻', 'ren2', 'nhân', 'người', '你 他 們 做 住'],
        ['口', 'kou3', 'khẩu', 'miệng', '吃 喝 嗎 叫 呢'],
        ['女', 'nv3', 'nữ', 'phụ nữ', '媽 她 好 姐 妹'],
        ['子', 'zi3', 'tử', 'con', '學 字 孩 孫'],
        ['水 / 氵', 'shui3', 'thủy', 'nước', '河 海 洗 湯 酒'],
        ['火 / 灬', 'huo3', 'hỏa', 'lửa', '熱 燈 煮 點'],
        ['木', 'mu4', 'mộc', 'cây, gỗ', '林 森 桌 椅 樹'],
        ['土', 'tu3', 'thổ', 'đất', '地 場 城 塊'],
        ['金 / 釒', 'jin1', 'kim', 'kim loại, vàng', '錢 銀 鐵 鐘'],
        ['日', 'ri4', 'nhật', 'mặt trời, ngày', '明 早 時 晚 星'],
        ['月', 'yue4', 'nguyệt', 'trăng, tháng; (thịt)', '朋 期 服 腳'],
        ['心 / 忄', 'xin1', 'tâm', 'tim, lòng', '想 忙 快 怕 您'],
        ['手 / 扌', 'shou3', 'thủ', 'tay', '打 找 把 拿 換'],
        ['足 / ⻊', 'zu2', 'túc', 'chân', '跑 跳 路 踢'],
        ['目', 'mu4', 'mục', 'mắt', '看 眼 睡 真'],
        ['言 / 訁', 'yan2', 'ngôn', 'lời nói', '說 話 請 謝 語'],
        ['心 (dưới)', 'xin1', 'tâm', 'tim (đứng dưới chữ)', '想 意 急 忘'],
        ['刀 / 刂', 'dao1', 'đao', 'dao', '分 別 到 利'],
        ['力', 'li4', 'lực', 'sức', '動 助 加 男'],
        ['大', 'da4', 'đại', 'to lớn', '天 太 夫 奇'],
        ['小', 'xiao3', 'tiểu', 'nhỏ', '少 尖 當'],
        ['山', 'shan1', 'sơn', 'núi', '岸 島 崗'],
        ['車', 'che1', 'xa', 'xe', '輛 輕 較 轉'],
        ['門', 'men2', 'môn', 'cửa', '開 關 問 間'],
        ['雨', 'yu3', 'vũ', 'mưa', '雪 雲 電 需']
      ],
      vocab: [
        ['人', 'ren2', 'người', 'nhân'],
        ['口', 'kou3', 'miệng', 'khẩu'],
        ['水', 'shui3', 'nước', 'thủy'],
        ['火', 'huo3', 'lửa', 'hỏa'],
        ['木', 'mu4', 'gỗ, cây', 'mộc'],
        ['土', 'tu3', 'đất', 'thổ'],
        ['金', 'jin1', 'vàng, kim loại', 'kim'],
        ['日', 'ri4', 'mặt trời, ngày', 'nhật'],
        ['月', 'yue4', 'trăng, tháng', 'nguyệt'],
        ['心', 'xin1', 'tim, lòng', 'tâm'],
        ['手', 'shou3', 'tay', 'thủ'],
        ['門', 'men2', 'cửa', 'môn']
      ],
      sentences: [
        ['人、口、手。', 'ren2 kou3 shou3', 'Người, miệng, tay.'],
        ['日、月、水、火。', 'ri4 yue4 shui3 huo3', 'Mặt trời, trăng, nước, lửa.'],
        ['木、土、金。', 'mu4 tu3 jin1', 'Gỗ, đất, kim.'],
        ['我的心。', 'wo3 de5 xin1', 'Trái tim tôi.']
      ],
      selfUse: 'Nhìn 5 chữ Hán bất kỳ quanh bạn (biển hiệu, bao bì) và gọi tên bộ thủ của chúng.'
    },
    {
      id: 'p0s8', title: 'Bộ thủ (2) và tổng kết phát âm', mins: 30,
      goal: 'Hoàn thành 50 bộ thủ; đọc được từ pinyin lạ mà không cần nghe mẫu.',
      focus: 'Kiểm tra tổng hợp giai đoạn 0: thanh điệu, thanh mẫu, vận mẫu, bộ thủ.',
      theory: [
        { t: 'Tự kiểm tra trước khi sang giai đoạn 1', b: '1) Đọc đúng một từ pinyin lạ mà không cần nghe mẫu.\n2) Nghe và đoán đúng thanh điệu khoảng 8/10 lần (bài nghe thanh điệu bên dưới).\n3) Nhận ra và gọi tên Hán Việt của 50 bộ thủ.' },
        { t: 'Bạn giả Hán Việt', b: 'Hai phần ba từ vựng có gốc Hán Việt, nhưng một số từ đổi nghĩa: 走 (tẩu) = đi bộ, không phải chạy; 東西 (đông tây) = đồ vật; 新聞 (tân văn) = tin tức; 小心 (tiểu tâm) = cẩn thận; 愛人 (ái nhân) = người yêu.' }
      ],
      radicals: [
        ['一', 'yi1', 'nhất', 'một', '三 上 下 不'],
        ['十', 'shi2', 'thập', 'mười', '千 午 半 南'],
        ['又', 'you4', 'hựu', 'lại; tay phải', '友 反 取 受'],
        ['工', 'gong1', 'công', 'công việc', '左 巧 差'],
        ['田', 'tian2', 'điền', 'ruộng', '男 畫 界 當'],
        ['白', 'bai2', 'bạch', 'trắng', '百 的 皆'],
        ['米', 'mi3', 'mễ', 'gạo', '粉 糖 精 糕'],
        ['竹 / ⺮', 'zhu2', 'trúc', 'tre', '筆 等 第 答 箱'],
        ['糸 / 糹', 'mi4', 'mịch', 'sợi tơ', '紅 線 給 經 紙'],
        ['肉 / 月', 'rou4', 'nhục', 'thịt', '腳 臉 肚 胖'],
        ['衣 / 衤', 'yi1', 'y', 'áo', '裙 襯 被 補'],
        ['走 / ⻌ (辶)', 'zou3', 'tẩu / sước', 'đi', '起 超 過 這 道 送'],
        ['貝', 'bei4', 'bối', 'vỏ sò; tiền', '買 賣 貴 費 貨'],
        ['食 / 飠', 'shi2', 'thực', 'ăn', '飯 餓 館 餅'],
        ['馬', 'ma3', 'mã', 'ngựa', '媽 嗎 駕 騎'],
        ['魚', 'yu2', 'ngư', 'cá', '鮮 鯨 魷'],
        ['鳥', 'niao3', 'điểu', 'chim', '雞 鴨 鵝 鳴'],
        ['草 / 艹', 'cao3', 'thảo', 'cỏ', '花 茶 菜 藥 英'],
        ['宀', 'mian2', 'miên', 'mái nhà', '家 安 完 客 室'],
        ['廣 / 广', 'guang3', 'quảng', 'nhà rộng', '店 床 廁 廚'],
        ['示 / 礻', 'shi4', 'thị', 'thần, lễ', '禮 祝 神 票'],
        ['石', 'shi2', 'thạch', 'đá', '破 硬 碗 研'],
        ['攵', 'pu1', 'phộc', 'đánh, làm', '教 放 數 收'],
        ['頁', 'ye4', 'hiệt', 'đầu; trang', '頭 題 顏 順'],
        ['辵 (阝 phải: 邑, trái: 阜)', 'yi4', 'ấp / phụ', 'thành, gò', '都 部 郵 / 陽 院 階']
      ],
      vocab: [
        ['走', 'zou3', 'đi bộ', 'tẩu', 'bạn giả: không phải chạy'],
        ['東西', 'dong1 xi5', 'đồ vật', 'đông tây', 'bạn giả'],
        ['新聞', 'xin1 wen2', 'tin tức', 'tân văn', 'bạn giả'],
        ['小心', 'xiao3 xin1', 'cẩn thận', 'tiểu tâm', 'bạn giả'],
        ['貝', 'bei4', 'vỏ sò', 'bối'],
        ['買', 'mai3', 'mua', 'mãi', 'bộ 貝 → tiền'],
        ['賣', 'mai4', 'bán', 'mại'],
        ['茶', 'cha2', 'trà', 'trà', 'bộ 艹'],
        ['菜', 'cai4', 'rau; món ăn', 'thái'],
        ['藥', 'yao4', 'thuốc', 'dược'],
        ['筆', 'bi3', 'bút', 'bút', 'bộ 竹'],
        ['雞', 'ji1', 'gà', 'kê', 'bộ 鳥']
      ],
      sentences: [
        ['小心！', 'xiao3 xin1', 'Cẩn thận!'],
        ['我買東西。', 'wo3 mai3 dong1 xi5', 'Tôi mua đồ.'],
        ['他看新聞。', 'ta1 kan4 xin1 wen2', 'Anh ấy xem tin tức.'],
        ['我走路去。', 'wo3 zou3 lu4 qu4', 'Tôi đi bộ đến.'],
        ['喝茶、吃菜。', 'he1 cha2 chi1 cai4', 'Uống trà, ăn rau.'],
        ['這是我的筆。', 'zhe4 shi4 wo3 de5 bi3', 'Đây là bút của tôi.']
      ],
      toneDrill: true,
      selfUse: 'Thử thách: đọc to 3 từ sau mà không nghe trước: 歡迎 huānyíng, 謝謝光臨 xièxie guānglín, 不好意思 bùhǎoyìsi. Sau đó bấm loa để so sánh.'
    }
  ]
});
