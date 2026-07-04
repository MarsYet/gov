#!/bin/bash

# 数据库重置脚本
# 按顺序执行 db 目录下的 SQL 文件

# 数据库配置
DB_HOST="127.0.0.1"
DB_PORT="23306"
DB_NAME="chengdu_gov"
DB_USER="root"
DB_PASS="root123456"

# SQL 文件目录
SQL_DIR="$(dirname "$0")/backend/src/main/resources/db"

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo "=========================================="
echo "  成都市智慧政务系统 - 数据库重置脚本"
echo "=========================================="
echo ""

# 检查 MySQL 客户端是否可用 (优先使用 docker exec)
USE_DOCKER=false
if docker ps --format '{{.Names}}' | grep -q "^gov-mysql$"; then
    USE_DOCKER=true
    echo -e "${GREEN}检测到 MySQL Docker 容器，使用 docker exec 执行 SQL${NC}"
elif ! command -v mysql &> /dev/null; then
    echo -e "${RED}错误: 未找到 MySQL 客户端${NC}"
    echo "请确保已安装 MySQL 客户端工具或启动 Docker 容器"
    exit 1
fi

# 检查 SQL 目录是否存在
if [ ! -d "$SQL_DIR" ]; then
    echo -e "${RED}错误: SQL 目录不存在: $SQL_DIR${NC}"
    exit 1
fi

# 按顺序执行的 SQL 文件列表
SQL_FILES=(
    "init.sql"
    "testdata_01_user.sql"
    "testdata_02_workorder.sql"
    "testdata_03_workorder_log.sql"
    "testdata_04_notice.sql"
    "testdata_05_notification.sql"
    "testdata_06_login_log.sql"
    "testdata_07_operation_log.sql"
    "testdata_08_process_step.sql"
    "testdata_09_service_item.sql"
    "testdata_10_certificate.sql"
    "testdata_10_complaint.sql"
    "testdata_11_complaint_log.sql"
    "testdata_12_user_address.sql"
    "testdata_13_cms_article.sql"
    "testdata_14_user_favorite.sql"
    "testdata_15_statistics_enhance.sql"
)

# 执行 SQL 文件
for sql_file in "${SQL_FILES[@]}"; do
    file_path="$SQL_DIR/$sql_file"
    
    if [ ! -f "$file_path" ]; then
        echo -e "${YELLOW}警告: 文件不存在，跳过: $sql_file${NC}"
        continue
    fi
    
    echo -e "${GREEN}正在执行: $sql_file${NC}"
    
    # 执行 SQL 文件
    if [ "$USE_DOCKER" = true ]; then
        # 使用 docker exec 执行
        if docker exec -i gov-mysql mysql --default-character-set=utf8mb4 -u "$DB_USER" -p"$DB_PASS" "$DB_NAME" < "$file_path" 2>&1; then
            echo -e "${GREEN}✓ $sql_file 执行成功${NC}"
        else
            echo -e "${RED}✗ $sql_file 执行失败${NC}"
            exit 1
        fi
    else
        # 使用本地 mysql 客户端执行
        if mysql -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" -p"$DB_PASS" < "$file_path" 2>&1; then
            echo -e "${GREEN}✓ $sql_file 执行成功${NC}"
        else
            echo -e "${RED}✗ $sql_file 执行失败${NC}"
            exit 1
        fi
    fi
    
    echo ""
done

echo "=========================================="
echo -e "${GREEN}数据库重置完成！${NC}"
echo "=========================================="
