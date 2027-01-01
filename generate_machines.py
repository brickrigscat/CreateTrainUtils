"""Original voxel machinery models, recipes and Ponder schematics; reuses approved material textures."""
from pathlib import Path
import ast,json,gzip,struct,copy
R=Path(__file__).parent/'src/main/resources';A=R/'assets/trainutils'
tree=ast.parse((Path(__file__).parent/'generate_assets.py').read_text())
for node in tree.body:
 if isinstance(node,ast.FunctionDef) and node.name in ['js','box','model','payload','utf']:exec(compile(ast.Module(body=[node],type_ignores=[]),'<helpers>','exec'))
base_model=model
def model(es):
 m=base_model(es);m['textures'].update({n:'trainutils:block/'+n for n in ['black','white','yellow','wood','screen','leaf']});m['textures']['glow']='minecraft:block/glowstone';m['textures']['glass']='minecraft:block/glass';m['textures']['banana']='trainutils:item/banana';m['render_type']='minecraft:cutout';return m
B=box
bodies={};parts={}
bodies['platform_fan']=[B([5,12,5],[11,15,11],'casing'),B([6,15,6],[10,16,10],'iron'),B([4,11,4],[12,12,12],'brass')]
for x in [1,14]:bodies['platform_fan'] +=[B([x,7,1],[x+1,11,15],'iron')]
for z in [1,14]:bodies['platform_fan'] +=[B([1,7,z],[15,11,z+1],'iron')]
for x in [3,6,9,12]:bodies['platform_fan'] +=[B([x,7,1],[x+.35,7.4,15],'iron')]
parts['fan_rotor']=[B([6,8,6],[10,11,10],'copper'),B([1,9,6],[15,10,10],'brass'),B([6,9,1],[10,10,15],'brass'),B([7,8,7],[9,8.5,9],'iron')]
bodies['coconut_cracker']=[B([1,0,1],[15,2,15],'iron'),B([2,2,2],[14,4,14],'brass'),B([2,4,11],[14,13,15],'casing'),B([5,6,15],[11,12,16],'iron'),B([4,4,3],[12,5,11],'wood'),B([1,4,3],[3,7,12],'iron'),B([13,4,3],[15,7,12],'iron'),B([3,12,10],[13,14,15],'copper')]
parts['cracker_left']=[B([2,5,4],[4,11,10],'iron'),B([4,6,4],[5,10,10],'brass'),B([1,7,6],[2,9,8],'copper')]
parts['cracker_right']=[B([12,5,4],[14,11,10],'iron'),B([11,6,4],[12,10,10],'brass'),B([14,7,6],[15,9,8],'copper')]
bodies['juice_dispenser']=[B([2,0,2],[14,2,14],'iron'),B([3,2,5],[13,13,14],'copper'),B([2,12,4],[14,14,15],'brass'),B([4,14,6],[12,15,13],'iron'),B([5,5,4],[11,10,5],'glass'),B([7,7,1],[9,9,5],'brass'),B([7,5,1],[9,8,3],'copper'),B([4,2,0],[12,3,5],'iron')]
parts['tap_handle']=[B([7.5,9,2],[8.5,13,3],'iron'),B([5,12,1.5],[11,14,3.5],'brass')]
parts['signal_pole']=[B([6,0,6],[10,16,10],'iron'),B([5.5,1,5.5],[10.5,2,10.5],'brass')]
bodies['shaft_signal']=parts['signal_pole']+[B([3,0,3],[13,2,13],'iron'),B([4,3,5],[12,10,12],'casing'),B([6,5,12],[10,9,16],'iron'),B([5,4,4],[11,9,5],'copper')]
parts['signal_head']=[B([5,9,5],[11,15,11],'brass'),B([6,10,3],[10,14,5],'copper'),B([6,6,4],[10,9,6],'red')]
parts['signal_arm']=[B([0,-1,-1],[16,2,1],'red'),B([9,-1,-1.1],[12,2,1.1],'white'),B([14,-1.5,-1.2],[16,2.5,1.2],'white'),B([0,-1.5,-1.5],[2,2.5,1.5],'brass')]
bodies['rotating_door']=[B([0,0,0],[16,1,16],'iron'),B([0,31,0],[16,32,16],'brass'),B([7,1,7],[9,31,9],'iron')]
parts['door_rotor']=[]
for axis in ['x','z']:
 for lo,hi in [(1,7),(9,15)]:
  def panel(a,b,c,d,t):return B([a,b,7.6],[c,d,8.4],t) if axis=='x' else B([7.6,b,a],[8.4,d,c],t)
  parts['door_rotor'] +=[panel(lo,2,hi,3,'brass'),panel(lo,29,hi,30,'brass'),panel(lo,3,lo+.5,29,'brass'),panel(hi-.5,3,hi,29,'brass'),panel(lo+.5,3,hi-.5,29,'glass'),panel(lo+1,14,hi-1,15,'copper')]
