# Runs in generate_assets.py's namespace. Original procedural textures, models, and scene definitions.
texture('wood',(121,82,46));texture('screen',(14,29,27));texture('leaf',(47,112,54));texture('yellow',(227,188,44))
def nm(es):
 m=model(es);m['textures'].update({n:'trainutils:block/'+n for n in ['wood','screen','leaf','yellow']});return m
# Original 32px icons.
for name in ['banana','coconut','coconut_juice','coconut_sapling','station_linker','megaphone']:
 im=Image.new('RGBA',(32,32));d=ImageDraw.Draw(im)
 if name=='banana':
  d.polygon([(4,5),(8,4),(9,13),(15,20),(23,21),(29,17),(27,24),(20,28),(12,26),(5,19),(3,11)],fill='#d4a928');d.line([(7,7),(9,17),(16,24),(24,23)],fill='#ffe56d',width=3);d.rectangle((4,3,8,6),fill='#6b5730')
 elif name=='coconut':
  d.ellipse((3,3,29,29),fill='#5e3d28');d.ellipse((5,4,27,26),fill='#95673f');d.arc((7,4,24,28),80,280,fill='#bd8f55',width=2)
  for x,y in [(17,8),(22,10),(19,14)]:d.rectangle((x,y,x+2,y+2),fill='#342619')
 elif name=='coconut_juice':
  d.ellipse((4,10,28,29),fill='#85552f');d.rectangle((4,9,28,17),fill='#95673f');d.ellipse((4,7,28,17),fill='#e5d9ba');d.ellipse((7,9,25,14),fill='#c1e5db');d.line((20,13,25,2),fill='#f4ebcb',width=2)
 elif name=='coconut_sapling':
  d.rectangle((14,12,17,30),fill='#96683f')
  for pts in [[(16,12),(3,7),(2,15)],[(16,12),(7,1),(14,3)],[(16,12),(26,2),(28,7)],[(16,12),(31,14),(27,18)]]:d.polygon(pts,fill='#4e9a4d')
 elif name=='station_linker':
  d.rounded_rectangle((9,7,23,29),2,fill='#b9954d');d.rectangle((11,11,21,21),fill='#193f38');d.line((16,7,22,1),fill='#555e63',width=3);d.rectangle((14,24,18,26),fill='#8ae1a5')
 else:
  d.polygon([(3,12),(12,12),(27,4),(27,26),(12,19),(3,19)],fill='#bba273');d.rectangle((12,19,17,29),fill='#35444a');d.rectangle((25,4,29,26),fill='#e4d8ac')
 im.save(A/'textures/item'/f'{name}.png');js(Path('models/item')/f'{name}.json',{'parent':'minecraft:item/generated','textures':{'layer0':'trainutils:item/'+name}})
