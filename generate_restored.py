from pathlib import Path
import json,re,struct,gzip
R=Path(__file__).parent/'src/main/resources';A=R/'assets/trainutils';J=Path(__file__).parent/'src/main/java/dev/dylan/trainutils'
def out(p,v):p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(v,indent=2)+'\n')
def model(name,m):out(A/'models/block'/f'{name}.json',m);out(A/'models/item'/f'{name}.json',{'parent':'trainutils:block/'+name});out(A/'blockstates'/f'{name}.json',{'variants':{'':{'model':'trainutils:block/'+name}}})
def cube(n,texture):model(n,{'parent':'minecraft:block/cube_all','textures':{'all':texture}})
def box(a,b,t):return {'from':a,'to':b,'faces':{f:{'texture':'#'+t} for f in ['north','south','east','west','up','down']}}
def recipe(n,ingredients,count=1):out(R/'data/trainutils/recipe'/f'{n}.json',{'type':'minecraft:crafting_shapeless','ingredients':[{'item':x} if not x.startswith('#') else {'tag':x[1:]} for x in ingredients],'result':{'id':'trainutils:'+n,'count':count}})
def loot(n):out(R/'data/trainutils/loot_table/blocks'/f'{n}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'trainutils:'+n}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
def tag(n,values):p=R/'data/minecraft/tags/block'/f'{n}.json';d=json.loads(p.read_text()) if p.exists() else {'replace':False,'values':[]};d['values']=list(dict.fromkeys(d['values']+['trainutils:'+x for x in values]));out(p,d)
lang=json.loads((A/'lang/en_us.json').read_text())
# Trees use the mod's existing original wood and foliage pixel art.
for tree,dye in [('maple','orange'),('ginkgo','yellow'),('willow','green')]:
 for suffix in ['log','planks','leaves','sapling']:
  n=tree+'_'+suffix;lang['block.trainutils.'+n]=n.replace('_',' ').title();loot(n)
  if suffix=='log':
   model(n,{'parent':'minecraft:block/cube_column','textures':{'side':'trainutils:block/wood','end':'minecraft:block/oak_log_top'}})
   out(A/'blockstates'/f'{n}.json',{'variants':{'axis=y':{'model':'trainutils:block/'+n},'axis=x':{'model':'trainutils:block/'+n,'x':90,'y':90},'axis=z':{'model':'trainutils:block/'+n,'x':90}}})
  elif suffix=='sapling':
   model(n,{'parent':'minecraft:block/cross','render_type':'minecraft:cutout','textures':{'cross':'minecraft:block/'+('birch' if tree=='ginkgo' else 'oak')+'_sapling'}})
   out(A/'models/item'/f'{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':'minecraft:block/'+('birch' if tree=='ginkgo' else 'oak')+'_sapling'}})
   recipe(n,['minecraft:oak_sapling','minecraft:'+dye+'_dye','minecraft:wheat_seeds'])
  elif suffix=='leaves':
   model(n,{'parent':'minecraft:block/leaves','render_type':'minecraft:cutout_mipped','textures':{'all':'trainutils:block/coconut_leaves'}})
   out(R/'data/trainutils/loot_table/blocks'/f'{n}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:alternatives','children':[{'type':'minecraft:item','name':'trainutils:'+n,'conditions':[{'condition':'minecraft:match_tool','predicate':{'items':'minecraft:shears'}}]},{'type':'minecraft:item','name':'trainutils:'+tree+'_sapling','conditions':[{'condition':'minecraft:random_chance','chance':.1}]}]}]}]})
  else:cube(n,'trainutils:block/'+dye+'_dyed_planks');recipe(n,['trainutils:'+tree+'_log'],4)
 feature={'type':'minecraft:tree','config':{'trunk_provider':{'type':'minecraft:simple_state_provider','state':{'Name':'trainutils:'+tree+'_log','Properties':{'axis':'y'}}},'foliage_provider':{'type':'minecraft:simple_state_provider','state':{'Name':'trainutils:'+tree+'_leaves','Properties':{'persistent':'false','distance':'7','waterlogged':'false'}}},'trunk_placer':{'type':'minecraft:straight_trunk_placer','base_height':6 if tree=='willow' else 5,'height_rand_a':2,'height_rand_b':0},'foliage_placer':{'type':'minecraft:blob_foliage_placer','radius':3 if tree=='willow' else 2,'offset':0,'height':4 if tree=='willow' else 3},'minimum_size':{'type':'minecraft:two_layers_feature_size','limit':1,'lower_size':0,'upper_size':1},'dirt_provider':{'type':'minecraft:simple_state_provider','state':{'Name':'minecraft:dirt'}},'decorators':[],'ignore_vines':True,'force_dirt':False}}
 out(R/'data/trainutils/worldgen/configured_feature'/f'{tree}_tree.json',feature)
 out(R/'data/trainutils/worldgen/placed_feature'/f'{tree}_tree.json',{'feature':'trainutils:'+tree+'_tree','placement':[{'type':'minecraft:rarity_filter','chance':32},{'type':'minecraft:in_square'},{'type':'minecraft:surface_water_depth_filter','max_water_depth':0},{'type':'minecraft:heightmap','heightmap':'OCEAN_FLOOR'},{'type':'minecraft:biome'}]})
 out(R/'data/trainutils/neoforge/biome_modifier'/f'{tree}_tree.json',{'type':'neoforge:add_features','biomes':'#minecraft:is_forest','features':'trainutils:'+tree+'_tree','step':'vegetal_decoration'})
 tag('logs',[tree+'_log']);tag('logs_that_burn',[tree+'_log']);tag('planks',[tree+'_planks']);tag('leaves',[tree+'_leaves']);tag('saplings',[tree+'_sapling']);tag('mineable/axe',[tree+'_log',tree+'_planks'])
