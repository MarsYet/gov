// 中国行政区划数据（省市区三级级联）
export const regionData = [
  { value: '110000', label: '北京市', children: [
    { value: '110100', label: '北京市', children: [
      { value: '110101', label: '东城区' }, { value: '110102', label: '西城区' },
      { value: '110105', label: '朝阳区' }, { value: '110106', label: '丰台区' },
      { value: '110107', label: '石景山区' }, { value: '110108', label: '海淀区' },
      { value: '110109', label: '门头沟区' }, { value: '110111', label: '房山区' },
      { value: '110112', label: '通州区' }, { value: '110113', label: '顺义区' },
      { value: '110114', label: '昌平区' }, { value: '110115', label: '大兴区' },
      { value: '110116', label: '怀柔区' }, { value: '110117', label: '平谷区' },
      { value: '110118', label: '密云区' }, { value: '110119', label: '延庆区' }
    ]}
  ]},
  { value: '120000', label: '天津市', children: [
    { value: '120100', label: '天津市', children: [
      { value: '120101', label: '和平区' }, { value: '120102', label: '河东区' },
      { value: '120103', label: '河西区' }, { value: '120104', label: '南开区' },
      { value: '120105', label: '河北区' }, { value: '120106', label: '红桥区' },
      { value: '120110', label: '东丽区' }, { value: '120111', label: '西青区' },
      { value: '120112', label: '津南区' }, { value: '120113', label: '北辰区' },
      { value: '120114', label: '武清区' }, { value: '120115', label: '宝坻区' },
      { value: '120116', label: '滨海新区' }
    ]}
  ]},
  { value: '130000', label: '河北省', children: [
    { value: '130100', label: '石家庄市', children: [
      { value: '130102', label: '长安区' }, { value: '130104', label: '桥西区' },
      { value: '130105', label: '新华区' }, { value: '130107', label: '井陉矿区' },
      { value: '130108', label: '裕华区' }, { value: '130109', label: '藁城区' },
      { value: '130110', label: '鹿泉区' }, { value: '130111', label: '栾城区' }
    ]},
    { value: '130200', label: '唐山市', children: [
      { value: '130202', label: '路南区' }, { value: '130203', label: '路北区' },
      { value: '130204', label: '古冶区' }, { value: '130205', label: '开平区' },
      { value: '130207', label: '丰南区' }, { value: '130208', label: '丰润区' }
    ]},
    { value: '130300', label: '秦皇岛市' }, { value: '130400', label: '邯郸市' },
    { value: '130500', label: '邢台市' }, { value: '130600', label: '保定市' },
    { value: '130700', label: '张家口市' }, { value: '130800', label: '承德市' },
    { value: '130900', label: '沧州市' }, { value: '131000', label: '廊坊市' },
    { value: '131100', label: '衡水市' }
  ]},
  { value: '140000', label: '山西省', children: [
    { value: '140100', label: '太原市' }, { value: '140200', label: '大同市' },
    { value: '140300', label: '阳泉市' }, { value: '140400', label: '长治市' },
    { value: '140500', label: '晋城市' }, { value: '140600', label: '朔州市' },
    { value: '140700', label: '晋中市' }, { value: '140800', label: '运城市' },
    { value: '140900', label: '忻州市' }, { value: '141000', label: '临汾市' },
    { value: '141100', label: '吕梁市' }
  ]},
  { value: '150000', label: '内蒙古自治区', children: [
    { value: '150100', label: '呼和浩特市' }, { value: '150200', label: '包头市' },
    { value: '150300', label: '乌海市' }, { value: '150400', label: '赤峰市' },
    { value: '150500', label: '通辽市' }, { value: '150600', label: '鄂尔多斯市' }
  ]},
  { value: '210000', label: '辽宁省', children: [
    { value: '210100', label: '沈阳市', children: [
      { value: '210102', label: '和平区' }, { value: '210103', label: '沈河区' },
      { value: '210104', label: '大东区' }, { value: '210105', label: '皇姑区' },
      { value: '210106', label: '铁西区' }, { value: '210111', label: '苏家屯区' },
      { value: '210112', label: '浑南区' }, { value: '210113', label: '沈北新区' },
      { value: '210114', label: '于洪区' }, { value: '210115', label: '辽中区' }
    ]},
    { value: '210200', label: '大连市', children: [
      { value: '210202', label: '中山区' }, { value: '210203', label: '西岗区' },
      { value: '210204', label: '沙河口区' }, { value: '210211', label: '甘井子区' },
      { value: '210212', label: '旅顺口区' }, { value: '210213', label: '金州区' }
    ]},
    { value: '210300', label: '鞍山市' }, { value: '210400', label: '抚顺市' },
    { value: '210500', label: '本溪市' }, { value: '210600', label: '丹东市' },
    { value: '210700', label: '锦州市' }, { value: '210800', label: '营口市' }
  ]},
  { value: '220000', label: '吉林省', children: [
    { value: '220100', label: '长春市' }, { value: '220200', label: '吉林市' },
    { value: '220300', label: '四平市' }, { value: '220400', label: '辽源市' }
  ]},
  { value: '230000', label: '黑龙江省', children: [
    { value: '230100', label: '哈尔滨市' }, { value: '230200', label: '齐齐哈尔市' },
    { value: '230600', label: '大庆市' }
  ]},
  { value: '310000', label: '上海市', children: [
    { value: '310100', label: '上海市', children: [
      { value: '310101', label: '黄浦区' }, { value: '310104', label: '徐汇区' },
      { value: '310105', label: '长宁区' }, { value: '310106', label: '静安区' },
      { value: '310107', label: '普陀区' }, { value: '310109', label: '虹口区' },
      { value: '310110', label: '杨浦区' }, { value: '310112', label: '闵行区' },
      { value: '310113', label: '宝山区' }, { value: '310114', label: '嘉定区' },
      { value: '310115', label: '浦东新区' }, { value: '310116', label: '金山区' },
      { value: '310117', label: '松江区' }, { value: '310118', label: '青浦区' },
      { value: '310120', label: '奉贤区' }, { value: '310151', label: '崇明区' }
    ]}
  ]},
  { value: '320000', label: '江苏省', children: [
    { value: '320100', label: '南京市', children: [
      { value: '320102', label: '玄武区' }, { value: '320104', label: '秦淮区' },
      { value: '320105', label: '建邺区' }, { value: '320106', label: '鼓楼区' },
      { value: '320111', label: '浦口区' }, { value: '320113', label: '栖霞区' },
      { value: '320114', label: '雨花台区' }, { value: '320115', label: '江宁区' },
      { value: '320116', label: '六合区' }
    ]},
    { value: '320200', label: '无锡市' }, { value: '320300', label: '徐州市' },
    { value: '320400', label: '常州市' }, { value: '320500', label: '苏州市' },
    { value: '320600', label: '南通市' }, { value: '320700', label: '连云港市' },
    { value: '320800', label: '淮安市' }, { value: '320900', label: '盐城市' },
    { value: '321000', label: '扬州市' }, { value: '321100', label: '镇江市' },
    { value: '321200', label: '泰州市' }, { value: '321300', label: '宿迁市' }
  ]},
  { value: '330000', label: '浙江省', children: [
    { value: '330100', label: '杭州市', children: [
      { value: '330102', label: '上城区' }, { value: '330105', label: '拱墅区' },
      { value: '330106', label: '西湖区' }, { value: '330108', label: '滨江区' },
      { value: '330109', label: '萧山区' }, { value: '330110', label: '余杭区' },
      { value: '330111', label: '富阳区' }, { value: '330112', label: '临安区' },
      { value: '330113', label: '临平区' }, { value: '330114', label: '钱塘区' }
    ]},
    { value: '330200', label: '宁波市' }, { value: '330300', label: '温州市' },
    { value: '330400', label: '嘉兴市' }, { value: '330500', label: '湖州市' },
    { value: '330600', label: '绍兴市' }, { value: '330700', label: '金华市' },
    { value: '330800', label: '衢州市' }, { value: '330900', label: '舟山市' },
    { value: '331000', label: '台州市' }, { value: '331100', label: '丽水市' }
  ]},
  { value: '340000', label: '安徽省', children: [
    { value: '340100', label: '合肥市' }, { value: '340200', label: '芜湖市' },
    { value: '340300', label: '蚌埠市' }, { value: '340400', label: '淮南市' },
    { value: '340500', label: '马鞍山市' }, { value: '340600', label: '淮北市' },
    { value: '340700', label: '铜陵市' }, { value: '340800', label: '安庆市' },
    { value: '341000', label: '黄山市' }
  ]},
  { value: '350000', label: '福建省', children: [
    { value: '350100', label: '福州市' }, { value: '350200', label: '厦门市' },
    { value: '350300', label: '莆田市' }, { value: '350400', label: '三明市' },
    { value: '350500', label: '泉州市' }, { value: '350600', label: '漳州市' }
  ]},
  { value: '360000', label: '江西省', children: [
    { value: '360100', label: '南昌市' }, { value: '360200', label: '景德镇市' },
    { value: '360400', label: '九江市' }, { value: '360700', label: '赣州市' }
  ]},
  { value: '370000', label: '山东省', children: [
    { value: '370100', label: '济南市' }, { value: '370200', label: '青岛市' },
    { value: '370300', label: '淄博市' }, { value: '370500', label: '东营市' },
    { value: '370600', label: '烟台市' }, { value: '370700', label: '潍坊市' },
    { value: '370800', label: '济宁市' }, { value: '371300', label: '临沂市' }
  ]},
  { value: '410000', label: '河南省', children: [
    { value: '410100', label: '郑州市' }, { value: '410200', label: '开封市' },
    { value: '410300', label: '洛阳市' }, { value: '410400', label: '平顶山市' },
    { value: '410500', label: '安阳市' }, { value: '410600', label: '鹤壁市' },
    { value: '410700', label: '新乡市' }, { value: '410800', label: '焦作市' }
  ]},
  { value: '420000', label: '湖北省', children: [
    { value: '420100', label: '武汉市', children: [
      { value: '420102', label: '江岸区' }, { value: '420103', label: '江汉区' },
      { value: '420104', label: '硚口区' }, { value: '420105', label: '汉阳区' },
      { value: '420106', label: '武昌区' }, { value: '420107', label: '青山区' },
      { value: '420111', label: '洪山区' }, { value: '420112', label: '东西湖区' }
    ]},
    { value: '420200', label: '黄石市' }, { value: '420500', label: '宜昌市' },
    { value: '420600', label: '襄阳市' }
  ]},
  { value: '430000', label: '湖南省', children: [
    { value: '430100', label: '长沙市' }, { value: '430200', label: '株洲市' },
    { value: '430300', label: '湘潭市' }, { value: '430400', label: '衡阳市' },
    { value: '430600', label: '岳阳市' }
  ]},
  { value: '440000', label: '广东省', children: [
    { value: '440100', label: '广州市', children: [
      { value: '440103', label: '荔湾区' }, { value: '440104', label: '越秀区' },
      { value: '440105', label: '海珠区' }, { value: '440106', label: '天河区' },
      { value: '440111', label: '白云区' }, { value: '440112', label: '黄埔区' },
      { value: '440113', label: '番禺区' }, { value: '440114', label: '花都区' },
      { value: '440115', label: '南沙区' }
    ]},
    { value: '440300', label: '深圳市', children: [
      { value: '440303', label: '罗湖区' }, { value: '440304', label: '福田区' },
      { value: '440305', label: '南山区' }, { value: '440306', label: '宝安区' },
      { value: '440307', label: '龙岗区' }, { value: '440308', label: '盐田区' },
      { value: '440309', label: '龙华区' }, { value: '440310', label: '坪山区' },
      { value: '440311', label: '光明区' }
    ]},
    { value: '440400', label: '珠海市' }, { value: '440600', label: '佛山市' },
    { value: '440700', label: '江门市' }, { value: '441900', label: '东莞市' },
    { value: '442000', label: '中山市' }
  ]},
  { value: '450000', label: '广西壮族自治区', children: [
    { value: '450100', label: '南宁市' }, { value: '450200', label: '柳州市' },
    { value: '450300', label: '桂林市' }
  ]},
  { value: '460000', label: '海南省', children: [
    { value: '460100', label: '海口市' }, { value: '460200', label: '三亚市' },
    { value: '460300', label: '三沙市' }
  ]},
  { value: '500000', label: '重庆市', children: [
    { value: '500100', label: '重庆市', children: [
      { value: '500101', label: '万州区' }, { value: '500102', label: '涪陵区' },
      { value: '500103', label: '渝中区' }, { value: '500104', label: '大渡口区' },
      { value: '500105', label: '江北区' }, { value: '500106', label: '沙坪坝区' },
      { value: '500107', label: '九龙坡区' }, { value: '500108', label: '南岸区' },
      { value: '500109', label: '北碚区' }, { value: '500110', label: '綦江区' },
      { value: '500111', label: '大足区' }, { value: '500112', label: '渝北区' },
      { value: '500113', label: '巴南区' }, { value: '500114', label: '黔江区' },
      { value: '500115', label: '长寿区' }, { value: '500116', label: '江津区' },
      { value: '500117', label: '合川区' }, { value: '500118', label: '永川区' },
      { value: '500119', label: '南川区' }, { value: '500120', label: '璧山区' },
      { value: '500151', label: '铜梁区' }, { value: '500152', label: '潼南区' },
      { value: '500153', label: '荣昌区' }, { value: '500154', label: '开州区' }
    ]}
  ]},
  { value: '510000', label: '四川省', children: [
    { value: '510100', label: '成都市', children: [
      { value: '510104', label: '锦江区' }, { value: '510105', label: '青羊区' },
      { value: '510106', label: '金牛区' }, { value: '510107', label: '武侯区' },
      { value: '510108', label: '成华区' }, { value: '510112', label: '龙泉驿区' },
      { value: '510113', label: '青白江区' }, { value: '510114', label: '新都区' },
      { value: '510115', label: '温江区' }, { value: '510116', label: '双流区' },
      { value: '510117', label: '郫都区' }, { value: '510118', label: '新津区' },
      { value: '510121', label: '金堂县' }, { value: '510129', label: '大邑县' },
      { value: '510131', label: '蒲江县' }, { value: '510181', label: '都江堰市' },
      { value: '510182', label: '彭州市' }, { value: '510183', label: '邛崃市' },
      { value: '510184', label: '崇州市' }, { value: '510185', label: '简阳市' }
    ]},
    { value: '510300', label: '自贡市', children: [
      { value: '510302', label: '自流井区' }, { value: '510303', label: '贡井区' },
      { value: '510304', label: '大安区' }, { value: '510311', label: '沿滩区' },
      { value: '510321', label: '荣县' }, { value: '510322', label: '富顺县' }
    ]},
    { value: '510400', label: '攀枝花市', children: [
      { value: '510402', label: '东区' }, { value: '510403', label: '西区' },
      { value: '510411', label: '仁和区' }, { value: '510421', label: '米易县' },
      { value: '510422', label: '盐边县' }
    ]},
    { value: '510500', label: '泸州市', children: [
      { value: '510502', label: '江阳区' }, { value: '510503', label: '纳溪区' },
      { value: '510504', label: '龙马潭区' }, { value: '510521', label: '泸县' }
    ]},
    { value: '510600', label: '德阳市', children: [
      { value: '510603', label: '旌阳区' }, { value: '510604', label: '罗江区' },
      { value: '510623', label: '中江县' }, { value: '510681', label: '广汉市' },
      { value: '510682', label: '什邡市' }, { value: '510683', label: '绵竹市' }
    ]},
    { value: '510700', label: '绵阳市', children: [
      { value: '510703', label: '涪城区' }, { value: '510704', label: '游仙区' },
      { value: '510705', label: '安州区' }
    ]},
    { value: '510800', label: '广元市' }, { value: '510900', label: '遂宁市' },
    { value: '511000', label: '内江市' }, { value: '511100', label: '乐山市' },
    { value: '511300', label: '南充市' }, { value: '511400', label: '眉山市' },
    { value: '511500', label: '宜宾市' }, { value: '511600', label: '广安市' },
    { value: '511700', label: '达州市' }, { value: '511800', label: '雅安市' },
    { value: '511900', label: '巴中市' }, { value: '512000', label: '资阳市' },
    { value: '513200', label: '阿坝藏族羌族自治州' },
    { value: '513300', label: '甘孜藏族自治州' },
    { value: '513400', label: '凉山彝族自治州' }
  ]},
  { value: '520000', label: '贵州省', children: [
    { value: '520100', label: '贵阳市' }, { value: '520200', label: '六盘水市' },
    { value: '520300', label: '遵义市' }
  ]},
  { value: '530000', label: '云南省', children: [
    { value: '530100', label: '昆明市' }, { value: '530600', label: '大理白族自治州' },
    { value: '532500', label: '红河哈尼族彝族自治州' }
  ]},
  { value: '540000', label: '西藏自治区', children: [
    { value: '540100', label: '拉萨市' }
  ]},
  { value: '610000', label: '陕西省', children: [
    { value: '610100', label: '西安市', children: [
      { value: '610102', label: '新城区' }, { value: '610103', label: '碑林区' },
      { value: '610104', label: '莲湖区' }, { value: '610111', label: '灞桥区' },
      { value: '610112', label: '未央区' }, { value: '610113', label: '雁塔区' },
      { value: '610114', label: '阎良区' }, { value: '610115', label: '临潼区' },
      { value: '610116', label: '长安区' }
    ]},
    { value: '610200', label: '铜川市' }, { value: '610300', label: '宝鸡市' },
    { value: '610400', label: '咸阳市' }
  ]},
  { value: '620000', label: '甘肃省', children: [
    { value: '620100', label: '兰州市' }
  ]},
  { value: '630000', label: '青海省', children: [
    { value: '630100', label: '西宁市' }
  ]},
  { value: '640000', label: '宁夏回族自治区', children: [
    { value: '640100', label: '银川市' }
  ]},
  { value: '650000', label: '新疆维吾尔自治区', children: [
    { value: '650100', label: '乌鲁木齐市' }
  ]},
  { value: '710000', label: '台湾省', children: [
    { value: '710100', label: '台北市' }, { value: '710200', label: '高雄市' }
  ]},
  { value: '810000', label: '香港特别行政区', children: [
    { value: '810100', label: '香港岛' }, { value: '810200', label: '九龙' },
    { value: '810300', label: '新界' }
  ]},
  { value: '820000', label: '澳门特别行政区', children: [
    { value: '820100', label: '澳门半岛' }, { value: '820200', label: '氹仔' },
    { value: '820300', label: '路环' }
  ]}
]