bodies['mailbox']=[B([4,0,4],[12,1,12],'iron'),B([6,1,6],[10,8,10],'iron'),B([2,7,2],[14,15,14],'casing'),B([3,15,3],[13,16,13],'brass'),B([3,9,1.5],[13,13,2],'copper'),B([4,11,1],[12,12,1.5],'black'),B([13,10,5],[14,16,6],'iron'),B([13,14,5],[16,16,6],'red'),B([4,8,1],[12,9,2],'brass')]
bodies['banana_peel_sign']=[B([2,0,3],[14,1,5],'black'),B([2,0,11],[14,1,13],'black'),B([3,1,4],[4,13,6],'yellow'),B([12,1,4],[13,13,6],'yellow'),B([3,1,10],[4,13,12],'yellow'),B([12,1,10],[13,13,12],'yellow'),B([2,12,5],[14,14,11],'yellow'),B([4,3,5],[12,12,6],'yellow'),B([4,3,10],[12,12,11],'yellow'),B([4,4,4.95],[12,11,5],'banana'),B([4,4,11],[12,11,11.05],'banana'),B([5,1.5,4.9],[11,2.5,5],'black')]
for lit in [False,True]:
 bodies['station_lamp_'+str(int(lit))]=[B([5,0,5],[11,2,11],'iron'),B([3,2,3],[13,3,13],'brass'),B([4,3,4],[12,12,12],'glass'),B([5,4,5],[11,11,11],'glow' if lit else 'screen'),B([3,12,3],[13,14,13],'brass'),B([5,14,5],[11,15,11],'iron'),B([7,15,7],[9,16,9],'iron')]+[B([x,3,z],[x+1,12,z+1],'iron') for x in [3,12] for z in [3,12]]
for n,es in bodies.items():js(Path('models/block')/(n+'.json'),model(es))
for n,es in parts.items():js(Path('models/block')/(n+'.json'),model(es))
js(Path('models/block/machine_empty.json'),model([]))
for n in ['platform_fan','coconut_cracker','juice_dispenser','shaft_signal','rotating_door']:
 variants={}
 for facing,rot in [('north',0),('east',90),('south',180),('west',270)]:
  for opened in ['false','true']:
   for half in ['lower','upper']:variants[f'facing={facing},open={opened},half={half}']={'model':'trainutils:block/'+(n if half=='lower' else 'machine_empty'),'y':rot}
 js(Path('blockstates')/(n+'.json'),{'variants':variants})
for n in ['mailbox','banana_peel_sign']:
 variants={'':{'model':'trainutils:block/'+n}} if n=='mailbox' else {f'facing={f}':{'model':'trainutils:block/'+n,'y':rot} for f,rot in [('north',0),('east',90),('south',180),('west',270)]}
 js(Path('blockstates')/(n+'.json'),{'variants':variants})
