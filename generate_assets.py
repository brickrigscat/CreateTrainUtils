"""Deterministic original pixel textures, detailed voxel models and Ponder NBT."""
from pathlib import Path
from PIL import Image,ImageDraw
import random,json,gzip,struct
R=Path(__file__).parent/'src/main/resources'; A=R/'assets/trainutils'
def js(path,data):
 p=A/path;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(data,indent=2))
def texture(name,color,kind='metal'):
 im=Image.new('RGBA',(32,32)); px=im.load();rng=random.Random(name)
 for y in range(32):
  for x in range(32):
   v=rng.choice([-6,-3,0,0,2,4]);px[x,y]=tuple(max(0,min(255,c+v)) for c in color)+(255,)
 d=ImageDraw.Draw(im)
 d.rectangle((0,0,31,31),outline=tuple(int(c*.55) for c in color));d.line((1,1,30,1),fill=tuple(min(255,int(c*1.3)) for c in color));d.line((1,1,1,30),fill=tuple(min(255,int(c*1.2)) for c in color))
 if kind=='metal':
  for x,y in [(3,3),(28,3),(3,28),(28,28)]:
   d.rectangle((x-1,y-1,x+1,y+1),fill='#303638');d.point((x-1,y-1),fill='#e2cca0')
 elif kind=='vent':
  for y in range(6,27,5): d.rectangle((5,y,26,y+1),fill='#19282b');d.line((5,y+2,26,y+2),fill='#728078')
 elif kind=='port':
  d.rectangle((3,5,28,26),fill='#151e23',outline='#d2a15b');d.rectangle((6,9,25,12),fill='#080e10');d.line((7,13,24,13),fill='#c18451')
  for x in range(8,24,3):d.line((x,10,x,11),fill='#e7c56f')
  d.arc((10,16,21,27),190,350,fill='#58cbb0',width=2);d.arc((13,18,18,23),190,350,fill='#58cbb0')
 elif kind=='stripe':
  for x in range(-32,64,12):d.polygon([(x,0),(x+6,0),(x+38,32),(x+32,32)],fill='#303538')
 p=A/'textures/block'/f'{name}.png';p.parent.mkdir(parents=True,exist_ok=True);im.save(p)
for n,c,k in [('iron',(65,77,79),'metal'),('brass',(171,132,66),'metal'),('copper',(176,103,63),'metal'),('casing',(72,101,94),'metal'),('vent',(67,82,82),'vent'),('port',(137,88,53),'port'),('hazard',(213,171,62),'stripe'),('green',(48,214,159),'light'),('amber',(244,160,52),'light'),('red',(177,58,50),'light')]:texture(n,c,k)
def box(a,b,tex,faces=None):
 return {'from':a,'to':b,'faces':{d:{'texture':'#'+(faces or {}).get(d,tex),'uv':[0,0,16,16]} for d in ['north','south','east','west','up','down']}}
def model(elements):return {'ambientocclusion':True,'textures':{n:'trainutils:block/'+n for n in ['iron','brass','copper','casing','vent','port','hazard','green','amber','red','railway_sign']}|{'particle':'trainutils:block/casing'},'elements':elements,'display':{'gui':{'rotation':[30,225,0],'translation':[0,0,0],'scale':[.62,.62,.62]},'fixed':{'rotation':[0,180,0],'scale':[.5,.5,.5]},'ground':{'translation':[0,3,0],'scale':[.3,.3,.3]},'firstperson_righthand':{'rotation':[0,45,0],'scale':[.4,.4,.4]},'thirdperson_righthand':{'rotation':[75,45,0],'translation':[0,2.5,0],'scale':[.375,.375,.375]}}}
# Readable original railway utilities sign (TU + rail glyph).
im=Image.new('RGBA',(32,32),'#dbc58b');d=ImageDraw.Draw(im);d.rectangle((0,0,31,31),outline='#54452f',width=2)
for ox,rows in [(6,['11111','00100','00100','00100','00100']),(18,['10001','10001','10001','10001','01110'])]:
 for yy,row in enumerate(rows):
  for xx,c in enumerate(row):
   if c=='1':d.rectangle((ox+xx,7+yy*2,ox+xx,8+yy*2),fill='#304943')