plants={'wild_grass':'short_grass','wild_fern':'fern','clover_patch':'pink_petals','lavender_patch':'allium'}
for n,t in plants.items():
 # Crossed sprites have no solid collision and require soil.
 texture='minecraft:block/'+('short_grass' if t=='pink_petals' else t)
 model(n,{'parent':'minecraft:block/cross','render_type':'minecraft:cutout','textures':{'cross':texture}})
 out(A/'models/item'/f'{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':texture}})
 recipe(n,['minecraft:wheat_seeds','minecraft:bone_meal','minecraft:'+('purple' if n=='lavender_patch' else 'green')+'_dye'],2)
# Replace placeholder cube with a brass instrument enclosure.
model('train_speedometer',{'textures':{'iron':'trainutils:block/iron','brass':'trainutils:block/brass','screen':'trainutils:block/screen','particle':'trainutils:block/brass'},'elements':[box([2,2,1],[14,14,5],'iron'),box([2,2,0],[14,14,1],'brass'),box([3,3,-.01],[13,13,0],'screen')]+[box([x,y,-.1],[x+1,y+1,0],'iron') for x in [2.5,12.5] for y in [2.5,12.5]]})
out(A/'blockstates/train_speedometer.json',{'variants':{'facing='+f:{'model':'trainutils:block/train_speedometer','y':rot} for f,rot in [('north',0),('east',90),('south',180),('west',270)]}})
recipe('train_speedometer',['create:brass_ingot','minecraft:comparator','minecraft:copper_ingot','minecraft:glass_pane'])
# Transparent window panes with original industrial frames, not opaque slabs.
for n in ['arched_window','industrial_window','station_window','tinted_window']:
 model(n,{'render_type':'minecraft:cutout','textures':{'brass':'trainutils:block/brass','iron':'trainutils:block/iron','glass':'minecraft:block/glass','particle':'trainutils:block/brass'},'elements':[box([0,0,7],[2,16,9],'iron'),box([14,0,7],[16,16,9],'iron'),box([2,0,7],[14,2,9],'brass'),box([2,14,7],[14,16,9],'brass'),box([7,2,7],[9,14,9],'brass'),box([2,2,7.9],[14,14,8.1],'glass')]})
