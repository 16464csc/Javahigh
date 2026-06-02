#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""生成实验报告 Word 文档"""

from docx import Document
from docx.shared import Pt, Inches, Cm, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn
from docx.oxml import OxmlElement
import os

doc = Document()

# ── 全局样式设置 ──────────────────────────────────────────────
style = doc.styles['Normal']
style.font.name = '宋体'
style.font.size = Pt(12)
style.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
style.paragraph_format.line_spacing = 1.5
style.paragraph_format.space_after = Pt(4)

# 设置页边距
for section in doc.sections:
    section.left_margin = Cm(2.5)
    section.right_margin = Cm(2.5)
    section.top_margin = Cm(2.5)
    section.bottom_margin = Cm(2.5)

# ── 辅助函数 ──────────────────────────────────────────────────

def set_cell_shading(cell, color):
    """设置单元格背景色"""
    shading = OxmlElement('w:shd')
    shading.set(qn('w:fill'), color)
    shading.set(qn('w:val'), 'clear')
    cell._tc.get_or_add_tcPr().append(shading)

def add_heading_styled(text, level=1):
    h = doc.add_heading(text, level=level)
    for run in h.runs:
        run.font.name = '黑体'
        run.element.rPr.rFonts.set(qn('w:eastAsia'), '黑体')
        if level == 1:
            run.font.size = Pt(16)
            run.font.color.rgb = RGBColor(0x1A, 0x3C, 0x6E)
        elif level == 2:
            run.font.size = Pt(14)
            run.font.color.rgb = RGBColor(0x2B, 0x57, 0x9A)
        elif level == 3:
            run.font.size = Pt(12)
            run.font.color.rgb = RGBColor(0x3A, 0x6E, 0xA5)
    return h

def add_para(text, bold=False, indent=True, font_size=12, font_name='宋体'):
    p = doc.add_paragraph()
    run = p.add_run(text)
    run.font.name = font_name
    run.font.size = Pt(font_size)
    run.bold = bold
    run.element.rPr.rFonts.set(qn('w:eastAsia'), font_name)
    if indent:
        p.paragraph_format.first_line_indent = Pt(24)
    p.paragraph_format.line_spacing = 1.5
    return p

def add_bullet(text, level=0):
    p = doc.add_paragraph(text, style='List Bullet')
    p.paragraph_format.line_spacing = 1.5
    return p

def make_table(headers, rows, col_widths=None):
    """创建美观的表格"""
    table = doc.add_table(rows=1 + len(rows), cols=len(headers))
    table.style = 'Table Grid'
    table.alignment = WD_TABLE_ALIGNMENT.CENTER

    # 表头
    for i, header in enumerate(headers):
        cell = table.rows[0].cells[i]
        cell.text = ''
        p = cell.paragraphs[0]
        run = p.add_run(header)
        run.bold = True
        run.font.name = '宋体'
        run.font.size = Pt(10.5)
        run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        set_cell_shading(cell, '1A3C6E')
        run.font.color.rgb = RGBColor(0xFF, 0xFF, 0xFF)

    # 数据行
    for r_idx, row in enumerate(rows):
        for c_idx, val in enumerate(row):
            cell = table.rows[r_idx + 1].cells[c_idx]
            cell.text = ''
            p = cell.paragraphs[0]
            run = p.add_run(str(val))
            run.font.name = '宋体'
            run.font.size = Pt(10)
            run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
            p.alignment = WD_ALIGN_PARAGRAPH.CENTER
            if r_idx % 2 == 0:
                set_cell_shading(cell, 'EDF2F9')

    if col_widths:
        for i, w in enumerate(col_widths):
            for row in table.rows:
                row.cells[i].width = Cm(w)
    return table


# ══════════════════════════════════════════════════════════════
# 封面
# ══════════════════════════════════════════════════════════════
for _ in range(6):
    doc.add_paragraph()  # 空行

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
run = p.add_run('学生基本信息管理系统')
run.font.name = '黑体'
run.font.size = Pt(28)
run.bold = True
run.font.color.rgb = RGBColor(0x1A, 0x3C, 0x6E)
run.element.rPr.rFonts.set(qn('w:eastAsia'), '黑体')

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
run = p.add_run('基于 Spring Boot + MyBatis 的实现')
run.font.name = '宋体'
run.font.size = Pt(16)
run.font.color.rgb = RGBColor(0x55, 0x55, 0x55)
run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')

