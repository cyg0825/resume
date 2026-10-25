# H2 → MySQL 导出工具

把运行中的 H2 文件库（`backend/data/resume.mv.db`）导出成一份 MySQL 方言的 SQL 脚本，
可选顺带导入目标 MySQL。工具独立于 `backend/`，不引用项目任何类，也不改动应用配置。

## 用法

```bash
tools/h2-mysql/sync.sh                                   # 默认读 backend/data/resume.mv.db
tools/h2-mysql/sync.sh backend/data/resume.mv.db out.sql # 指定输入输出
MYSQL_HOST=127.0.0.1 MYSQL_PORT=3306 MYSQL_DATABASE=resume MYSQL_USER=root \
  MYSQL_PWD='<口令从环境变量传入>' tools/h2-mysql/sync.sh  # 导出后直接导入
```

- 驱动版本优先从 `resume-backend.jar` 的 `BOOT-INF/lib/h2-*.jar` 里解出，保证与写库的版本一致；
  解不出来再退回 `~/.m2` 下最新的 h2 jar；也可以用 `H2JAR=/path/h2.jar` 直接指定。
- 输出默认落在 `tools/h2-mysql/out/<日期>-mysql.sql`，该目录已在 `.gitignore` 里排除——
  导出的脚本含真实简历内容，只留本地。
- 脚本不含 `CREATE DATABASE` / `USE`，目标库要先建好。

## 转换规则

| H2 侧 | MySQL 侧 | 原因 |
|---|---|---|
| `character varying(1000000000)`（即 `text`） | `text` / `mediumtext` / `longtext` | 按该列真实最大字节数选档，避免 65535 字节截断 |
| `timestamp` | `datetime` / `datetime(3)` / `datetime(6)` | 取声明精度与数据里实际出现过的最高小数位数的较大值 |
| `bigint` + `IS_IDENTITY` | `bigint NOT NULL AUTO_INCREMENT` | 自增列必须落在主键上，否则降级为普通列并告警 |
| `DEFAULT CURRENT_TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP(6)` | 精度要跟列定义一致 |
| `DEFAULT 'U&'\4e2a\4eba...'` | `DEFAULT '个人...'` | H2 的 `COLUMN_DEFAULT` 对非 ASCII 默认值回传 Unicode 转义形态，必须解码后重新按 MySQL 转义 |
| TEXT/BLOB 列的默认值 | 不写 | MySQL 对这类列的 `DEFAULT` 直接报错 1101 |
| 数据里的 `'` `\` 换行 制表 NUL `0x1A` | `''` `\\` `\n` `\t` `\0` `\Z` | 走 MySQL 反斜杠转义，NUL 会被记一条告警 |
| 索引 | 沿用 H2 里的原索引名 | 与 `schema.sql` 保持一致，便于比对 |

## 读库方式

H2 文件库是独占锁，后端在跑时打不开原文件，所以工具默认**先拷一份**再只读打开。
代价是：拷到的内容是最近一次 checkpoint，最后几笔写入可能在里面缺席。
要一份绝对一致的快照，就先停后端再跑；确认后端已停还可以加 `--in-place` 直接读原文件。

## 重复执行

每张表前一句 `DROP TABLE IF EXISTS`，所以同一份脚本可以反复导入，结果行数不会累加。
导入前请注意：目标库里的同名表会被删掉重建。

## 实测记录

| 场景 | 数据量 | 结果 |
|---|---|---|
| 边界数据：单引号/双引号/反斜杠/换行/制表/NUL/`0x1A`/4 字节 emoji/30 万字节正文/亚秒时间戳/显式 id 空洞/空表 | 12 表 270 行 | 导入 MySQL 8.0 无错误，逐单元格比对 1934 个，差异 0 |
| 中文默认值（`DEFAULT '个人简历'`）与 `DEFAULT 'local'` | 1 行 | DDL 解码正确，导入后值一致 |
| 重复导入同一份脚本 | 250 行表 | 第二次导入后仍是 250 行，未累加 |
| 自增续号：显式 id 5 与 9 载入后插入 | 1 行 | 新 id = 10，`AUTO_INCREMENT` 起点正确 |
| 真实运行库导出 | 12 表 113 行，脚本 26.8 KB | 逐单元格比对 858 个，差异 0；比对只读副本，未打开 `backend/data` 里的原文件 |

## 未覆盖

- 只读导出，不做双向同步；MySQL 侧后续写入不会回流 H2。
- 校验用的 MySQL 是本地一次性容器（`mysql:8.0`），未在 MariaDB 上验证。
- 视图、存储过程、触发器不在转换范围内（本库也没有）。
