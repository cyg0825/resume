import re

with open('resume_dump.sql', 'r', encoding='utf-8') as f:
    content = f.read()

def decode_h2_unicode(text):
    def replace(m):
        inner = m.group(1).replace("''", "'")
        result = []
        i = 0
        while i < len(inner):
            c = inner[i]
            if c == '\\' and i + 4 < len(inner):
                hex4 = inner[i+1:i+5]
                if all(h in '0123456789abcdefABCDEF' for h in hex4):
                    result.append(chr(int(hex4, 16)))
                    i += 5
                    continue
            result.append(c)
            i += 1
        return "'" + ''.join(result) + "'"
    return re.sub(r"U&'((?:[^']|'')*)'", replace, text)

content = decode_h2_unicode(content)

content = re.sub(r'"public"\.', '', content)

content = re.sub(r'\bTIMESTAMP\s+', '', content)
content = re.sub(r'\bDATE\s+', '', content)

table_columns = {
    'resume_version': ['id', 'version_name', 'description', 'is_default', 'create_time', 'update_time'],
    'profile': ['id', 'version_id', 'name', 'job_title', 'slogan', 'avatar', 'email', 'phone', 'wechat', 'github', 'gitee', 'csdn', 'address', 'about', 'update_time'],
    'education': ['id', 'version_id', 'school', 'major', 'degree', 'start_date', 'end_date', 'description', 'sort'],
    'experience': ['id', 'version_id', 'type', 'company', 'position', 'start_date', 'end_date', 'description', 'tech_stack', 'sort'],
    'skill': ['id', 'version_id', 'category', 'name', 'level', 'sort'],
    'portfolio': ['id', 'owner_name', 'title', 'cover', 'url', 'description', 'sort'],
    'honor': ['id', 'owner_name', 'title', 'image', 'issuer', 'level', 'honor_date', 'description', 'sort'],
    'site_config': ['id', 'site_title', 'default_theme', 'ai_enabled', 'update_time'],
    'user': ['id', 'username', 'password', 'nickname', 'avatar', 'create_time'],
    'share_link': ['id', 'token', 'remark', 'version_id', 'expire_time', 'max_views', 'view_count', 'enabled', 'last_view_time', 'last_view_ip', 'create_time'],
    'ai_chat_history': ['id', 'session_id', 'question', 'answer', 'source', 'create_time'],
    'visit_log': ['id', 'ip', 'user_agent', 'referer', 'path', 'session_id', 'visit_time'],
}

lines = content.split('\n')
insert_sections = []
current = []
in_insert = False

for line in lines:
    s = line.strip()
    if s.startswith('INSERT INTO'):
        in_insert = True
        current = [line]
    elif in_insert:
        current.append(line)
        if s.endswith(';'):
            in_insert = False
            insert_sections.append('\n'.join(current))

print(f"Found {len(insert_sections)} INSERT sections")

result_lines = []
for section in insert_sections:
    sec_lines = section.split('\n')
    header = sec_lines[0]
    values_part = sec_lines[1:]

    m = re.match(r'INSERT INTO\s+(\S+)\s+VALUES', header, re.IGNORECASE)
    table_name = m.group(1) if m else None

    if not table_name or table_name not in table_columns:
        print(f"  SKIP unknown table: {table_name}")
        continue

    cols = table_columns[table_name]
    col_str = '(' + ', '.join(cols) + ')'

    all_values = ' '.join(v.strip() for v in values_part)
    all_values = all_values.rstrip(';').strip()

    records = []
    depth = 0
    current_record = []
    in_str = False
    i = 0
    while i < len(all_values):
        c = all_values[i]
        if in_str:
            current_record.append(c)
            if c == "'" and i + 1 < len(all_values) and all_values[i+1] == "'":
                current_record.append("'")
                i += 2
                continue
            elif c == "'":
                in_str = False
            i += 1
            continue
        if c == "'":
            in_str = True
            current_record.append(c)
            i += 1
            continue
        if c == '(':
            if depth == 0:
                current_record = ['(']
            else:
                current_record.append('(')
            depth += 1
        elif c == ')':
            depth -= 1
            current_record.append(')')
            if depth == 0:
                rec_str = ''.join(current_record).strip()
                records.append(rec_str)
                current_record = []
        else:
            current_record.append(c)
        i += 1

    print(f"  {table_name}: {len(records)} records")

    if records:
        result_lines.append(f"INSERT INTO {table_name} {col_str} VALUES")
        result_lines.append(',\n'.join(records) + ';')
        result_lines.append('')

output = '\n'.join(result_lines)

with open('backend/src/main/resources/data.sql', 'w', encoding='utf-8') as f:
    f.write(output + '\n')

print("\nDone! data.sql written.")
print(f"Total lines: {len(output.split(chr(10)))}")