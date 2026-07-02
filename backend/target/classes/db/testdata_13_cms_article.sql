-- ============================================
-- 政务公开-文章测试数据
-- 包含政策法规、通知公告、部门动态等多个栏目
-- 富文本内容涵盖图文混排、表格、引用、列表等
-- ============================================
SET NAMES utf8mb4;
USE chengdu_gov;

-- 重置自增ID（避免与init.sql的8条栏目数据冲突）
ALTER TABLE `cms_column` AUTO_INCREMENT = 9;

-- ============================================
-- 文章数据
-- ============================================
INSERT IGNORE INTO `cms_article`
(`id`, `title`, `sub_title`, `summary`, `content`, `cover_url`, `column_id`, `column_name`, `author_id`, `author_name`, `dept_id`, `dept_name`, `district_id`, `district_name`, `tags`, `source`, `status`, `is_top`, `is_recommend`, `is_hot`, `is_home_show`, `is_carousel`, `priority`, `view_count`, `publish_time`, `create_time`)
VALUES
-- ===== 政策法规 =====
(1, '成都市政务服务条例实施细则', '规范政务服务行为 提升行政效能',
 '《成都市政务服务条例实施细则》已由市第十五届人大常委会审议通过，自2026年8月1日起施行。本细则对政务服务事项管理、办理流程、监督问责等方面作出明确规定。',
 '<h2>第一章 总 则</h2><p>第一条 为规范政务服务行为，提升行政效能，保障公民、法人和其他组织的合法权益，根据《中华人民共和国行政许可法》等法律法规，结合本市实际，制定本细则。</p><p>第二条 本市行政区域内的政务服务活动适用本细则。</p><blockquote><p>政务服务应当遵循合法、公开、便民、高效、诚信的原则。</p></blockquote><h2>第二章 服务事项管理</h2><p>第三条 政务服务事项实行目录管理，未纳入目录的事项不得实施。目录实行动态调整，及时向社会公布。</p><p>各部门应当将本部门实施的政务服务事项的依据、条件、程序、期限、申请材料、办理流程等向社会公开。</p><h3>2.1 事项编码规则</h3><table border="1" cellpadding="6" cellspacing="0" style="border-collapse:collapse;width:100%"><thead><tr style="background:#f0f5ff"><th>编码段</th><th>含义</th><th>示例</th></tr></thead><tbody><tr><td>前2位</td><td>部门代码</td><td>GA（公安）</td></tr><tr><td>3-4位</td><td>事项类别</td><td>01（户籍）</td></tr><tr><td>5-8位</td><td>事项序号</td><td>0001</td></tr></tbody></table><h2>第三章 办理流程</h2><p>第四条 政务服务事项实行一窗受理、集成服务。申请人可通过线上平台或线下窗口提交申请。</p><ul><li>窗口受理：1个工作日内完成材料审核</li><li>部门审批：一般事项5个工作日内办结</li><li>办结发证：符合条件的应当场发证或邮寄送达</li></ul><p>更多详情可查阅<a href="https://www.chengdu.gov.cn" target="_blank">成都市人民政府门户网站</a>。</p>',
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=government%20policy%20document%20book%20with%20red%20seal%20official%20chinese%20style%20clean%20background&image_size=landscape_16_9',
 1, '政策法规', 2, 'admin', 1, '锦江区城市管理和综合执法局', 1, '锦江区', '政务服务,条例,法规', '成都市人民政府', 'published', 1, 1, 1, 1, 1, 100, 2856, '2026-06-15 09:30:00', '2026-06-14 16:20:00'),

(2, '关于深化"放管服"改革进一步优化营商环境的通知',
 '持续深化简政放权 放管结合 优化服务',
 '为深入贯彻落实党中央、国务院关于优化营商环境的决策部署，结合我市实际，现就深化"放管服"改革、进一步优化营商环境有关事项通知如下。',
 '<h2>一、总体要求</h2><p>以习近平新时代中国特色社会主义思想为指导，全面贯彻党的二十大精神，坚持市场化、法治化、国际化原则，持续优化营商环境，激发市场主体活力。</p><h2>二、重点任务</h2><h3>（一）深化简政放权</h3><ol><li><strong>取消下放行政许可事项。</strong>再取消下放一批行政许可事项，全面清理变相审批。</li><li><strong>推进"证照分离"改革。</strong>对所有涉企经营许可事项实行清单管理。</li><li><strong>压缩企业开办时间。</strong>将企业开办时间压缩至1个工作日内。</li></ol><h3>（二）创新监管方式</h3><p>推进"互联网+监管"，建立健全以"双随机、一公开"监管为基本手段、以重点监管为补充、以信用监管为基础的新型监管机制。</p><img src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20office%20building%20chinese%20government%20service%20hall%20clean&image_size=landscape_16_9" alt="政务服务大厅" style="max-width:100%;border-radius:8px"/><h3>（三）优化政务服务</h3><ul><li>全面推行"一网通办"、"一窗通办"</li><li>推进跨部门、跨层级、跨地区协同办理</li><li>推行"好差评"制度，接受社会监督</li></ul><h2>三、保障措施</h2><p>各地区、各部门要切实加强组织领导，明确责任分工，确保各项改革措施落地见效。建立营商环境评价机制，定期开展评估。</p><p style="text-align:right;color:#666">成都市深化"放管服"改革推进政府职能转变领导小组办公室<br/>2026年6月10日</p>',
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20business%20district%20skyline%20chengdu%20city%20clean%20professional&image_size=landscape_16_9',
 1, '政策法规', 2, 'admin', NULL, '成都市人民政府办公厅', NULL, NULL, '放管服,营商环境,改革', '成都市人民政府办公厅', 'published', 0, 1, 1, 1, 0, 80, 1568, '2026-06-10 14:00:00', '2026-06-09 17:30:00'),

