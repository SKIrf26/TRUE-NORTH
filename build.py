#!/usr/bin/env python3
"""Builds TRUE/NORTH: www/ -> dist/web (installable PWA) and android/app/src/main/{assets,res}."""
import base64, json, os, shutil, sys
from PIL import Image, ImageDraw
ROOT = os.path.dirname(os.path.abspath(__file__))
FONTDIR = sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, 'fonts')
fonts = [('Rajdhani', w, f'rajdhani-latin-{w}-normal.woff2') for w in (500, 600, 700)] + \
        [('JetBrains Mono', w, f'jetbrains-mono-latin-{w}-normal.woff2') for w in (500, 600)] + \
        [('B612', w, f'b612-latin-{w}-normal.woff2') for w in (400, 700)] + \
        [('B612 Mono', w, f'b612-mono-latin-{w}-normal.woff2') for w in (400, 700)] + \
        [('Orbitron', w, f'orbitron-latin-{w}-normal.woff2') for w in (500, 700)] + \
        [('Cinzel', w, f'cinzel-latin-{w}-normal.woff2') for w in (600, 700)]
css = ''
for fam, w, fn in fonts:
    path = next(os.path.join(dp, fn) for dp, _, fs in os.walk(FONTDIR) if fn in fs)
    b64 = base64.b64encode(open(path, 'rb').read()).decode()
    css += f"@font-face{{font-family:'{fam}';font-weight:{w};font-style:normal;font-display:block;src:url(data:font/woff2;base64,{b64}) format('woff2')}}\n"
html = open(os.path.join(ROOT, 'www/index.html')).read().replace('/*@FONTS@*/', css)

ART = os.path.join(ROOT, 'art')
def icon(size, maskable=False):
    im = Image.open(os.path.join(ART, 'icon_maskable.png' if maskable else 'icon.png')).convert('RGBA')
    return im.resize((size, size), Image.LANCZOS)

web = os.path.join(ROOT, 'dist/web'); shutil.rmtree(web, ignore_errors=True); os.makedirs(web)
open(os.path.join(web, 'index.html'), 'w').write(html)
for s in (192, 512): icon(s).save(os.path.join(web, f'icon-{s}.png'))
icon(512, True).save(os.path.join(web, 'icon-maskable.png'))
json.dump({"name": "TRUE/NORTH", "short_name": "TRUE/NORTH", "description": "Compass, GPS, satellites, waypoints and trip computer.",
           "start_url": "./", "scope": "./", "display": "standalone", "orientation": "portrait",
           "background_color": "#0a0e0d", "theme_color": "#0a0e0d",
           "icons": [{"src": "icon-192.png", "sizes": "192x192", "type": "image/png"},
                     {"src": "icon-512.png", "sizes": "512x512", "type": "image/png"},
                     {"src": "icon-maskable.png", "sizes": "512x512", "type": "image/png", "purpose": "maskable"}]},
          open(os.path.join(web, 'manifest.webmanifest'), 'w'), indent=1)
open(os.path.join(web, 'sw.js'), 'w').write("""const V='tn-v1',F=['./','index.html','manifest.webmanifest','icon-192.png','icon-512.png','icon-maskable.png'];
self.addEventListener('install',e=>{e.waitUntil(caches.open(V).then(c=>c.addAll(F)));self.skipWaiting()});
self.addEventListener('activate',e=>{e.waitUntil(caches.keys().then(k=>Promise.all(k.filter(x=>x!==V).map(x=>caches.delete(x)))));self.clients.claim()});
self.addEventListener('fetch',e=>{e.respondWith(caches.match(e.request,{ignoreSearch:true}).then(r=>r||fetch(e.request)))});
""")

main = os.path.join(ROOT, 'android/app/src/main')
os.makedirs(os.path.join(main, 'assets'), exist_ok=True)
open(os.path.join(main, 'assets/index.html'), 'w').write(html)
for dn, s in (('mdpi', 48), ('hdpi', 72), ('xhdpi', 96), ('xxhdpi', 144), ('xxxhdpi', 192)):
    p = os.path.join(main, f'res/mipmap-{dn}'); os.makedirs(p, exist_ok=True)
    icon(s).save(os.path.join(p, 'ic_launcher.png'))
    icon(s * 9 // 4, True).save(os.path.join(p, 'ic_launcher_fg.png'))  # 108dp adaptive foreground
os.makedirs(os.path.join(main, 'res/mipmap-anydpi-v26'), exist_ok=True)
open(os.path.join(main, 'res/mipmap-anydpi-v26/ic_launcher.xml'), 'w').write(
    '<?xml version="1.0" encoding="utf-8"?>\n<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
    '    <background android:drawable="@android:color/black" />\n    <foreground android:drawable="@mipmap/ic_launcher_fg" />\n</adaptive-icon>\n')
print('built', len(html)//1024, 'KB html')