doc.add_paragraph()
doc.add_paragraph()

for line in ['课程名称：Java 高级程序设计', '实验项目：学生基本信息管理系统', '指导教师：__________', '完成日期：2026 年 5 月']:
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run(line)
    run.font.name = '宋体'
    run.font.size = Pt(14)
    run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')

doc.add_page_break()

# ══════════════════════════════════════════════════════════════
# 目录页（手动）
# ══════════════════════════════════════════════════════════════
add_heading_styled('目  录', level=1)
toc_items = [
    ('1  系统概述', 1),
    ('2  系统设计', 1),
    ('    2.1  功能设计', 2),
    ('    2.2  数据库设计', 2),
    ('    2.3  关键类设计', 2),
    ('3  系统实现', 1),
    ('    3.1  系统实现效果展示', 2),
]
for item, level in toc_items:
    p = doc.add_paragraph()
    run = p.add_run(item)
    run.font.name = '宋体'
    run.font.size = Pt(14 if level == 1 else 12)
    run.bold = (level == 1)
    run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
    p.paragraph_format.line_spacing = 2.0

doc.add_page_break()

# ══════════════════════════════════════════════════════════════
# 1  系统概述
# ══════════════════════════════════════════════════════════════
add_heading_styled('1  系统概述', level=1)

add_para(
    '学生基本信息管理系统是一个基于 Java 语言、采用 Spring Boot 3.3.5 框架构建的 Web 应用，'
    '旨在解决高校或教育机构中学生信息管理效率低下、数据分散、权限混乱等问题。系统通过 '
    'MyBatis ORM 框架实现数据库的高效访问，结合 MySQL 关系型数据库进行数据持久化存储，'
    '为学生信息的规范化管理提供了一套完整的解决方案。'
)

add_para(
    '在功能层面，系统实现了对学生信息（学号、姓名、专业、年龄、联系电话等）的增删改查操作，'
    '同时将专业信息独立存放在专业信息表中，通过外键关联，保证了数据的完整性和规范性。'
    '系统采用基于 Token 的认证机制，用户通过学号和姓名登录后获取访问凭证，后续请求需在 '
    'HTTP 头部携带 Token 进行身份验证。在此基础上，系统引入了基于角色的权限控制模型，'
    '将用户划分为普通用户（user）和管理员（admin）两个角色，普通用户仅能查询学生信息，'
    '而管理员可以执行所有增删改查操作。'
)

add_para(
    '在技术架构上，本系统的核心亮点在于自定义注解与动态代理技术的运用。通过自定义 '
    '@StringLength、@NumberRange 等注解实现实体字段级别的约束定义；通过 @RequirePermission '
    '注解实现方法级别的权限声明；通过 @LogOperation 注解实现操作日志的自动记录。'
    '系统采用 JDK 动态代理技术对 Service 层进行包装，在方法调用前后自动织入权限校验、'
    '参数验证等横切关注点。同时，Spring 拦截器在 Controller 层实现了请求级别的权限验证、'
    '操作日志记录和参数校验，形成了双层 AOP 的防护体系。此外，系统还提供了基于 JSP 和 '
    'HTML 的前端页面，支持用户通过浏览器进行交互式操作。'
)

# ══════════════════════════════════════════════════════════════
# 2  系统设计
# ══════════════════════════════════════════════════════════════
add_heading_styled('2  系统设计', level=1)

# ── 2.1 功能设计 ──
add_heading_styled('2.1  功能设计', level=2)

add_para(
    '系统按照分层架构设计，主要分为表示层（Controller）、业务逻辑层（Service）、'
    '数据访问层（Mapper）和数据存储层（MySQL），同时通过自定义注解和动态代理实现横切关注点的分离。'
    '整体功能结构如下图所示：',
    bold=True
)

