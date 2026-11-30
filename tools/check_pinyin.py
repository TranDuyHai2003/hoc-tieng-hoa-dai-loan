# Đối chiếu pinyin trong dữ liệu với pypinyin (cảnh báo, không phải lỗi chắc chắn: có cách đọc Đài Loan khác đại lục)
import json, sys, os
from pypinyin import pinyin, Style
pairs = json.load(open(os.path.join(os.path.dirname(__file__), 'pairs.json'), encoding='utf-8'))
# cách đọc Đài Loan được chấp nhận: chữ -> tập pinyin hợp lệ thêm
TW = {'和':{'han4','he2'}, '垃':{'le4'}, '圾':{'se4'}, '期':{'qi2','qi1'}, '企':{'qi4'}, '法':{'fa3','fa4'}, '液':{'yi4'}, '微':{'wei2','wei1'}, '危':{'wei2','wei1'},
      '究':{'jiu4','jiu1'}, '識':{'shi4','shi2'}, '息':{'xi2','xi1'}, '質':{'zhi2','zhi4'}, '擊':{'ji2','ji1'}, '夕':{'xi4','xi1'}, '血':{'xie3','xue4'}, '亞':{'ya3','ya4'},
      '癌':{'yan2','ai2'}, '熟':{'shou2','shu2'}, '俄':{'e4','e2'}, '跌':{'die2','die1'}, '築':{'zhu2','zhu4'}, '暫':{'zhan4','zan4'}, '檔':{'dang3','dang4'},
      '寂':{'ji2','ji4'}, '誰':{'shei2','shui2'}, '什':{'shen2','she2'}, '麼':{'me5','mo5'}, '曝':{'pu4'}, '誒':{'ei1','ei5'}, '卡':{'ka3'}, '咖':{'ka1'}, '啡':{'fei1'},
      '一':{'yi1'}, '不':{'bu4'}, '的':{'de5','di4','di2'}, '了':{'le5','liao3'}, '地':{'de5','di4'}, '得':{'de5','dei3','de2'}, '著':{'zhe5','zhao2','zhu4','zhuo2'},
      '過':{'guo4','guo5'}, '個':{'ge5','ge4'}, '們':{'men5'}, '嗎':{'ma5'}, '呢':{'ne5'}, '吧':{'ba5'}, '啊':{'a5','a1'}, '子':{'zi5','zi3'}, '頭':{'tou5','tou2'},
      '裡':{'li3','li5'}, '面':{'mian4','mian5'}, '上':{'shang4','shang5'}, '麵':{'mian4'}, '覺':{'jiao4','jue2'}, '會':{'hui4','kuai4'}, '發':{'fa1','fa3'}, '佛':{'fo2'},
      '誰':{'shei2','shui2'}, '乾':{'gan1','qian2'}, '乘':{'cheng2'}, '便':{'pian2','bian4'}, '宜':{'yi2'}, '西':{'xi1','xi5'}, '服':{'fu2','fu5'}, '思':{'si5','si1'},
      '處':{'chu4','chu3'}, '教':{'jiao1','jiao4'}, '數':{'shu4','shu3'}, '行':{'xing2','hang2'}, '長':{'chang2','zhang3'}, '重':{'zhong4','chong2'}, '只':{'zhi3','zhi1'},
      '朋':{'peng2'}, '友':{'you3','you5'}, '夫':{'fu1','fu5'}, '太':{'tai4','tai5'}, '師':{'shi1','shi5'}, '生':{'sheng1','sheng5'}, '客':{'ke4'}, '氣':{'qi4','qi5'},
      '關':{'guan1'}, '係':{'xi4','xi5'}, '息':{'xi2','xi1','xi5'}, '意':{'yi4','yi5'}, '喜':{'xi3'}, '歡':{'huan1','huan5'}, '方':{'fang1','fang5'}, '候':{'hou4','hou5'},
      '識':{'shi4','shi2','shi5'}, '量':{'liang4','liang2'}, '還':{'hai2','huan2'}, '為':{'wei4','wei2'}, '要':{'yao4','yao1'}, '那':{'na4','nei4'}, '哪':{'na3','nei3'},
      '差':{'cha4','cha1','chai1'}, '少':{'shao3','shao4'}, '好':{'hao3','hao4'}, '看':{'kan4','kan1'}, '幹':{'gan4'}, '結':{'jie2','jie1'}, '當':{'dang1','dang4'},
      '相':{'xiang1','xiang4'}, '興':{'xing4','xing1'}, '傳':{'chuan2','zhuan4'}, '更':{'geng4','geng1'}, '種':{'zhong3','zhong4'}, '應':{'ying1','ying4'},
      '假':{'jia4','jia3'}, '正':{'zheng4','zheng1'}, '間':{'jian1','jian4'}, '幾':{'ji3','ji1'}, '約':{'yue1'}, '累':{'lei4','lei3'}, '捷':{'jie2'}, '角':{'jiao3','jue2'},
      '血':{'xie3','xue4'}, '剎':{'cha4','sha1'}, '載':{'zai4','zai3'}, '鑰':{'yao4'}, '匙':{'shi5','chi2'}, '奶':{'nai3'}, '姐':{'jie3','jie5'}, '妹':{'mei4','mei5'},
      '弟':{'di4','di5'}, '哥':{'ge1','ge5'}, '爸':{'ba4','ba5'}, '媽':{'ma1','ma5'}, '爺':{'ye2','ye5'}, '婆':{'po2','po5'}, '叔':{'shu2','shu5','shu1'}, '舅':{'jiu4','jiu5'},
      '底':{'di3','de5'}, '麻':{'ma2','ma5'}, '煩':{'fan2','fan5'}, '葡':{'pu2'}, '萄':{'tao2','tao5'}, '蔔':{'bo5'}, '蘿':{'luo2'}, '餃':{'jiao3'}, '肚':{'du4','du3'},
      '脹':{'zhang4'}, '腰':{'yao1'}, '阿':{'a1','e1'}, '哦':{'o5','o2'}, '欸':{'ei4','ei5','ai1'}, '嘛':{'ma5'}, '喔':{'o5','wo1'}, '啦':{'la5'}, '呀':{'ya5','ya1'},
      '呃':{'e4','e5'}, '囉':{'luo5','luo1'}, '鋪':{'pu4','pu1'}, '藏':{'cang2','zang4'}, '朝':{'chao2','zhao1'}, '調':{'tiao2','diao4'}, '轉':{'zhuan3','zhuan4'},
      '樂':{'le4','yue4'}, '省':{'sheng3','xing3'}, '降':{'jiang4','xiang2'}, '塞':{'sai1','se4','sai4'}, '系':{'xi4'}, '率':{'lv4','shuai4'}, '供':{'gong1','gong4'},
      '擔':{'dan1','dan4'}, '扇':{'shan4','shan1'}, '切':{'qie1','qie4'}, '似':{'si4','shi4'}, '模':{'mo2','mu2'}, '薄':{'bao2','bo2'}, '露':{'lu4','lou4'},
      '削':{'xiao1','xue1'}, '熟':{'shou2','shu2'}, '殼':{'ke2','qiao4'}, '禿':{'tu1'}, '鹹':{'xian2'}, '辣':{'la4'}, '尾':{'wei3','yi3'}, '芽':{'ya2'}, '攪':{'jiao3'},
      '惡':{'e4','wu4','e3'}, '娜':{'na4','nuo2'}, '呀':{'ya5','ya1'}, '骨':{'gu3','gu2'}, '濕':{'shi1'}, '蝦':{'xia1'}, '粥':{'zhou1'}, '哇':{'wa1','wa5'}, '吁':{'xu1','yu4'}, '蚵':{'e2','ke1'}}
warn = 0
for h, p, where in pairs:
    syls = p.split(' ')
    ref = pinyin(h, style=Style.TONE3, heteronym=True)
    for i, ch in enumerate(h):
        mine = syls[i].replace('v', 'ü')
        okset = set(x.replace('ü', 'v') for x in ref[i]) if i < len(ref) else set()
        okset2 = set(x if x[-1].isdigit() else x + '5' for x in okset)
        if mine.replace('ü', 'v') in okset2: continue
        if ch in TW and syls[i] in TW[ch]: continue
        # bỏ qua khác biệt thanh nhẹ (5 vs thanh gốc)
        base = syls[i][:-1]
        if any(x[:-1] == base for x in okset2): continue
        warn += 1
        print(f'[?] {where}: {ch} = {syls[i]}  (pypinyin: {sorted(okset2)})')
print('warnings', warn)
