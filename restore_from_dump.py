# -*- coding: utf-8 -*-
"""从原始 dump 中提取中文名称，生成恢复 SQL（UNHEX 形式，纯 ASCII）"""
import re

DUMP = r'd:\project\jeecgboot-platform\jeecg-boot\db\jeecgboot-mysql-5.7.sql'
OUT = r'd:\project\jeecgboot-platform\restore.sql'

# 表名 -> (目标列, 目标列索引, id列索引)
TABLES = {
    'sys_permission': ('name', 2, 0),
    'sys_dict_item': ('item_text', 2, 0),
    'sys_category': ('name', 2, 0),
    'sys_user': ('realname', 2, 0),
}

ESCAPES = {'n': '\n', 'r': '\r', 't': '\t', '0': '\0', '\\': '\\', "'": "'", '"': '"', 'Z': '\x1a'}


def parse_values(s):
    """解析一行 INSERT 的所有 VALUES 元组，返回 list[list[str|None]]"""
    tuples = []
    i, n = 0, len(s)
    while i < n:
        if s[i] != '(':
            i += 1
            continue
        # 解析一个元组
        i += 1
        row = []
        while i < n:
            while i < n and s[i] in ' \t':
                i += 1
            if i >= n:
                break
            if s[i] == "'":
                # 字符串值
                i += 1
                buf = []
                while i < n:
                    c = s[i]
                    if c == '\\' and i + 1 < n:
                        buf.append(ESCAPES.get(s[i + 1], s[i + 1]))
                        i += 2
                        continue
                    if c == "'":
                        if i + 1 < n and s[i + 1] == "'":
                            buf.append("'")
                            i += 2
                            continue
                        i += 1
                        break
                    buf.append(c)
                    i += 1
                row.append(''.join(buf))
            else:
                # 非字符串值（NULL / 数字）
                j = i
                while j < n and s[j] not in ',)':
                    j += 1
                val = s[i:j].strip()
                row.append(None if val.upper() == 'NULL' else val)
                i = j
            # 跳过逗号或结束
            while i < n and s[i] in ' \t':
                i += 1
            if i < n and s[i] == ',':
                i += 1
            elif i < n and s[i] == ')':
                i += 1
                break
        tuples.append(row)
    return tuples


def sql_str(v):
    return "'" + v.replace("\\", "\\\\").replace("'", "\\'") + "'"


out_lines = ['SET NAMES utf8mb4;']
found = {t: 0 for t in TABLES}

with open(DUMP, 'r', encoding='utf-8', errors='replace') as f:
    for line in f:
        for table, (col, col_idx, id_idx) in TABLES.items():
            prefix = 'INSERT INTO `%s` VALUES' % table
            if not line.startswith(prefix):
                continue
            for row in parse_values(line[len(prefix):]):
                if len(row) <= max(col_idx, id_idx):
                    continue
                rid, val = row[id_idx], row[col_idx]
                if rid is None or val is None or '?' in val:
                    continue
                hexval = val.encode('utf-8').hex().upper()
                out_lines.append(
                    'UPDATE `%s` SET `%s` = CONVERT(UNHEX(\'%s\') USING utf8mb4) WHERE `id` = %s;'
                    % (table, col, hexval, sql_str(rid)))
                found[table] += 1

with open(OUT, 'w', encoding='ascii', newline='\n') as f:
    f.write('\n'.join(out_lines) + '\n')

for t, c in found.items():
    print('%s: %d rows' % (t, c))
print('written to', OUT)