# 功能结构图（文本形式）
add_para('┌─────────────────────────────────────────────────────────┐', bold=True, indent=False)
add_para('│              学生基本信息管理系统                          │', bold=True, indent=False)
add_para('├──────────┬──────────┬──────────┬──────────────────────┤', bold=True, indent=False)
add_para('│  学生管理  │  专业管理  │  系统管理  │  横切关注点            │', bold=True, indent=False)
add_para('├──────────┼──────────┼──────────┼──────────────────────┤', bold=True, indent=False)
add_para('│  • 查询   │  • 查询   │  • 登录   │  • 参数校验(@StringLength)', bold=True, indent=False)
add_para('│  • 新增   │  • 新增   │  • 鉴权   │  • 参数校验(@NumberRange)', bold=True, indent=False)
add_para('│  • 修改   │  • 修改   │  • 日志查看│  • 权限校验(@RequirePermission)', bold=True, indent=False)
add_para('│  • 删除   │  • 删除   │           │  • 日志记录(@LogOperation)', bold=True, indent=False)
add_para('└──────────┴──────────┴──────────┴──────────────────────┘', bold=True, indent=False)

add_para('')  # 空行

funcs = [
    ('学生管理功能', '提供学生信息的增删改查操作。查询支持按学号精确查询和按姓名模糊查询两种方式。'
     '新增和修改操作需要管理员权限（admin），普通用户（user）仅能查询。新增时自动校验学号格式（11位）和年龄范围（17-25）。'),
    ('专业管理功能', '提供专业信息的增删改查操作。专业信息单独存放在 major 表中，学生表通过 MajorId '
     '外键关联专业表，保证了数据的参照完整性。新增、修改、删除专业需要管理员权限。'),
    ('系统管理功能', '包含用户登录认证和操作日志查看。用户通过学号和姓名进行登录，登录后生成 UUID Token '
     '存储在 login_session 表中，后续请求通过 X-Token 请求头进行身份验证。管理员可以查看所有用户的操作日志。'),
    ('参数校验功能', '通过自定义 @StringLength 和 @NumberRange 注解定义字段约束，利用 Spring 拦截器 '
     '在 Controller 层对请求体中的实体对象进行参数验证，确保数据的合法性和完整性。'),
    ('权限校验功能', '通过自定义 @RequirePermission 注解标记需要权限控制的方法，利用 Spring 拦截器 '
     '在请求到达 Controller 之前进行角色校验，阻止越权操作。'),
    ('日志记录功能', '通过自定义 @LogOperation 注解标记需要记录日志的方法，利用 Spring 拦截器 '
     '在请求处理完成后自动记录操作人、操作描述、方法名、请求参数、处理结果和时间等信息到 operation_log 表中。'),
]

for title, desc in funcs:
    p = doc.add_paragraph()
    run1 = p.add_run(f'（{funcs.index((title, desc))+1}）{title}：')
    run1.bold = True
    run1.font.name = '宋体'
    run1.font.size = Pt(12)
    run1.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
    run2 = p.add_run(desc)
    run2.font.name = '宋体'
    run2.font.size = Pt(12)
    run2.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
    p.paragraph_format.first_line_indent = Pt(24)
    p.paragraph_format.line_spacing = 1.5

# ── 2.2 数据库设计 ──
add_heading_styled('2.2  数据库设计', level=2)

add_para('系统采用 MySQL 数据库，数据库名为 stuuse，包含四张数据表。', indent=False)

# 表1: major
add_para('（1）major（专业信息表）', bold=True, indent=False)
make_table(
    headers=['字段名', '类型', '约束', '说明'],
    rows=[
        ['id', 'INT', 'PRIMARY KEY, AUTO_INCREMENT', '专业ID'],
        ['major_name', 'VARCHAR(100)', 'NOT NULL', '专业名称'],
    ],
    col_widths=[3.5, 3.5, 5, 5]
)

# 表2: student
add_para('')
add_para('（2）student（学生信息表）', bold=True, indent=False)
make_table(
    headers=['字段名', '类型', '约束', '说明'],
    rows=[
        ['StuCode', 'VARCHAR(11)', 'PRIMARY KEY', '学号（11位）'],
        ['StuName', 'VARCHAR(50)', 'NOT NULL', '姓名'],
        ['MajorId', 'INT', 'FOREIGN KEY → major.id', '专业ID'],
        ['StuAge', 'INT', '', '年龄（17-25）'],
        ['Phone', 'VARCHAR(20)', '', '联系电话'],
        ['role', 'VARCHAR(10)', "DEFAULT 'user'", '角色（admin/user）'],
    ],
    col_widths=[3, 3.5, 5.5, 5]
)

