"""Comprueba que los tres modelos publicados representan el DDL del taller."""
from pathlib import Path
import json
import re
from lxml import etree as E

ROOT=Path(__file__).resolve().parents[2]
BASE=ROOT/'02. MER'
spec=json.loads((ROOT/'03. BDD/especificacion_taller.json').read_text(encoding='utf-8'))
ns={'a':'attribute','c':'collection','o':'object'}


def generic_type(typ):
    if typ.startswith('VARCHAR'): return 'VA'+re.search(r'\d+',typ).group()
    if typ.startswith('CHAR'): return 'A'+re.search(r'\d+',typ).group()
    if typ.startswith('DECIMAL'): return 'DC'+typ[8:-1]
    if typ.startswith('ENUM'): return 'VA'+str(max(len(x) for x in re.findall(r"'([^']*)'",typ)))
    return {'BIGINT':'LI','TIMESTAMP':'DT','DATETIME':'DT','BOOLEAN':'BL'}[typ]


project=E.parse(str(BASE/'01_MER.prj'))
for suffix,filename in [('pdm','MER_EUREKABANK_TALLER_FISICO.pdm'),('ldm','MER_EUREKABANK_TALLER_LOGICO.ldm'),('cdm','MER_EUREKABANK_TALLER_CONCEPTUAL.cdm')]:
    tree=E.parse(str(BASE/filename))
    model=tree.xpath('//o:Model[@Id]',namespaces=ns)[0]
    all_ids=tree.xpath('//@Id')
    assert len(all_ids)==len(set(all_ids)), filename+' tiene identificadores XML duplicados'
    assert not set(tree.xpath('//@Ref'))-set(all_ids), filename+' tiene referencias sin destino'
    kind='Table' if suffix=='pdm' else 'Entity'
    column_kind='Column' if suffix=='pdm' else 'EntityAttribute'
    table_nodes=tree.xpath('//o:'+kind+'[@Id]',namespaces=ns)
    tables={n.findtext('a:Code',namespaces=ns):n for n in table_nodes}
    assert set(tables)==set(spec), filename+' contiene tablas distintas del taller'
    items={n.get('Id'):n for n in tree.xpath('//o:DataItem[@Id]',namespaces=ns)}
    codes=[n.findtext('a:Code',namespaces=ns) for n in items.values()]
    assert len(codes)==len(set(codes)), 'Codigos de DataItem duplicados en CDM'
    total=0
    for name,t in spec.items():
        nodes=tables[name].xpath('./c:'+('Columns' if suffix=='pdm' else 'Attributes')+'/o:'+column_kind+'[@Id]',namespaces=ns)
        resolved={}
        for node in nodes:
            data=node
            if suffix=='cdm':
                data=items[node.xpath('./c:DataItem/o:DataItem/@Ref',namespaces=ns)[0]]
            column=data.findtext('a:Name',namespaces=ns)
            resolved[column]=(node,data)
        assert set(resolved)=={f['name'] for f in t['fields']}, (filename,name,'columnas distintas')
        total+=len(nodes)
        for f in t['fields']:
            node,data=resolved[f['name']]
            typ=data.findtext('a:DataType',namespaces=ns)
            expected=(f['type'] if f['type'].startswith('ENUM') else f['type'].lower()) if suffix=='pdm' else generic_type(f['type'])
            assert typ==expected,(filename,name,f['name'],'tipo',typ,expected)
            if suffix=='pdm':
                assert (node.findtext('a:Identity',namespaces=ns)=='1')==('AUTO_INCREMENT' in f['definition'])
    assert total==68
    relations=tree.xpath('//o:'+('Reference' if suffix=='pdm' else 'Relationship')+'[@Id]',namespaces=ns)
    assert {n.findtext('a:Code',namespaces=ns) for n in relations}=={f[0] for t in spec.values() for f in t['fks']}
    documents=project.xpath('//o:ModelDocument[a:Extension="'+suffix+'"]',namespaces=ns)
    assert len(documents)==1
    assert documents[0].findtext('a:Location',namespaces=ns).endswith('/'+filename)
    assert documents[0].findtext('a:ModelDocument.ModelID',namespaces=ns)==model.findtext('a:ObjectID',namespaces=ns)
    print(filename+': 8 tablas, 68 columnas y 9 relaciones; proyecto y XML coherentes.')

html=(BASE/'MER_EUREKABANK_MASHUP.html').read_text(encoding='utf-8')
assert len(re.findall(r'class="entity" data-name=',html))==8
assert '13 tablas' not in html and 'CONTROL_CARGA' not in html and 'TASA_CAMBIO' not in html
assert '8 tablas' in html
print('Vista HTML: ocho tablas y sin elementos eliminados.')