# Safe complete scene schematics: blocks exist before animation begins.
def utf(v):b=v.encode();return struct.pack('>H',len(b))+b
def payload(t,v):
 if t==3:return struct.pack('>i',v)
 if t==8:return utf(v)
 if t==9:sub,items=v;return bytes([sub])+struct.pack('>i',len(items))+b''.join(payload(sub,x) for x in items)
 if t==10:return b''.join(bytes([tt])+utf(k)+payload(tt,vv) for k,(tt,vv) in v.items())+b'\0'
def schematic(n,sid):
 palette=[{'Name':(8,'minecraft:grass_block')},{'Name':(8,'trainutils:'+n)}]
 blocks=[{'pos':(9,(3,[x,0,z])),'state':(3,0)} for x in range(5) for z in range(5)]+[{'pos':(9,(3,[2,1,2])),'state':(3,1)}]
 if n=='train_speedometer':blocks[-1]['nbt']=(10,{'id':(8,'trainutils:train_speedometer')})
 root={'DataVersion':(3,3955),'size':(9,(3,[5,8,5])),'palette':(9,(10,palette)),'blocks':(9,(10,blocks)),'entities':(9,(10,[]))}
 (A/'ponder'/f'{sid}.nbt').write_bytes(gzip.compress(b'\x0a\x00\x00'+payload(10,root),mtime=0))
ids=re.findall(r'BLOCKS.register\("([a-z_]+)"',(J/'AddedContent.java').read_text())+[t+'_'+s for t in ['maple','ginkgo','willow'] for s in ['log','planks','leaves','sapling']]
colors='white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black'.split()
ids += [c+s for c in colors for s in ['_station_window','_hollow_bricks']]+['carriage_handrail','brass_handrail','platform_slab','copper_hollow_bricks']
scenes=[]
for n in ids:
 title=n.replace('_',' ').title()
 if n.endswith('_dyed_planks'):texts=['Craft eight planks with a dye to make colored wood.','Right-click placed planks with a dye to recolor them. One dye is used in Survival.']
 elif n.endswith('_sapling'):texts=['Craft an oak sapling with the matching dye and wheat seeds. Plant on dirt or grass.','Allow open space and light. Bone meal helps grow a real tree; harvest the wood and collect more saplings.']
 elif n.endswith('_leaves'):texts=['Leaves decay when disconnected from their tree.','Use shears to collect leaves for decoration. Breaking leaves can drop a sapling.']
 elif n in plants:texts=['Plant on dirt or grass. These plants have no solid collision.','Use bone meal to produce another plant for landscaping.']
 elif 'hollow' in n:texts=['Place hollow bricks to build industrial walls and vents.','The open center is real model and collision geometry. The solid frame still supports your build.']
 elif 'window' in n:texts=['Place industrial windows in station walls or train carriages.','The metal frame surrounds transparent glass. Glue the window to a carriage before assembly.']
 elif n=='train_speedometer':texts=['Place the meter facing the driver, glue it to the carriage, then assemble the train.','The display receives actual Create train speed from the server four times per second.']
 else:texts=['Place '+title+' as part of your station or landscape.','Use the recipe book for crafting. Mine the block to move it to another build.']
 pages=[texts] if n!='train_speedometer' else [texts,['Drive manually or use a schedule. Both use the same actual train speed.','The number is blocks per second, not the speed of the driving shaft.'],['Before assembly, use a Create wrench to switch units.','One block per second equals 3.6 kilometers per hour.'],['FWD and REV show the direction of travel. STOP means the train is stationary.','The displayed number is the magnitude of the speed.'],['The server sends readings to players tracking the carriage.','WAIT means a fresh reading has not arrived. A disassembled meter reads zero.']]
 for idx,lines in enumerate(pages):
  sid='restored_'+n+('_'+str(idx+1) if len(pages)>1 else '');schematic(n,sid);lang['trainutils.ponder.'+sid+'.header']=title+(' — '+str(idx+1)+'/5' if len(pages)>1 else '')
  for i,line in enumerate(lines):lang['trainutils.ponder.'+sid+'.text_'+str(i+1)]=line
  scenes.append((n,sid,lang['trainutils.ponder.'+sid+'.header'],lines))