js(Path('blockstates/station_lamp.json'),{'variants':{f'lit={str(lit).lower()},hanging={str(h).lower()}':{'model':'trainutils:block/station_lamp_'+str(int(lit)),'x':180 if h else 0} for lit in [False,True] for h in [False,True]}})
js(Path('blockstates/signal_mast.json'),{'variants':{f'offset={i}':{'model':'trainutils:block/machine_empty'} for i in range(1,8)}})
for n in ['platform_fan','coconut_cracker','juice_dispenser','shaft_signal','rotating_door','mailbox','banana_peel_sign','station_lamp']:
 es=copy.deepcopy(bodies[n if n!='station_lamp' else 'station_lamp_1'])
 for part in {'platform_fan':['fan_rotor'],'coconut_cracker':['cracker_left','cracker_right'],'juice_dispenser':['tap_handle'],'rotating_door':['door_rotor'],'shaft_signal':['signal_head']}.get(n,[]):es+=copy.deepcopy(parts[part])
 if n=='shaft_signal':
  for e in copy.deepcopy(parts['signal_arm']):
   for key in ['from','to']:e[key]=[e[key][0]+8,e[key][1]+12,e[key][2]+7]
   es.append(e)
 m=model(es)
 if n=='rotating_door':m['display']['gui']['scale']=[.4,.4,.4];m['display']['gui']['translation']=[0,-3,0]
 js(Path('models/item')/(n+'.json'),m)
# Paper items have folded edges, a brass eyelet or wax seal; original voxel silhouettes.
for n in ['letter','luggage_label']:
 es=[B([2,4,7],[14,13,8],'white'),B([2,4,6.8],[14,4.6,7],'wood'),B([2,12.5,6.8],[14,13,7],'wood')]
 if n=='letter':
  for x,angle in [(5,-22.5),(10,22.5)]:
   e=B([x,8,6.7],[x+.4,13,7],'wood');e['rotation']={'origin':[x,10,7],'axis':'z','angle':angle};es.append(e)
  es +=[B([6.5,7.5,6],[9.5,10.5,6.7],'red'),B([7,8,5.8],[9,10,6],'brass')]
 else:es +=[B([3,7,6.5],[5,9,7],'brass'),B([3.5,7.5,6.4],[4.5,8.5,6.5],'black')]+[B([7,y,6.7],[12,y+.4,7],'iron') for y in [7,9,11]]
 m=model(es);m['textures']['white']='minecraft:block/white_concrete';m['display']['gui']['rotation']=[0,180,0];m['display']['gui']['scale']=[1,1,1];js(Path('models/item')/(n+'.json'),m)
# A striped carton with individually modelled popped kernels.
es=[B([4,1,4],[12,11,12],'white'),B([3.5,10,3.5],[12.5,11,12.5],'red')]
for x in [4,7,10]:es.extend([B([x,1,3.9],[x+1,10,4],'red'),B([x,1,12],[x+1,10,12.1],'red')])
for x in [4,7,10]:
 for z in [4,7,10]:
  y=10+((x+z)%3);es.extend([B([x,y,z],[x+2.5,y+2.5,z+2.5],'white'),B([x+.5,y+2,z+.5],[x+2,y+3,z+2],'yellow')])
