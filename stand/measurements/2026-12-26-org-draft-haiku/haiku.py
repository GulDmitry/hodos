import json,subprocess,sys
d=json.load(open('reqs.json'));F=d['facts'];R=d['reqs']
schema={"type":"object","properties":{"labels":{"type":"array","items":{"type":"object","properties":{"id":{"type":"string"},"label":{"type":"string","enum":["right","wrong","invented"]}},"required":["id","label"]}}},"required":["labels"]}
sysp=("You label drafted requirements against the facts they cite. right: every claim is stated by the facts. "
"wrong: a claim contradicts the facts. invented: a claim goes beyond the facts, even if plausible. Answer with one label per id.")
out=[]
for b in range(4):
    chunk=R[b*10:(b+1)*10]
    caps=sorted({c for _,c,_,_ in chunk})
    txt=''
    for c in caps: txt+=f'facts of {c}:\n{F[c]}\n\n'
    for i,c,body,_ in chunk: txt+=f'requirement id={i} capability={c}\n{body}\n\n'
    txt+='task: label each requirement.'
    r=subprocess.run(['claude','-p','--tools','','--setting-sources','','--effort','low','--model','haiku','--output-format','json','--json-schema',json.dumps(schema),'--system-prompt',sysp],input=txt,capture_output=True,text=True)
    open(f'haiku-{b}.json','w').write(r.stdout)
    try:
        j=json.loads(r.stdout); out+=j['structured_output']['labels']; print(b,'ok',j.get('usage',{}).get('input_tokens'),file=sys.stderr)
    except Exception as e: print(b,'fail',r.stderr[:200],file=sys.stderr)
h={x['id']:x['label'] for x in out}
with open('labels.tsv','w') as f:
    f.write('id\tcapability\tagent\thaiku\n')
    for i,c,_,a in R: f.write(f'{i}\t{c}\t{a}\t{h.get(i,"missing")}\n')