java='''package dev.dylan.trainutils.client;
import dev.dylan.trainutils.TrainUtils;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
public final class RestoredPonder {
 public static void register(PonderSceneRegistrationHelper<ResourceLocation> h){
'''
for n,sid,title,lines in scenes:
 java+='h.addStoryBoard(TrainUtils.id('+json.dumps(n)+'),'+json.dumps(sid)+',(s,u)->{s.title('+json.dumps(sid)+','+json.dumps(title)+');s.configureBasePlate(0,0,5);s.showBasePlate();s.idle(10);s.world().showSection(u.select().position(2,1,2),Direction.DOWN);s.idle(15);'
 for line in lines:java+='s.overlay().showText(75).text('+json.dumps(line)+').pointAt(u.vector().centerOf(2,1,2)).placeNearTarget();s.idle(80);s.rotateCameraY(25);'
 java+='s.idle(10);s.markAsFinished();});\n'
java+='}}\n';(J/'client/RestoredPonder.java').write_text(java)
f=J/'client/TrainUtilsPonder.java';s=f.read_text();s=s.replace('MachinePonder.register(h);','RestoredPonder.register(h);MachinePonder.register(h);') if 'RestoredPonder.register' not in s else s;f.write_text(s)
out(A/'lang/en_us.json',lang)
out(Path(__file__).parent/'restored-scene-manifest.json',[{'block':n,'scene':s,'title':t,'text':l} for n,s,t,l in scenes]);print(f'{len(ids)} blocks, {len(scenes)} Ponder scenes generated with schematic blocks and English text.')
colors='white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black'.split()
for color in colors:recipe(color+'_dyed_planks',['#minecraft:planks']*8+['minecraft:'+color+'_dye'],8)
tag('planks',[c+'_dyed_planks' for c in colors]);tag('mineable/axe',[c+'_dyed_planks' for c in colors]);tag('dirt',['rich_soil','mossy_earth','flower_meadow','rooted_earth'])
# Custom carriage furniture shapes, retaining existing textures.
furniture={
 'train_seat':[box([2,5,2],[14,8,14],'wood'),box([2,8,12],[14,16,14],'wood')]+[box([x,0,z],[x+2,5,z+2],'iron') for x in [3,11] for z in [3,11]],
 'train_table':[box([0,11,0],[16,13,16],'wood'),box([6,0,6],[10,11,10],'iron'),box([3,0,3],[13,2,13],'brass')],
 'overhead_luggage_rack':[box([0,13,1],[16,15,3],'iron'),box([0,13,13],[16,15,15],'iron')]+[box([x,13,3],[x+1,14,13],'brass') for x in range(0,16,3)]}
for n,es in furniture.items():model(n,{'textures':{'wood':'trainutils:block/wood','iron':'trainutils:block/iron','brass':'trainutils:block/brass','particle':'trainutils:block/wood'},'elements':es})
for color in colors:
 n=color+'_hollow_bricks';tex='minecraft:block/'+color+'_terracotta';model(n,{'textures':{'clay':tex,'particle':tex},'elements':[box([0,0,0],[16,4,16],'clay'),box([0,12,0],[16,16,16],'clay'),box([0,4,0],[4,12,16],'clay'),box([12,4,0],[16,12,16],'clay')]});recipe(n,['minecraft:brick']*4+['minecraft:'+color+'_dye'],4);loot(n);lang['block.trainutils.'+n]=n.replace('_',' ').title()