# Leaf texture has real cutout holes and original coconut specks.
im=Image.open(A/'textures/block/leaf.png').convert('RGBA');d=ImageDraw.Draw(im)
for x,y in [(2,2),(7,3),(12,11),(4,13),(10,7)]:d.rectangle((x,y,x+1,y+1),fill=(0,0,0,0))
for x,y in [(4,7),(11,3)]:d.rectangle((x,y,x+2,y+2),fill='#89613c')
im.save(A/'textures/block/coconut_leaves.png')
# Decorative sign texture.
im=Image.new('RGBA',(64,32),'#223a40');d=ImageDraw.Draw(im);d.rectangle((0,0,63,31),outline='#c6a55b',width=3);d.text((7,4),'LOST &',fill='#f0d99b');d.text((10,17),'FOUND',fill='#f0d99b');im.save(A/'textures/block/lost_sign.png')
blocks=['departure_board','passenger_counter','lost_and_found','lost_and_found_pole','coconut_sapling','coconut_leaves']
for name in blocks:
 if name=='departure_board':es=[box([0,0,0],[16,16,3],'iron'),box([2,4,3],[4,12,6],'copper'),box([12,4,3],[14,12,6],'copper'),box([.5,.5,-.05],[15.5,15.5,.2],'brass'),box([1,1,-.1],[15,15,0],'screen')];m=nm(es)
 elif name=='passenger_counter':m=nm([box([0,0,0],[16,1,16],'iron'),box([1,1,1],[15,2,15],'brass'),box([3,1.8,3],[13,2.1,13],'screen'),box([2,1.9,2],[3,2.2,14],'green'),box([13,1.9,2],[14,2.2,14],'green')])
 elif name=='lost_and_found':
  m=nm([box([0,0,0],[16,16,16],'wood'),box([0,2,-.1],[16,4,16.1],'iron'),box([0,12,-.1],[16,14,16.1],'iron'),box([2,5,-.2],[14,11,0],'sign')]);m['textures']['sign']='trainutils:block/lost_sign'
 elif name=='lost_and_found_pole':
  m=nm([box([7,0,7],[9,16,9],'iron'),box([1,10,6],[15,16,10],'brass'),box([1.5,10.5,5.9],[14.5,15.5,6],'sign')]);m['textures']['sign']='trainutils:block/lost_sign'
 elif name=='coconut_sapling':m={'parent':'minecraft:block/cross','render_type':'minecraft:cutout','textures':{'cross':'trainutils:item/coconut_sapling'}}
 else:m={'parent':'minecraft:block/leaves','render_type':'minecraft:cutout_mipped','textures':{'all':'trainutils:block/coconut_leaves'}}
 js(Path('models/block')/f'{name}.json',m)
 variants={f'facing={f}':{'model':'trainutils:block/'+name,'y':rot} for f,rot in [('north',0),('east',90),('south',180),('west',270)]} if name in ['departure_board','passenger_counter'] else {'':{'model':'trainutils:block/'+name}}
 js(Path('blockstates')/f'{name}.json',{'variants':variants})
 if name!='coconut_sapling':js(Path('models/item')/f'{name}.json',{'parent':'trainutils:block/'+name})
# Push trolley: wheels, luggage tray, two uprights and handle in the player's hands.
es=[box([1,3,0],[15,5,15],'brass'),box([1,5,1],[15,6,14],'wood'),box([2,5,13],[3,26,14],'iron'),box([13,5,13],[14,26,14],'iron'),box([2,25,13],[14,27,15],'iron'),box([3,6,2],[13,16,12],'casing'),box([3,10,1.9],[13,11,12.1],'copper'),box([5,16,5],[11,18,8],'iron')]
for x in [2,12]:
 for z in [2,12]:es.append(box([x-1,0,z-1],[x+2,4,z+2],'iron'))
