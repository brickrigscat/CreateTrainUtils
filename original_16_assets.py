"""Replace only vanilla artwork in the 1.6 additions. Preserve custom geometry/art.
Uses ImageMagick for atlas extraction and nearest-neighbor texture sizing.
"""
from pathlib import Path
import subprocess,json
r=Path(__file__).parent;a=r/'src/main/resources/assets/trainutils';art=r/'artwork/original-1.6.2'
def write(p,d):p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(d,indent=2)+'\n')
def cut(src,col,row,cols,rows,out,size=32,cutout=True):
 w,h=map(int,subprocess.check_output(['magick','identify','-format','%w %h',str(src)],text=True).split());x=col*w//cols;y=row*h//rows;ww=(col+1)*w//cols-x;hh=(row+1)*h//rows-y
 args=['magick',str(src),'-crop',f'{ww}x{hh}+{x}+{y}','+repage','-filter','point','-resize',f'{size}x{size}!']
 if cutout:args+=['-channel','A','-threshold','60%','+channel']
 subprocess.run(args+[str(out)],check=True)
plants=['wild_grass','wild_fern','clover_patch','lavender_patch','maple_sapling','ginkgo_sapling','willow_sapling','terra_emblem']
for i,n in enumerate(plants):
 folder='item' if n=='terra_emblem' else 'block';cut(art/'flora-atlas.png',i%4,i//4,4,2,a/'textures'/folder/(n+('' if n=='terra_emblem' else '_original')+'.png'),64 if n=='terra_emblem' else 32)
 if n=='terra_emblem':write(a/'models/item'/f'{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':'trainutils:item/'+n}})
 else:
  write(a/'models/block'/f'{n}.json',{'parent':'minecraft:block/cross','render_type':'minecraft:cutout','textures':{'cross':'trainutils:block/'+n+'_original'}})
  write(a/'models/item'/f'{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':'trainutils:block/'+n+'_original'}})
materials=['painted_metal_original','clay_original','glass_original','maple_end_original','ginkgo_end_original','willow_end_original']
for i,n in enumerate(materials):cut(art/'material-atlas.png',i%3,i//3,3,2,a/'textures/block'/f'{n}.png',32,cutout=i==2)
ids={s['block'] for s in json.loads((r/'restored-scene-manifest.json').read_text())}
count=0
for p in (a/'models').rglob('*.json'):
 n=p.stem
 if n not in ids and not any(n.startswith(i+'_') for i in ids):continue
 d=json.loads(p.read_text());tinted=set();changed=False
 for key,t in list(d.get('textures',{}).items()):
  if t=='minecraft:block/glass':d['textures'][key]='trainutils:block/glass_original';changed=True
  elif t.endswith('_terracotta') and t.startswith('minecraft:'):d['textures'][key]='trainutils:block/clay_original';tinted.add(key);changed=True
  elif t.endswith('_concrete') and t.startswith('minecraft:'):d['textures'][key]='trainutils:block/painted_metal_original';tinted.add(key);changed=True
  elif t=='minecraft:block/oak_log_top':d['textures'][key]='trainutils:block/'+n.split('_')[0]+'_end_original';changed=True
 for el in d.get('elements',[]):
  for face in el.get('faces',{}).values():
   if face.get('texture','').removeprefix('#') in tinted:face['tintindex']=0
 if changed:write(p,d);count+=1
lang=json.loads((a/'lang/en_us.json').read_text());lang['item.trainutils.terra_emblem']='Train Utils: Terra';write(a/'lang/en_us.json',lang)
print('Original sprites installed; replaced vanilla material references in',count,'models.')
