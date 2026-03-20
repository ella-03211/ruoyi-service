#!/bin/bash
echo "开始导入数据库，使用 utf8mb4 字符集..."
mysql -u root -p"${MYSQL_ROOT_PASSWORD}" --default-character-set=utf8mb4 "${MYSQL_DATABASE}" < /tmp/sql/01_ry.sql
mysql -u root -p"${MYSQL_ROOT_PASSWORD}" --default-character-set=utf8mb4 "${MYSQL_DATABASE}" < /tmp/sql/02_quartz.sql
echo "数据库导入完成"