(3, '《成都市城市管理条例》政策解读', NULL,
 '《成都市城市管理条例》已于2026年5月1日正式施行，现就条例的重点内容进行政策解读。',
 '<h2>一、立法背景</h2><p>随着城市化进程加快，城市管理面临新情况新问题，亟需通过立法完善城市治理体系，提升城市精细化管理水平。</p><h2>二、主要内容</h2><h3>1. 明确管理职责</h3><p>条例明确市、区、街道三级城市管理职责分工，建立"横向到边、纵向到底"的管理体系。</p><h3>2. 规范执法行为</h3><table border="1" cellpadding="6" style="border-collapse:collapse;width:100%"><thead><tr style="background:#fef0f0"><th>违法行为</th><th>处罚标准</th><th>执行主体</th></tr></thead><tbody><tr><td>占道经营</td><td>200-2000元</td><td>城管执法部门</td></tr><tr><td>乱张贴广告</td><td>500-5000元</td><td>城管执法部门</td></tr><tr><td>噪音扰民</td><td>责令改正，情节严重处罚</td><td>城管+环保部门</td></tr></tbody></table><h3>3. 公众参与机制</h3><p>建立"门前三包"责任制，鼓励市民通过12345热线投诉举报。</p><h2>三、亮点解读</h2><blockquote><p>"柔性执法"首次入法：对首次轻微违法可不予处罚，体现执法温度。</p></blockquote><p>市民如有疑问，可拨打城管服务热线咨询。</p>',
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=urban%20management%20city%20street%20clean%20chengdu%20professional&image_size=landscape_16_9',
 1, '政策法规', 5, '王建国', 1, '锦江区城市管理和综合执法局', 1, '锦江区', '城市管理,政策解读', '成都市人大常委会', 'published', 0, 0, 1, 1, 0, 50, 892, '2026-05-20 10:00:00', '2026-05-19 15:00:00'),

-- ===== 通知公告 =====
(4, '关于2026年端午节放假安排的通知', NULL,
 '根据国务院办公厅通知精神，2026年端午节放假安排如下：6月19日（星期五）至6月21日（星期日）放假，共3天。',
 '<p style="text-indent:2em">各区政府、市政府各部门：</p><p style="text-indent:2em">根据《国务院办公厅关于2026年部分节假日安排的通知》精神，现将2026年端午节放假安排通知如下：</p><p style="text-indent:2em"><strong>2026年6月19日（星期五）至6月21日（星期日）放假，共3天。</strong></p><p style="text-indent:2em">节假日期间，各部门要妥善安排好值班和安全、保卫等工作，遇有重大突发事件发生，要按规定及时报告并妥善处置，确保人民群众祥和平安度过节日假期。</p><p style="text-indent:2em">特此通知。</p><p style="text-align:right;margin-top:30px">成都市人民政府办公厅<br/>2026年6月8日</p>',
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=dragon%20boat%20festival%20traditional%20chinese%20culture%20red%20and%20gold&image_size=landscape_16_9',
 2, '通知公告', 2, 'admin', NULL, '成都市人民政府办公厅', NULL, NULL, '放假,端午节,通知', '成都市人民政府办公厅', 'published', 1, 1, 1, 1, 1, 90, 4521, '2026-06-08 08:30:00', '2026-06-07 18:00:00'),

(5, '关于开展2026年度城乡居民基本医疗保险参保缴费工作的通告',
 '2026年度城乡居民医保参保缴费工作即将开始',
 '2026年度成都市城乡居民基本医疗保险参保缴费工作将于2026年7月1日开始，请符合条件的居民及时参保缴费。',
 '<h2>一、参保对象</h2><p>本市户籍城乡居民；非本市户籍但在本市居住的居民；本市各类全日制在校学生。</p><h2>二、缴费标准</h2><table border="1" cellpadding="6" style="border-collapse:collapse;width:100%"><thead><tr style="background:#f0fff0"><th>人员类别</th><th>个人缴费（元/人·年）</th><th>财政补助（元/人·年）</th></tr></thead><tbody><tr><td>成年居民</td><td>380</td><td>640</td></tr><tr><td>学生儿童</td><td>300</td><td>640</td></tr><tr><td>低保/特困人员</td><td>0（政府全额资助）</td><td>1020</td></tr></tbody></table><h2>三、缴费方式</h2><ol><li><strong>线上缴费：</strong>通过"四川税务"微信公众号、支付宝、微信支付等渠道缴费。</li><li><strong>线下缴费：</strong>前往各银行网点、税务大厅或社区（村）便民服务中心办理。</li></ol><h2>四、缴费时间</h2><p>2026年7月1日至2026年12月31日。</p><blockquote><p>温馨提示：请在规定时间内完成缴费，逾期将影响下一年度医保待遇享受。</p></blockquote><p>咨询电话：12333</p>',
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=medical%20insurance%20card%20health%20service%20blue%20clean%20professional&image_size=landscape_16_9',
 2, '通知公告', 4, '李梅', 4, '锦江区人力资源和社会保障局', 1, '锦江区', '医保,社保,缴费', '成都市医疗保障局', 'published', 0, 1, 1, 1, 0, 85, 3265, '2026-06-25 09:00:00', '2026-06-24 16:00:00'),

