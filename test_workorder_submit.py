#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
工单提交测试脚本
测试完整的工单提交流程
"""

import requests
import json
import time

# 配置
BASE_URL = "http://localhost:28080/api"
LOGIN_URL = f"{BASE_URL}/auth/login"

# 测试账号（市民账号）
TEST_USER = {
    "username": "cdjqsm1",
    "password": "123456"
}

def login():
    """登录获取token"""
    print("正在登录...")
    response = requests.post(LOGIN_URL, json=TEST_USER)
    if response.status_code == 200:
        data = response.json()
        if data.get('code') == 200:
            token = data['data']['accessToken']  # 修改为 accessToken
            print(f"✓ 登录成功，token: {token[:20]}...")
            return token
        else:
            print(f"✗ 登录失败: {data.get('msg')}")
            return None
    else:
        print(f"✗ 登录请求失败: {response.status_code}")
        return None

def create_workorder(token):
    """创建工单"""
    print("\n正在创建工单...")
    
    headers = {
        "Authorization": f"Bearer {token}",
        "Content-Type": "application/json"
    }
    
    # 工单数据（包含所有必填字段）
    workorder_data = {
        "title": "测试工单 - 身份证办理",
        "categoryId": 1,  # 假设分类ID为1
        "categoryName": "户籍办理",
        "content": "这是一个测试工单，用于验证工单提交流程是否正常工作。",
        "contactName": "张三",
        "contactPhone": "13800138000",
        "districtId": 1,  # 假设区域ID为1
        "districtName": "锦江区",
        "address": "锦江区春熙路100号",
        "urgency": "普通",
        "isAnonymous": 0,
        "attachUrls": []
    }
    
    print(f"工单数据: {json.dumps(workorder_data, ensure_ascii=False, indent=2)}")
    
    response = requests.post(
        f"{BASE_URL}/workorder/create",
        headers=headers,
        json=workorder_data
    )
    
    print(f"\n响应状态码: {response.status_code}")
    print(f"响应内容: {response.text}")
    
    if response.status_code == 200:
        data = response.json()
        if data.get('code') == 200:
            workorder = data['data']
            print(f"\n✓ 工单创建成功！")
            print(f"  工单ID: {workorder.get('id')}")
            print(f"  工单编号: {workorder.get('orderNo')}")
            print(f"  状态: {workorder.get('status')}")
            return workorder
        else:
            print(f"\n✗ 工单创建失败: {data.get('msg')}")
            return None
    else:
        print(f"\n✗ 工单创建请求失败: {response.status_code}")
        return None

def get_workorder_detail(token, workorder_id):
    """获取工单详情"""
    print(f"\n正在获取工单详情 (ID: {workorder_id})...")
    
    headers = {
        "Authorization": f"Bearer {token}"
    }
    
    response = requests.get(
        f"{BASE_URL}/workorder/detail/{workorder_id}",
        headers=headers
    )
    
    if response.status_code == 200:
        data = response.json()
        if data.get('code') == 200:
            workorder = data['data']
            print(f"\n✓ 工单详情获取成功！")
            print(f"  工单编号: {workorder.get('orderNo')}")
            print(f"  标题: {workorder.get('title')}")
            print(f"  状态: {workorder.get('status')}")
            print(f"  提交人: {workorder.get('submitterName')}")
            print(f"  联系电话: {workorder.get('contactPhone')}")
            print(f"  区域: {workorder.get('districtName')}")
            print(f"  地址: {workorder.get('address')}")
            print(f"  部门: {workorder.get('deptName')}")
            print(f"  创建时间: {workorder.get('createTime')}")
            return workorder
        else:
            print(f"\n✗ 工单详情获取失败: {data.get('msg')}")
            return None
    else:
        print(f"\n✗ 工单详情请求失败: {response.status_code}")
        return None

def main():
    """主函数"""
    print("=" * 60)
    print("工单提交测试")
    print("=" * 60)
    
    # 1. 登录
    token = login()
    if not token:
        print("\n测试失败：无法登录")
        return
    
    # 2. 创建工单
    workorder = create_workorder(token)
    if not workorder:
        print("\n测试失败：工单创建失败")
        return
    
    # 3. 获取工单详情
    workorder_id = workorder.get('id')
    if workorder_id:
        get_workorder_detail(token, workorder_id)
    
    print("\n" + "=" * 60)
    print("测试完成！")
    print("=" * 60)

if __name__ == "__main__":
    main()