d.line((6,24,25,24),fill='#304943',width=2);d.line((6,27,25,27),fill='#304943',width=2)
for x in range(8,26,5):d.line((x,22,x,29),fill='#304943')
im.save(A/'textures/block/railway_sign.png')
for insert in [False,True]:
 for power in [False,True]:
  es=[box([1,0,1],[15,2,15],'iron'),box([2,2,3],[14,13,14],'casing',{'east':'vent','west':'vent'}),box([1,13,2],[15,15,15],'brass'),box([3,3,1],[13,12,3],'copper',{'north':'port'}),box([4,4,.5],[12,5,1],'iron'),box([5,10,.4],[11,11,1],'green' if power else 'red'),box([3,15,4],[13,16,12],'iron')]
  for x in [2,13]:
   for z in [2,13]:es.append(box([x,2,z],[x+1,13,z+1],'brass'))
  if insert:es += [box([4,6,0],[12,7,1],'iron'),box([4,7,0],[5,9,1],'brass'),box([11,7,0],[12,9,1],'brass')]
  else:es.append(box([6,6,0],[10,9,.5],'copper'))
  js(Path('models/block')/f'reader_{int(insert)}_{int(power)}.json',model(es))
variants={}
for f,r in [('north',0),('east',90),('south',180),('west',270)]:
 for ins in [False,True]:
  for power in [False,True]:variants[f'facing={f},insert={str(ins).lower()},powered={str(power).lower()}']={'model':f'trainutils:block/reader_{int(ins)}_{int(power)}','y':r}
js(Path('blockstates/stj_reader.json'),{'variants':variants})
# Wall-fixed motor casing, axle, and independent vertical-plane rotor.
rotor=[box([5.5,5.5,4],[10.5,10.5,7],'brass'),box([6.5,6.5,3.5],[9.5,9.5,4],'copper')]
for angle in [-45,45]:
 e=box([1,7.25,5],[15,8.75,6.5],'iron');e['rotation']={'origin':[8,8,6],'axis':'z','angle':angle};rotor.append(e)
 for x in [1,13]:
  e=box([x,7,4.75],[x+2,9,6.75],'brass');e['rotation']={'origin':[8,8,6],'axis':'z','angle':angle};rotor.append(e)
js(Path('models/block/turn_tenba_rotor.json'),model(rotor))
for opened in [False,True]:
 es=[box([3,1,14],[13,15,16],'iron'),box([4,2,11],[12,14,14],'casing'),box([3.5,13,10.5],[12.5,15,14.5],'brass'),box([5,4,10],[11,12,11],'vent'),box([6,6,7],[10,10,11],'copper'),box([6.5,6.5,6],[9.5,9.5,7],'iron'),box([6,12,10.5],[10,13,11],'green' if opened else 'red')]
 for x in [3.5,11.5]:
  for y in [1.5,13.5]:es.append(box([x,y,13.5],[x+1,y+1,14],'copper'))
 js(Path('models/block')/('turn_tenba_open.json' if opened else 'turn_tenba.json'),model(es))
 if not opened:js(Path('models/item/turn_tenba.json'),model(es+rotor))
js(Path('models/block/empty.json'),{'textures':{'particle':'trainutils:block/casing'},'elements':[]})
js(Path('blockstates/turn_tenba.json'),{'variants':{'':{'model':'trainutils:block/empty'}}})
js(Path('models/item/stj_reader.json'),{'parent':'trainutils:block/reader_0_0'})

