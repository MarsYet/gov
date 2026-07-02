#!/usr/bin/env python3
"""
政务系统全面测试脚本
测试所有页面（市民端 + 管理端）的数据渲染和功能
"""
from playwright.sync_api import sync_playwright
import time

BASE_URL = "http://localhost:28182"

def test_login(page, username, password, expected_role):
    """测试登录"""
    print(f"\n{'='*60}")
    print(f"测试登录: {username} ({expected_role})")
    print(f"{'='*60}")
    
    page.goto(f"{BASE_URL}/login")
    page.wait_for_load_state("networkidle")
    
    # 填写登录表单
    page.fill('input[placeholder="请输入账号"]', username)
    page.fill('input[placeholder="请输入密码"]', password)
    
    # 点击登录按钮
    page.click('button:has-text("登录")')
    page.wait_for_load_state("networkidle")
    time.sleep(1)
    
    # 检查是否登录成功
    page.wait_for_timeout(3000)
    current_url = page.url
    print(f"登录后 URL: {current_url}")

    # 检查页面内容判断是否登录成功（hash路由URL可能不变）
    page_content = page.content()
    login_success = any([
        "办事大厅" in page_content,
        "工作台" in page_content,
        "登录成功" in page_content,
        "/portal" in current_url,
        "/dashboard" in current_url,
        "#/portal" in current_url,
    ])

    if login_success:
        print(f"✓ {username} 登录成功")
        return True
    else:
        print(f"✗ {username} 登录失败")
        page.screenshot(path=f"/tmp/login_fail_{username}.png", full_page=True)
        return False

def test_citizen_portal(page):
    """测试市民门户页面"""
    print(f"\n{'='*60}")
    print("测试市民门户 - 主页")
    print(f"{'='*60}")
    
    page.goto(f"{BASE_URL}/portal")
    page.wait_for_load_state("networkidle")
    time.sleep(2)
    
    # 截图
    page.screenshot(path="/tmp/citizen_home.png", full_page=True)
    print("✓ 市民主页截图: /tmp/citizen_home.png")
    
    # 检查搜索框
    search_box = page.locator('input[placeholder*="搜索"]')
    if search_box.count() > 0:
        print("✓ 搜索框存在")
    else:
        print("✗ 搜索框不存在")
    
    # 检查分类标签
    tabs = page.locator('.el-tabs__item')
    tab_count = tabs.count()
    print(f"✓ 分类标签数量: {tab_count}")
    
    # 检查事项列表
    items = page.locator('.item-row')
    item_count = items.count()
    print(f"✓ 事项列表数量: {item_count}")
    
    # 检查右侧边栏
    stats = page.locator('.stat-item')
    stats_count = stats.count()
    print(f"✓ 办件统计项数量: {stats_count}")
    
    return item_count > 0

def test_service_item_detail(page):
    """测试事项详情页"""
    print(f"\n{'='*60}")
    print("测试事项详情页")
    print(f"{'='*60}")
    
    # 先获取一个事项ID
    page.goto(f"{BASE_URL}/portal")
    page.wait_for_load_state("networkidle")
    time.sleep(2)
    
    # 点击第一个事项
    first_item = page.locator('.item-row').first
    if first_item.count() > 0:
        first_item.click()
        page.wait_for_load_state("networkidle")
        time.sleep(2)
        
        # 截图
        page.screenshot(path="/tmp/item_detail.png", full_page=True)
        print("✓ 事项详情页截图: /tmp/item_detail.png")
        
        # 检查关键元素
        hero = page.locator('.detail-hero')
        if hero.count() > 0:
            print("✓ 顶部信息卡存在")
        
        materials = page.locator('.material-item')
        print(f"✓ 材料清单数量: {materials.count()}")
        
        flow_steps = page.locator('.flow-step')
        print(f"✓ 办理流程步骤数量: {flow_steps.count()}")
        
        return True
    else:
        print("✗ 未找到事项")
        return False

def test_workorder_create(page):
    """测试事项申请流程"""
    print(f"\n{'='*60}")
    print("测试事项申请流程")
    print(f"{'='*60}")
    
    # 从详情页进入申请
    page.goto(f"{BASE_URL}/portal")
    page.wait_for_load_state("networkidle")
    time.sleep(2)
    
    # 点击第一个事项的"立即申请"按钮
    apply_btn = page.locator('.item-row .el-button:has-text("立即申请")').first
    if apply_btn.count() > 0:
        apply_btn.click()
        page.wait_for_load_state("networkidle")
        time.sleep(2)
        
        # 截图
        page.screenshot(path="/tmp/workorder_create_step0.png", full_page=True)
        print("✓ 申请页步骤0截图: /tmp/workorder_create_step0.png")
        
        # 检查步骤条
        steps = page.locator('.el-step')
        print(f"✓ 步骤条数量: {steps.count()}")
        
        # 检查区域选择
        district_select = page.locator('.el-select').first
        if district_select.count() > 0:
            print("✓ 区域选择下拉框存在")
        
        return True
    else:
        print("✗ 未找到立即申请按钮")
        return False