(6, '关于2026年中小学暑假放假时间安排的通知', NULL,
 '全市中小学2026年暑假放假时间为7月5日，开学时间为9月1日。请各校做好放假前相关工作。',
 '<p style="text-indent:2em">各区（市）县教育局、直属中小学校：</p><p style="text-indent:2em">结合我市中小学教学实际，现将2026年中小学暑假放假时间安排通知如下：</p><h3>一、放假时间</h3><ul><li><strong>义务教育阶段学校：</strong>2026年7月5日（星期日）开始放假</li><li><strong>普通高中学校：</strong>2026年7月12日（星期日）开始放假</li></ul><h3>二、开学时间</h3><p>全市中小学统一于2026年9月1日（星期二）正式上课。</p><h3>三、相关要求</h3><ol><li>各校要认真做好期末考试和综合素质评价工作</li><li>合理安排学生假期生活，避免过度补习</li><li>加强安全教育，开展防溺水、交通安全等专题教育</li><li>做好校园安全检查和值班值守</li></ol><p style="text-align:right">成都市教育局<br/>2026年6月20日</p>',
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=school%20building%20summer%20vacation%20students%20happy%20blue%20sky&image_size=landscape_16_9',
 2, '通知公告', 6, '张敏', 6, '锦江区教育局', 1, '锦江区', '暑假,中小学,放假', '成都市教育局', 'published', 0, 0, 1, 1, 0, 70, 2189, '2026-06-20 11:00:00', '2026-06-19 17:00:00'),

-- ===== 部门动态 =====
(7, '锦江区城管局开展夏季市容环境专项整治行动',
 '多措并举提升城市颜值 打造洁净有序生活环境',
 '为切实提升城市品质，营造整洁有序的市容环境，锦江区城市管理和综合执法局自6月起开展为期3个月的夏季市容环境专项整治行动。',
 '<h2>行动背景</h2><p>夏季是占道经营、夜市烧烤、流动摊贩等问题的高发期。为营造整洁有序的市容环境，锦江区城管局决定开展夏季专项整治行动。</p><img src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=urban%20management%20workers%20cleaning%20street%20summer%20china%20city&image_size=landscape_16_9" alt="城管执法现场" style="max-width:100%;border-radius:8px"/><h2>整治重点</h2><ol><li><strong>占道经营整治：</strong>对重点路段、商圈周边的占道经营行为进行集中整治</li><li><strong>夜市烧烤管理：</strong>规范夜市经营秩序，整治油烟噪音扰民</li><li><strong>流动摊贩治理：</strong>引导流动摊贩入室经营、入市经营</li><li><strong>"门前三包"落实：</strong>督促商户落实"门前三包"责任制</li></ol><h2>整治成效</h2><p>截至目前，本次行动共出动执法人员 <strong>320人次</strong>，整治占道经营 <strong>156处</strong>，规范夜市摊点 <strong>89个</strong>，处理投诉举报 <strong>43件</strong>。</p><table border="1" cellpadding="6" style="border-collapse:collapse;width:100%"><thead><tr style="background:#fff3e0"><th>街道</th><th>出动人次</th><th>整治点位</th></tr></thead><tbody><tr><td>春熙路街道</td><td>85</td><td>32</td></tr><tr><td>督院街街道</td><td>62</td><td>28</td></tr><tr><td>书院街街道</td><td>78</td><td>35</td></tr><tr><td>其他街道</td><td>95</td><td>61</td></tr></tbody></table><blockquote><p>"通过此次整治，辖区市容环境明显改善，市民满意度显著提升。"——锦江区城管局相关负责人</p></blockquote><p>下一步，城管局将建立长效管理机制，巩固整治成果。</p>',
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=city%20management%20officers%20working%20uniform%20china%20summer&image_size=landscape_16_9',
 3, '部门动态', 5, '王建国', 1, '锦江区城市管理和综合执法局', 1, '锦江区', '城管,整治,市容', '锦江区城管局', 'published', 0, 1, 1, 1, 0, 75, 1245, '2026-06-28 16:00:00', '2026-06-28 14:00:00'),

