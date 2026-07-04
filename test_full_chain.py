#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
全链路测试脚本
测试政务服务系统的完整流程
"""

import requests
import json
import time

BASE_URL = "http://localhost:28080/api"

def test_api(name, method, url, headers=None, data=None):
    """测试API并打印结果"""
    print(f"\n{'='*60}")
    print(f"测试: {name}")
    print(f"{'='*60}")
    try:
        if method == 'GET':
            response = requests.get(url, headers=headers)
        elif method == 'POST':
            response = requests.post(url, headers=headers, json=data)
        elif method == 'PUT':
            response = requests.put(url, headers=headers, json=data)
        
        print(f"状态码: {response.status_code}")
        if response.status_code == 200:
            result = response.json()
            print(f"响应: {json.dumps(result, ensure_ascii=False, indent=2)[:500]}...")
            return result
        else:
            print(f"错误: {response.text}")
            return None
    except Exception as e:
        print(f"异常: {e}")
        return None

def main():
    print("\n" + "="*60)
    print("政务服务系统全链路测试")
    print("="*60)
    
    # 0. 获取验证码
    captcha_result = test_api(
        "0. 获取验证码",
        "GET",
        f"{BASE_URL}/auth/captcha"
    )
    captcha_data = captcha_result.get('data', {})
    captcha_key = captcha_data.get('captchaKey', '')
    captcha_code = None
    
    # 从验证码图片URL解析验证码（hutool的ShearCaptcha是4位数字字母）
    # 测试环境：通过Redis直接获取验证码值
    try:
        import subprocess
        result = subprocess.run(
            ['docker', 'exec', 'gov-redis', 'redis-cli', '-a', 'redis123456', '--no-auth-warning', 
             'get', f'captcha:{captcha_key}'],
            capture_output=True, text=True, timeout=5
        )
        captcha_code = result.stdout.strip().strip('"')
        if not captcha_code:
            captcha_code = None
    except:
        captcha_code = None
    
    # fallback: 如果无法从Redis获取，跳过验证码测试
    if not captcha_code:
        print("\n⚠ 无法获取验证码，跳过测试（请确保Redis可访问）")
        return
    
    print(f"\n✓ 验证码: {captcha_code}")
    
    # 1. 登录获取token
    result = test_api(
        "1. 用户登录",
        "POST",
        f"{BASE_URL}/auth/login",
        data={"username": "cdjqsm1", "password": "123456", "captchaKey": captcha_key, "captcha": captcha_code}
    )
    if not result or result.get('code') != 200:
        print("\n❌ 登录失败，测试终止")
        return
    
    token = result['data']['accessToken']
    headers = {
        "Authorization": f"Bearer {token}",
        "Content-Type": "application/json"
    }
    print(f"\n✓ 登录成功，token: {token[:30]}...")
    
    # 2. 获取事项分类
    result = test_api(
        "2. 获取事项分类",
        "GET",
        f"{BASE_URL}/system/category/list",
        headers=headers
    )
    
    # 3. 获取事项列表
    result = test_api(
        "3. 获取事项列表",
        "GET",
        f"{BASE_URL}/service-item/list?page=1&pageSize=10",
        headers=headers
    )
    
    # 4. 获取事项详情
    if result and result.get('data', {}).get('records'):
        item_id = result['data']['records'][0]['id']
        test_api(
            f"4. 获取事项详情 (ID: {item_id})",
            "GET",
            f"{BASE_URL}/service-item/{item_id}",
            headers=headers
        )
    
    # 5. 获取区域列表
    test_api(
        "5. 获取区域列表",
        "GET",
        f"{BASE_URL}/system/district/list",
        headers=headers
    )
    
    # 6. 提交工单
    workorder_data = {
        "title": "全链路测试工单",
        "categoryId": 1,
        "categoryName": "城市管理",
        "content": "这是一个全链路测试工单",
        "contactName": "测试用户",
        "contactPhone": "13800138000",
        "districtId": 1,
        "districtName": "锦江区",
        "address": "锦江区测试地址",
        "urgency": "普通",
        "attachUrls": []
    }
    
    result = test_api(
        "6. 提交工单",
        "POST",
        f"{BASE_URL}/workorder/create",
        headers=headers,
        data=workorder_data
    )
    
    workorder_id = None
    if result and result.get('code') == 200:
        workorder_id = result['data']['id']
        print(f"\n✓ 工单提交成功，ID: {workorder_id}")
    
    # 7. 获取我的办件列表
    test_api(
        "7. 获取我的办件列表",
        "GET",
        f"{BASE_URL}/workorder/my-applications?page=1&size=10",
        headers=headers
    )
    
    # 8. 获取工单详情
    if workorder_id:
        test_api(
            f"8. 获取工单详情 (ID: {workorder_id})",
            "GET",
            f"{BASE_URL}/workorder/detail/{workorder_id}",
            headers=headers
        )
        
        # 9. 获取工单流程节点
        test_api(
            f"9. 获取工单流程节点 (ID: {workorder_id})",
            "GET",
            f"{BASE_URL}/workorder/{workorder_id}/steps",
            headers=headers
        )
    
    # 10. 获取我的证件
    test_api(
        "10. 获取我的证件",
        "GET",
        f"{BASE_URL}/certificate/my",
        headers=headers
    )
    
    # 11. 获取部门统计
    test_api(
        "11. 获取部门统计",
        "GET",
        f"{BASE_URL}/statistics/dept/summary?deptId=1",
        headers=headers
    )
    
    # 12. 获取区域统计
    test_api(
        "12. 获取区域统计",
        "GET",
        f"{BASE_URL}/statistics/district/summary?districtId=1",
        headers=headers
    )
    
    print("\n" + "="*60)
    print("全链路测试完成")
    print("="*60)

if __name__ == "__main__":
    main()
