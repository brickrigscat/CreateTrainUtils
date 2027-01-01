# Executed by generate_assets.py with its asset helpers in scope.
texture('purple',(115,51,168));texture('black',(31,25,42));texture('white',(194,202,198))
def exmodel(es):
 m=model(es);m['textures'].update({n:'trainutils:block/'+n for n in ['purple','black','white']});return m
# Purple/black creative checker pattern, freshly generated rather than recoloring Create artwork.
im=Image.new('RGBA',(32,32));d=ImageDraw.Draw(im)
for y in range(0,32,4):
 for x in range(0,32,4):d.rectangle((x,y,x+3,y+3),fill='#8f42c7' if (x//4+y//4)%2 else '#20172c')
d.line((2,0,2,31),fill='#c38bf1');d.line((28,0,28,31),fill='#623287');im.save(A/'textures/item/creative_wrench.png')
mini=[box([5,16,5],[13,17,11],'black'),box([5,17,6],[10,20,10],'purple'),box([10,17,5],[13,22,11],'purple'),box([9.5,22,4.5],[13.5,23,11.5],'black'),box([6,20,7],[7.5,22,9],'black'),box([10.5,19,4.8],[12.5,21,5],'green')]
for x in [6,9,12]:
 for z in [5,10]:mini.append(box([x-.7,15.5,z],[x+.7,17.5,z+1],'white'))
js(Path('models/item/wrench_train.json'),exmodel(mini))
js(Path('models/item/creative_train_wrench.json'),{'parent':'create:item/wrench/item','loader':'neoforge:composite','textures':{'particle':'trainutils:item/creative_wrench'},'children':{'wrench':{'parent':'create:item/wrench/item','textures':{'5':'trainutils:item/creative_wrench','particle':'trainutils:item/creative_wrench'}},'gear':{'parent':'create:item/wrench/gear','textures':{'5':'trainutils:item/creative_wrench'}},'train':{'parent':'trainutils:item/wrench_train'}}})
# Held tools, distinct silhouettes.
es=[box([7,1,7],[9,13,9],'iron'),box([4,12,6],[12,15,10],'casing'),box([2,0,2],[14,2,14],'iron'),box([4,2,4],[12,5,12],'copper'),box([3,4,4],[13,6,12],'green')]
js(Path('models/item/grass_cutter.json'),model(es))
es=[box([3,1,3],[13,10,13],'casing'),box([4,10,4],[12,12,12],'brass'),box([6,12,6],[10,16,10],'iron'),box([1,3,0],[15,5,4],'iron'),box([4,5,1],[12,8,4],'copper'),box([5,7,2],[11,9,3],'green')]
js(Path('models/item/vacuum.json'),model(es))
for name in ['vending_machine','security_detector','departure_detector','pole','train_light']:
 variants={}
 if name=='pole':
  js(Path('models/block/pole.json'),model([box([6,0,6],[10,16,10],'iron'),box([5.5,0,5.5],[10.5,2,10.5],'brass'),box([5.5,14,5.5],[10.5,16,10.5],'brass')]))
  variants={'':{'model':'trainutils:block/pole'}}
 elif name=='departure_detector':
  for power in [False,True]:
   es=[box([1,0,1],[15,3,15],'iron'),box([2,3,2],[14,9,14],'casing'),box([1,9,1],[15,11,15],'brass'),box([5,11,5],[11,15,11],'copper'),box([6,15,6],[10,16,10],'green' if power else 'red'),box([4,4,1],[12,7,2],'hazard')]
   js(Path('models/block')/f'{name}_{int(power)}.json',model(es));variants[f'powered={str(power).lower()}']={'model':f'trainutils:block/{name}_{int(power)}'}
 else:
  for half in (['lower','upper'] if name in ['security_detector','vending_machine'] else ['lower']):
   for power in [False,True]:
    if name=='security_detector':
     es=[box([0,0,5],[2,16,11],'iron'),box([14,0,5],[16,16,11],'iron'),box([.5,1,4.5],[1.5,15,5],'copper'),box([14.5,1,4.5],[15.5,15,5],'copper')]
     if half=='upper':es += [box([0,13,4],[16,16,12],'brass'),box([5,13.5,3.5],[11,15.5,4],'red' if power else 'green')]
     else:es += [box([0,0,4],[3,2,12],'brass'),box([13,0,4],[16,2,12],'brass'),box([.5,6,4],[2,9,5],'red' if power else 'green')]
    elif name=='vending_machine':
     es=[box([0,0,1],[16,2,15],'iron'),box([1,2,2],[15,15,15],'casing'),box([0,14,1],[16,16,16],'brass'),box([2,5,1],[11,13,2],'iron'),box([12,8,.5],[14,12,2],'copper'),box([12.5,10,0],[13.5,11,.5],'green'),box([2,2,0],[14,4,3],'iron')]
     for y in [6,9,12]:
      es.append(box([2,y,0],[11,y+.5,2],'brass'))
      for x in [3,6,9]:es.append(box([x,y+.5,.5],[x+1.5,y+2.3,1.5],'copper' if y==6 else 'green'))
    else:
     es=[box([6,0,6],[10,5,10],'iron'),box([3,4,5],[13,16,12],'iron'),box([2,14,3],[14,16,12],'brass'),box([3,4,3],[13,6,6],'brass'),box([3,6,3],[5,14,6],'brass'),box([11,6,3],[13,14,6],'brass'),box([5,6,2.8],[11,14,4],'red' if power else 'green')]
    suffix=f'{name}_{half}_{int(power)}';js(Path('models/block')/(suffix+'.json'),model(es))
    for f,rot in [('north',0),('east',90),('south',180),('west',270)]:
     key=f'facing={f},powered={str(power).lower()}'+(f',half={half}' if name in ['security_detector','vending_machine'] else '')
     variants[key]={'model':'trainutils:block/'+suffix,'y':rot}
 js(Path('blockstates')/(name+'.json'),{'variants':variants})
 parent='pole' if name=='pole' else name+'_0' if name=='departure_detector' else name+'_lower_0'
 if name=='security_detector':
  lower=json.loads((A/'models/block/security_detector_lower_0.json').read_text())['elements'];upper=json.loads((A/'models/block/security_detector_upper_0.json').read_text())['elements']
  for e in upper:e['from'][1]+=16;e['to'][1]+=16
  m=model(lower+upper);m['display']['gui']['scale']=[.42,.42,.42];m['display']['gui']['translation']=[0,-3,0];js(Path('models/item/security_detector.json'),m)
 else:js(Path('models/item')/(name+'.json'),{'parent':'trainutils:block/'+parent})
# Every new survival object receives a recipe; the creative wrench intentionally does not.
recipes={'vending_machine':('minecraft:chest','create:brass_ingot'),'security_detector':('minecraft:tripwire_hook','minecraft:iron_ingot'),'departure_detector':('create:track_observer','create:brass_ingot'),'pole':('minecraft:stick','minecraft:iron_ingot'),'train_light':('minecraft:redstone_lamp','create:brass_ingot'),'grass_cutter':('minecraft:shears','minecraft:iron_ingot'),'vacuum':('minecraft:hopper','minecraft:iron_ingot')}
for name,(center,metal) in recipes.items():
 p=R/'data/trainutils/recipe'/f'{name}.json';p.write_text(json.dumps({'type':'minecraft:crafting_shaped','category':'misc','pattern':[' M ','MCM',' R '],'key':{'M':{'item':metal},'C':{'item':center},'R':{'item':'minecraft:redstone'}},'result':{'id':'trainutils:'+name,'count':4 if name=='pole' else 1}}))
for name in ['vending_machine','security_detector','departure_detector','pole','train_light']:
 conditions=[{'condition':'minecraft:survives_explosion'}]
 if name=='security_detector':conditions.append({'condition':'minecraft:block_state_property','block':'trainutils:security_detector','properties':{'half':'lower'}})
 p=R/'data/trainutils/loot_table/blocks'/f'{name}.json';p.write_text(json.dumps({'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'trainutils:'+name}],'conditions':conditions}]}))
# New structures. Train movement is a scripted Ponder contraption; gameplay uses Create edge points.
names=['vending_machine','security_detector','departure_detector','pole','train_light','creative_train_wrench','grass_cutter','vacuum']
for name in names:
 palette=[{'Name':(8,'minecraft:polished_andesite')}];blocks=[{'pos':(9,(3,[x,0,z])),'state':(3,0)} for x in range(5) for z in range(5)]
 def put(x,y,z,block,props=None):
  entry={'Name':(8,block)}
  if props:entry['Properties']=(10,{k:(8,str(v)) for k,v in props.items()})
  palette.append(entry);blocks.append({'pos':(9,(3,[x,y,z])),'state':(3,len(palette)-1)})
 if name in ['vending_machine','security_detector']:
  put(2,1,2,'trainutils:'+name,{'facing':'north','half':'lower','powered':'false'})
  if name=='security_detector':put(2,2,2,'trainutils:'+name,{'facing':'north','half':'upper','powered':'false'})
 elif name=='departure_detector':
  put(2,1,0,'trainutils:departure_detector',{'powered':'false'});put(3,1,0,'minecraft:redstone_lamp',{'lit':'false'})
  for x in range(5):put(x,1,2,'create:track',{'shape':'xo','waterlogged':'false'})
  for x in [0,1]:put(x,2,2,'create:andesite_casing');put(x,3,2,'minecraft:red_concrete')
 elif name in ['pole','train_light']:
  put(2,1,2,'trainutils:pole',{'power':'0'});put(2,2,2,'trainutils:pole',{'power':'0'});put(2,3,2,'trainutils:train_light',{'facing':'north','powered':'false'})
 elif name=='grass_cutter':
  for x,z in [(1,1),(2,2),(3,3)]:put(x,1,z,'minecraft:short_grass')
 root={'DataVersion':(3,3955),'size':(9,(3,[5,5,5])),'palette':(9,(10,palette)),'blocks':(9,(10,blocks)),'entities':(9,(10,[]))}
 (A/'ponder'/f'{name}.nbt').write_bytes(gzip.compress(b'\x0a\x00\x00'+payload(10,root),mtime=0))
lang=json.loads((A/'lang/en_us.json').read_text());labels={'vending_machine':'Vending Machine','security_detector':'Security Detector','departure_detector':'Departure Detector','pole':'Pole','train_light':'Train Light','creative_train_wrench':'Creative Train Wrench','grass_cutter':'Grass Cutter','vacuum':'Vacuum'}
for name,label in labels.items():lang[('block.' if name in ['vending_machine','security_detector','departure_detector','pole','train_light'] else 'item.')+'trainutils.'+name]=label
src=(Path(__file__).parent/'src/main/java/dev/dylan/trainutils/client/ExpansionPonder.java').read_text()
for name,method in zip(names,['vending','security','departure','pole','light','wrench','grass','vacuum']):
 part=src.split('public static void '+method+'(')[1].split('public static void ')[0]
 lang[f'trainutils.ponder.{name}.header']=re.search(r's.title\("[^"]+","([^"]+)"\)',part).group(1)
 for i,t in enumerate(re.findall(r'text\(s,"([^"]+)"',part),1):lang[f'trainutils.ponder.{name}.text_{i}']=t
js(Path('lang/en_us.json'),lang)
p=R/'data/minecraft/tags/block/mineable/pickaxe.json';v=json.loads(p.read_text());v['values'] += ['trainutils:'+n for n in ['vending_machine','security_detector','departure_detector','pole','train_light']];p.write_text(json.dumps(v))
print('Expansion: five blocks, three tools, eight Ponders, and seven survival recipes generated.')