(8, '青羊区市场监管局开展食品安全专项检查', NULL,
 '为保障夏季食品安全，青羊区市场监督管理局对辖区餐饮单位、超市、农贸市场开展专项检查。',
 '<h2>检查背景</h2><p>夏季气温升高，食品安全风险增大。为切实保障群众"舌尖上的安全"，青羊区市场监管局自6月15日起开展为期2个月的食品安全专项检查。</p><h2>检查内容</h2><ul><li>餐饮单位食品安全管理制度落实情况</li><li>食品原料采购、储存、加工环节</li><li>从业人员健康证明</li><li>食品添加剂使用管理</li><li>冷链食品管理</li></ul><img src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=food%20safety%20inspection%20restaurant%20china%20health%20officer&image_size=landscape_16_9" alt="食品安全检查" style="max-width:100%;border-radius:8px"/><h2>检查成效</h2><p>截至6月25日，共检查餐饮单位 <strong>268家</strong>，超市便利店 <strong>52家</strong>，农贸市场 <strong>12个</strong>。发现问题 <strong>89项</strong>，责令整改 <strong>67家</strong>，立案查处 <strong>5起</strong>。</p><p>下一步，市场监管局将持续加大检查力度，对违法违规行为依法严肃查处。</p>',
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=food%20safety%20inspection%20market%20vegetables%20clean%20professional&image_size=landscape_16_9',
 3, '部门动态', 9, '刘洋', 9, '青羊区市场监督管理局', 2, '青羊区', '食品安全,市场监管,检查', '青羊区市场监管局', 'published', 0, 0, 0, 1, 0, 60, 856, '2026-06-26 15:30:00', '2026-06-26 11:00:00'),

(9, '武侯区人社局举办2026年高校毕业生就业专场招聘会', NULL,
 '为促进高校毕业生就业，武侯区人力资源和社会保障局将于7月15日举办2026年高校毕业生就业专场招聘会。',
 '<h2>活动详情</h2><p>为深入实施就业优先战略，促进高校毕业生高质量充分就业，武侯区人社局联合辖区企业举办专场招聘会。</p><h3>时间地点</h3><table border="1" cellpadding="6" style="border-collapse:collapse;width:100%"><tr><td style="background:#f0f5ff"><strong>时间</strong></td><td>2026年7月15日 9:00-12:00</td></tr><tr><td style="background:#f0f5ff"><strong>地点</strong></td><td>武侯区人力资源市场（武侯祠大街266号）</td></tr><tr><td style="background:#f0f5ff"><strong>参与企业</strong></td><td>120余家（含30家世界500强）</td></tr><tr><td style="background:#f0f5ff"><strong>提供岗位</strong></td><td>2600余个</td></tr></table><h3>参会企业（部分）</h3><ul><li>腾讯科技（成都）有限公司</li><li>京东方科技集团</li><li>通威集团</li><li>新希望集团</li><li>成都银行</li></ul><h3>温馨提示</h3><blockquote><p>请参会毕业生携带身份证、学历证明、简历等材料。建议提前通过"武侯就业"微信公众号进行预约登记。</p></blockquote><p>咨询电话：028-85063821</p>',
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=job%20fair%20recruitment%20china%20graduates%20crowd%20professional&image_size=landscape_16_9',
 3, '部门动态', 12, '陈晓', 12, '武侯区人力资源和社会保障局', 4, '武侯区', '招聘会,就业,毕业生', '武侯区人社局', 'published', 0, 1, 0, 1, 0, 65, 1856, '2026-06-30 10:00:00', '2026-06-29 16:00:00'),

-- ===== 工作信息 =====
(10, '成都市2026年上半年政务服务工作总结', NULL,
 '今年上半年，全市政务服务系统围绕"一网通办"改革主线，扎实推进各项工作，取得阶段性成效。',
 '<h2>一、工作成效</h2><h3>1. 政务服务效能持续提升</h3><p>全市新增"一网通办"事项 <strong>156项</strong>，累计达到 <strong>1286项</strong>。线上办理率提升至 <strong>87.5%</strong>，群众满意度达到 <strong>96.8%</strong>。</p><img src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=government%20service%20hall%20modern%20digital%20screen%20data%20visualization&image_size=landscape_16_9" alt="政务大厅" style="max-width:100%;border-radius:8px"/><h3>2. 重点改革任务扎实推进</h3><table border="1" cellpadding="6" style="border-collapse:collapse;width:100%"><thead><tr style="background:#f0f5ff"><th>改革事项</th><th>目标</th><th>完成情况</th></tr></thead><tbody><tr><td>"一件事一次办"</td><td>100项</td><td>已完成85项</td></tr><tr><td>跨省通办</td><td>132项</td><td>已完成132项</td></tr><tr><td>"免申即享"</td><td>50项</td><td>已完成42项</td></tr></tbody></table><h2>二、存在问题</h2><ol><li>部分事项办理流程仍需简化</li><li>部门间数据共享有待加强</li><li>基层服务能力需进一步提升</li></ol><h2>三、下半年工作安排</h2><p>下半年将围绕 "四个聚焦" 推进工作：</p><ul><li><strong>聚焦便民利企：</strong>持续深化"一网通办"改革</li><li><strong>聚焦数字赋能：</strong>加快政务服务数字化转型</li><li><strong>聚焦基层基础：</strong>提升基层政务服务能力</li><li><strong>聚焦监督问效：</strong>完善"好差评"制度</li></ul>',
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=government%20work%20meeting%20summary%20report%20data%20charts&image_size=landscape_16_9',
 4, '工作信息', 2, 'admin', NULL, '成都市政务服务管理局', NULL, NULL, '工作总结,政务服务,一网通办', '成都市政务服务管理局', 'published', 0, 1, 1, 1, 0, 70, 986, '2026-07-01 09:00:00', '2026-06-30 18:00:00'),

