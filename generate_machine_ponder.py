from pathlib import Path
import json,shutil
p=Path(__file__).parent;a=p/'src/main/resources/assets/trainutils';lang=json.loads((a/'lang/en_us.json').read_text());reg=[];sceneids=[]
for row in json.loads((p/'machine-scenes.json').read_text()):
 n=row['item'];groups=[[t] for t in row['texts']] if n=='shaft_signal' else [row['texts']]
 for i,lines in enumerate(groups):
  sid='machine_'+n+('_'+str(i+1) if len(groups)>1 else '');title=row['title']+(f' — {i+1}/5' if len(groups)>1 else '')
  if len(groups)>1:shutil.copy2(a/'ponder'/f'machine_{n}.nbt',a/'ponder'/f'{sid}.nbt')
  lang[f'trainutils.ponder.{sid}.header']=title
  for j,t in enumerate(lines,1):lang[f'trainutils.ponder.{sid}.text_{j}']=t
  reg.append(f'h.addStoryBoard(TrainUtils.id("{n}"),"{sid}",(s,u)->page(s,u,"{n}","{sid}",{json.dumps(title)},new String[]{{'+','.join(json.dumps(t) for t in lines)+f'}},{i}));')
  sceneids.append(sid)
f=p/'src/main/java/dev/dylan/trainutils/client/MachinePonder.java';f.write_text((p/'MachinePonder.template').read_text().replace('/*REG*/','\n'.join(reg)))
(a/'lang/en_us.json').write_text(json.dumps(lang,indent=2));(p/'machine-scene-ids.json').write_text(json.dumps(sceneids,indent=2))
f=p/'src/main/java/dev/dylan/trainutils/client/TrainUtilsPonder.java';f.write_text(f.read_text() if 'MachinePonder.register(h);' in f.read_text() else f.read_text().replace('ExpansionPonder.register(h);','MachinePonder.register(h);ExpansionPonder.register(h);'))