m=nm(es);m['display'].update({'thirdperson_righthand':{'rotation':[0,0,0],'translation':[0,-8,-4],'scale':[.9,.9,.9]},'thirdperson_lefthand':{'rotation':[0,0,0],'translation':[0,-8,-4],'scale':[.9,.9,.9]},'firstperson_righthand':{'rotation':[0,-15,0],'translation':[-4,-7,-5],'scale':[.65,.65,.65]},'firstperson_lefthand':{'rotation':[0,15,0],'translation':[-4,-7,-5],'scale':[.65,.65,.65]},'gui':{'rotation':[30,225,0],'translation':[0,-2,0],'scale':[.55,.55,.55]}});js(Path('models/item/luggage_trolley.json'),m)
# Food status icon.
(A/'textures/mob_effect').mkdir(exist_ok=True);Image.open(A/'textures/item/coconut.png').resize((18,18),Image.Resampling.NEAREST).save(A/'textures/mob_effect/coconut_fullness.png')
# Loot; natural leaf decay supplies coconuts and replacement saplings.
for name in blocks:
 if name=='coconut_leaves':
  pools=[{'rolls':1,'entries':[{'type':'minecraft:item','name':'trainutils:coconut'}],'conditions':[{'condition':'minecraft:random_chance','chance':.25},{'condition':'minecraft:survives_explosion'}]},{'rolls':1,'entries':[{'type':'minecraft:item','name':'trainutils:coconut_sapling'}],'conditions':[{'condition':'minecraft:random_chance','chance':.12},{'condition':'minecraft:survives_explosion'}]}]

  harvest={'condition':'minecraft:any_of','terms':[{'ability':'shears_dig','condition':'neoforge:can_item_perform_ability'},{'condition':'minecraft:match_tool','predicate':{'predicates':{'minecraft:enchantments':[{'enchantments':'minecraft:silk_touch','levels':{'min':1}}]}}}]}
  for pool in pools:pool['conditions'].append({'condition':'minecraft:inverted','term':harvest})
  pools.append({'rolls':1,'entries':[{'type':'minecraft:item','name':'trainutils:coconut_leaves'}],'conditions':[harvest]})
 else:pools=[{'rolls':1,'entries':[{'type':'minecraft:item','name':'trainutils:'+name}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]
 (R/'data/trainutils/loot_table/blocks'/f'{name}.json').write_text(json.dumps({'type':'minecraft:block','pools':pools}))
recipes={'departure_board':('create:display_board','create:brass_ingot'),'passenger_counter':('minecraft:heavy_weighted_pressure_plate','minecraft:iron_ingot'),'lost_and_found':('minecraft:barrel','minecraft:gold_nugget'),'lost_and_found_pole':('minecraft:oak_sign','minecraft:iron_ingot'),'station_linker':('minecraft:compass','create:brass_ingot'),'luggage_trolley':('minecraft:chest','minecraft:iron_ingot'),'megaphone':('minecraft:note_block','create:brass_ingot')}
for name,(center,metal) in recipes.items():(R/'data/trainutils/recipe'/f'{name}.json').write_text(json.dumps({'type':'minecraft:crafting_shaped','category':'misc','pattern':[' M ','MCM',' R '],'key':{'M':{'item':metal},'C':{'item':center},'R':{'item':'minecraft:redstone'}},'result':{'id':'trainutils:'+name,'count':1}}))
for name,ingredients in {'banana':['minecraft:apple','minecraft:yellow_dye'],'coconut_sapling':['minecraft:jungle_sapling','trainutils:coconut']}.items():(R/'data/trainutils/recipe'/f'{name}.json').write_text(json.dumps({'type':'minecraft:crafting_shapeless','category':'misc','ingredients':[{'item':i} for i in ingredients],'result':{'id':'trainutils:'+name,'count':1}}))
(R/'data/trainutils/recipe/coconut_juice.json').write_text(json.dumps({'type':'create:pressing','ingredients':[{'item':'trainutils:coconut'}],'results':[{'id':'trainutils:coconut_juice','count':1}]}))
# Natural palms on beaches in NEW chunks. Existing worlds can craft a starter sapling.
(R/'data/trainutils/recipe/coconut_sapling_starter.json').write_text(json.dumps({'type':'minecraft:crafting_shapeless','category':'misc','ingredients':[{'item':'minecraft:jungle_sapling'},{'item':'minecraft:cocoa_beans'}],'result':{'id':'trainutils:coconut_sapling','count':1}}))
for folder,name,data in [('worldgen/configured_feature','coconut_tree',{'type':'trainutils:coconut_tree','config':{}}),('worldgen/placed_feature','coconut_tree',{'feature':'trainutils:coconut_tree','placement':[{'type':'minecraft:rarity_filter','chance':4},{'type':'minecraft:in_square'},{'type':'minecraft:heightmap','heightmap':'WORLD_SURFACE_WG'},{'type':'minecraft:biome'}]}),('neoforge/biome_modifier','coconut_trees',{'type':'neoforge:add_features','biomes':['minecraft:beach'],'features':'trainutils:coconut_tree','step':'vegetal_decoration'})]:
 p=R/'data/trainutils'/folder/f'{name}.json';p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(data))
for tag,values in {'leaves':['trainutils:coconut_leaves'],'saplings':['trainutils:coconut_sapling'],'mineable/axe':['trainutils:lost_and_found'],'mineable/pickaxe':['trainutils:departure_board','trainutils:passenger_counter','trainutils:lost_and_found_pole']}.items():
 p=R/'data/minecraft/tags/block'/f'{tag}.json';p.parent.mkdir(parents=True,exist_ok=True);old=json.loads(p.read_text()) if p.exists() else {'replace':False,'values':[]};old['values']+=values;p.write_text(json.dumps(old))
# Scene plan: five real pages each for the board, trolley, and coconut system.
scenes=[]
def page(id,title,kind,texts,items):scenes.append((id,title,kind,texts,items))
page('board_1','Departure Board 1/5: link a station','board',['Place boards next to each other in a FILLED RECTANGLE, facing the same way. Up to 8 wide and 4 tall join into one display.','The panels must have the same owner. Use the Station Linker on a Create station, then on ANY joined panel.','One large screen shares up to 64 station or counter links. Wider and taller screens make the lettering larger.'],['departure_board'])
page('board_2','Departure Board 2/5: real railway distance','board',['Shows trains on the connected approach side BEHIND the station, including manually driven and stopped trains. No schedule is required.','Distances follow actual rail lengths, including curves. Manual trains use the shortest drivable upstream path at junctions.','Nearest trains appear first. Trains spanning the station marker show AT PLATFORM; trains ahead or on disconnected tracks are excluded.'],['departure_board'])
page('board_3','Departure Board 3/5: passenger entries','counter',['Place a Passenger Counter across the walking route. It is a thin, pass-through sensor.','Each player entering adds one. Standing inside does not repeatedly count; leave and reenter to count again.','Link the counter to the board using the same Station Linker. This measures entries, not live train occupancy.'],['departure_board'])
page('board_4','Departure Board 4/5: multiple links','board',['Select another station or counter, then click ANY joined panel. All panels share their connections and live rows.','Rows page automatically. Right-click for the full list in chat. A train behind the station may be stopped or moving away; arrival is not guaranteed.','Keep linked blocks loaded in this dimension. Rail search is bounded to 32768 blocks and 8192 directed edges; limits are reported on screen.'],['departure_board'])
page('board_5','Departure Board 5/5: reset and ownership','board',['Only the owner or an operator can edit links. Incomplete shapes or different owners stay separate; fill the rectangle to join it.','Shift-right-click any panel with a Create wrench to clear the WHOLE screen. Removing a panel normally keeps links on surviving panels.','Links are saved on every joined panel. Shift-wrench an owned Passenger Counter to reset its entries to zero.'],['departure_board'])
page('trolley_1','Luggage Trolley 1/5: carry your storage','trolley',['The Luggage Trolley is a portable item with 54 storage slots, the size of a double chest.','Hold it to carry the wheeled trolley model in front of you. It does not spawn a separate vehicle.'],['luggage_trolley'])
page('trolley_2','Luggage Trolley 2/5: drop items onto it','trolley',['In your inventory, pick up an item stack and click it onto the trolley icon to store it.','Matching stacks merge first; then empty slots fill. Any overflow stays on your cursor.'],['luggage_trolley'])
page('trolley_3','Luggage Trolley 3/5: open the chest screen','trolley',['Hold the trolley and right-click to open its double-chest screen.','You can also right-click its icon with an empty cursor while it is in your inventory.','Take items out using normal inventory clicks or shift-clicks. The trolley itself is locked while open.'],['luggage_trolley'])
page('trolley_4','Luggage Trolley 4/5: saved luggage','trolley',['Close the screen, move the trolley, drop it or save the world: its contents remain attached to that item.','Item names, enchantments and other stack data are preserved. Two different trolleys keep separate contents.'],['luggage_trolley'])
page('trolley_5','Luggage Trolley 5/5: storage limits','trolley',['Trolleys and other container items cannot be nested inside the trolley.','There are 54 stack slots, not unlimited storage. Filled trolleys can still be lost if their dropped item is destroyed.','Keep your Vacuum put away when dropping luggage!'],['luggage_trolley'])
page('coconut_1','Coconuts 1/5: grow a coconut tree','tree',['Find coconut palms on beaches in newly generated chunks, or craft a sapling from a jungle sapling and cocoa beans.','Plant on dirt or grass. Give it room and bonemeal, or wait for growth.','Coconut leaves drop coconuts and more saplings. The trunk is ordinary jungle wood.'],['coconut','coconut_sapling','coconut_leaves','coconut_juice'])
page('coconut_2','Coconuts 2/5: the giant nut','fat',['COCO NUT NUT IS A GIANT NUT! IF YOU EAT TOO MUCH YOU WILL GET VERY FAT!','Eat twenty coconuts to gain the playful Very Full effect for one hour at normal game speed.','Your player model becomes wider. This is a visual effect: your movement and collision size stay normal.'],['coconut','coconut_sapling','coconut_leaves','coconut_juice'])
page('coconut_3','Coconuts 3/5: press coconut juice','press',['Place a coconut on a depot beneath a Create Mechanical Press. Supply rotational power to the press.','One pressed coconut makes one Coconut Juice. Belts can feed and collect the recipe too.','This is an actual Create pressing recipe, not a custom pretend machine.'],['coconut','coconut_sapling','coconut_leaves','coconut_juice'])
page('coconut_4','Coconuts 4/5: drink your juice','juice',['Drink Coconut Juice to restore food. It returns an empty glass bottle.','Juice does not count toward the twenty-coconut secret. Only eating whole coconuts counts.'],['coconut','coconut_sapling','coconut_leaves','coconut_juice'])
page('coconut_5','Coconuts 5/5: remove the effect','fat',['Very Full lasts 72000 game ticks. Milk removes it like other ordinary effects.','With permission, use: /effect clear @s trainutils:coconut_fullness','Your eating counter resets when the twentieth coconut triggers the effect. It is saved with your player.'],['coconut','coconut_sapling','coconut_leaves','coconut_juice'])
page('passenger_counter','Passenger Counter: count entries','counter',['Place this pass-through sensor on a walkway. Each new player entry adds one to its saved count.','Use the Station Linker on the counter, then a Departure Board to display its count.','The owner can shift-right-click with a Create wrench to reset. This is an entry total, not unique visitors.'],['passenger_counter'])
page('lost_and_found','Lost & Found: a station barrel','lost',['This is a retextured, barrel-sized container with 27 slots. Right-click to open it.','Players put found items inside and retrieve them normally. It does not automatically vacuum items.','Breaking the box drops its stored contents.'],['lost_and_found'])
page('lost_and_found_pole','Lost & Found pole: point the way','lostpole',['Place this decorative sign pole beside your Lost & Found box.','It has no redstone, storage, collection or linking function. It simply helps passengers find the box.'],['lost_and_found_pole'])
page('megaphone','Megaphone: speak through chat','megaphone',['Hold the megaphone in your main hand and type in chat. Players within range hear their local narrator.','Right-click cycles the hearing radius: 16, 32, 64 or 128 blocks, in the same dimension.','Narrator voice volume belongs to each listener. The API cannot set quiet or loud per message.','Each listener can mute Train Utils narration with the Voice setting. A text copy still arrives.'],['megaphone'])
page('banana','Banana: a yellow station snack','banana',['The banana works like an apple: four food points and the same saturation.','Craft an apple with yellow dye, then eat it normally. Find it in the Extra creative tab.'],['banana'])
page('station_linker','Station Linker: connect multiple sources','linker',['Right-click a Create station or Passenger Counter to select it. Then right-click your Departure Board.','Repeat with other sources to add up to 16 links. One source can feed multiple boards.','Only the board owner or an operator can change its links. Sources must be loaded in the same dimension.'],['station_linker'])
# NBT base plus demonstration blocks.
for sid,title,kind,texts,items in scenes:
 palette=[{'Name':(8,'minecraft:polished_andesite')}];blocksnbt=[{'pos':(9,(3,[x,0,z])),'state':(3,0)} for x in range(5) for z in range(5)]
 def put(x,y,z,name,props=None):
  v={'Name':(8,name)}
  if props:v['Properties']=(10,{k:(8,str(val)) for k,val in props.items()})
  palette.append(v);blocksnbt.append({'pos':(9,(3,[x,y,z])),'state':(3,len(palette)-1)})
 if kind=='board':put(2,1,2,'trainutils:departure_board',{'facing':'north'})
 if kind=='counter':put(2,1,2,'trainutils:passenger_counter',{'facing':'north'});put(3,2,3,'trainutils:departure_board',{'facing':'north'})
 if kind=='lost':put(2,1,2,'trainutils:lost_and_found')
 if kind=='lostpole':put(2,1,2,'trainutils:lost_and_found_pole');put(3,1,2,'trainutils:lost_and_found')
 if kind=='tree':
  put(2,1,2,'minecraft:dirt');put(2,2,2,'trainutils:coconut_sapling',{'stage':'0'})
 if kind=='press':put(2,1,2,'create:depot');put(2,3,2,'create:mechanical_press',{'axis':'x','waterlogged':'false'})
 root={'DataVersion':(3,3955),'size':(9,(3,[5,10,5])),'palette':(9,(10,palette)),'blocks':(9,(10,blocksnbt)),'entities':(9,(10,[]))};(A/'ponder'/f'{sid}.nbt').write_bytes(gzip.compress(b'\x0a\x00\x00'+payload(10,root),mtime=0))
# Runtime scene definitions are data in Java; every storyboard has its own title/text translations.
lang=json.loads((A/'lang/en_us.json').read_text());names={'departure_board':'Departure Board','passenger_counter':'Passenger Counter','lost_and_found':'Lost & Found','lost_and_found_pole':'Lost & Found Pole','coconut_sapling':'Coconut Sapling','coconut_leaves':'Coconut Leaves','luggage_trolley':'Luggage Trolley','station_linker':'Station Linker','megaphone':'Megaphone','banana':'Banana','coconut':'Coconut','coconut_juice':'Coconut Juice'}
for name,label in names.items():lang[('block.' if name in ['departure_board','passenger_counter','lost_and_found','lost_and_found_pole','coconut_sapling','coconut_leaves'] else 'item.')+'trainutils.'+name]=label
lang['effect.trainutils.coconut_fullness']='Very Full'
registration=[]
for sid,title,kind,texts,items in scenes:
 lang[f'trainutils.ponder.{sid}.header']=title
 for i,text in enumerate(texts,1):lang[f'trainutils.ponder.{sid}.text_{i}']=text
 for item in items:registration.append(f'        h.addStoryBoard(TrainUtils.id({json.dumps(item)}),{json.dumps(sid)},(s,u)->page(s,u,{json.dumps(sid)},{json.dumps(title)},{json.dumps(kind)},new String[]{{'+','.join(json.dumps(t) for t in texts)+'}));')
js(Path('lang/en_us.json'),lang)
template=(Path(__file__).parent/'NextPonder.template').read_text();(Path(__file__).parent/'src/main/java/dev/dylan/trainutils/client/NextPonder.java').write_text(template.replace('/*REGISTRATION*/','\n'.join(registration)))
(Path(__file__).parent/'next-scenes.json').write_text(json.dumps([{'id':sid,'kind':kind,'items':items,'duration':len(texts)*100+100} for sid,title,kind,texts,items in scenes],indent=2))
print('Next release: 6 blocks, 6 items, 21 unique Ponder pages, recipes and coconut world generation.')

# Preserve the approved original item artwork when regenerating other assets.
import shutil
for texture in (Path(__file__).parent/'artwork/item-refresh/game').glob('*.png'):
 shutil.copy2(texture,A/'textures/item'/texture.name)