js(Path('models/item/popcorn.json'),model(es))
js(Path('models/item/coconut_flesh.json'),model([B([3,5,5],[13,7,11],'wood'),B([2,7,4],[14,9,12],'wood'),B([3,8,5],[13,10,11],'white'),B([4,9,6],[12,10.5,10],'white')]))
names={'platform_fan':'Platform Fan','station_lamp':'Station Lamp','luggage_label':'Lost Luggage Label','letter':'Letter','mailbox':'Mailbox','popcorn':'Popcorn','banana_peel_sign':'Banana Peel Warning Sign','rotating_door':'Rotating Door','coconut_cracker':'Coconut Cracker','juice_dispenser':'Juice Dispenser Tap','shaft_signal':'Shaft-operated Train Signal','coconut_flesh':'Coconut Flesh'}
lang=json.loads((A/'lang/en_us.json').read_text())
blocks=['platform_fan','station_lamp','mailbox','banana_peel_sign','rotating_door','coconut_cracker','juice_dispenser','shaft_signal']
for n,title in names.items():lang[('block' if n in blocks else 'item')+'.trainutils.'+n]=title
# Recipes use existing survival ingredients, no unexplained creative-only ingredient.
ing={'platform_fan':['create:propeller','create:andesite_casing','create:shaft'],'station_lamp':['minecraft:lantern','create:brass_sheet'],'luggage_label':['minecraft:paper','minecraft:string'],'letter':['minecraft:paper','minecraft:ink_sac'],'mailbox':['minecraft:barrel','minecraft:iron_ingot','minecraft:red_dye'],'banana_peel_sign':['minecraft:stick','minecraft:yellow_dye','trainutils:banana'],'rotating_door':['minecraft:glass','minecraft:glass','create:shaft','create:brass_sheet'],'coconut_cracker':['create:andesite_casing','create:cogwheel','minecraft:iron_ingot'],'juice_dispenser':['minecraft:copper_ingot','minecraft:glass_bottle','minecraft:lever'],'shaft_signal':['create:shaft','create:brass_sheet','minecraft:red_dye','minecraft:iron_ingot'],'coconut_flesh':['trainutils:coconut']}
for n,items in ing.items():
 f=R/'data/trainutils/recipe'/f'{n}.json';f.write_text(json.dumps({'type':'minecraft:crafting_shapeless','category':'misc','ingredients':[{'item':i} for i in items],'result':{'id':'trainutils:'+n,'count':1}},indent=2))
(R/'data/trainutils/recipe/popcorn.json').write_text(json.dumps({'type':'minecraft:smelting','category':'food','ingredient':{'item':'minecraft:wheat'},'result':{'id':'trainutils:popcorn'},'experience':.1,'cookingtime':100},indent=2))
(R/'data/trainutils/recipe/coconut_flesh_juice.json').write_text(json.dumps({'type':'create:pressing','ingredients':[{'item':'trainutils:coconut_flesh'}],'results':[{'id':'trainutils:coconut_juice','count':1}]}))
for n in blocks:
 conditions=[{'condition':'minecraft:survives_explosion'}]
 if n=='rotating_door':conditions.append({'condition':'minecraft:block_state_property','block':'trainutils:rotating_door','properties':{'half':'lower'}})
 (R/'data/trainutils/loot_table/blocks'/f'{n}.json').write_text(json.dumps({'type':'minecraft:block','pools':[{'rolls':1,'conditions':conditions,'entries':[{'type':'minecraft:item','name':'trainutils:'+n}]}]}))
