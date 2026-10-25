#!/usr/bin/env bash
# H2 → MySQL 导出（可选顺带导入 MySQL）。不依赖 backend 模块，只用 H2 自带驱动。
#   tools/h2-mysql/sync.sh                          # 读 backend/data/resume.mv.db
#   tools/h2-mysql/sync.sh <h2文件> <输出sql>
#   MYSQL_HOST=... MYSQL_DATABASE=... ./sync.sh     # 导出生成后再导入该库
# 密码走 MYSQL_PWD 环境变量，不出现在命令行与进程列表里。
set -euo pipefail
cd "$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"

DB=${1:-backend/data/resume.mv.db}
OUT=${2:-tools/h2-mysql/out/$(date +%Y%m%d-%H%M)-mysql.sql}
[[ -f $DB ]] || { echo "找不到 H2 文件: $DB"; exit 1; }

# 驱动版本要跟写这份库的应用一致，优先从 fat jar 里取，取不到再用本地仓库
CACHE=${TMPDIR:-/tmp}/h2-mysql-driver
if [[ -z ${H2JAR:-} ]]; then
  LIB=$(unzip -l resume-backend.jar 2>/dev/null | grep -o 'BOOT-INF/lib/h2-[0-9.]*\.jar' | head -1 || true)
  if [[ -n $LIB ]]; then
    mkdir -p "$CACHE"
    [[ -f $CACHE/$(basename "$LIB") ]] || unzip -jo resume-backend.jar "$LIB" -d "$CACHE" >/dev/null
    H2JAR="$CACHE/$(basename "$LIB")"
  else
    H2JAR=$(ls -1 "$HOME"/.m2/repository/com/h2database/h2/*/h2-*.jar 2>/dev/null | tail -1)
  fi
fi
[[ -f $H2JAR ]] || { echo "找不到 H2 驱动，设 H2JAR=<h2-x.y.z.jar> 再试"; exit 1; }

mkdir -p "$(dirname "$OUT")"
java -cp "$H2JAR" tools/h2-mysql/H2ToMysql.java --db "$DB" --out "$OUT"

if [[ -n ${MYSQL_HOST:-} && -n ${MYSQL_DATABASE:-} ]]; then
  mysql --host="$MYSQL_HOST" --port="${MYSQL_PORT:-3306}" --user="${MYSQL_USER:-root}" \
    --default-character-set=utf8mb4 "$MYSQL_DATABASE" < "$OUT"
  echo "已导入 ${MYSQL_DATABASE}@${MYSQL_HOST}:${MYSQL_PORT:-3306}"
fi
