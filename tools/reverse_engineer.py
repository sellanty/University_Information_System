#!/usr/bin/env python3
"""Учебный Java-to-UML: извлечение классов, полей и публичных операций из Java."""
from pathlib import Path
import re
ROOT=Path(__file__).resolve().parents[1]
SRC=ROOT/'src/main/java'
OUT=ROOT/'models/reverse-engineered/reverse-from-java.puml'

def find_symbols(text):
    m=re.search(r'\bpublic\s+(?:(?:final|abstract)\s+)?(class|enum|record)\s+(\w+)',text)
    if not m:return None
    kind,name=m.groups()
    fields=[]
    for match in re.finditer(r'^\s*private\s+(?:final\s+)?([^;=\n]+?)\s+([A-Za-z_]\w*)\s*(?:[;=])',text,re.MULTILINE):
        data_type,field_name=match.groups()
        fields.append((field_name,data_type.strip()))
    methods=[]
    for method in re.finditer(r'\bpublic\s+(?:(?:static|final)\s+)*([\w<>?,. ]+)\s+(\w+)\s*\(([^()]*)\)\s*(?:\{|;)',text,re.MULTILINE):
        type_name,method_name,params=method.groups()
        if method_name!=name:methods.append((method_name,' '.join(params.split()),' '.join(type_name.split())))
    if kind=='record':
        fields=[]
        match=re.search(r'\brecord\s+'+re.escape(name)+r'\s*\((.*?)\)\s*\{',text,re.DOTALL)
        if match:
            for param in match.group(1).split(','):
                toks=param.strip().split()
                if len(toks)>=2:fields.append((toks[-1],' '.join(toks[:-1])))
    if kind=='enum':
        enum_body=text.split('{',1)[1].split('}',1)[0].split(';',1)[0]
        fields=[(x.strip(),'enum value') for x in enum_body.split(',') if x.strip()]
    return kind,name,fields,methods

def main():
    classes=[result for path in sorted(SRC.rglob('*.java')) if (result:=find_symbols(path.read_text(encoding='utf-8')))]
    names={name for _,name,_,_ in classes}
    lines=['@startuml','skinparam defaultFontName "DejaVu Sans"','skinparam classAttributeIconSize 0','title Java → UML: автоматически восстановленная структура']
    for kind,name,fields,methods in classes:
        lines.append(('enum' if kind=='enum' else 'class')+' '+name+(' <<record>>' if kind=='record' else '')+' {')
        for field,type_name in fields:
            lines.append('  '+field if kind=='enum' else f'  - {field} : {type_name}')
        for method,args,return_type in methods:lines.append(f'  + {method}({args}) : {return_type}')
        lines.append('}')
    links=set()
    for _,name,fields,methods in classes:
        payload=' '.join(t for _,t in fields)+' '+' '.join(ret for _,_,ret in methods)
        for other in names:
            if other!=name and re.search(r'\b'+re.escape(other)+r'\b',payload):links.add((name,other))
    for src,dst in sorted(links):lines.append(f'{src} ..> {dst}')
    lines.append('@enduml')
    OUT.parent.mkdir(parents=True,exist_ok=True)
    OUT.write_text('\n'.join(lines)+'\n',encoding='utf-8')
    print(f'Java → UML: {len(classes)} типов, {len(links)} зависимостей; файл {OUT.relative_to(ROOT)}')
if __name__=='__main__':main()