(11, '关于推进基层政务服务标准化建设的实施方案', NULL,
 '为提升基层政务服务能力，制定本方案，明确建设目标、主要任务和保障措施。',
 '<h2>一、建设目标</h2><p>到2026年底，全市所有街道（镇）便民服务中心实现标准化建设全覆盖，社区（村）便民服务站覆盖率达到100%。</p><h2>二、主要任务</h2><h3>任务一：规范场所建设</h3><p>按照"一门集中、一窗受理、一网通办"要求，统一标识、统一布局、统一标准。</p><h3>任务二：完善服务事项</h3><p>梳理形成基层政务服务事项清单，确保街道级办理事项不少于 <strong>80项</strong>，社区级代办事项不少于 <strong>30项</strong>。</p><h3>任务三：优化服务流程</h3><ul><li>全面推行"前台综合受理、后台分类审批、统一窗口出件"</li><li>推行"帮办代办"服务</li><li>建立"15分钟政务服务圈"</li></ul><h2>三、保障措施</h2><ol><li>加强组织领导，明确责任分工</li><li>加大经费投入，保障建设需求</li><li>加强人员培训，提升服务能力</li><li>建立考核机制，确保落地见效</li></ol>',
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=community%20service%20center%20modern%20clean%20china&image_size=landscape_16_9',
 4, '工作信息', 2, 'admin', NULL, '成都市政务服务管理局', NULL, NULL, '基层服务,标准化,建设', '成都市政务服务管理局', 'published', 0, 0, 0, 1, 0, 60, 542, '2026-06-22 10:30:00', '2026-06-21 17:00:00'),

-- ===== 公示公开 =====
(12, '2026年度成都市老旧小区改造项目公示', NULL,
 '现将2026年度成都市老旧小区改造项目名单予以公示，公示期7天，欢迎社会各界监督。',
 '<h2>公示说明</h2><p>根据《国务院办公厅关于全面推进城镇老旧小区改造工作的指导意见》精神，现将我市2026年度老旧小区改造项目名单予以公示。</p><h2>公示时间</h2><p>2026年6月25日 — 2026年7月1日（共7天）</p><h2>项目名单</h2><table border="1" cellpadding="6" style="border-collapse:collapse;width:100%"><thead><tr style="background:#f0fff0"><th>序号</th><th>区县</th><th>小区名称</th><th>户数</th><th>投资额（万元）</th></tr></thead><tbody><tr><td>1</td><td>锦江区</td><td>红星小区</td><td>412</td><td>1850</td></tr><tr><td>2</td><td>锦江区</td><td>锦绣花园</td><td>328</td><td>1520</td></tr><tr><td>3</td><td>青羊区</td><td>浣花小区</td><td>526</td><td>2380</td></tr><tr><td>4</td><td>金牛区</td><td>金牛花园</td><td>286</td><td>1280</td></tr><tr><td>5</td><td>武侯区</td><td>武侯小区</td><td>392</td><td>1750</td></tr><tr><td>6</td><td>成华区</td><td>建设小区</td><td>345</td><td>1560</td></tr></tbody></table><h2>改造内容</h2><ol><li>基础设施改造：水电气路、管网改造</li><li>环境整治：绿化提升、垃圾分类</li><li>公共服务：增设电梯、停车场、社区服务用房</li><li>智慧化改造：智能门禁、安防监控</li></ol><blockquote><p>公示期间，如对公示内容有异议，可通过书面形式向市住建局反映。</p></blockquote><p>联系电话：028-86269175<br/>邮箱：zjj_xx@chengdu.gov.cn</p>',
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=old%20residential%20building%20renovation%20china%20community&image_size=landscape_16_9',
 5, '公示公开', 2, 'admin', 3, '锦江区住房和城乡建设局', 1, '锦江区', '老旧小区,改造,公示', '成都市住建局', 'published', 0, 1, 0, 1, 0, 65, 1124, '2026-06-25 09:00:00', '2026-06-24 17:00:00'),

(13, '关于2026年度食品安全监督抽检结果的公示', NULL,
 '2026年第二季度食品安全监督抽检结果公示，共抽检样品1280批次，合格率98.2%。',
 '<h2>抽检情况</h2><p>2026年第二季度，我市组织开展了食品安全监督抽检工作，现将结果公示如下：</p><h2>总体情况</h2><table border="1" cellpadding="6" style="border-collapse:collapse;width:100%"><thead><tr style="background:#fff3e0"><th>项目</th><th>数量</th></tr></thead><tbody><tr><td>抽检样品总数</td><td>1280批次</td></tr><tr><td>合格样品</td><td>1257批次</td></tr><tr><td>不合格样品</td><td>23批次</td></tr><tr><td>合格率</td><td>98.2%</td></tr></tbody></table><h2>不合格产品类别</h2><ol><li>食用农产品：8批次（农药残留超标）</li><li>餐饮食品：6批次（微生物超标）</li><li>肉制品：5批次（添加剂超标）</li><li>炒货食品：4批次（过氧化值超标）</li></ol><h2>处置情况</h2><p>对抽检中发现的不合格产品，市场监管部门已依法开展核查处置，责令下架召回，立案查处违法行为。</p><p>详细抽检名单请<a href="https://www.chengdu.gov.cn" target="_blank">查看附件</a>。</p>',
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=food%20testing%20laboratory%20china%20professional%20clean&image_size=landscape_16_9',
 5, '公示公开', 9, '刘洋', 9, '青羊区市场监督管理局', 2, '青羊区', '食品安全,抽检,公示', '成都市市场监管局', 'published', 0, 0, 1, 1, 0, 60, 768, '2026-06-28 14:00:00', '2026-06-28 10:00:00'),

