from pathlib import Path
import json
root=Path(__file__).parent/'src/main/resources/assets/trainutils'
for name,texture in [('screen','screen'),('trim','brass')]:
 model={'textures':{'all':'trainutils:block/'+texture,'particle':'trainutils:block/'+texture},'elements':[{'from':[0,0,0],'to':[16,16,.1],'faces':{side:{'texture':'#all'} for side in ['north','south','east','west','up','down']}}]}
 (root/'models/block'/f'board_{name}.json').write_text(json.dumps(model,indent=2))