# Ticket kiosk: raised screen, copper payment slot, ticket chute and brass corner guards.
for name in ['ticket_machine','announcement_speaker']:
 for on in [False,True]:
  if name=='ticket_machine':
   es=[box([1,0,1],[15,2,15],'iron'),box([2,2,3],[14,14,14],'casing'),box([1.5,14,2],[14.5,16,15],'brass'),box([3,8,1.5],[13,13,3],'brass'),box([4,9,1],[12,12,1.5],'green'),box([4,4,1],[12,7,3],'copper'),box([5,5,.75],[11,6,1],'iron'),box([8,7,1],[11,8,2],'port'),box([3,2,0],[13,3,3],'iron'),box([4,3,1],[12,3.5,2.5],'railway_sign')]
   for x in [2,13]:es.append(box([x,2,2],[x+1,14,3],'brass'))
  else:
   es=[box([3,0,5],[13,2,14],'iron'),box([4,2,9],[12,14,15],'casing'),box([3,13,8],[13,15,15],'brass'),box([6,5,5],[10,11,10],'copper'),box([4,3,3],[12,13,6],'iron'),box([2,1,1],[14,3,4],'brass'),box([2,13,1],[14,15,4],'brass'),box([1,3,1],[3,13,4],'brass'),box([13,3,1],[15,13,4],'brass'),box([3,3,2],[13,13,3],'iron'),box([10,14,7],[12,15,8],'green' if on else 'red')]
   for y in range(4,13,2):es.append(box([3,y,.75],[13,y+.5,2],'copper'))
  js(Path('models/block')/f'{name}_{int(on)}.json',model(es))
 variants={}
 for facing,angle in [('north',0),('east',90),('south',180),('west',270)]:
  for on in [False,True]:variants[f'facing={facing},powered={str(on).lower()}']={'model':f'trainutils:block/{name}_{int(on)}','y':angle}
 js(Path('blockstates')/(name+'.json'),{'variants':variants})
 js(Path('models/item')/(name+'.json'),{'parent':f'trainutils:block/{name}_0'})
# Original handheld inspector: grip, copper frame, scanning lens and status display.
es=[box([6,1,6],[10,7,10],'iron'),box([5,5,5],[11,8,11],'copper'),box([3,7,5],[13,15,11],'brass'),box([4,8,4.5],[12,14,5],'casing'),box([5,10,4],[11,13,4.5],'green'),box([5,8,4],[7,9,4.5],'copper'),box([9,8,4],[11,9,4.5],'iron'),box([5,15,6],[11,16,10],'iron'),box([6,15.5,5.5],[10,16,6],'green')]
js(Path('models/item/ticket_checker.json'),model(es))
# STJ is a layered, bevelled physical ticket/token, not a stock item retexture.
es=[box([2,3,7],[14,12,9],'brass'),box([3,4,6.8],[13,11,7],'casing'),box([4,5,6.5],[7,9,6.8],'copper'),box([8,5,6.5],[12,6,6.8],'green'),box([8,7,6.5],[12,8,6.8],'iron'),box([8,9,6.5],[11,10,6.8],'brass')]
js(Path('models/item/stj.json'),model(es))
es=[box([1,1,3],[15,3,13],'iron'),box([2,4,5],[10,9,11],'casing'),box([3,9,7],[5,13,9],'copper'),box([10,3,4],[15,12,12],'brass'),box([10,12,3],[16,13,13],'iron'),box([11,8,3.8],[14,11,4],'green'),box([2,7,3],[9,11,4],'brass'),box([3,7.5,2.8],[8,10.5,3],'railway_sign')]
for x in [3,7,12]:
 for z in [3,11]:es.append(box([x-1,1,z],[x+1,5,z+2],'copper'))