(R/'data/trainutils/loot_table/blocks/signal_mast.json').write_text(json.dumps({'type':'minecraft:block','pools':[]}))
# One real schematic per normal block and useful item.
texts={
'platform_fan':['Mount the fan overhead. Connect a Create shaft to its TOP socket.','Supply rotation: the brass blades spin faster at higher RPM.','Air pushes players and loose items down within four blocks. Solid blocks stop the airflow.'],
'station_lamp':['Place a brass station lamp on the floor or hang it from a ceiling.','Right-click with an empty hand to switch the lamp on or off. The lit lamp emits light level 15.'],
'luggage_label':['Right-click the label and write a name, then Save.','Drag the saved label onto a luggage trolley in your inventory. One label is used; the stored luggage is preserved.'],
'letter':['Right-click a letter to write up to four lines. Save keeps it editable.','Seal your letter to prevent further edits. Anyone holding it can still read it.','Put the physical letter in a mailbox for another player to collect.'],
'mailbox':['Right-click the mailbox to open its 27 storage slots.','Place letters, parcels or ordinary items inside. Other players can collect them here.','Contents persist; breaking the mailbox drops its contents. This is local storage, not automatic remote delivery.'],
'popcorn':['Smelt wheat in a furnace to make a carton of popcorn.','Hold right-click to eat: five hunger points. Stock it in your station vending machine.'],
'banana_peel_sign':['Place this folding warning sign beside your station snack stand.','The banana picture warns visitors. This is decoration; it does not make players slip.'],
'rotating_door':['Place the door with two clear blocks of height. One item builds the complete door.','Walk into its entrance or right-click: the glass leaves turn and let you pass.','While anyone occupies the doorway it stays passable. Collision returns only after everyone leaves.','An optional shaft BELOW the door drives continuous rotation. Removing either half removes the whole door.'],
'coconut_cracker':['Insert ONE coconut by right-clicking the cracker.','Connect rotation to the shaft socket at the BACK. Faster rotation cracks faster.','The moving jaws crack one coconut into TWO coconut flesh pieces. No rotation means no progress.','Eat the flesh or use a Create Mechanical Press to produce coconut juice.'],
'juice_dispenser':['Load coconut juice into the dispenser: up to sixteen servings. Your empty bottle is returned.','Use an empty glass bottle on the tap. The handle moves and one stored serving is poured.','No free refills: each bottle uses exactly one serving. Breaking the dispenser returns stored juice.'],
'shaft_signal':['Connect a shaft to the BACK of the signal gearbox. This arm is driven by rotation, not a timer.','Positive rotation raises the arm; reverse rotation lowers it. Stop the shaft to hold its position.','Use a Create wrench to choose pole height: one to eight blocks. Clear the space above first.','Sneak with the wrench to choose arm length: one to four blocks. Leave room for its sweep.','Fully raised gives strength 15 redstone. Use that output with your station controls; this is not an automatic track signal.'],
'coconut_flesh':['Crack a coconut with the Coconut Cracker for two pieces. Hand crafting gives one.','Eat the flesh or put it beneath a Mechanical Press to make coconut juice.']}
for n,lines in texts.items():
 lang[f'trainutils.ponder.machine_{n}.header']=names[n]
 for i,t in enumerate(lines,1):lang[f'trainutils.ponder.machine_{n}.text_{i}']=t
 palette=[];entries=[]
 def add(x,y,z,name,props=None):
  v={'Name':(8,name)}
  if props:v['Properties']=(10,{k:(8,str(val)) for k,val in props.items()})
  if v not in palette:palette.append(v)
  entries.append({'pos':(9,(3,[x,y,z])),'state':(3,palette.index(v))})
 for x in range(5):
  for z in range(5):add(x,0,z,'minecraft:polished_andesite')
 if n in blocks:
  prop={'facing':'north','half':'lower','open':'false'} if n in ['platform_fan','coconut_cracker','juice_dispenser','shaft_signal','rotating_door'] else {'facing':'north'} if n=='banana_peel_sign' else {'lit':'true','hanging':'false'} if n=='station_lamp' else None
  add(2,3 if n=='platform_fan' else 1,2,'trainutils:'+n,prop)
  if n=='rotating_door':add(2,2,2,'trainutils:'+n,{'facing':'north','half':'upper','open':'false'})
  if n in ['platform_fan','coconut_cracker','shaft_signal']:
   add(2,4 if n=='platform_fan' else 1,2 if n=='platform_fan' else 3,'create:shaft',{'axis':'y' if n=='platform_fan' else 'z'})
 else:add(2,1,2,'trainutils:mailbox' if n in ['letter','luggage_label'] else 'create:depot')
 root={'DataVersion':(3,3955),'size':(9,(3,[5,10,5])),'palette':(9,(10,palette)),'blocks':(9,(10,entries)),'entities':(9,(10,[]))}
 (A/'ponder'/f'machine_{n}.nbt').write_bytes(gzip.compress(b'\x0a\x00\x00'+payload(10,root),mtime=0))
js(Path('lang/en_us.json'),lang)
(Path(__file__).parent/'machine-scenes.json').write_text(json.dumps([{'item':n,'title':names[n],'texts':t} for n,t in texts.items()],indent=2))
tag=R/'data/minecraft/tags/block/mineable/pickaxe.json'
data=json.loads(tag.read_text());data['values']=list(dict.fromkeys(data['values']+['trainutils:'+n for n in blocks]+['trainutils:signal_mast']));tag.write_text(json.dumps(data,indent=2))
print('Generated 8 functional/decorative blocks, 4 items, original voxel models, 12 Ponder schematics and survival recipes.')

exec(compile((Path(__file__).parent/'generate_machine_ponder.py').read_text(),'generate_machine_ponder.py','exec'))
