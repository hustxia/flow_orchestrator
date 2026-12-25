#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""从 gen_schema.TABLES 生成 38 个 Entity 与 38 个 Mapper，确保与 DDL 逐字段一致。"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
from gen_schema import TABLES, AUDIT  # noqa: E402

BASE = Path("D:/workspace/flow_orchestrator/flow_orchestrator-server/src/main/java/com/flow_orchestrator")
(BASE / "entity").mkdir(parents=True, exist_ok=True)
(BASE / "mapper").mkdir(parents=True, exist_ok=True)

TYPE_MAP = {
    "bigint": "Long",
    "int": "Integer",
    "tinyint": "Integer",
    "varchar": "String",
    "char": "String",
    "text": "String",
    "longtext": "String",
    "datetime": "LocalDateTime",
    "date": "LocalDate",
    "decimal": "BigDecimal",
}

def camel(s):
    parts = s.split("_")
    return parts[0] + "".join(p.capitalize() for p in parts[1:])

def class_name(table):
    return "".join(p.capitalize() for p in table.split("_"))

def java_type(sql_type):
    return TYPE_MAP[sql_type.split("(")[0].strip()]

def gen_entity(name, comment, cols, *_):
    cls = class_name(name)
    imports = {"com.baomidou.mybatisplus.annotation.TableName", "com.flow_orchestrator.common.BaseEntity", "lombok.Data", "lombok.EqualsAndHashCode", "lombok.experimental.Accessors"}
    fields = []
    for c, t, _, cm in cols:
        jt = java_type(t)
        if jt in ("LocalDateTime", "LocalDate"):
            imports.add("java.time." + jt)
        elif jt == "BigDecimal":
            imports.add("java.math.BigDecimal")
        fields.append(f"    /** {cm} */\n    @TableField(\"{c}\")\n    private {jt} {camel(c)};")
    imports.add("com.baomidou.mybatisplus.annotation.TableField")
    return (
        "package com.flow_orchestrator.entity;\n\n"
        + "\n".join(f"import {i};" for i in sorted(imports))
        + "\n\n"
        + f"/** {comment} */\n"
        + "@Data\n@EqualsAndHashCode(callSuper = true)\n@Accessors(chain = true)\n"
        + f'@TableName("{name}")\n'
        + f"public class {cls} extends BaseEntity {{\n"
        + "\n".join(fields)
        + "\n}\n"
    )

def gen_mapper(name, *_):
    cls = class_name(name)
    return (
        "package com.flow_orchestrator.mapper;\n\n"
        + "import com.baomidou.mybatisplus.core.mapper.BaseMapper;\n"
        + f"import com.flow_orchestrator.entity.{cls};\n"
        + "import org.apache.ibatis.annotations.Mapper;\n\n"
        + f"@Mapper\npublic interface {cls}Mapper extends BaseMapper<{cls}> {{\n}}\n"
    )

for t in TABLES:
    (BASE / "entity" / (class_name(t[0]) + ".java")).write_text(gen_entity(*t), encoding="utf-8")
    (BASE / "mapper" / (class_name(t[0]) + "Mapper.java")).write_text(gen_mapper(*t), encoding="utf-8")

print(f"Generated {len(TABLES)} entities + {len(TABLES)} mappers")
