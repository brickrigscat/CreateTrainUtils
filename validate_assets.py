from pathlib import Path
import json,gzip,struct
from PIL import Image
root=Path(__file__).parent/'src/main/resources';assets=root/'assets/trainutils';checks=0
for p in root.rglob('*.json'):
 data=json.loads(p.read_text());checks+=1
 if 'models' in p.parts:
  for value in data.get('textures',{}).values():
   if value.startswith('trainutils:'):assert (assets/'textures'/(value.split(':')[1]+'.png')).is_file(),(p,value)
  parent=data.get('parent','')
  if parent.startswith('trainutils:'):assert (assets/'models'/(parent.split(':')[1]+'.json')).is_file(),(p,parent)
  for e in data.get('elements',[]):
   assert all(-16<=v<=32 for v in e['from']+e['to'])
   assert all(a<b for a,b in zip(e['from'],e['to']))
   for face in e['faces'].values():assert face['texture'][1:] in data['textures']
 if 'blockstates' in p.parts:
  for variant in data['variants'].values():assert (assets/'models'/(variant['model'].split(':')[1]+'.json')).is_file()
for p in assets.rglob('*.png'):
 with Image.open(p) as im:im.verify()
 checks+=1
for block in ['stj_reader','turn_tenba','ticket_machine','announcement_speaker']:
 data=gzip.decompress((assets/'ponder'/(block+'.nbt')).read_bytes());assert data[:3]==b'\x0a\0\0';assert block.encode() in data;checks+=1
for state in ['reader_0_0','reader_0_1','reader_1_0','reader_1_1','turn_tenba','turn_tenba_open','ticket_machine_0','ticket_machine_1','announcement_speaker_0','announcement_speaker_1']:
 model=json.loads((assets/'models/block'/(state+'.json')).read_text());assert len(model['elements'])>=10;checks+=1
print(f'PASS: {checks} resource/structure checks; all model and texture references resolve.')
print('NOT TESTED HERE: actual Minecraft rendering, Ponder playback, GUI clicks, multiplayer networking.')

data=gzip.decompress((assets/'ponder/ticket_checker.nbt').read_bytes());assert data[:3]==b'\x0a\0\0' and b'minecraft:polished_andesite' in data
print('PASS: checker item-only Ponder structure decodes; no fake checker block required.')
new_blocks=['vending_machine','security_detector','departure_detector','pole','train_light']
new_tools=['creative_train_wrench','grass_cutter','vacuum']
lang=json.loads((assets/'lang/en_us.json').read_text())
for name in new_blocks+new_tools:
 assert (assets/'models/item'/f'{name}.json').is_file()
 data=gzip.decompress((assets/'ponder'/f'{name}.nbt').read_bytes());assert data[:3]==b'\x0a\0\0'
 assert f'trainutils.ponder.{name}.header' in lang and f'trainutils.ponder.{name}.text_1' in lang
 if name!='creative_train_wrench':assert (root/'data/trainutils/recipe'/f'{name}.json').is_file()
for name in new_blocks:assert (root/'data/trainutils/loot_table/blocks'/f'{name}.json').is_file()
m=json.loads((assets/'models/item/creative_train_wrench.json').read_text());assert m['loader']=='neoforge:composite'
for child in m['children'].values():
 for texture in child.get('textures',{}).values():
  if texture.startswith('trainutils:'):assert (assets/'textures'/(texture.split(':')[1]+'.png')).is_file()
assert m['children']['wrench']['parent']=='create:item/wrench/item'
assert not (root/'data/trainutils/recipe/creative_train_wrench.json').exists()
print('PASS: all eight expansion Ponders, seven survival recipes, five loot tables, and runtime composite wrench references.')

scenes=json.loads((Path(__file__).parent/'next-scenes.json').read_text())
assert len(scenes)==21
for entry in scenes:
 data=gzip.decompress((assets/'ponder'/(entry['id']+'.nbt')).read_bytes());assert data[:3]==b'\x0a\0\0'
 assert f"trainutils.ponder.{entry['id']}.header" in lang
for name in ['departure_board','luggage_trolley','coconut','coconut_sapling','coconut_leaves','coconut_juice']:
 assert sum(name in e['items'] for e in scenes)==5
for name in ['departure_board','passenger_counter','station_linker','lost_and_found','lost_and_found_pole','luggage_trolley','megaphone','banana','coconut_sapling_starter','coconut_juice']:
 assert (root/'data/trainutils/recipe'/f'{name}.json').exists()
assert json.loads((root/'data/trainutils/recipe/coconut_juice.json').read_text())['type']=='create:pressing'
assert (root/'data/trainutils/neoforge/biome_modifier/coconut_trees.json').exists()
print('PASS: 21 next-release Ponder pages, six five-page item groups, survival recipes, pressing recipe and worldgen data.')
