#!/usr/bin/env python3
"""Valida y empaqueta un paquete de contenido para Claw Mania.

Uso:
    python clawpack.py CARPETA [-o salida.zip]

La carpeta puede contener collections.json, prizes.json y machines.json (mismo formato que
app/src/main/assets/content). Para probarlo sin importador: copia los JSON a
<datos de la app>/files/packs/<nombre>/ (la app los fusiona al arrancar; mismo id = sustituye).
"""
import argparse
import json
import os
import sys
import zipfile

FILES = ("collections.json", "prizes.json", "machines.json")
REQ = {
    "collections.json": ("id", "name_es", "name_en"),
    "prizes.json": ("id", "c", "r", "shape", "col", "name_es", "name_en"),
    "machines.json": ("id", "name_es", "name_en"),
}


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("folder")
    ap.add_argument("-o", "--out")
    a = ap.parse_args()
    found = [f for f in FILES if os.path.exists(os.path.join(a.folder, f))]
    if not found:
        sys.exit("No hay ningun JSON de contenido en " + a.folder)
    for f in found:
        with open(os.path.join(a.folder, f), encoding="utf-8") as fh:
            data = json.load(fh)
        assert isinstance(data, list), f + ": debe ser una lista"
        ids = set()
        for i, item in enumerate(data):
            for k in REQ[f]:
                assert k in item, f"{f}[{i}]: falta '{k}'"
            assert item["id"] not in ids, f"{f}: id repetido {item['id']}"
            ids.add(item["id"])
            if f == "prizes.json":
                assert 0 <= item["r"] <= 4, f"{item['id']}: rareza fuera de 0..4"
                assert len(item["col"]) >= 3, f"{item['id']}: hacen falta 3 colores"
    out = a.out or os.path.basename(os.path.abspath(a.folder)) + ".clawpack.zip"
    with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as z:
        for f in found:
            z.write(os.path.join(a.folder, f), f)
    print("OK:", out, "->", ", ".join(found))


if __name__ == "__main__":
    main()
