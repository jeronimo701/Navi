"""Convert the user-approved 01..10 concept sheet to launcher and chooser resources."""
from pathlib import Path
from PIL import Image,ImageDraw
import sys
src=Image.open(sys.argv[1]).convert("RGBA")
# Bounding rectangles exclude the sheet background and number labels, in pixels.
boxes=[(47,47,381,385),(395,48,718,385),(730,48,1051,385),(1063,47,1387,385),(1400,47,1730,385),(42,470,369,801),(380,469,714,801),(725,469,1049,801),(1060,469,1387,801),(1399,469,1734,801)]
colors=['#aa94ee','#222a36','#fbecd5','#0734c3','#150c22','#e8c99a','#11bad4','#f2f2f2','#135be9','#31103d']
res=Path('app/src/main/res'); values=[]
for i,(box,color) in enumerate(zip(boxes,colors),1):
    key=f'{i:02}'; image=src.crop(box)
    # rounded corner mask at full source resolution; inset avoids sheet artifacts.
    w,h=image.size; mask=Image.new('L',(w*3,h*3));d=ImageDraw.Draw(mask)
    d.rounded_rectangle((3,3,w*3-4,h*3-4),radius=72*3,fill=255)
    image.putalpha(mask.resize((w,h),Image.Resampling.LANCZOS))
    tile=image.resize((192,192),Image.Resampling.LANCZOS)
    tile.save(res/'mipmap-xxxhdpi'/f'navi_icon_{key}.png',optimize=True)
    # 108dp adaptive canvas, 72dp content; matching solid backing avoids white corners.
    fg=Image.new('RGBA',(324,324)); fg.alpha_composite(image.resize((216,216),Image.Resampling.LANCZOS),(54,54))
    fg.save(res/'drawable-nodpi'/f'navi_foreground_{key}.png',optimize=True)
    (res/'mipmap-anydpi-v26'/f'navi_icon_{key}.xml').write_text(f'<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android"><background android:drawable="@color/navi_bg_{key}"/><foreground android:drawable="@drawable/navi_foreground_{key}"/></adaptive-icon>\n')
    values.append(f'<color name="navi_bg_{key}">{color}</color>')
(res/'values'/'navi_icons.xml').write_text('<resources>\n'+'\n'.join(values)+'\n</resources>\n')
