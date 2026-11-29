# New font packs for the Ronevis store: picks files, makes static weights out of variable fonts, and prints the
# catalog.json entries. Sources are in ronevis-store-src/gfonts (Google Fonts, OFL) and the rastikerdar folders.
import json, os, pathlib, re, sys
from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont

SRC = pathlib.Path(os.environ.get("STORE_SRC", "/Volumes/Datas/Developments/_scratch/ronevis-store-src"))
OUT = SRC / "gfonts-static"
NAMES = {100: "Thin", 200: "ExtraLight", 300: "Light", 400: "Regular", 500: "Medium", 600: "SemiBold", 700: "Bold", 800: "ExtraBold", 900: "Black"}

# (family folder, display name for files, weights to make from a variable font, or None to take the static files listed)
PACKS = [
    ("fa_Modern", "مدرن", [("cairo", "Cairo", [400, 700]), ("almarai", "Almarai", None), ("changa", "Changa", [400, 700]),
                           ("mada", "Mada", [400, 700]), ("alexandria", "Alexandria", [400, 700])]),
    ("fa_Readable", "خوانا", [("notosansarabic", "NotoSansArabic", [400, 600, 700]), ("ibmplexsansarabic", "IBMPlexSansArabic", ["Regular", "Medium", "Bold"]),
                              ("rubik", "Rubik", [400, 700]), ("beiruti", "Beiruti", [400, 700])]),
    ("fa_Kufi", "کوفی", [("notokufiarabic", "NotoKufiArabic", [400, 700]), ("kufam", "Kufam", [400, 700]), ("reemkufifun", "ReemKufiFun", [400, 700]),
                         ("reemkufiink", "ReemKufiInk", None), ("elmessiri", "ElMessiri", [400, 700])]),
    ("fa_Playful", "شاد و بازیگوش", [("lemonada", "Lemonada", [400, 700]), ("baloobhaijaan2", "BalooBhaijaan2", [400, 800]),
                                     ("playpensansarabic", "PlaypenSansArabic", [400, 700]), ("handjet", "Handjet", [400, 700]),
                                     ("badeendisplay", "BadeenDisplay", None), ("vibes", "Vibes", None)]),
    ("fa_BoldTitles", "تیتر جسور", [("rakkas", "Rakkas", None), ("blaka", "Blaka", None), ("blakahollow", "BlakaHollow", None),
                                     ("blakaink", "BlakaInk", None), ("qahiri", "Qahiri", None)]),
    ("fa_Classic", "کلاسیک", [("lateef", "Lateef", ["Regular", "Bold"]), ("scheherazadenew", "ScheherazadeNew", ["Regular", "Bold"]),
                              ("arefruqaaink", "ArefRuqaaInk", ["Regular", "Bold"]), ("zain", "Zain", ["Regular", "Bold"])]),
    ("fa_Handwritten", "دست‌نویس", [("../nahid-font", "Nahid", None), ("../tanha-font", "Tanha", None)]),
]


def static_files(folder: pathlib.Path, pick):
    files = sorted(folder.glob("*.ttf"))
    if pick is None:
        return files
    return [f for f in files if any(re.search(rf"-{w}\.ttf$", f.name) for w in pick)]


def build():
    entries = []
    for subcat, title, families in PACKS:
        files = []
        for folder, name, weights in families:
            src = (SRC / "gfonts" / folder).resolve()
            variable = [f for f in src.glob("*.ttf") if "fvar" in TTFont(f, lazy=True) and "Italic" not in f.name]
            out = OUT / src.name
            out.mkdir(parents=True, exist_ok=True)
            if weights and isinstance(weights[0], int) and variable:
                vf_path = variable[0]
                for w in weights:
                    vf = TTFont(vf_path)
                    # Every other axis (slant, width, Handjet's element axes) at its default.
                    loc = {a.axisTag: (w if a.axisTag == "wght" else a.defaultValue) for a in vf["fvar"].axes}
                    target = out / f"{name}-{NAMES[w]}.ttf"
                    inst = instantiateVariableFont(vf, loc, updateFontNames=True)
                    inst.save(target)
                    files.append(target)
            else:
                for f in static_files(src, weights if weights and isinstance(weights[0], str) else None):
                    if f.name.startswith(("Farsi", "Without")):
                        continue
                    target = out / f.name
                    target.write_bytes(f.read_bytes())
                    files.append(target)
            lic = next((p for p in [src / "OFL.txt", src / "LICENSE"] if p.exists()), None)
            if lic:
                (out / lic.name).write_bytes(lic.read_bytes())
        entries.append({
            "subcat": subcat, "maincat": "fa", "name_fa": title,
            "files": [str(f.relative_to(SRC)) for f in files],
            "licence": "OFL-1.1" if subcat != "fa_Handwritten" else "Public domain + Apache-2.0 (Roboto glyphs)",
            "source": "https://github.com/google/fonts" if subcat != "fa_Handwritten" else "https://github.com/rastikerdar",
        })
        size = sum(f.stat().st_size for f in files) // 1024
        print(f"{subcat:16} {len(files):2} files {size:5} KB  {title}", file=sys.stderr)
    return entries


if __name__ == "__main__":
    print(json.dumps(build(), ensure_ascii=False, indent=2))
