/* Mẹo phát âm và học tập dành riêng cho người Việt học tiếng Hoa Đài Loan */
window.TIPS = {
  /* ---- 1. Phát âm: đối chiếu với tiếng Việt ---- */
  pron: [
    { t: 'Thanh điệu: so với dấu tiếng Việt', rows: [
      ['Thanh 1 (ā)', 'Cao, phẳng, kéo dài. Cao hơn "ngang" của tiếng Việt. Tưởng tượng hát một nốt cao đều.', '媽 mā, 天 tiān, 三 sān'],
      ['Thanh 2 (á)', 'Đi lên từ giữa như dấu SẮC, nhưng bắt đầu cao hơn và lên dứt khoát.', '麻 má, 人 rén, 來 lái'],
      ['Thanh 3 (ǎ)', 'Thấp, hơi trũng. Trong câu thường chỉ đọc nửa đầu (thấp, kéo nhẹ) gần dấu HỎI miền Nam; chỉ lên lại khi đứng cuối câu.', '馬 mǎ, 好 hǎo, 我 wǒ'],
      ['Thanh 4 (à)', 'Từ cao rơi xuống thấp, mạnh và ngắn. Giống dấu NẶNG nhưng xuất phát từ cao. Không rơi đủ sẽ nghe như thanh 1.', '罵 mà, 大 dà, 是 shì'],
      ['Thanh nhẹ', 'Ngắn, nhẹ, không dấu. Đài Loan dùng ít hơn đại lục nhưng vẫn có ở 媽媽, 謝謝, 我們, 什麼.', '媽媽 māma, 謝謝 xièxie']
    ] },
    { t: 'Phụ âm đầu: điểm người Việt hay sai nhất', rows: [
      ['b, d, g', 'KHÔNG phải b, đ, g tiếng Việt (dây thanh rung). Đọc như p, t, c tiếng Việt: không rung, không bật hơi.', '爸 bà ≈ "pà" · 大 dà ≈ "tà" · 哥 gē ≈ "cơ"'],
      ['p, t, k', 'Bật hơi mạnh. t ≈ "th" tiếng Việt. p, k = p, c + luồng hơi. Thử để giấy trước miệng: giấy phải bay.', '怕 pà · 他 tā ≈ "tha" · 可 kě'],
      ['j, q, x', 'Lưỡi phẳng, đầu lưỡi chạm răng dưới. j ≈ "ch" mềm, q = j + hơi, x ≈ "x" tiếng Việt. Sau j q x, "u" luôn là ü.', '雞 jī · 七 qī · 西 xī · 去 qù ≈ "chuy"'],
      ['zh, ch, sh, r', 'Cong lưỡi lên vòm. zh ≈ "tr" miền Nam, ch = zh + hơi, sh ≈ "s" miền Nam uốn lưỡi, r ≈ "r" miền Nam rung nhẹ. "i" sau nhóm này đọc như "ư".', '知 zhī · 吃 chī · 是 shì · 日 rì'],
      ['z, c, s', 'Lưỡi phẳng, răng khép. z ≈ "tz", c ≈ "ts" bật hơi, s ≈ "x" tiếng Việt. "i" sau z c s cũng đọc "ư" (lưỡi phẳng).', '字 zì · 次 cì · 四 sì'],
      ['h', 'Không phải "h" nhẹ của tiếng Việt. Hơi thoát từ cuống họng, gần "kh" nhẹ.', '好 hǎo · 喝 hē · 很 hěn'],
      ['f', 'Giống "ph" tiếng Việt, răng trên chạm môi dưới.', '飯 fàn · 風 fēng']
    ] },
    { t: 'Vần: những chỗ tiếng Việt không có', rows: [
      ['e', 'Đọc như "ơ" (hoặc "ưa"), không bao giờ là "e" tiếng Việt.', '餓 è · 喝 hē · 哥 gē · 車 chē'],
      ['ü (yu, ju, qu, xu)', 'Chu môi tròn như huýt sáo rồi đọc "i". Người Việt hay đọc thành "u".', '魚 yú · 女 nǚ · 去 qù · 月 yuè'],
      ['-n và -ng', 'an ≠ ang, en ≠ eng, in ≠ ing. Đuôi -ng phải có âm mũi rõ, lưỡi không chạm răng.', '反 fǎn / 訪 fǎng · 新 xīn / 星 xīng'],
      ['en, eng', 'en = "ân", eng = "âng" (môi không tròn). Không đọc thành "en" tiếng Việt.', '很 hěn ≈ "hân" · 冷 lěng ≈ "lâng"'],
      ['ian', 'Đọc "iên", không phải "ian".', '天 tiān · 點 diǎn · 見 jiàn'],
      ['iu, ui, un', 'Viết tắt của iou, uei, uen: 六 liù ≈ "liâu", 對 duì ≈ "tuây", 春 chūn ≈ "chuân".', '六 liù · 對 duì · 春 chūn'],
      ['ong, iong', 'ong = "ung", iong = "iung".', '中 zhōng · 用 yòng'],
      ['er', '"ơ" cong lưỡi. Ở Đài Loan chỉ gặp trong 二, 兒, 耳; không có đuôi 兒 hoá như Bắc Kinh.', '二 èr · 兒子 érzi']
    ] },
    { t: 'Biến điệu bắt buộc', rows: [
      ['3 + 3', 'Âm đầu đổi thành thanh 2.', '你好 nǐ hǎo → ní hǎo · 可以 → ké yǐ · 很好 → hén hǎo'],
      ['不 bù', 'Trước thanh 4 → bú.', '不是 bú shì · 不要 bú yào · 不對 bú duì'],
      ['一 yī', 'Trước thanh 4 → yí; trước thanh 1, 2, 3 → yì; đứng một mình/đếm số → yī.', '一個 yí ge · 一天 yì tiān · 一年 yì nián'],
      ['Ba thanh 3 liền', 'Thường đọc 2-2-3 hoặc tách nhóm theo nghĩa.', '我很好 wǒ hén hǎo']
    ] }
  ],
  /* ---- 2. Cặp âm dễ lẫn để luyện nghe (chữ 1, pinyin 1, chữ 2, pinyin 2, giải thích) ---- */
  pairs: [
    ['八', 'bā', '趴', 'pā', 'b không bật hơi / p bật hơi'],
    ['肚', 'dù', '兔', 'tù', 'd không bật hơi / t bật hơi'],
    ['哥', 'gē', '科', 'kē', 'g không bật hơi / k bật hơi'],
    ['雞', 'jī', '七', 'qī', 'j / q (bật hơi)'],
    ['字', 'zì', '置', 'zhì', 'z lưỡi phẳng / zh cong lưỡi'],
    ['次', 'cì', '翅', 'chì', 'c lưỡi phẳng / ch cong lưỡi'],
    ['四', 'sì', '是', 'shì', 's lưỡi phẳng / sh cong lưỡi'],
    ['西', 'xī', '思', 'sī', 'x (lưỡi phẳng, mềm) / s'],
    ['反', 'fǎn', '訪', 'fǎng', '-n / -ng'],
    ['根', 'gēn', '更', 'gēng', '-en / -eng'],
    ['新', 'xīn', '星', 'xīng', '-in / -ing'],
    ['五', 'wǔ', '雨', 'yǔ', 'u / ü chu môi'],
    ['路', 'lù', '綠', 'lǜ', 'u / ü sau l'],
    ['媽', 'mā', '罵', 'mà', 'thanh 1 / thanh 4'],
    ['麻', 'má', '馬', 'mǎ', 'thanh 2 / thanh 3'],
    ['拔', 'bá', '爸', 'bà', 'thanh 2 / thanh 4'],
    ['買', 'mǎi', '賣', 'mài', 'thanh 3 / thanh 4: mua / bán'],
    ['湯', 'tāng', '糖', 'táng', 'thanh 1 / thanh 2: canh / đường'],
    ['問', 'wèn', '吻', 'wěn', 'thanh 4 / thanh 3: hỏi / hôn'],
    ['睡覺', 'shuìjiào', '水餃', 'shuǐjiǎo', 'câu đùa kinh điển: đi ngủ / sủi cảo']
  ],
  /* ---- 3. Hán Việt → pinyin: quy luật gần đúng ---- */
  hanviet: {
    intro: 'Khoảng 60–70% từ vựng tiếng Hoa có âm Hán Việt. Biết quy luật đối ứng, bạn đoán được cách đọc của chữ mới và nhớ từ nhanh gấp đôi người học không phải người Việt. Các quy luật dưới đây đúng với đa số chữ, không phải tất cả.',
    initials: [
      ['ph', 'f', '法 pháp fǎ · 飯 phạn fàn · 風 phong fēng · 方 phương fāng'],
      ['v', 'w / y', '文 văn wén · 王 vương wáng · 萬 vạn wàn · 永 vĩnh yǒng'],
      ['nh', 'r', '人 nhân rén · 日 nhật rì · 入 nhập rù · 熱 nhiệt rè · 肉 nhục ròu'],
      ['kh', 'k / q / h', '客 khách kè · 開 khai kāi · 氣 khí qì · 口 khẩu kǒu'],
      ['h', 'h / x', '海 hải hǎi · 好 hảo hǎo · 學 học xué · 下 hạ xià'],
      ['tr', 'zh / ch', '中 trung zhōng · 長 trường cháng · 茶 trà chá · 重 trọng zhòng'],
      ['ch', 'zh / j', '真 chân zhēn · 正 chính zhèng · 主 chủ zhǔ · 戰 chiến zhàn'],
      ['th', 'sh / t', '時 thời shí · 水 thủy shuǐ · 天 thiên tiān · 體 thể tǐ'],
      ['qu', 'g / j', '國 quốc guó · 光 quang guāng · 軍 quân jūn · 貴 quý guì'],
      ['ng (đầu)', 'w / y / (mất)', '我 ngã wǒ · 五 ngũ wǔ · 魚 ngư yú · 月 nguyệt yuè · 外 ngoại wài'],
      ['đ', 'd / t', '大 đại dà · 電 điện diàn · 東 đông dōng · 地 địa dì'],
      ['t', 'x / d / t', '心 tâm xīn · 新 tân xīn · 西 tây xī · 大 đại dà'],
      ['l', 'l', '老 lão lǎo · 來 lai lái · 路 lộ lù · 力 lực lì'],
      ['m', 'm', '媽 ma mā · 門 môn mén · 美 mỹ měi · 明 minh míng']
    ],
    finals: [
      ['-ng', '-ng', '東 đông dōng · 工 công gōng · 方 phương fāng · 生 sinh shēng'],
      ['-nh', '-ng / -ing', '明 minh míng · 京 kinh jīng · 生 sinh shēng · 成 thành chéng'],
      ['-n', '-n', '安 an ān · 山 sơn shān · 門 môn mén · 分 phân fēn'],
      ['-m', '-n (tiếng Hoa mất -m)', '心 tâm xīn · 南 nam nán · 三 tam sān · 金 kim jīn · 音 âm yīn'],
      ['-p, -t, -c (nhập thanh)', 'mất phụ âm cuối, thường thanh 2 hoặc 4', '學 học xué · 國 quốc guó · 十 thập shí · 法 pháp fǎ · 一 nhất yī · 六 lục liù'],
      ['-ông', '-ong', '東 đông dōng · 公 công gōng · 同 đồng tóng'],
      ['-ư, -u', '-u / -ü', '女 nữ nǚ · 書 thư shū · 住 trú zhù'],
      ['-ai', '-ai', '開 khai kāi · 海 hải hǎi · 來 lai lái'],
      ['-ao', '-ao', '高 cao gāo · 好 hảo hǎo · 老 lão lǎo']
    ],
    tones: [
      ['Ngang (không dấu)', 'Thanh 1', '天 thiên tiān · 三 tam sān · 山 sơn shān · 風 phong fēng · 東 đông dōng'],
      ['Huyền', 'Thanh 2', '人 nhân rén · 門 môn mén · 年 niên nián · 來 lai lái · 時 thời shí'],
      ['Hỏi / Ngã', 'Thanh 3', '好 hảo hǎo · 老 lão lǎo · 水 thủy shuǐ · 有 hữu yǒu · 我 ngã wǒ · 美 mỹ měi'],
      ['Sắc / Nặng (không -p -t -c)', 'Thanh 4', '四 tứ sì · 大 đại dà · 見 kiến jiàn · 是 thị shì · 電 điện diàn · 對 đối duì'],
      ['Sắc / Nặng có -p -t -c', 'Thanh 2 hoặc 4 (không đoán được)', '學 học xué (2) · 國 quốc guó (2) · 十 thập shí (2) · 法 pháp fǎ (3) · 六 lục liù (4) · 日 nhật rì (4)']
    ],
    falseFriends: [
      ['走 tẩu', 'đi bộ (không phải chạy; chạy là 跑)'],
      ['東西 đông tây', 'đồ vật'],
      ['新聞 tân văn', 'tin tức'],
      ['小心 tiểu tâm', 'cẩn thận'],
      ['愛人 ái nhân', 'người yêu (vợ/chồng ở Đài Loan là 太太 / 先生)'],
      ['老婆 lão bà', 'vợ (thân mật), không phải bà già'],
      ['手紙 thủ chỉ', 'giấy vệ sinh (衛生紙), không phải thư tay'],
      ['勉強 miễn cưỡng', 'ngoài nghĩa miễn cưỡng còn có nghĩa gắng gượng'],
      ['工夫 công phu', 'thời gian rảnh, công sức'],
      ['麻煩 ma phiền', 'phiền phức, làm phiền'],
      ['客氣 khách khí', 'khách sáo, lịch sự'],
      ['方便 phương tiện', 'tiện lợi; đi vệ sinh (uyển ngữ)'],
      ['大家 đại gia', 'mọi người'],
      ['認真 nhận chân', 'nghiêm túc, chăm chỉ'],
      ['點心 điểm tâm', 'đồ ăn nhẹ (dimsum), không riêng bữa sáng']
    ]
  },
  /* ---- 4. Đài Loan khác đại lục ---- */
  taiwan: {
    intro: 'Đài Loan dùng chữ phồn thể, chú âm ㄅㄆㄇㄈ để gõ và dạy trẻ em, giọng nhẹ hơn (ít cong lưỡi, không đuôi 兒). Một số từ khác hẳn đại lục; dùng từ Đài Loan sẽ được quý hơn.',
    words: [
      ['tàu điện ngầm', '捷運 jiéyùn', '地鐵 dìtiě'],
      ['xe đạp', '腳踏車 jiǎotàchē', '自行車 zìxíngchē'],
      ['taxi', '計程車 jìchéngchē', '出租車 chūzūchē'],
      ['xe máy', '機車 jīchē', '摩托車 mótuōchē'],
      ['video', '影片 yǐngpiàn', '視頻 shìpín'],
      ['phần mềm', '軟體 ruǎntǐ', '軟件 ruǎnjiàn'],
      ['mạng internet', '網路 wǎnglù', '網絡 wǎngluò'],
      ['thông tin', '資訊 zīxùn', '信息 xìnxī'],
      ['khoai tây', '馬鈴薯 mǎlíngshǔ', '土豆 tǔdòu (ở Đài Loan 土豆 = đậu phộng)'],
      ['dứa', '鳳梨 fènglí', '菠蘿 bōluó'],
      ['bữa sáng ngoài tiệm', '早餐店 zǎocāndiàn (rất phổ biến)', '—'],
      ['chào buổi sáng', '早安 zǎo\'ān', '早上好 zǎoshang hǎo'],
      ['xin lỗi / làm phiền', '不好意思 bùhǎoyìsi (dùng rất nhiều)', '對不起 (nặng hơn)'],
      ['rác', '垃圾 lèsè', '垃圾 lājī'],
      ['và', '和 hàn (cũng đọc hé)', '和 hé'],
      ['tuần', '星期 xīngqí / 禮拜 lǐbài', '星期 xīngqī'],
      ['ok, được', '好啊 / 可以 / 沒問題', '行 xíng (ít dùng ở Đài Loan)'],
      ['bạn (lịch sự)', '您 nín ít dùng, thường chỉ 你 + giọng lịch sự', '您 dùng nhiều']
    ],
    manners: [
      'Người Đài Loan nói nhẹ, hay thêm 喔, 耶, 啦, 嘛 cuối câu để mềm giọng: 好喔, 對啊, 走啦.',
      'Nhờ vả mở đầu bằng 不好意思 hoặc 請問; cảm ơn nhân viên bằng 謝謝 hay 辛苦了 (vất vả rồi).',
      'Ở nhà máy, gọi quản lý là 主管, tổ trưởng là 班長, kỹ sư là 工程師; chủ là 老闆, vợ chủ là 老闆娘.',
      'Đi thang cuốn đứng bên phải; trên MRT không ăn uống; xếp hàng mọi nơi.',
      'Nhận danh thiếp/giấy tờ bằng hai tay; nhận lì xì nói 謝謝, 新年快樂.'
    ]
  },
  /* ---- 5. Cách học hiệu quả cho người Việt ---- */
  study: [
    { t: 'Nhớ mặt chữ bằng bộ thủ và cách ghép', b: 'Chữ Hán không phải tranh vẽ ngẫu nhiên: hơn 80% là chữ hình thanh = một bộ thủ chỉ NGHĨA + một phần gợi ÂM. 媽 嗎 罵 碼 đều có 馬 (mã) nên đều đọc gần "ma"; bộ 女 (nữ) → mẹ, bộ 口 (khẩu) → trợ từ nói, bộ 石 (thạch) → mã số (khắc trên đá).\nCách dùng trong app: ở mỗi từ mới bấm "🔍 Mặt chữ". Nhìn bộ thủ, đọc tên Hán Việt của từng thành phần, đọc gợi ý nhớ, rồi bấm "Thứ tự nét" xem một lần và "Tập viết" vẽ bằng ngón tay 2–3 lần. Viết tay dù chỉ vài lần giúp nhớ mặt chữ gấp nhiều lần so với chỉ nhìn.\nMẹo riêng cho người Việt: tên Hán Việt của phần gợi âm thường cũng gần âm Hán Việt của chữ (馬 mã → 媽 ma, 青 thanh → 請 thỉnh, 情 tình, 清 thanh). Nhớ được 50 bộ thủ thường gặp ở Giai đoạn 0 là đọc được "cấu trúc" của hầu hết chữ sau này.' },
    { t: 'Dùng Hán Việt làm móc nhớ', b: 'Gặp từ mới, đọc âm Hán Việt trước (app ghi sẵn). 公司 "công ty", 學生 "học sinh", 醫院 "y viện" gần như không cần học. Với từ không quen (捷運 "tiệp vận"), vẫn tách từng chữ: 運 "vận" đã gặp ở 運動 "vận động". Một chữ nhớ được kéo theo cả chùm từ.' },
    { t: 'Tai đi trước miệng: shadowing đúng cách', b: '1) Nghe câu mẫu 2 lần, không nhìn chữ. 2) Nghe lần 3 và đọc chồng lên cùng lúc, bắt chước nhịp và ngữ điệu, bỏ qua chữ không kịp. 3) Nghe lại và tự nói một mình. 4) Chấm điểm. Mỗi câu 3–5 lượt, mỗi ngày 5 phút. Đừng cố đọc "đúng từng chữ" trước khi tai quen.' },
    { t: 'Ba lỗi phát âm phải sửa trước tiên', b: '• b d g đọc rung như tiếng Việt → người Đài vẫn hiểu nhưng nghe "giọng Việt" rất rõ. Tập cặp 爸/怕, 大/他, 哥/可.\n• shi đọc thành si, zhi thành zi → nhầm 十 và 四, 是 và 四. Cong lưỡi lên khi gặp zh ch sh r.\n• Thanh 1 không đủ cao, thanh 4 không đủ mạnh → câu nghe đều đều. Hãy cường điệu quá một chút, người Đài sẽ thấy "rất chuẩn".' },
    { t: 'Thẻ nhớ: ít mà đều', b: 'Mỗi ngày ôn hết thẻ đến hạn trước khi học mới, kể cả ngày bận (5 phút). Chấm thật lòng: không chắc thì bấm "Quên". Mỗi tuần chỉ thêm 10–20 thẻ; thêm nhiều hơn, khối ôn sẽ nuốt hết 30 phút. Từ sách hoặc từ bắt được ở chỗ làm: thêm vào "Thẻ của tôi".' },
    { t: 'Học chữ: ghép hình, không nhớ nét', b: 'Phần lớn chữ = bộ thủ (nghĩa) + thành phần âm. 媽 嗎 碼 đều có 馬 mǎ nên đọc gần "ma"; bộ 女 → mẹ, bộ 口 → trợ từ, bộ 石 → mã số (đá). Khi học chữ mới, hỏi: bộ gì? phần âm là gì? đã gặp phần âm này ở chữ nào? Viết tay mỗi chữ 5 lần theo thứ tự nét: trái trước phải, trên trước dưới, ngang trước sổ.' },
    { t: 'Nói với người Đài ngay từ tuần 2', b: 'Ba câu cứu cánh: 這個中文怎麼說？(cái này tiếng Trung nói sao?) · 請再說一次 (nói lại giúp) · 我聽不懂，可以寫給我看嗎？(tôi không hiểu, viết cho tôi xem được không?). Mỗi ngày dùng 1 câu mới với đồng nghiệp; ghi lại câu "bắt được" vào Thẻ của tôi.' },
    { t: 'Nghe hằng ngày bằng nội dung thật', b: 'Giai đoạn 0–1: bật YouTube kênh học tiếng Hoa Đài Loan tốc độ chậm, nhạc Hoa có phụ đề (周杰倫, 五月天, 田馥甄). Giai đoạn 2: tin ngắn 華視, 公視 trên YouTube, phim Đài Loan phụ đề tiếng Trung (想見你, 俗女養成記). Nghe 10 phút mỗi ngày trên đường đi làm, không cần hiểu hết, chỉ cần bắt được từ đã học.' },
    { t: 'Gõ tiếng Trung trên điện thoại', b: 'Cài bàn phím Gboard → thêm "Tiếng Trung (Phồn thể, Đài Loan)" → chọn gõ Pinyin hoặc Chú âm. Gõ pinyin không dấu: "nihao" → 你好. Gõ được chữ là tra từ điển, nhắn LINE với đồng nghiệp và tự kiểm tra chính tả. Từ điển nên dùng: Pleco (Anh–Trung, có phồn thể), 萌典 moedict.tw (chuẩn Đài Loan, có chú âm).' },
    { t: 'Tự kiểm tra cuối tháng', b: 'Cuối mỗi tháng dành 1 buổi: 1) đếm số thẻ đang học và tỉ lệ nhớ (tab Ôn thẻ); 2) ghi âm 1 phút nói về một chủ đề, lưu vào Hồ sơ; 3) đọc một đoạn chưa từng thấy (dán vào Luyện âm). Sau 3 tháng nghe lại bản ghi cũ, bạn sẽ thấy rõ tiến bộ và biết cần sửa gì.' },
    { t: 'Quy tắc vàng về thói quen', b: 'Không bỏ 2 ngày liên tiếp. Ngày mệt chỉ ôn thẻ 5 phút (vẫn giữ chuỗi). Nghỉ hơn một tuần thì quay lại bằng một tuần chỉ ôn, không học mới. Học vào giờ cố định (ví dụ 21:00 sau khi tắm), điện thoại để chế độ không làm phiền.' }
  ],
  /* ---- 6. Mẹo của ngày (xoay vòng trong buổi học) ---- */
  daily: [
    'Đọc Hán Việt của từ mới trước khi nghe pinyin: nhớ nhanh gấp đôi.',
    'b d g pinyin = p t c tiếng Việt, không rung. 爸 bà đọc "pà".',
    'Thanh 1 hãy đọc cao hơn bạn nghĩ; thanh 4 rơi mạnh như quát nhỏ.',
    'Hai thanh 3 liền nhau: âm đầu đổi thành thanh 2 (你好 → ní hǎo).',
    'shi cong lưỡi, si lưỡi phẳng: 十 shí (10) khác 四 sì (4). Nhầm là mất tiền!',
    'e đọc là "ơ": 喝 hē = "hơ", 餓 è = "ợ".',
    'ü phải chu môi: 魚 yú ≠ 五 wǔ. Thử trước gương.',
    'Nghe mẫu 2 lần không nhìn chữ rồi mới đọc theo: tai đi trước miệng.',
    'Chấm "Quên" khi không chắc. Thẻ quay lại sớm tốt hơn là tưởng đã nhớ.',
    'Mỗi ngày dùng 1 câu mới với đồng nghiệp người Đài. Bắt đầu bằng 不好意思，請問…',
    '不 trước thanh 4 đọc bú: 不是 bú shì, 不要 bú yào.',
    '一 trước thanh 4 đọc yí (一個 yí ge), trước thanh khác đọc yì (一天 yì tiān).',
    'Đuôi -ng (ang, eng, ing) phải có âm mũi, lưỡi không chạm răng. 新 xīn ≠ 星 xīng.',
    'Người Đài nói nhẹ, thêm 喔/啊/啦 cuối câu: 好喔, 對啊. Nhại cả ngữ điệu, không chỉ từ.',
    'Chữ mới: hỏi "bộ gì, phần âm gì?". 媽 嗎 碼 đều có 馬 → đọc gần "ma".',
    'Ngày bận: chỉ ôn thẻ 5 phút. Giữ chuỗi quan trọng hơn khối lượng.',
    'Gặp từ tiếng Việt có gốc Hán (công ty, y tá, điện thoại), thử đoán tiếng Hoa rồi tra: 公司, 護士, 電話.',
    'Hán Việt dấu huyền thường là thanh 2 (人 nhân rén), dấu hỏi/ngã thường là thanh 3 (好 hảo hǎo).',
    'Ghi âm bản thân mỗi thứ Bảy. Ba tháng sau nghe lại để thấy tiến bộ.',
    'Ở Đài Loan nói 捷運, 機車, 腳踏車, 早安, 不好意思; đừng dùng 地鐵, 摩托車, 自行車 của đại lục.'
  ]
};
