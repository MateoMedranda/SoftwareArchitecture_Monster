"""Sincroniza modelos PowerDesigner y una vista HTML desde el SQL canonico.

Usa lxml (incluido en el runtime de documentos). Publica modelos TALLER nuevos
para no sobrescribir modelos antiguos abiertos. El SQL es la autoridad DDL.
"""
from pathlib import Path
from copy import deepcopy
from uuid import UUID, uuid5
from datetime import datetime, timezone
from html import escape
import json
import re
from lxml import etree as E

BASE = Path(__file__).resolve().parent
SQL = (BASE.parent/'03. BDD/EUREKABANK_MASHUP.sql').read_text(encoding='utf-8')
NS = {'a':'attribute','c':'collection','o':'object'}
SEED = UUID('c895191b-cac2-47b9-9717-fa3dd5583433')
STAMP = str(int(datetime.now(timezone.utc).timestamp()))


def tag(prefix, name):
    return '{'+NS[prefix]+'}'+name


def attr(node, name, value):
    old = node.find('a:'+name, NS)
    if old is None:
        old = E.SubElement(node, tag('a',name))
    old.text = str(value)


def collection(node, name):
    el = node.find('c:'+name, NS)
    if el is None:
        el = E.SubElement(node,tag('c',name))
    return el


def ref(node, coll, kind, identity):
    E.SubElement(collection(node,coll),tag('o',kind),Ref=identity)


def cols(raw):
    return tuple(x.strip() for x in raw.split(','))


tables=json.loads((BASE.parent/'03. BDD/especificacion_taller.json').read_text(encoding='utf-8'))
for t in tables.values():
    t['pk']=tuple(t['pk'])
    t['unique']=[(n,tuple(c)) for n,c in t['unique']]
    t['fks']=[(n,tuple(c),p,tuple(pc)) for n,c,p,pc in t['fks']]
assert len(tables)==8 and sum(len(t['fields']) for t in tables.values())==68
assert all(t['sql'] in SQL for t in tables.values()), 'El manifiesto no coincide con el SQL'

# Orden y posiciones compartidos por los tres modelos y la visualizacion.
layout={
 'clientes':(80,120),'usuarios':(840,120),'agencias':(1600,120),
 'cuentas':(80,820),'establecimientos':(840,820),'codigos_qr':(1600,820),
 'movimientos':(80,1520),'pagos':(840,1520),
}
WIDTH=620


def logical_type(typ):
    if typ.startswith('VARCHAR'): return 'VA'+re.search(r'\d+',typ).group()
    if typ.startswith('CHAR'): return 'A'+re.search(r'\d+',typ).group()
    if typ.startswith('DECIMAL'): return 'DC'+typ[8:-1]
    if typ.startswith('ENUM'): return 'VA'+str(max(len(x) for x in re.findall(r"'([^']*)'",typ)))
    return {'DATETIME':'DT','TIMESTAMP':'DT','DATE':'D','BOOLEAN':'BL','BIGINT':'LI'}[typ]