-- ===== 办事指南 =====
(14, '居民身份证补换领办事指南', NULL,
 '居民身份证丢失、损坏或有效期满需要补换领的，可在线上或线下窗口办理，办理时限为60日。',
 '<h2>办理条件</h2><p>本市户籍居民身份证丢失、损坏、有效期满或登记项目变更需要换领的；非本市户籍居民在本市合法稳定就业、就学、居住的。</p><h2>申请材料</h2><table border="1" cellpadding="6" style="border-collapse:collapse;width:100%"><thead><tr style="background:#f0f5ff"><th>材料名称</th><th>必要性</th><th>说明</th></tr></thead><tbody><tr><td>居民户口簿</td><td>必需</td><td>原件</td></tr><tr><td>旧居民身份证</td><td>换领时必需</td><td>原件，丢失补领无需提供</td></tr><tr><td>居住证</td><td>非本市户籍必需</td><td>原件</td></tr><tr><td>照片回执</td><td>必需</td><td>通过指定照相馆拍摄获取</td></tr></tbody></table><h2>办理流程</h2><ol><li><strong>预约：</strong>通过"成都公安微户政"微信公众号预约</li><li><strong>申请：</strong>携带材料到户籍所在地派出所或办证中心办理</li><li><strong>缴费：</strong>缴纳工本费40元/证（丢失补领60元/证）</li><li><strong>领取：</strong>60日内到办理点领取或选择邮寄送达</li></ol><h2>办理时限</h2><p>法定时限：60日；承诺时限：30个工作日。</p><h2>收费标准</h2><ul><li>期满换领：20元/证</li><li>损坏换领：40元/证</li><li>丢失补领：40元/证</li></ul><h2>办理地点</h2><p>户籍所在地公安派出所或区公安办证中心。</p><p>咨询电话：028-86407777</p>',
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=id%20card%20office%20china%20police%20station%20professional&image_size=landscape_16_9',
 6, '办事指南', 3, '李强', 2, '锦江区公安分局', 1, '锦江区', '身份证,补换领,办事指南', '成都公安', 'published', 1, 1, 1, 1, 1, 95, 3582, '2026-06-12 09:00:00', '2026-06-11 16:00:00'),

(15, '食品经营许可证办理指南', NULL,
 '食品经营许可证适用于食品销售、餐饮服务、单位食堂等经营活动，办理时限为20个工作日。',
 '<h2>适用范围</h2><p>本市行政区域内从事食品销售、餐饮服务、单位食堂等食品经营活动，应当依法取得食品经营许可证。</p><h2>申请材料</h2><ol><li>食品经营许可证申请表</li><li>营业执照复印件</li><li>法定代表人（负责人）身份证明</li><li>经营场所平面图</li><li>食品安全管理制度</li><li>从业人员健康证明</li></ol><h2>办理流程</h2><ul><li>第一步：网上提交申请（四川政务服务网）</li><li>第二步：窗口受理审查材料</li><li>第三步：现场核查</li><li>第四步：审批发证</li></ul><img src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=food%20license%20office%20window%20china%20service&image_size=landscape_16_9" alt="办证大厅" style="max-width:100%;border-radius:8px"/><h2>办理时限</h2><p>法定时限：30日；承诺时限：20个工作日（含现场核查10日）。</p><h2>收费标准</h2><p>不收费。</p><h2>办理地点</h2><p>各区市场监督管理局政务服务窗口。</p>',
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=food%20business%20license%20office%20china%20service%20window&image_size=landscape_16_9',
 6, '办事指南', 9, '刘洋', 9, '青羊区市场监督管理局', 2, '青羊区', '食品经营许可,办事指南', '成都市市场监管局', 'published', 0, 0, 1, 1, 0, 75, 1925, '2026-06-18 10:00:00', '2026-06-17 17:00:00'),