# 表3: login_session
add_para('')
add_para('（3）login_session（登录会话表）', bold=True, indent=False)
make_table(
    headers=['字段名', '类型', '约束', '说明'],
    rows=[
        ['token', 'VARCHAR(64)', 'PRIMARY KEY', '登录令牌（UUID）'],
        ['StuCode', 'VARCHAR(11)', '', '学号'],
        ['revoked', 'INT', "DEFAULT 0", '是否撤销（0-有效，1-撤销）'],
    ],
    col_widths=[3.5, 3.5, 5, 5]
)

# 表4: operation_log
add_para('')
add_para('（4）operation_log（操作日志表）', bold=True, indent=False)
make_table(
    headers=['字段名', '类型', '约束', '说明'],
    rows=[
        ['id', 'INT', 'PRIMARY KEY, AUTO_INCREMENT', '日志ID'],
        ['operator', 'VARCHAR(50)', 'NOT NULL', '操作人（学号）'],
        ['operation', 'VARCHAR(200)', 'NOT NULL', '操作描述'],
        ['method_name', 'VARCHAR(100)', '', '方法名'],
        ['params', 'TEXT', '', '请求参数（JSON格式）'],
        ['result', 'VARCHAR(20)', '', '操作结果'],
        ['create_time', 'DATETIME', 'NOT NULL', '创建时间'],
    ],
    col_widths=[3, 3.5, 3, 7.5]
)

add_para('')
add_para('四张表的关联关系：major 表通过 id 被 student 表的 MajorId 外键引用，保证专业数据的参照完整性；'
         'student 表通过 StuCode 关联 login_session 表，实现 Token 到用户的映射；'
         'operation_log 表独立记录所有用户的操作行为，通过 operator 字段关联操作人学号。',
         indent=True)

# ── 2.3 关键类设计 ──
add_heading_styled('2.3  关键类设计', level=2)

add_para('（1）自定义注解', bold=True, indent=False)
make_table(
    headers=['注解类', '作用目标', '属性', '用途'],
    rows=[
        ['@StringLength', 'FIELD', 'min, max, message', '验证字符串长度范围'],
        ['@NumberRange', 'FIELD', 'min, max, message', '验证数值范围'],
        ['@RequirePermission', 'METHOD, TYPE', 'value（角色名）', '标记需要特定权限的方法或类'],
        ['@LogOperation', 'METHOD', 'value（操作描述）', '标记需要记录日志的方法'],
    ],
    col_widths=[4, 3.5, 4.5, 5]
)

add_para('')
add_para('（2）动态代理类', bold=True, indent=False)
make_table(
    headers=['类名', '类型', '功能描述'],
    rows=[
        ['ServiceProxyFactory', '代理工厂', '使用 JDK Proxy.newProxyInstance 创建 Service 的动态代理对象，'
         '在 InvocationHandler 中依次执行权限检查 → 执行目标方法 → 日志记录'],
        ['PermissionInvocationHandler', '权限处理器', '检查 @RequirePermission 注解，对比当前用户角色与要求角色，'
         '权限不足时抛出 SecurityException'],
        ['LoggingInvocationHandler', '日志处理器', '将方法调用信息（操作人、操作描述、参数、结果等）封装为 OperationLog，'
         '通过 OperationLogMapper 写入数据库'],
        ['ValidationInvocationHandler', '验证处理器', '通过反射读取实体字段上的 @StringLength 和 @NumberRange 注解，'
         '对实体对象进行字段级别验证，验证失败抛出 IllegalArgumentException'],
    ],
    col_widths=[4, 3, 10]
)

add_para('')
add_para('（3）数据库访问层（Mapper）', bold=True, indent=False)
make_table(
    headers=['Mapper 接口', '对应 XML', '主要方法'],
    rows=[
        ['StudentMapper', 'StudentMapper.xml', 'getAllStudents, queryStudents, findByCode, insert, update, deleteByCode'],
        ['MajorMapper', 'MajorMapper.xml', 'getAllMajors, findById, insert, update, deleteById'],
        ['LoginSessionMapper', 'LoginSessionMapper.xml', 'insert, findByToken'],
        ['OperationLogMapper', 'OperationLogMapper.xml', 'insert, findAll'],
    ],
    col_widths=[4, 4, 9]
)