def rebuild(filename, mode, output_name):
    path=BASE/filename
    backup=BASE/'respaldo_pre_mashup'/filename
    backup.parent.mkdir(exist_ok=True)
    if not backup.exists(): backup.write_bytes(path.read_bytes())
    tree=E.parse(str(path))
    model=tree.xpath('//o:Model[@Id]',namespaces=NS)[0]
    model_guid=str(uuid5(SEED,output_name)).upper()
    attr(model,'ObjectID',model_guid)
    attr(model,'Name',Path(output_name).stem)
    attr(model,'Code',Path(output_name).stem)
    physical=mode=='pdm'
    conceptual=mode=='cdm'
    entity_kind='Table' if physical else 'Entity'
    field_kind='Column' if physical else 'EntityAttribute'
    key_kind='Key' if physical else 'Identifier'
    rel_kind='Reference' if physical else 'Relationship'
    sym_kind='TableSymbol' if physical else 'EntitySymbol'
    link_kind='ReferenceSymbol' if physical else 'RelationshipSymbol'
    diagram=tree.xpath('//o:*[contains(local-name(),"Diagram") and @Id]',namespaces=NS)[0]
    sym_template=deepcopy(tree.xpath('//o:'+sym_kind+'[@Id]',namespaces=NS)[0])
    link_template=deepcopy(tree.xpath('//o:'+link_kind+'[@Id]',namespaces=NS)[0])
    ids=[int(n[1:]) for n in tree.xpath('//@Id') if re.fullmatch('o[0-9]+',n)]
    sequence=max(ids)+1

    def obj(kind,name=''):
        nonlocal sequence
        identity='o'+str(sequence); sequence+=1
        node=E.Element(tag('o',kind),Id=identity)
        attr(node,'ObjectID',str(uuid5(SEED,filename+'/'+kind+'/'+name+'/'+identity)).upper())
        if name:
            attr(node,'Name',name); attr(node,'Code',name)
        for field,value in [('CreationDate',STAMP),('ModificationDate',STAMP),('Creator','EurekaBank'),('Modifier','Codex')]:
            attr(node,field,value)
        return node

    # No conservar asociaciones de atributos procedentes de generaciones antiguas.
    for name in ['Tables','References','Entities','Relationships','DataItems','GeneratedModels','GenerationOrigins']:
        existing=model.find('c:'+name,NS)
        if existing is not None: model.remove(existing)
    target=model.find('c:TargetModels',NS)
    if target is not None:
        for child in list(target):
            if child.findtext('a:Code',namespaces=NS)!='MYSQL50': target.remove(child)
    symbols=collection(diagram,'Symbols')
    for child in list(symbols): symbols.remove(child)
    attr(model,'Comment','Ocho tablas, 68 columnas y nueve relaciones del taller. MySQL 8.4. DDL: 03. BDD/EUREKABANK_MASHUP.sql. Perfil visual heredado MySQL 5.0: no generar el SQL de despliegue desde ese perfil.')
    attr(model,'ModificationDate',STAMP)
    attr(model,'Modifier','Codex')
    table_nodes={}; field_ids={}; key_ids={}; symbol_ids={}
    item_registry={}
    item_nodes=collection(model,'DataItems') if conceptual else None
    for name,t in tables.items():
        node=obj(entity_kind,name); table_nodes[name]=node.get('Id')
        collection(model,'Tables' if physical else 'Entities').append(node)
        attr(node,'Comment',t['sql'])
        for f in t['fields']:
            field=obj(field_kind,f['name']); field_ids[name,f['name']]=field.get('Id')
            collection(node,'Columns' if physical else 'Attributes').append(field)
            data=field
            if conceptual:
                item_key=(f['name'],f['type'])
                if item_key not in item_registry:
                    item_registry[item_key]=obj('DataItem',f['name'])
                    # El diccionario CDM es global; nombres iguales con tipos
                    # distintos necesitan codigos internos unicos.
                    attr(item_registry[item_key],'Code',f['name']+'_'+re.sub(r'\W','_',logical_type(f['type'])))
                    item_nodes.append(item_registry[item_key])
                data=item_registry[item_key]
                ref(field,'DataItem','DataItem',data.get('Id'))
                # El nombre y tipo se obtienen del DataItem en CDM.
                for label in ['Name','Code']:
                    field.remove(field.find('a:'+label,NS))
            physical_type=f['type'] if f['type'].startswith('ENUM') else f['type'].lower()
            attr(data,'DataType',physical_type if physical else logical_type(f['type']))
            if physical and 'AUTO_INCREMENT' in f['definition']: attr(field,'Identity',1)
            numbers=re.findall(r'\d+',f['type'])
            if numbers:
                attr(data,'Length',numbers[0])
                if len(numbers)>1: attr(data,'Precision',numbers[1])
            if f['mandatory']:
                attr(field,'Column.Mandatory' if physical else ('BaseAttribute.Mandatory' if conceptual else 'LogicalAttribute.Mandatory'),1)
            default=re.search(r'\bDEFAULT\s+(.+)$',f['definition'])
            if default and physical: attr(field,'DefaultValue',default.group(1))
        for keyname,keycols in [('PK_'+name,t['pk'])]+t['unique']:
            key=obj(key_kind,keyname); key_ids[name,keycols]=key.get('Id')
            collection(node,'Keys' if physical else 'Identifiers').append(key)
            for col in keycols: ref(key,'Key.Columns' if physical else 'Identifier.Attributes',field_kind,field_ids[name,col])
            if keyname=='PK_'+name: ref(node,'PrimaryKey' if physical else 'PrimaryIdentifier',key_kind,key.get('Id'))
        if physical and t['checks']:
            attr(node,'ServerCheck',' AND '.join('('+expr+')' for _,expr in t['checks']))
        symbol=deepcopy(sym_template); symbol.set('Id',obj(sym_kind,name).get('Id'))
        symbol_ids[name]=symbol.get('Id')
        x,y=layout[name]; h=100+len(t['fields'])*27
        # LDM/CDM incluyen tipos e identificadores: requieren mas separacion.
        spacing=50 if not physical else 30
        box_width=WIDTH*40 if not physical else WIDTH*25
        box_height=(h+len(t['unique'])*27+27)*30
        attr(symbol,'Rect',f'(({x*spacing},{y*spacing}), ({x*spacing+box_width},{y*spacing+box_height}))')
        attr(symbol,'ModificationDate',STAMP)
        for old in list(symbol):
            if E.QName(old).namespace=='collection': symbol.remove(old)
        ref(symbol,'Object',entity_kind,node.get('Id')); symbols.append(symbol)

    for name,t in tables.items():
        unique_sets=[t['pk']]+[v for _,v in t['unique']]
        for fk,childcols,parent,parentcols in t['fks']:
            rel=obj(rel_kind,fk)
            collection(model,'References' if physical else 'Relationships').append(rel)
            one=childcols in unique_sets
            mandatory=all(next(f['mandatory'] for f in t['fields'] if f['name']==c) for c in childcols)
            if physical:
                attr(rel,'Cardinality','0..1' if one else '0..*')
                attr(rel,'UpdateConstraint',1); attr(rel,'DeleteConstraint',1)
                ref(rel,'ParentTable','Table',table_nodes[parent]); ref(rel,'ChildTable','Table',table_nodes[name])
                ref(rel,'ParentKey','Key',key_ids[parent,parentcols])
            else:
                attr(rel,'DominantRole','A')
                attr(rel,'Entity1ToEntity2RoleCardinality','0,1' if one else '0,n')
                attr(rel,'Entity2ToEntity1RoleCardinality','1,1' if mandatory else '0,1')
                ref(rel,'Object1','Entity',table_nodes[name]); ref(rel,'Object2','Entity',table_nodes[parent])
                if not conceptual: ref(rel,'ParentIdentifier','Identifier',key_ids[parent,parentcols])
            if not conceptual:
                for pc,cc in zip(parentcols,childcols):
                    join=obj('ReferenceJoin' if physical else 'RelationshipJoin',fk+'/'+cc)
                    collection(rel,'Joins').append(join)
                    ref(join,'Object1',field_kind,field_ids[parent,pc]); ref(join,'Object2',field_kind,field_ids[name,cc])
            symbol=deepcopy(link_template); symbol.set('Id',obj(link_kind,fk).get('Id'))
            for old in list(symbol):
                if E.QName(old).namespace=='collection': symbol.remove(old)
            x,y=layout[name]; px,py=layout[parent]
            spacing=50 if not physical else 30
            bw=WIDTH*40 if not physical else WIDTH*25
            parent_h=(127+len(tables[parent]['fields'])*27+len(tables[parent]['unique'])*27)*30
            points=[(x*spacing+bw//2,y*spacing),(px*spacing+bw//2,py*spacing+parent_h)]
            attr(symbol,'ListOfPoints','('+','.join(f'({a},{b})' for a,b in points)+')')
            attr(symbol,'Rect',f'(({min(a for a,b in points)},{min(b for a,b in points)}), ({max(a for a,b in points)+1},{max(b for a,b in points)+1}))')
            ref(symbol,'SourceSymbol',sym_kind,symbol_ids[name]); ref(symbol,'DestinationSymbol',sym_kind,symbol_ids[parent])
            ref(symbol,'Object',rel_kind,rel.get('Id')); symbols.insert(0,symbol)

    # PowerDesigner permite ocultar columnas por defecto; aqui se muestran todas.
    for option in ['DisplayPreferences','DisplayPreferencesText']:
        pref=diagram.find('a:'+option,NS)
        if pref is not None and pref.text:
            pref.text=re.sub(r'(Table.Columns._Limit|Entity.Attributes._Limit)=-?\d+',r'\1=0',pref.text)
    ids=tree.xpath('//@Id'); refs=tree.xpath('//@Ref')
    assert len(ids)==len(set(ids)), filename+' tiene Id duplicados'
    assert not set(refs)-set(ids), (filename,'Referencias sin objeto',set(refs)-set(ids))
    pi=tree.xpath('/processing-instruction("PowerDesigner")')
    if pi:
        text=pi[0].text
        for key,value in [('Objects',len(ids)),('Symbols',len(symbols)),('LastModificationDate',STAMP)]:
            text=re.sub(key+r'="[^"]*"',f'{key}="{value}"',text)
        text=re.sub(r' ID="[^"]*"',' ID="{'+model_guid+'}"',text)
        text=re.sub(r' Name="[^"]*"',' Name="'+Path(output_name).stem+'"',text)
        pi[0].text=text
    output=BASE/output_name
    tree.write(str(output),encoding='UTF-8',xml_declaration=True,pretty_print=True)
    E.parse(str(output))
    print(output_name,':',len(tables),'objetos de datos,',sum(len(t['fks']) for t in tables.values()),'relaciones; referencias XML verificadas')
    return model_guid


published={}
for file,mode,name in [('MER_EUREKABANK FISICO.pdm','pdm','MER_EUREKABANK_TALLER_FISICO.pdm'),('MER_EUREKABANK LOGICO.ldm','ldm','MER_EUREKABANK_TALLER_LOGICO.ldm'),('MER_EUREKABANK.cdm','cdm','MER_EUREKABANK_TALLER_CONCEPTUAL.cdm')]:
    published[mode]=(name,rebuild(file,mode,name))
project_path=BASE/'01_MER.prj'
project_backup=BASE/'respaldo_pre_mashup/01_MER.prj'
if not project_backup.exists(): project_backup.write_bytes(project_path.read_bytes())
project=E.parse(str(project_path))
for document in project.xpath('//o:ModelDocument[@Id]',namespaces=NS):
    extension=document.findtext('a:Extension',namespaces=NS)
    if extension in published:
        name,guid=published[extension]
        attr(document,'Name',Path(name).stem); attr(document,'Code',Path(name).stem)
        attr(document,'Location','file:///%[PRJ_ROOT_DIR]%/'+name)
        attr(document,'ModelDocument.ModelID',guid)
project.write(str(project_path),encoding='UTF-8',xml_declaration=True,pretty_print=True)

# Vista de consulta sin dependencias de red ni servidor.
svg=['<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 2320 2140" font-family="Arial, sans-serif" role="img" aria-label="MER EurekaBank Mashup">',
 '<defs><marker id="arrow" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0 0L8 4L0 8" fill="#64748b"/></marker></defs>',
 '<rect width="2320" height="2140" fill="#f3f6fa"/>']
for name,t in tables.items():
    x,y=layout[name]
    for i,(fk,cc,parent,pc) in enumerate(t['fks']):
        px,py=layout[parent]; ph=100+len(tables[parent]['fields'])*27
        if py<y:
            sx,sy=x+WIDTH/2,y; ex,ey=px+WIDTH/2,py+ph
        else:
            sx,sy=x,y+65+i*12; ex,ey=px+WIDTH,py+65
        mid=(sy+ey)/2
        svg.append(f'<path class="edge" data-from="{name}" data-to="{parent}" d="M{sx},{sy} C{sx},{mid} {ex},{mid} {ex},{ey}" fill="none" stroke="#94a3b8" stroke-width="3" marker-end="url(#arrow)"><title>{fk}: {name}({", ".join(cc)}) → {parent}({", ".join(pc)})</title></path>')
for name,t in tables.items():
    x,y=layout[name]; h=100+len(t['fields'])*27
    color='#0369a1' if name=='agencias' else '#0f766e' if name in ['pagos','establecimientos','codigos_qr'] else '#334155'
    fks={c for _,cs,_,_ in t['fks'] for c in cs}
    svg.append(f'<g class="entity" data-name="{name}" tabindex="0"><rect x="{x}" y="{y}" width="{WIDTH}" height="{h}" rx="12" fill="white" stroke="#cbd5e1" stroke-width="2"/><path d="M{x+12},{y}H{x+WIDTH-12}Q{x+WIDTH},{y} {x+WIDTH},{y+12}V{y+55}H{x}V{y+12}Q{x},{y} {x+12},{y}" fill="{color}"/><text x="{x+20}" y="{y+36}" fill="white" font-size="23" font-weight="700">{name}</text>')
    for i,f in enumerate(t['fields']):
        yy=y+89+i*27
        flags=('PK ' if f['name'] in t['pk'] else '')+('FK' if f['name'] in fks else '')
        svg.append(f'<text x="{x+14}" y="{yy}" font-size="14" fill="#0369a1">{flags}</text><text x="{x+77}" y="{yy}" font-size="16" fill="#172033">{f["name"]}</text><text x="{x+WIDTH-12}" y="{yy}" font-size="14" fill="#64748b" text-anchor="end">{f["type"]}{" *" if f["mandatory"] else ""}</text>')
    svg.append('</g>')
svg.append('</svg>')
svg=''.join(svg)
(BASE/'MER_EUREKABANK_MASHUP.svg').write_text(svg,encoding='utf-8')
data=json.dumps(tables,ensure_ascii=False).replace('</','<\\/')
html='''<!doctype html><html lang="es"><meta charset="utf-8"><title>MER EurekaBank Mashup</title>
<style>*{box-sizing:border-box}body{margin:0;font:15px system-ui;color:#172033;background:#f3f6fa}header{padding:17px 24px;background:#102b43;color:white;display:flex;align-items:center;gap:20px}h1{font-size:21px;margin:0}header span{color:#bdd2e2}button,select{padding:8px 12px;border:1px solid #cbd5e1;border-radius:6px;background:white;color:#172033;cursor:pointer}main{display:grid;grid-template-columns:minmax(0,1fr) 360px;height:calc(100vh - 72px)}#viewport{overflow:auto;position:relative}#canvas{width:1550px;transform-origin:0 0}svg{width:100%;height:auto;font-family:Consolas,monospace}.entity{cursor:pointer}.entity:hover>rect,.entity.selected>rect{stroke:#0284c7;stroke-width:5}.muted{opacity:.13}.edge.active{stroke:#0284c7;stroke-width:5}aside{padding:22px;overflow:auto;border-left:1px solid #cbd5e1;background:white}aside h2{margin-top:0}pre{white-space:pre-wrap;overflow-wrap:anywhere;font-size:12px;line-height:1.6}small{color:#536579}#zoom{min-width:70px}details{margin-top:20px}@media(max-width:800px){main{grid-template-columns:1fr}aside{height:300px}header{flex-wrap:wrap}}</style>
<header><h1>MER EurekaBank Mashup</h1><span>8 tablas · 68 columnas · MySQL 8.4</span><button id="minus">−</button><button id="plus">+</button><button id="reset">Ajustar</button><span id="zoom"></span><select id="table"><option value="">Todas las relaciones</option></select></header>
<main><div id="viewport"><div id="canvas">SVG</div></div><aside><h2 id="title">Modelo actualizado</h2><p id="intro">Selecciona una tabla para resaltar sus relaciones y consultar su definición SQL. PK = clave primaria; FK = clave foránea; * = obligatorio.</p><p><b>Agencias:</b> agencias contiene exactamente los campos del taller, incluido nombre, ubicación y estado.</p><p><b>Pagos:</b> clientes, cuentas, establecimientos y codigos_qr se relacionan con pagos como define el taller. El servicio Java debe validar titularidad, moneda, estados y atomicidad.</p><small>Datos ficticios de Pichincha. Sin tablas auxiliares, vistas ni campos adicionales. QR conservado.</small><details open><summary>Definición SQL</summary><pre id="sql">Selecciona una tabla.</pre></details></aside></main>
<script>const tables=DATA;const select=document.getElementById('table'),canvas=document.getElementById('canvas'),viewport=document.getElementById('viewport');Object.keys(tables).forEach(n=>select.add(new Option(n,n)));let scale=.5;function zoom(s){scale=Math.min(1.7,Math.max(.2,s));canvas.style.width=2320*scale+'px';document.getElementById('zoom').textContent=Math.round(scale*100)+'%'}document.getElementById('plus').onclick=()=>zoom(scale+.15);document.getElementById('minus').onclick=()=>zoom(scale-.15);document.getElementById('reset').onclick=()=>zoom(viewport.clientWidth/2320);function focus(n){select.value=n;let related=new Set([n]);document.querySelectorAll('.edge').forEach(e=>{const hit=e.dataset.from===n||e.dataset.to===n;if(hit){related.add(e.dataset.from);related.add(e.dataset.to)}e.classList.toggle('active',!!n&&hit);e.classList.toggle('muted',!!n&&!hit)});document.querySelectorAll('.entity').forEach(e=>{e.classList.toggle('selected',e.dataset.name===n);e.classList.toggle('muted',!!n&&!related.has(e.dataset.name))});document.getElementById('title').textContent=n||'Modelo actualizado';document.getElementById('sql').textContent=n?tables[n].sql:'Selecciona una tabla.'}select.onchange=()=>focus(select.value);document.querySelectorAll('.entity').forEach(e=>{e.onclick=()=>focus(e.dataset.name);e.onkeydown=k=>{if(k.key==='Enter')focus(e.dataset.name)}});zoom(viewport.clientWidth/2320);</script></html>'''.replace('SVG',svg).replace('DATA',data)
(BASE/'MER_EUREKABANK_MASHUP.html').write_text(html,encoding='utf-8')
print('Vista HTML y SVG actualizadas desde el mismo esquema SQL.')