(16, '成都市居住证办理指南', NULL,
 '在本市居住半年以上的非本市户籍人员，可申领居住证，办理时限为15个工作日。',
 '<h2>申领条件</h2><p>非本市户籍人员，在本市居住 <strong>满半年</strong> 以上，符合有合法稳定就业、合法稳定住所、连续就读条件之一的，可申领居住证。</p><h2>申请材料</h2><h3>1. 共同材料</h3><ul><li>居民身份证原件及复印件</li><li>近期免冠照片2张</li></ul><h3>2. 居住证明材料（任选其一）</h3><table border="1" cellpadding="6" style="border-collapse:collapse;width:100%"><thead><tr style="background:#f0f5ff"><th>情形</th><th>所需材料</th></tr></thead><tbody><tr><td>自有房屋</td><td>房屋产权证</td></tr><tr><td>租赁房屋</td><td>租赁合同+房东身份证明</td></tr><tr><td>单位宿舍</td><td>单位出具的住宿证明</td></tr><tr><td>学校宿舍</td><td>学校出具的住宿证明</td></tr></tbody></table><h2>办理流程</h2><ol><li>申报居住登记（居住满半年证明）</li><li>提交申领材料</li><li>派出所审核</li><li>制证发放</li></ol><h2>办理时限</h2><p>15个工作日。</p><h2>办理地点</h2><p>居住地派出所。</p>',
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=residence%20permit%20china%20police%20office%20professional&image_size=landscape_16_9',
 6, '办事指南', 3, '李强', 2, '锦江区公安分局', 1, '锦江区', '居住证,办事指南', '成都公安', 'published', 0, 1, 1, 1, 0, 80, 2786, '2026-06-08 14:00:00', '2026-06-07 17:00:00'),

-- ===== 招标采购 =====
(17, '成都市锦江区2026年道路改造工程招标公告', NULL,
 '锦江区2026年道路改造工程已批准建设，现进行公开招标，欢迎符合条件的单位参加投标。',
 '<h2>招标条件</h2><p>本招标项目锦江区2026年道路改造工程已由成都市锦江区发展和改革局批准建设，项目业主为锦江区住房和城乡建设局，资金来源为区级财政资金，出资比例100%。</p><h2>项目概况</h2><table border="1" cellpadding="6" style="border-collapse:collapse;width:100%"><thead><tr style="background:#fff3e0"><th>项目</th><th>内容</th></tr></thead><tbody><tr><td>项目名称</td><td>锦江区2026年道路改造工程</td></tr><tr><td>建设地点</td><td>锦江区辖区</td></tr><tr><td>建设规模</td><td>改造道路总长8.5公里</td></tr><tr><td>计划工期</td><td>180日历天</td></tr><tr><td>招标控制价</td><td>5280万元</td></tr><tr><td>资金来源</td><td>区级财政资金</td></tr></tbody></table><h2>投标人资格要求</h2><ol><li>具备市政公用工程施工总承包 <strong>一级及以上</strong> 资质</li><li>具有有效的安全生产许可证</li><li>项目经理具有 <strong>一级注册建造师</strong> 资格</li><li>近3年完成类似项目业绩不少于2个</li></ol><h2>投标文件递交</h2><p><strong>截止时间：</strong>2026年7月20日 09:30<br/><strong>递交地点：</strong>成都市公共资源交易中心</p><h2>联系方式</h2><p>招标人：锦江区住房和城乡建设局<br/>地址：锦江区督院街32号<br/>电话：028-86623456</p>',
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=road%20construction%20china%20engineering%20professional&image_size=landscape_16_9',
 7, '招标采购', 7, '赵明', 3, '锦江区住房和城乡建设局', 1, '锦江区', '招标,道路,工程', '锦江区住建局', 'published', 0, 0, 0, 1, 0, 60, 685, '2026-06-29 09:00:00', '2026-06-28 17:00:00'),

(18, '成都市政务服务大厅办公设备采购中标公告', NULL,
 '成都市政务服务大厅办公设备采购项目已完成招标，现将中标结果予以公告。',
 '<h2>项目基本信息</h2><table border="1" cellpadding="6" style="border-collapse:collapse;width:100%"><thead><tr style="background:#f0f5ff"><th>项目</th><th>内容</th></tr></thead><tbody><tr><td>项目名称</td><td>成都市政务服务大厅办公设备采购</td></tr><tr><td>项目编号</td><td>CDZFCG-2026-0625</td></tr><tr><td>采购方式</td><td>公开招标</td></tr><tr><td>采购预算</td><td>280万元</td></tr></tbody></table><h2>中标信息</h2><table border="1" cellpadding="6" style="border-collapse:collapse;width:100%"><thead><tr style="background:#fff3e0"><th>中标供应商</th><th>中标金额（万元）</th><th>地址</th></tr></thead><tbody><tr><td>四川永盛办公设备有限公司</td><td>265.8</td><td>成都市高新区天府大道中段</td></tr></tbody></table><h2>主要标的信息</h2><p>采购内容包括：办公电脑120台、打印机20台、复印机5台、投影设备10套、会议系统2套。</p><h2>公告期限</h2><p>自本公告发布之日起 <strong>7个工作日</strong>。</p><h2>联系方式</h2><p>采购人：成都市政务服务管理局<br/>联系人：王老师<br/>电话：028-86923456</p>',
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=office%20equipment%20computer%20procurement%20china&image_size=landscape_16_9',
 7, '招标采购', 2, 'admin', NULL, '成都市政务服务管理局', NULL, NULL, '采购,中标,办公设备', '成都市政务服务管理局', 'published', 0, 0, 0, 1, 0, 55, 432, '2026-06-27 16:00:00', '2026-06-27 14:00:00'),