add_para('')
add_para('（4）Spring 拦截器', bold=True, indent=False)
make_table(
    headers=['拦截器类', '执行时机', '功能描述'],
    rows=[
        ['ValidationInterceptor', 'preHandle → 最先执行',
         '扫描 HandlerMethod 的 @RequestBody 参数，若为实体类型则反序列化后调用 '
         'ValidationInvocationHandler.validate() 进行字段验证，失败则返回错误响应并阻止执行'],
        ['RequirePermissionInterceptor', 'preHandle → 验证拦截器之后',
         '读取方法或类上的 @RequirePermission 注解，从 SecurityContext 获取当前用户角色，'
         '角色不足则返回 403 JSON 响应并阻止执行'],
        ['LogOperationInterceptor', 'preHandle + afterCompletion',
         'preHandle 中存储注解元数据，afterCompletion 中将操作信息写入 operation_log 表'],
    ],
    col_widths=[4, 4, 9]
)

add_para('')
add_para('（5）其他关键类', bold=True, indent=False)
make_table(
    headers=['类名', '所属包', '功能描述'],
    rows=[
        ['SecurityFilter', 'filter', 'OncePerRequestFilter，从 HTTP 头 X-Token 提取 Token，'
         '解析出当前用户并设置到 SecurityContext（ThreadLocal）中'],
        ['SecurityContext', 'util', '基于 ThreadLocal 的当前用户上下文，提供 setCurrentUser/getCurrentUser/clear 方法'],
        ['WebConfig', 'interceptor', '@Configuration 类，注册三个拦截器并配置拦截路径，同时声明动态代理 Bean'],
        ['ApiResult<T>', 'entities', '统一响应封装类，包含 success、message、data 三个字段及静态工厂方法 ok/fail'],
        ['MyRestController', 'controller', '学生信息 REST API 控制器，处理 /rest/my/** 路径的请求'],
        ['MajorController', 'controller', '专业信息 REST API 控制器，处理 /rest/majors/** 路径的请求'],
        ['LogController', 'controller', '操作日志 REST API 控制器，处理 /rest/logs 路径的请求'],
        ['StudentService', 'service', '业务逻辑实现类，实现学生 CRUD、登录认证、Token 校验等核心业务逻辑'],
    ],
    col_widths=[4, 3, 10]
)

add_para('')
add_para('各类之间的调用关系：', bold=True, indent=False)
add_para(
    'Web 请求到达后，依次经过 RequestCachingFilter（缓存请求体）→ SecurityFilter（解析 Token 设置用户）→ '
    'ValidationInterceptor（参数验证）→ RequirePermissionInterceptor（权限校验）→ '
    'LogOperationInterceptor（日志记录）→ Controller（接收请求）→ '
    'ServiceProxy（JDK 动态代理，含权限检查 + 日志记录）→ Service（业务逻辑）→ '
    'Mapper（MyBatis 数据访问）→ 数据库。',
    indent=True
)

# ══════════════════════════════════════════════════════════════
# 3  系统实现
# ══════════════════════════════════════════════════════════════
add_heading_styled('3  系统实现', level=1)
add_heading_styled('3.1  系统实现效果展示', level=2)

add_para('（1）登录页面', bold=True, indent=False)
add_para('【此处插入登录页面截图】', indent=False, font_name='楷体')

add_para('（2）学生列表页面（普通用户视角）', bold=True, indent=False)
add_para('【此处插入学生列表页面截图】', indent=False, font_name='楷体')

add_para('（3）新增学生操作（管理员权限）', bold=True, indent=False)
add_para('【此处插入新增学生页面/操作截图】', indent=False, font_name='楷体')

add_para('（4）参数校验效果展示', bold=True, indent=False)
add_para('【此处插入学号格式错误/年龄超出范围的报错提示截图】', indent=False, font_name='楷体')

add_para('（5）权限校验效果展示', bold=True, indent=False)
add_para('【此处插入普通用户尝试新增/删除操作时返回"权限不足"提示的截图】', indent=False, font_name='楷体')

add_para('（6）操作日志界面（admin 视角）', bold=True, indent=False)
add_para('【此处插入操作日志查询页面截图，展示操作人、操作描述、时间等信息】', indent=False, font_name='楷体')

add_para('（7）Token 鉴权流程展示', bold=True, indent=False)
add_para('【此处插入未登录时访问需认证接口返回"未登录或 token 无效"的截图】', indent=False, font_name='楷体')

# ── 保存 ──
output_path = os.path.join(os.path.dirname(__file__), '学生基本信息管理系统_实验报告.docx')
doc.save(output_path)
print(f'报告已生成: {output_path}')