js(Path('models/item/railway_emblem.json'),model(es))
# Original sprite reference sheets also supplied alongside voxel item models.
for n in ['stj','railway_emblem']:
 im=Image.new('RGBA',(32,32));d=ImageDraw.Draw(im)
 if n=='stj':
  d.rounded_rectangle((3,7,28,24),2,fill='#b68e4c',outline='#f5d694');d.rectangle((6,10,25,21),fill='#3c6057');d.rectangle((8,12,12,18),fill='#cb915c');d.line((16,12,23,12),fill='#68e9b1',width=2);d.line((16,16,23,16),fill='#cfb571')
 else:
  d.ellipse((1,1,30,30),fill='#2e4647',outline='#c6a05b');d.rectangle((4,14,22,22),fill='#6c8d74');d.rectangle((20,8,27,23),fill='#b58b4c');d.rectangle((7,9,10,15),fill='#bc7855');d.rectangle((18,6,28,9),fill='#454d4e')
  for x in [8,16,24]:d.ellipse((x-3,21,x+3,27),fill='#292e33',outline='#c4a263')
  d.rectangle((3,8,16,13),fill='#d8c48a');d.text((4,7),'TU',fill='#303939')
 dest=A/'textures/item'/f'{n}.png';dest.parent.mkdir(parents=True,exist_ok=True);im.save(dest)
lang={'itemGroup.trainutils':'Create: Train Utils','block.trainutils.stj_reader':'STJ Reader','block.trainutils.turn_tenba':'Turn Tenba','item.trainutils.stj':'STJ','item.trainutils.railway_emblem':'Railway Utilities Emblem','message.trainutils.tap':'STJ mode: TAP','message.trainutils.insert':'STJ mode: INSERT','message.trainutils.port':'Use the copper port on the front.','tooltip.trainutils.reader':'TAP: keep STJ • INSERT: consumes 1 • Wrench switches modes • Pulse: 2 seconds','tooltip.trainutils.stj':'TAP keeps it. INSERT consumes it. Cats seem very interested…'}
lang.update({'item.trainutils.ticket_checker':'Ticket Checker','tooltip.trainutils.ticket_checker':'Use on a player: checks both hands for STJ. Takes nothing.','block.trainutils.ticket_machine':'STJ Ticket Machine','block.trainutils.announcement_speaker':'Announcement Speaker'})
# Ponder requires baked language entries outside its editing mode.
import re
source=(Path(__file__).parent/'src/main/java/dev/dylan/trainutils/client/TrainUtilsPonder.java').read_text()
for scene,method in [('stj_reader','reader'),('turn_tenba','tenba'),('ticket_machine','ticket'),('announcement_speaker','speaker'),('ticket_checker','checker')]:
 part=source.split('public static void '+method+'(')[1].split('    public static void ')[0].split('    private static void ')[0]
 title=re.search(r's.title\("[^"]+","([^"]+)"\)',part).group(1)
 lang[f'trainutils.ponder.{scene}.header']=title
 for i,text in enumerate(re.findall(r'text\(s,"([^"]+)"',part),1):lang[f'trainutils.ponder.{scene}.text_{i}']=text
js(Path('lang/en_us.json'),lang)
# Minimal vanilla structure format, gzip NBT; original 5x5 training layouts.
def utf(s):b=s.encode();return struct.pack('>H',len(b))+b
def payload(t,v):
 if t==3:return struct.pack('>i',v)
 if t==8:return utf(v)
 if t==9:sub,items=v;return bytes([sub])+struct.pack('>i',len(items))+b''.join(payload(sub,x) for x in items)
 if t==10:return b''.join(bytes([tt])+utf(k)+payload(tt,vv) for k,(tt,vv) in v.items())+b'\0'
def structure(name):
 props={'facing':(8,'north'),'powered':(8,'false')}
 if name=='stj_reader':props['insert']=(8,'false')
 if name=='turn_tenba':props.update({'open':(8,'false'),'rotation':(8,'0')})
 palette=[{'Name':(8,'minecraft:polished_andesite')},{'Name':(8,'trainutils:'+name),'Properties':(10,props)}]
 if name=='stj_reader':palette += [{'Name':(8,'minecraft:redstone_wire'),'Properties':(10,{'power':(8,'0'),'east':(8,'side'),'west':(8,'side')})},{'Name':(8,'minecraft:redstone_lamp'),'Properties':(10,{'lit':(8,'false')})}]
 else:palette += [{'Name':(8,'minecraft:air')}]
 blocks=[{'pos':(9,(3,[x,0,z])),'state':(3,0)} for x in range(5) for z in range(5)]
 blocks.append({'pos':(9,(3,[2,1,2])),'state':(3,1)})
 blocks.append({'pos':(9,(3,[3,1,2])),'state':(3,2)})
 if name=='turn_tenba':
  for y in [1,2]:blocks.append({'pos':(9,(3,[2,y,3])),'state':(3,0)})
 if name=='stj_reader':blocks.append({'pos':(9,(3,[4,1,2])),'state':(3,3)})
 root={'DataVersion':(3,3955),'size':(9,(3,[5,4,5])),'palette':(9,(10,palette)),'blocks':(9,(10,blocks)),'entities':(9,(10,[]))}
 out=A/'ponder'/f'{name}.nbt';out.parent.mkdir(parents=True,exist_ok=True);out.write_bytes(gzip.compress(b'\x0a\x00\x00'+payload(10,root),mtime=0))