-- ===== 人事信息 =====
(19, '成都市2026年公务员公开招考公告', NULL,
 '根据公务员法和公务员录用规定，成都市2026年度公务员公开招考工作即将开始，计划招考528名。',
 '<h2>招考计划</h2><p>2026年度成都市各级机关计划招考公务员 <strong>528名</strong>，其中市级机关 <strong>128名</strong>，区（市）县级机关 <strong>400名</strong>。</p><h2>报考条件</h2><ol><li>具有中华人民共和国国籍</li><li>年龄18周岁以上、35周岁以下（1990年1月1日至2008年1月1日期间出生）</li><li>拥护中华人民共和国宪法</li><li>具有良好的政治素质和道德品行</li><li>具有大学本科及以上文化程度</li><li>具有符合职位要求的工作能力</li></ol><h2>报名程序</h2><table border="1" cellpadding="6" style="border-collapse:collapse;width:100%"><thead><tr style="background:#f0f5ff"><th>环节</th><th>时间</th></tr></thead><tbody><tr><td>网上报名</td><td>2026年7月10日-7月16日</td></tr><tr><td>资格初审</td><td>2026年7月10日-7月17日</td></tr><tr><td>缴费确认</td><td>2026年7月10日-7月18日</td></tr><tr><td>准考证打印</td><td>2026年8月20日-8月23日</td></tr><tr><td>笔试</td><td>2026年8月24日</td></tr></tbody></table><h2>考试内容</h2><ul><li>笔试：行政职业能力测验、申论</li><li>面试：结构化面试</li></ul><blockquote><p>报名网址：四川人事考试网（www.scpta.com.cn）</p></blockquote><p>咨询电话：028-61885100</p>',
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=civil%20service%20exam%20china%20recruitment%20professional&image_size=landscape_16_9',
 8, '人事信息', 2, 'admin', NULL, '成都市委组织部', NULL, NULL, '公务员,招考,招聘', '成都市委组织部', 'published', 1, 1, 1, 1, 1, 90, 3265, '2026-07-01 08:00:00', '2026-06-30 18:00:00'),

(20, '关于锦江区部分科级领导职位公开选拔的公告', NULL,
 '为进一步拓宽选人用人渠道，锦江区决定面向全区公开选拔5名科级领导干部。',
 '<h2>选拔职位</h2><table border="1" cellpadding="6" style="border-collapse:collapse;width:100%"><thead><tr style="background:#fff3e0"><th>职位</th><th>人数</th><th>任职要求</th></tr></thead><tbody><tr><td>街道办副主任</td><td>2</td><td>40周岁以下，正科级3年以上</td></tr><tr><td>区住建局副局长</td><td>1</td><td>40周岁以下，建筑工程相关专业</td></tr><tr><td>区教育局副局长</td><td>1</td><td>40周岁以下，教育管理相关专业</td></tr><tr><td>区卫健局副局长</td><td>1</td><td>40周岁以下，医学相关专业</td></tr></tbody></table><h2>报名条件</h2><ol><li>政治素质好，遵纪守法</li><li>具有公务员身份或参照管理人员身份</li><li>现任正科级及以上职务</li><li>近3年年度考核均为称职及以上</li></ol><h2>报名时间</h2><p>2026年7月5日 — 2026年7月12日。</p><h2>选拔程序</h2><p>报名 → 资格审查 → 笔试 → 面试 → 组织考察 → 任前公示 → 任用</p>',
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=government%20office%20leadership%20selection%20china%20professional&image_size=landscape_16_9',
 8, '人事信息', 8, '孙伟', NULL, '锦江区委组织部', 1, '锦江区', '干部选拔,人事,公告', '锦江区委组织部', 'published', 0, 0, 0, 1, 0, 60, 658, '2026-06-30 15:00:00', '2026-06-30 10:00:00');

-- ============================================
-- 文章附件数据
-- ============================================
INSERT IGNORE INTO `cms_article_attachment` (`id`, `article_id`, `file_name`, `file_url`, `file_size`, `file_type`, `download_count`, `sort_order`) VALUES
(1, 1, '成都市政务服务条例实施细则（全文）.pdf', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=pdf%20document%20file%20icon%20red&image_size=square', 2568000, 'pdf', 156, 1),
(2, 2, '深化放管服改革任务清单.xlsx', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=excel%20spreadsheet%20file%20icon%20green&image_size=square', 524000, 'xlsx', 89, 1),
(3, 5, '2026年度城乡居民医保缴费指南.pdf', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=pdf%20document%20icon%20blue&image_size=square', 1856000, 'pdf', 432, 1),
(4, 10, '2026年上半年政务服务工作总结报告.doc', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=word%20document%20icon%20blue&image_size=square', 1024000, 'doc', 78, 1),
(5, 14, '居民身份证补换领申请表.pdf', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=form%20document%20pdf%20icon&image_size=square', 358000, 'pdf', 685, 1),
(6, 17, '道路改造工程招标文件.pdf', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=pdf%20file%20icon%20document&image_size=square', 5680000, 'pdf', 124, 1),
(7, 17, '工程量清单.xlsx', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=excel%20file%20icon%20spreadsheet&image_size=square', 1856000, 'xlsx', 98, 2),
(8, 19, '2026年公务员招考职位表.xlsx', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=excel%20spreadsheet%20file%20icon&image_size=square', 856000, 'xlsx', 1256, 1);

-- 重置自增ID
ALTER TABLE `cms_article` AUTO_INCREMENT = 21;
ALTER TABLE `cms_article_attachment` AUTO_INCREMENT = 9;