def test_my_applications(page):
    """测试我的办件页面"""
    print(f"\n{'='*60}")
    print("测试我的办件页面")
    print(f"{'='*60}")

    # 通过导航栏点击"我的办件"
    my_apps_link = page.locator('text=我的办件').first
    if my_apps_link.count() > 0:
        my_apps_link.click()
        page.wait_for_load_state("networkidle")
        time.sleep(2)
    else:
        page.goto(f"{BASE_URL}/#/workorder/my-applications")
        page.wait_for_load_state("networkidle")
        time.sleep(2)

    # 截图
    page.screenshot(path="/tmp/my_applications.png", full_page=True)
    print("✓ 我的办件截图: /tmp/my_applications.png")
    print(f"  当前URL: {page.url}")

    # 检查页面标题
    page_title = page.locator('.page-title').first
    if page_title.count() > 0:
        title_text = page_title.text_content()
        print(f"  页面标题: {title_text}")

    # 检查表格
    table = page.locator('.el-table')
    if table.count() > 0:
        rows = page.locator('.el-table__row')
        print(f"✓ 办件列表行数: {rows.count()}")
        return True
    else:
        print("✗ 表格不存在")
        # 检查是否有错误信息
        err = page.locator('text=无权限, text=错误, text=失败').first
        if err.count() > 0:
            print(f"  错误信息: {err.text_content()}")
        return False

def test_admin_dashboard(page):
    """测试管理端工作台"""
    print(f"\n{'='*60}")
    print("测试管理端工作台")
    print(f"{'='*60}")
    
    page.goto(f"{BASE_URL}/dashboard")
    page.wait_for_load_state("networkidle")
    time.sleep(2)
    
    # 截图
    page.screenshot(path="/tmp/admin_dashboard.png", full_page=True)
    print("✓ 管理端工作台截图: /tmp/admin_dashboard.png")
    
    # 检查统计卡片
    stat_cards = page.locator('.stat-card, .el-card')
    print(f"✓ 统计卡片数量: {stat_cards.count()}")
    
    return True

def test_admin_workorder_list(page):
    """测试管理端办件列表"""
    print(f"\n{'='*60}")
    print("测试管理端办件列表")
    print(f"{'='*60}")
    
    page.goto(f"{BASE_URL}/workorder/list")
    page.wait_for_load_state("networkidle")
    time.sleep(2)
    
    # 截图
    page.screenshot(path="/tmp/admin_workorder_list.png", full_page=True)
    print("✓ 办件列表截图: /tmp/admin_workorder_list.png")
    
    # 检查表格
    table = page.locator('.el-table')
    if table.count() > 0:
        rows = page.locator('.el-table__row')
        print(f"✓ 办件列表行数: {rows.count()}")
        return True
    else:
        print("✗ 表格不存在")
        return False

def test_admin_system_pages(page):
    """测试管理端系统管理页面"""
    print(f"\n{'='*60}")
    print("测试管理端系统管理页面")
    print(f"{'='*60}")
    
    pages = [
        ("/dept/list", "部门管理"),
        ("/district/list", "区管理"),
        ("/user/list", "人员管理"),
        ("/notice/list", "公告管理"),
    ]
    
    for path, name in pages:
        print(f"\n  导航到: {path} ({name})")
        page.goto(f"{BASE_URL}/#/{path.lstrip('/')}")
        page.wait_for_load_state("networkidle")
        time.sleep(2)
        
        # 检查当前 URL
        current_url = page.url
        print(f"  当前 URL: {current_url}")
        
        # 检查页面标题
        page_title = page.locator('.crumb-current').first
        if page_title.count() > 0:
            title_text = page_title.text_content()
            print(f"  页面标题: {title_text}")
        
        # 截图
        safe_name = name.replace("/", "_")
        page.screenshot(path=f"/tmp/admin_{safe_name}.png", full_page=True)
        print(f"✓ {name}截图: /tmp/admin_{safe_name}.png")
    
    return True

def main():
    print("="*60)
    print("政务系统全面测试")
    print("="*60)
    
    with sync_playwright() as p:
        browser = p.chromium.launch(headless=True)
        
        # 测试市民端
        print("\n" + "="*60)
        print("开始测试市民端")
        print("="*60)
        
        context = browser.new_context(viewport={"width": 1920, "height": 1080})
        page = context.new_page()
        
        # 登录市民账号
        if test_login(page, "cdjqsm1", "123456", "市民"):
            test_citizen_portal(page)
            test_service_item_detail(page)
            test_workorder_create(page)
            test_my_applications(page)
        
        context.close()
        
        # 测试管理端
        print("\n" + "="*60)
        print("开始测试管理端")
        print("="*60)
        
        context = browser.new_context(viewport={"width": 1920, "height": 1080})
        page = context.new_page()
        
        # 登录管理员账号
        if test_login(page, "admin", "123456", "超级管理员"):
            test_admin_dashboard(page)
            test_admin_workorder_list(page)
            test_admin_system_pages(page)
        
        context.close()
        browser.close()
        
        print("\n" + "="*60)
        print("测试完成！")
        print("="*60)
        print("\n截图文件位置:")
        print("- /tmp/citizen_home.png - 市民主页")
        print("- /tmp/item_detail.png - 事项详情页")
        print("- /tmp/workorder_create_step0.png - 申请页")
        print("- /tmp/my_applications.png - 我的办件")
        print("- /tmp/admin_dashboard.png - 管理端工作台")
        print("- /tmp/admin_workorder_list.png - 办件列表")
        print("- /tmp/admin_*.png - 系统管理页面")

if __name__ == "__main__":
    main()