for n in ['stj_reader','turn_tenba','ticket_machine','announcement_speaker']:structure(n)
# The checker is an item: its tutorial needs only the base plate, not an invented block.
checker_root={'DataVersion':(3,3955),'size':(9,(3,[5,4,5])),'palette':(9,(10,[{'Name':(8,'minecraft:polished_andesite')}])),'blocks':(9,(10,[{'pos':(9,(3,[x,0,z])),'state':(3,0)} for x in range(5) for z in range(5)])),'entities':(9,(10,[]))}
(A/'ponder/ticket_checker.nbt').write_bytes(gzip.compress(b'\x0a\x00\x00'+payload(10,checker_root),mtime=0))
# Survival loot and tool tags.
for n in ['stj_reader','turn_tenba','ticket_machine','announcement_speaker']:
 p=R/'data/trainutils/loot_table/blocks'/f'{n}.json';p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps({'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'trainutils:'+n}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]}))
p=R/'data/minecraft/tags/block/mineable/pickaxe.json';p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps({'replace':False,'values':['trainutils:stj_reader','trainutils:turn_tenba','trainutils:ticket_machine','trainutils:announcement_speaker']}))
print('Generated original textures, voxel models, language, loot, and five Ponder schematics.')
# Retain Dylan's approved block-built logo when regenerating the asset set.
import runpy
runpy.run_path(str(Path(__file__).parent/'package_icon.py'))

for name,ingredients in [('ticket_machine',{'B':{'item':'create:brass_ingot'},'E':{'item':'minecraft:emerald'},'R':{'item':'minecraft:redstone'},'C':{'item':'create:andesite_casing'}}),('announcement_speaker',{'B':{'item':'create:brass_ingot'},'E':{'item':'minecraft:note_block'},'R':{'item':'minecraft:redstone'},'C':{'item':'create:andesite_casing'}})]:
 p=R/'data/trainutils/recipe'/f'{name}.json';p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps({'type':'minecraft:crafting_shaped','category':'redstone','pattern':['BBB','CEC','CRC'],'key':ingredients,'result':{'id':'trainutils:'+name,'count':1}}))

p=R/'data/trainutils/recipe/ticket_checker.json';p.write_text(json.dumps({'type':'minecraft:crafting_shaped','category':'equipment','pattern':['BAB','CRC',' I '],'key':{'B':{'item':'create:brass_ingot'},'A':{'item':'minecraft:amethyst_shard'},'C':{'item':'minecraft:copper_ingot'},'R':{'item':'minecraft:redstone'},'I':{'item':'minecraft:iron_ingot'}},'result':{'id':'trainutils:ticket_checker','count':1}}))

exec(compile((Path(__file__).parent/'generate_expansion.py').read_text(),str(Path(__file__).parent/'generate_expansion.py'),'exec'))
exec(compile((Path(__file__).parent/'generate_next.py').read_text(),str(Path(__file__).parent/'generate_next.py'),'exec'))

exec(compile((Path(__file__).parent/'generate_machines.py').read_text(),'generate_machines.py','exec'))

exec(compile((Path(__file__).parent/'generate_board_surface.py').read_text(),'generate_board_surface.py','exec'))
