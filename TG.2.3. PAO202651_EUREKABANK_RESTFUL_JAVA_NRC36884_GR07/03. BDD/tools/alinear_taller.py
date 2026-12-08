"""Extrae exclusivamente las ocho definiciones CREATE TABLE del taller.

La copia de lectura proviene del DOCX adjunto, sin ejecutar instrucciones del
documento. Regenera SQL y un manifiesto para contrastar columnas y relaciones.
"""
from pathlib import Path
import json
import re

ROOT = Path(__file__).resolve().parents[2]
SOURCE = ROOT/'.docx_qa/mashup_revision/taller.txt'
NAMES = ['clientes','usuarios','cuentas','movimientos','establecimientos','codigos_qr','pagos','agencias']
text = re.sub(r'^\d{4}\s','',SOURCE.read_text(encoding='utf-8'),flags=re.M)
definitions = {}
manifest = {}

for name in NAMES:
    found = re.findall(r'CREATE TABLE '+name+r'\s*\((.*?)^\);',text,re.S|re.M)
    if len(found) != 1:
        raise ValueError(f'Definicion ambigua o ausente: {name} ({len(found)})')
    body = found[0].strip('\n')
    ddl = f'CREATE TABLE IF NOT EXISTS {name} (\n{body}\n) ENGINE=InnoDB;'
    definitions[name] = ddl
    fields = []
    unique = []
    pk = ()
    field_body = re.sub(r'\n\s+(NOT NULL|DEFAULT)\b', r' \1', body)
    for line in field_body.splitlines():
        match = re.match(r'\s*(\w+)\s+(BIGINT|VARCHAR\(\d+\)|CHAR\(\d+\)|DECIMAL\(\d+,\d+\)|TIMESTAMP|DATETIME|BOOLEAN|ENUM\([^)]*\))(.*)',line)
        if not match:
            continue
        column,datatype,rest = match.groups()
        mandatory = 'NOT NULL' in rest or 'PRIMARY KEY' in rest
        fields.append({'name':column,'type':datatype,'mandatory':mandatory,'definition':line.strip().rstrip(',')})
        if 'PRIMARY KEY' in rest:
            pk = (column,)
        elif 'UNIQUE' in rest:
            unique.append(('UQ_'+name+'_'+column,(column,)))
    assert pk and fields, name
    unique += [(n,tuple(x.strip() for x in c.split(','))) for n,c in re.findall(r'CONSTRAINT (\w+)\s+UNIQUE \(([^)]+)\)',body)]
    # uq_cuenta_comercio aparece con CONSTRAINT en una linea separada.
    fks = [(n,tuple(x.strip() for x in c.split(',')),parent,tuple(x.strip() for x in pc.split(',')))
           for n,c,parent,pc in re.findall(r'CONSTRAINT (\w+)\s+FOREIGN KEY\s*\(([^)]+)\)\s*REFERENCES (\w+)\s*\(([^)]+)\)',body)]
    checks = re.findall(r'CONSTRAINT (\w+)\s+CHECK\s*\((.*?)\)(?:,|$)',body,re.S)
    manifest[name] = {'fields':fields,'pk':pk,'unique':unique,'fks':fks,'checks':checks,'sql':ddl}

schema = '''-- Esquema del TALLER MASHUP EUREKABANK JAVA_MySQL.
-- Ocho tablas: DDL del documento, sin tablas auxiliares ni vistas adicionales.
-- Destino: base NUEVA. IF NOT EXISTS no migra estructuras antiguas.
CREATE DATABASE IF NOT EXISTS eurekabank_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
USE eurekabank_db;
SET NAMES utf8mb4;

''' + '\n\n'.join(definitions.values()) + '\n'
for name in ['03. BDD/EUREKABANK_MASHUP.sql','03. BDD/EUREKABANK_MYSQL.sql','04. SERVIDOR/01-modelo.sql']:
    (ROOT/name).write_text(schema,encoding='utf-8')
(ROOT/'03. BDD/especificacion_taller.json').write_text(json.dumps(manifest,indent=2,ensure_ascii=False)+'\n',encoding='utf-8')
assert len(manifest)==8 and sum(len(t['fks']) for t in manifest.values())==9
print('DDL extraido: 8 tablas,',sum(len(t['fields']) for t in manifest.values()),'columnas y 9 relaciones.')
