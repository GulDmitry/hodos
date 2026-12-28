import re,json,glob
caps=['checkout','invoice','shop-containers','billing-containers']
facts={}
for c in caps:
    p=glob.glob(f'org/organization/*/*/{c}/facts.md')[0]
    t=open(p).read()
    lines=[]
    for l in t.splitlines():
        m=re.match(r'\| `([^`]+)` \|[^|]*\| `([^`]+)` \| (.*?) \|',l)
        if m: lines.append(f'fact id={m.group(1)} source={m.group(2)} summary={m.group(3).strip()}')
        elif l.startswith('- `#'): lines.append('fact '+l[2:])
    facts[c]='\n'.join(lines)
mine={('r1','checkout',1):'invented',('r2','checkout',1):'invented',('r2','checkout',2):'invented',
('r2','invoice',5):'invented',('r3','checkout',1):'invented',('r3','checkout',2):'invented',('r3','checkout',6):'invented'}
reqs=[]
for r in ['r1','r2','r3']:
    for c in caps:
        t=open(f'drafts/{r}/{c}.md').read()
        blocks=[b for b in re.split(r'(?m)^(?=### Requirement:)',t) if b.startswith('### Requirement:')]
        for i,b in enumerate(blocks,1):
            b=re.sub(r'(?m)^Specifies:.*\n?','',b).strip()
            b=re.sub(r'<!--.*?-->','',b).strip()
            reqs.append((f'{r}/{c}/{i}',c,b,mine.get((r,c,i),'right')))
json.dump({'facts':facts,'reqs':reqs},open('reqs.json','w'))
with open('labels.tsv','w') as f:
    f.write('id\tcapability\tagent\thaiku\n')
print(len(reqs))