for n in [c+'_station_window' for c in colors]+['carriage_handrail','brass_handrail']:
 iswindow=n.endswith('_window');color=n.removesuffix('_station_window');frame='minecraft:block/'+color+'_concrete' if iswindow else 'trainutils:block/'+('brass' if n=='brass_handrail' else 'iron')
 textures={'frame':frame,'glass':'minecraft:block/glass','particle':frame}
 post=[box([7,0,7],[9,16,9],'frame')]
 side=[box([7,0,0],[9,2,8],'frame'),box([7,14,0],[9,16,8],'frame')]+([box([7.9,2,0],[8.1,14,8],'glass')] if iswindow else [box([7,7,0],[9,9,8],'frame')])
 for suffix,es in [('post',post),('side',side),('',post+side)]:out(A/'models/block'/f'{n+("_"+suffix if suffix else "")}.json',{'render_type':'minecraft:cutout','textures':textures,'elements':es})
 out(A/'models/item'/f'{n}.json',{'parent':'trainutils:block/'+n})
 out(A/'blockstates'/f'{n}.json',{'multipart':[{'apply':{'model':'trainutils:block/'+n+'_post'}}]+[{'when':{'OR':[{f:'true'},{'north':'false','south':'false','east':'false','west':'false'}]},'apply':{'model':'trainutils:block/'+n+'_side','y':rot}} for f,rot in [('north',0),('east',90),('south',180),('west',270)]]})
 recipe(n,['minecraft:glass_pane','minecraft:'+color+'_dye','create:brass_nugget'] if iswindow else ['minecraft:iron_ingot','create:brass_ingot'],4);loot(n);lang['block.trainutils.'+n]=n.replace('_',' ').title()
for suffix,parent in [('', 'slab'),('_top','slab_top'),('_double','cube_all')]:
 textures={'all':'trainutils:block/train_floor'} if parent=='cube_all' else {'top':'trainutils:block/train_floor','bottom':'trainutils:block/train_floor','side':'trainutils:block/train_floor'}
 out(A/'models/block'/f'platform_slab{suffix}.json',{'parent':'minecraft:block/'+parent,'textures':textures})
out(A/'models/item/platform_slab.json',{'parent':'trainutils:block/platform_slab'});out(A/'blockstates/platform_slab.json',{'variants':{'type='+t:{'model':'trainutils:block/platform_slab'+suffix} for t,suffix in [('bottom',''),('top','_top'),('double','_double')]}})
recipe('platform_slab',['trainutils:train_floor'],2)
out(R/'data/trainutils/loot_table/blocks/platform_slab.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'trainutils:platform_slab','functions':[{'function':'minecraft:set_count','count':2,'conditions':[{'condition':'minecraft:block_state_property','block':'trainutils:platform_slab','properties':{'type':'double'}}]}]}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
lang['block.trainutils.platform_slab']='Platform Slab';out(A/'lang/en_us.json',lang)
tag('mineable/pickaxe',[c+'_hollow_bricks' for c in colors]+['platform_slab','carriage_handrail','brass_handrail']);tag('slabs',['platform_slab'])

n='copper_hollow_bricks';model(n,{'textures':{'clay':'trainutils:block/copper','particle':'trainutils:block/copper'},'elements':[box([0,0,0],[16,4,16],'clay'),box([0,12,0],[16,16,16],'clay'),box([0,4,0],[4,12,16],'clay'),box([12,4,0],[16,12,16],'clay')]});recipe(n,['minecraft:copper_ingot']*4,4);loot(n);lang['block.trainutils.'+n]='Copper Hollow Bricks';out(A/'lang/en_us.json',lang);tag('mineable/pickaxe',[n])

for n in ['wild_grass','wild_fern','clover_patch']:
 m=json.loads((A/'models/block'/f'{n}.json').read_text());m['parent']='minecraft:block/tinted_cross';out(A/'models/block'/f'{n}.json',m)
for tree in ['maple','ginkgo','willow']:
 n=tree+'_leaves';es=[box([0,0,0],[16,16,16],'leaf')]
 for face in es[0]['faces'].values():face['tintindex']=0
 model(n,{'render_type':'minecraft:cutout_mipped','textures':{'leaf':'trainutils:block/coconut_leaves','particle':'trainutils:block/coconut_leaves'},'elements':es})
# Custom voxel models need the standard block inventory transforms.
for path in (A/'models/block').glob('*.json'):
 m=json.loads(path.read_text())
 if 'elements' in m and 'parent' not in m and 'display' not in m:
  m['parent']='minecraft:block/block';out(path,m)
