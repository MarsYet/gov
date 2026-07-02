package com.gov.chengdu.config;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gov.chengdu.common.enums.RoleCode;
import com.gov.chengdu.entity.*;
import com.gov.chengdu.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final PasswordEncoder passwordEncoder;
    private final SysUserMapper userMapper;
    private final SysDeptMapper deptMapper;
    private final SysDistrictMapper districtMapper;
    private final BizWorkorderMapper workorderMapper;
    private final BizWorkorderLogMapper workorderLogMapper;
    private final SysNoticeMapper noticeMapper;
    private final SysCategoryMapper categoryMapper;

    private static final String[][] DEPT_CONFIG = {
        {"城市管理和综合执法局", "city_management"},
        {"公安分局", "public_security"},
        {"市场监督管理局", "market_supervision"},
        {"人力资源和社会保障局", "human_resources"},
        {"医疗保障局", "medical_security"},
        {"教育局", "education"},
        {"住房和城乡建设局", "housing_construction"},
        {"交通运输局", "transport"}
    };

    private static final String[] SURNAMES = {"张","李","王","刘","陈","杨","赵","黄","周","吴","徐","孙","马","胡","朱","郭","何","林","罗","高",
            "郑","梁","谢","宋","唐","许","韩","冯","邓","曹","彭","曾","萧","田","董","潘","袁","蔡","蒋","余","于","杜","叶","程","苏","魏","吕","丁","任","沈"};
    private static final String[] MALE_NAMES = {"伟","强","磊","军","勇","杰","涛","明","超","华","鹏","飞","刚","平","辉","毅","俊","峰","洋","斌",
            "建国","建华","志明","文博","景辉","泽宇","鸿飞","志远","浩宇","浩然","博文","承恩","子涵","宇轩"};
    private static final String[] FEMALE_NAMES = {"芳","敏","静","丽","婷","雪","琳","玲","云","倩","秀兰","秀英","桂英","秀珍","玉兰","丽华",
            "慧敏","晓红","文娟","雪梅","雨桐","思雨","欣怡","紫萱","诗涵","梦洁","若兰","惜文","语嫣","子萱"};
    private static final String[] DEPT_POSITIONS = {"科员","副主任科员","主任科员","一级科员","二级科员","四级主任科员"};
    private static final String[] CITIZEN_PREFIXES = {"cdjq","cdqy","cdjn","cdwh","cdch","cdsl"};

    private static final String[] WORKORDER_TITLES_POOL = {
        "投诉小区垃圾无人清理，影响居民生活", "建议修复破损路面，存在安全隐患",
        "反映夜间施工噪音扰民问题", "举报占道经营影响交通秩序", "反映食品安全问题",
        "投诉商品质量问题要求退货", "咨询社保缴纳政策", "反映学区划分不合理",
        "投诉小区物业不作为", "反映公交线路设置不合理", "举报治安隐患",
        "建议增设交通信号灯", "反映下水道堵塞污水横流", "投诉商场违规售卖",
        "咨询医保报销流程", "反映学校周边交通拥堵", "投诉房屋质量问题",
        "建议完善无障碍设施", "反映路边烧烤摊油烟扰民", "举报非法营运车辆",
        "投诉拖欠工资问题", "反映公园设施损坏", "建议增加社区健身器材",
        "投诉供水管道老化", "举报非法加建违章建筑", "咨询低保申请条件"
    };

    @Override
    public void run(String... args) {
        Long userCount = userMapper.selectCount(null);
        if (userCount != null && userCount > 100) {
            log.info("数据已初始化，跳过...");
            return;
        }
        log.info("========== 开始初始化系统数据 ==========");

        try {
            // 1. 初始化部门（如果没有则从SQL已创建）
            List<SysDistrict> districts = districtMapper.selectList(null);
            if (districts.isEmpty()) {
                log.warn("区数据为空，请确保init.sql已执行");
                return;
            }
            ensureDepts(districts);

            // 2. 初始化账号
            initAccounts(districts);

            // 3. 初始化历史工单
            initHistoricalWorkorders();

            // 4. 初始化公告
            initNotices();

            log.info("========== 系统数据初始化完成，共生成{}个账号 ==========", userMapper.selectCount(null));
        } catch (Exception e) {
            log.error("数据初始化失败", e);
        }
    }

    private void ensureDepts(List<SysDistrict> districts) {
        Long deptCount = deptMapper.selectCount(null);
        if (deptCount >= districts.size() * DEPT_CONFIG.length) return;

        for (SysDistrict district : districts) {
            for (int i = 0; i < DEPT_CONFIG.length; i++) {
                String deptName = district.getDistrictName() + DEPT_CONFIG[i][0];
                SysDept exist = deptMapper.selectOne(new LambdaQueryWrapper<SysDept>()
                        .eq(SysDept::getDistrictId, district.getId())
                        .eq(SysDept::getDeptType, DEPT_CONFIG[i][1]));
                if (exist == null) {
                    SysDept dept = new SysDept();
                    dept.setDeptName(deptName);
                    dept.setDeptCode(district.getDistrictCode() + "_" + DEPT_CONFIG[i][1]);
                    dept.setDistrictId(district.getId());
                    dept.setDistrictName(district.getDistrictName());
                    dept.setDeptType(DEPT_CONFIG[i][0]);
                    dept.setSortOrder(i + 1);
                    dept.setStatus(1);
                    deptMapper.insert(dept);
                }
            }
        }
        log.info("部门数据已确保: {} 条", deptMapper.selectCount(null));
    }

    private void initAccounts(List<SysDistrict> districts) {
        List<SysUser> users = new ArrayList<>();
        String defaultPwd = passwordEncoder.encode("123456");

        // 超级管理员
        SysUser superAdmin = new SysUser();
        superAdmin.setUsername("admin");
        superAdmin.setPassword(defaultPwd);
        superAdmin.setRealName("系统管理员");
        superAdmin.setGender("男");
        superAdmin.setPhone("13800000000");
        superAdmin.setEmail("admin@chengdu.gov.cn");
        superAdmin.setWorkNo("CD000001");
        superAdmin.setPosition("系统超级管理员");
        superAdmin.setRoleCode(RoleCode.SUPER_ADMIN.getCode());
        superAdmin.setStatus(1);
        users.add(superAdmin);

        // 2名市级管理员
        String[][] cityAdmins = {{"陈国强", "男", "13800000001"}, {"林晓燕", "女", "13800000002"}};
        for (int i = 0; i < cityAdmins.length; i++) {
            SysUser admin = new SysUser();
            admin.setUsername("cityadmin" + (i + 1));
            admin.setPassword(defaultPwd);
            admin.setRealName(cityAdmins[i][0]);
            admin.setGender(cityAdmins[i][1]);
            admin.setPhone(cityAdmins[i][2]);
            admin.setEmail("cityadmin" + (i + 1) + "@chengdu.gov.cn");
            admin.setWorkNo("CD00000" + (i + 2));
            admin.setPosition("市级管理员");
            admin.setRoleCode(RoleCode.CITY_ADMIN.getCode());
            admin.setDistrictName("成都市");
            admin.setStatus(1);
            users.add(admin);
        }

        // 各区管理员
        String[][] districtAdminNames = {{"赵志宏","男"},{"钱丽华","女"},{"孙建国","男"},{"周秀英","女"},{"吴国栋","男"},{"郑慧敏","女"}};
        for (int i = 0; i < districts.size(); i++) {
            SysDistrict d = districts.get(i);
            SysUser admin = new SysUser();
            admin.setUsername("da" + d.getDistrictCode());
            admin.setPassword(defaultPwd);
            admin.setRealName(districtAdminNames[i][0]);
            admin.setGender(districtAdminNames[i][1]);
            admin.setPhone("139" + String.format("%08d", 10000000 + i));
            admin.setEmail("da" + d.getDistrictCode() + "@chengdu.gov.cn");
            admin.setWorkNo("CD10000" + (i + 1));
            admin.setPosition(d.getDistrictName() + "区管理员");
            admin.setRoleCode(RoleCode.DISTRICT_ADMIN.getCode());
            admin.setDistrictId(d.getId());
            admin.setDistrictName(d.getDistrictName());
            admin.setStatus(1);
            users.add(admin);
        }

        // 各部门管理员 + 工作人员
        Random rnd = new Random();
        for (SysDistrict district : districts) {
            List<SysDept> depts = deptMapper.selectList(
                    new LambdaQueryWrapper<SysDept>().eq(SysDept::getDistrictId, district.getId()));
            for (SysDept dept : depts) {
                // 部门管理员
                String adminName = SURNAMES[rnd.nextInt(SURNAMES.length)] +
                        (rnd.nextBoolean() ? MALE_NAMES[rnd.nextInt(MALE_NAMES.length)] : FEMALE_NAMES[rnd.nextInt(FEMALE_NAMES.length)]);
                String adminGender = rnd.nextBoolean() ? "男" : "女";
                SysUser deptAdmin = new SysUser();
                deptAdmin.setUsername("dm" + dept.getDeptCode().toLowerCase());
                deptAdmin.setPassword(defaultPwd);
                deptAdmin.setRealName(adminName);
                deptAdmin.setGender(adminGender);
                deptAdmin.setPhone("158" + String.format("%08d", rnd.nextInt(100000000)));
                deptAdmin.setEmail("dm" + dept.getDeptCode().toLowerCase() + "@chengdu.gov.cn");
                deptAdmin.setWorkNo("CD2" + String.format("%05d", rnd.nextInt(100000)));
                deptAdmin.setPosition(dept.getDeptName() + "管理员");
                deptAdmin.setRoleCode(RoleCode.DEPT_ADMIN.getCode());
                deptAdmin.setDistrictId(district.getId());
                deptAdmin.setDistrictName(district.getDistrictName());
                deptAdmin.setDeptId(dept.getId());
                deptAdmin.setDeptName(dept.getDeptName());
                deptAdmin.setStatus(1);
                users.add(deptAdmin);

                // 4-6名工作人员
                int staffCount = 4 + rnd.nextInt(3);
                for (int j = 0; j < staffCount; j++) {
                    String staffName = SURNAMES[rnd.nextInt(SURNAMES.length)] +
                            (rnd.nextBoolean() ? MALE_NAMES[rnd.nextInt(MALE_NAMES.length)] : FEMALE_NAMES[rnd.nextInt(FEMALE_NAMES.length)]);
                    String staffGender = rnd.nextBoolean() ? "男" : "女";
                    SysUser staff = new SysUser();
                    staff.setUsername("st" + dept.getDeptCode().toLowerCase() + (j + 1));
                    staff.setPassword(defaultPwd);
                    staff.setRealName(staffName);
                    staff.setGender(staffGender);
                    staff.setPhone("181" + String.format("%08d", rnd.nextInt(100000000)));
                    staff.setEmail("st" + dept.getDeptCode().toLowerCase() + (j + 1) + "@chengdu.gov.cn");
                    staff.setWorkNo("CD3" + String.format("%05d", rnd.nextInt(100000)));
                    staff.setPosition(DEPT_POSITIONS[rnd.nextInt(DEPT_POSITIONS.length)]);
                    staff.setRoleCode(RoleCode.STAFF.getCode());
                    staff.setDistrictId(district.getId());
                    staff.setDistrictName(district.getDistrictName());
                    staff.setDeptId(dept.getId());
                    staff.setDeptName(dept.getDeptName());
                    staff.setStatus(1);
                    users.add(staff);
                }
            }
        }

        // 固定测试市民账号（确保登录页提示的账号始终存在，幂等：已存在则跳过）
        String[][] fixedCitizens = {{"cdjqsm1", "张伟民", "男", "13500000001"}, {"cdqysm1", "李芳华", "女", "13500000002"}};
        for (String[] fc : fixedCitizens) {
            Long exists = userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, fc[0]));
            if (exists != null && exists > 0) continue;
            SysUser citizen = new SysUser();
            citizen.setUsername(fc[0]);
            citizen.setPassword(defaultPwd);
            citizen.setRealName(fc[1]);
            citizen.setGender(fc[2]);
            citizen.setPhone(fc[3]);
            citizen.setEmail(fc[0] + "@qq.com");
            citizen.setRoleCode(RoleCode.CITIZEN.getCode());
            citizen.setStatus(1);
            users.add(citizen);
        }

        // 约60名市民账号
        for (int i = 0; i < 60; i++) {
            String citizenName = SURNAMES[rnd.nextInt(SURNAMES.length)] +
                    (rnd.nextBoolean() ? MALE_NAMES[rnd.nextInt(MALE_NAMES.length)] : FEMALE_NAMES[rnd.nextInt(FEMALE_NAMES.length)]);
            String citizenPrefix = CITIZEN_PREFIXES[rnd.nextInt(CITIZEN_PREFIXES.length)];
            SysUser citizen = new SysUser();
            citizen.setUsername(citizenPrefix + "sm" + (i + 1));
            citizen.setPassword(defaultPwd);
            citizen.setRealName(citizenName);
            citizen.setGender(rnd.nextBoolean() ? "男" : "女");
            citizen.setPhone("135" + String.format("%08d", rnd.nextInt(100000000)));
            citizen.setEmail(citizenPrefix + "sm" + (i + 1) + "@qq.com");
            citizen.setRoleCode(RoleCode.CITIZEN.getCode());
            citizen.setStatus(1);
            users.add(citizen);
        }

        for (SysUser user : users) {
            try {
                userMapper.insert(user);
            } catch (Exception e) {
                log.warn("插入用户失败: {} - {}", user.getUsername(), e.getMessage());
            }
        }
        log.info("账号初始化完成: {} 条", userMapper.selectCount(null));
    }

    private void initHistoricalWorkorders() {
        if (workorderMapper.selectCount(null) >= 20) return;

        List<SysUser> citizens = userMapper.selectList(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getRoleCode, "citizen"));
        List<SysDept> depts = deptMapper.selectList(null);
        List<SysCategory> categories = categoryMapper.selectList(null);
        Random rnd = new Random();

        if (citizens.isEmpty() || depts.isEmpty() || categories.isEmpty()) {
            log.warn("基础数据不足，跳过工单初始化");
            return;
        }

        for (int i = 0; i < 30; i++) {
            SysUser citizen = citizens.get(rnd.nextInt(citizens.size()));
            SysCategory category = categories.get(rnd.nextInt(categories.size()));
            // 找对应该分类的部门
            List<SysDept> targetDepts = depts.stream()
                    .filter(d -> d.getDeptType().equals(category.getTargetDept()))
                    .toList();
            if (targetDepts.isEmpty()) {
                targetDepts = depts.stream()
                        .filter(d -> d.getDeptType().contains(category.getCategoryName()) || true)
                        .toList();
            }
            SysDept targetDept = targetDepts.get(rnd.nextInt(targetDepts.size()));

            BizWorkorder order = new BizWorkorder();
            order.setOrderNo("CD" + DateUtil.format(LocalDateTime.now().minusDays(rnd.nextInt(60) + 1), "yyyyMMddHHmmss") +
                    String.format("%04d", i + 1000));
            order.setTitle(WORKORDER_TITLES_POOL[rnd.nextInt(WORKORDER_TITLES_POOL.length)]);
            order.setCategoryId(category.getId());
            order.setCategoryName(category.getCategoryName());
            order.setContent("这是关于" + order.getTitle() + "的详细情况描述。市民反映该问题已持续一段时间，希望能尽快解决。");
            order.setSubmitterId(citizen.getId());
            order.setSubmitterName(citizen.getRealName());
            order.setContactName(citizen.getRealName());
            order.setContactPhone(citizen.getPhone());
            order.setDistrictId(targetDept.getDistrictId());
            order.setDistrictName(targetDept.getDistrictName());
            order.setAddress(targetDept.getDistrictName() + "某街道某小区");
            order.setUrgency(rnd.nextBoolean() ? "普通" : (rnd.nextBoolean() ? "紧急" : "特急"));
            order.setDeptId(targetDept.getId());
            order.setDeptName(targetDept.getDeptName());

            // 找到该部门的工作人员
            List<SysUser> staffs = userMapper.selectList(
                    new LambdaQueryWrapper<SysUser>().eq(SysUser::getDeptId, targetDept.getId())
                            .eq(SysUser::getRoleCode, "staff").eq(SysUser::getStatus, 1));
            if (!staffs.isEmpty()) {
                SysUser staff = staffs.get(rnd.nextInt(staffs.size()));
                order.setAssigneeId(staff.getId());
                order.setAssigneeName(staff.getRealName());
                order.setStatus("已完成");
                order.setResult("已对该问题进行核实和处理，相关情况已整改到位。感谢市民的监督与反馈。");
                order.setRating(3 + rnd.nextInt(3));
                order.setRatingComment(rnd.nextBoolean() ? "处理及时，满意" : "基本满意，希望加强监管");
                order.setRatingTime(LocalDateTime.now().minusDays(rnd.nextInt(10)));
                order.setCompleteTime(LocalDateTime.now().minusDays(rnd.nextInt(20) + 5));
                order.setDeadline(LocalDateTime.now().minusDays(rnd.nextInt(10)));
            } else {
                order.setStatus("待分配");
            }
            order.setCreateTime(LocalDateTime.now().minusDays(rnd.nextInt(60) + 5));
            workorderMapper.insert(order);

            // 办理记录
            BizWorkorderLog log1 = new BizWorkorderLog();
            log1.setOrderId(order.getId());
            log1.setOrderNo(order.getOrderNo());
            log1.setAction("submit");
            log1.setActionDesc("市民提交工单");
            log1.setContent(order.getContent());
            log1.setOperatorId(citizen.getId());
            log1.setOperatorName(citizen.getRealName());
            log1.setOperatorRole("citizen");
            log1.setToStatus("待分配");
            log1.setCreateTime(order.getCreateTime());
            workorderLogMapper.insert(log1);

            if (order.getAssigneeId() != null) {
                BizWorkorderLog log2 = new BizWorkorderLog();
                log2.setOrderId(order.getId());
                log2.setOrderNo(order.getOrderNo());
                log2.setAction("assign");
                log2.setActionDesc("部门管理员分配工单");
                log2.setContent("分配给" + order.getAssigneeName() + "办理");
                log2.setOperatorName("部门管理员");
                log2.setOperatorRole("dept_admin");
                log2.setToStatus("处理中");
                log2.setCreateTime(order.getCreateTime().plusHours(2));
                workorderLogMapper.insert(log2);

                BizWorkorderLog log3 = new BizWorkorderLog();
                log3.setOrderId(order.getId());
                log3.setOrderNo(order.getOrderNo());
                log3.setAction("complete");
                log3.setActionDesc("办结工单");
                log3.setContent(order.getResult());
                log3.setOperatorId(order.getAssigneeId());
                log3.setOperatorName(order.getAssigneeName());
                log3.setOperatorRole("staff");
                log3.setToStatus("待反馈");
                log3.setCreateTime(order.getCompleteTime());
                workorderLogMapper.insert(log3);

                if (order.getRating() != null) {
                    BizWorkorderLog log4 = new BizWorkorderLog();
                    log4.setOrderId(order.getId());
                    log4.setOrderNo(order.getOrderNo());
                    log4.setAction("rate");
                    log4.setActionDesc("市民评价");
                    log4.setContent("评分：" + order.getRating() + "星，" + order.getRatingComment());
                    log4.setOperatorId(citizen.getId());
                    log4.setOperatorName(citizen.getRealName());
                    log4.setOperatorRole("citizen");
                    log4.setToStatus("已完成");
                    log4.setCreateTime(order.getRatingTime());
                    workorderLogMapper.insert(log4);
                }
            }
        }
        log.info("历史工单初始化完成: {} 条", workorderMapper.selectCount(null));
    }

    private void initNotices() {
        if (noticeMapper.selectCount(null) >= 3) return;

        String[][] notices = {
            {"关于加强夏季城市管理工作的通知", "通知", "为做好夏季城市管理工作，各相关部门要加强对环境卫生、占道经营、食品安全等方面的监督和整治力度，确保市民生活秩序良好。"},
            {"关于开展政务服务满意度调查的公告", "公告", "为进一步提升政务服务质量，现面向全体市民开展满意度调查，欢迎广大市民积极参与，提出宝贵意见。"},
            {"关于优化工单办理流程的提醒", "提醒", "各部门请注意，工单办理时限为7个工作日，请各位工作人员及时查看和处理待办工单，避免超期。"},
            {"关于系统升级维护的通知", "通知", "系统计划于本周六凌晨2:00-5:00进行升级维护，届时系统将暂停服务，请各部门提前做好工作安排。"},
            {"2024年第三季度优秀办理人员表彰通报", "公告", "经综合评定，以下同志在第三季度工单办理工作中表现突出，特此通报表扬。"}
        };

        for (String[] n : notices) {
            SysNotice notice = new SysNotice();
            notice.setTitle(n[0]);
            notice.setContent(n[2]);
            notice.setNoticeType(n[1]);
            notice.setPublisherId(1L);
            notice.setPublisherName("系统管理员");
            notice.setTargetRole("ALL");
            notice.setStatus(1);
            notice.setCreateTime(LocalDateTime.now().minusDays(new Random().nextInt(30)));
            noticeMapper.insert(notice);
        }
        log.info("公告初始化完成: {} 条", noticeMapper.selectCount(null));
    }
}
