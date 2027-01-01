"""Install the approved icon resources. Gameplay classes are not modified."""
from pathlib import Path
from PIL import Image
import json
root=Path(__file__).parent
resources=root/'src/main/resources'
with Image.open(root/'artwork/approved_train_icon.png') as image:
    image.convert('RGBA').resize((512,512),Image.Resampling.LANCZOS).save(resources/'trainutils_logo.png')
    image.convert('RGBA').resize((256,256),Image.Resampling.LANCZOS).save(resources/'assets/trainutils/textures/item/railway_emblem.png')
model={'parent':'minecraft:item/generated','textures':{'layer0':'trainutils:item/railway_emblem'}}
(resources/'assets/trainutils/models/item/railway_emblem.json').write_text(json.dumps(model,indent=2)+'\n')
p=resources/'META-INF/neoforge.mods.toml'
s=p.read_text()
if 'logoFile =' not in s:s=s.replace('displayName="Create: Train Utils"','displayName="Create: Train Utils"\nlogoFile = "trainutils_logo.png"')
p.write_text(s)
