#!/usr/bin/env python3
"""Extract the B-II banks from the annexes of Resolución Directoral 004-2020-MTC/18.

That document is a numbered list ("12.- ...", "a) ...", "Respuesta: c"), not the table the
other balotarios print, so parse_questions.py and extract_images.py do not read it. Annex I
is the balotario of both B-IIa and B-IIb; annex II is B-IIc's. It prints no topic and no
fundamento, so the records carry neither.

Signs: when A-I asks the same question, the bank shows the artwork A-I already ships, which
is sharper than the scan this document prints. The rest are cut from the PDF.

Usage:  python3 extract_annex.py        # rewrites b2a, b2b and b2c
"""
import html
import json
import re
import subprocess
import tempfile
import xml.etree.ElementTree as ET
from difflib import SequenceMatcher
from pathlib import Path

from audit_questions import ANNEX, EXAMS, IMG_DIR, JSON_DIR, OPT_PREFIX, PDF_DIR, toks

LETTERHEAD = 108     # pt: the page's own header, logo included, ends above this
XML_SCALE = 1.5      # pdftohtml's pixels per point
# A-I asks this one too, but its picture lost the solid line the question is about
OWN_PICTURE = {182}


def text_lines(pdf: Path):
    """[(page, top, left, text)] in reading order."""
    out = subprocess.run(["pdftotext", "-bbox-layout", str(pdf), "-"],
                         capture_output=True, text=True, check=True).stdout
    lines = []
    for pno, page in enumerate(re.findall(r"<page .*?</page>", out, re.S), 1):
        words = sorted((float(y), float(x), float(end), html.unescape(w)) for x, y, end, w in re.findall(
            r'<word xMin="([\d.]+)" yMin="([\d.]+)" xMax="([\d.]+)"[^>]*>(.*?)</word>', page))
        rows = []
        for y, x, end, w in words:
            if rows and y - rows[-1][0] < 4:
                rows[-1][1].append((x, end, w))
            else:
                rows.append((y, [(x, end, w)]))
        for y, row in rows:
            row.sort()
            # the "fi" and "fl" ligatures come from another font, as words of their own that
            # touch the previous one
            text = "".join(("" if i == 0 or x - row[i - 1][1] < 1 else " ") + w
                           for i, (x, _end, w) in enumerate(row))
            text = re.sub(r"\s+", " ", text.replace("ﬁ", "fi").replace("ﬂ", "fl")).strip()
            if y >= LETTERHEAD:
                lines.append((pno, y, row[0][0], text))
    return lines


def questions(pdf: Path, annex: str):
    """The annex's questions, each with where it starts (page, top)."""
    found, inside = [], False
    for page, top, left, text in text_lines(pdf):
        if re.fullmatch(r"ANEXO I+", text):
            inside = text == f"ANEXO {annex}"
            continue
        if not inside or re.fullmatch(r"\d{7}-\d", text):     # the gazette's own notice number
            continue
        q = found[-1] if found else None
        if (m := re.match(r"(\d{1,3})\.- ?(.*)", text)) and left < 100 and int(m[1]) == len(found) + 1:
            found.append({"id": int(m[1]), "title": m[2], "answer": "", "options": [], "at": (page, top)})
        elif q is None:
            continue                                          # the annex's heading
        elif (m := re.match(r"([a-d])\) ?", text)) and left < 100 and m[1] == "abcd"[len(q["options"]):][:1]:
            q["options"].append(text)
        elif m := re.match(r"Respuesta ?: ?([a-dA-D])$", text):
            q["answer"] = m[1].lower()
        elif q["answer"]:
            raise ValueError(f"{pdf.name}: loose line after question {q['id']}: {text!r}")
        elif q["options"]:
            q["options"][-1] += " " + text
        else:
            q["title"] += " " + text
    return found


def pictures(pdf: Path, asked, out: Path):
    """{question id: picture file}, each picture given to the question it is printed under."""
    subprocess.run(["pdftohtml", "-xml", "-nodrm", "-q", str(pdf), str(out / "x")], check=True)
    found = {}
    for page in ET.fromstring((out / "x.xml").read_text(encoding="utf-8", errors="replace")).iter("page"):
        for im in page.iter("image"):
            top, height = int(im.get("top")), int(im.get("height"))
            if (top + height) / XML_SCALE < LETTERHEAD:
                continue
            middle = (int(page.get("number")), (top + height / 2) / XML_SCALE)
            owner = max((q for q in asked if q["at"] <= middle), key=lambda q: q["at"], default=None)
            if owner and owner is not asked[-1]:
                found.setdefault(owner["id"], Path(im.get("src")))
    return found


def same_question(q, bank):
    """The bank's record with the same wording, if any."""
    def words(r):
        return toks(r["title"]) + sorted(w for o in r["options"] for w in toks(OPT_PREFIX.sub("", o)))
    mine = words(q)
    best = max(bank, key=lambda r: SequenceMatcher(None, mine, words(r), autojunk=False).ratio())
    return best if SequenceMatcher(None, mine, words(best), autojunk=False).ratio() >= 0.9 else None


def main():
    from PIL import Image
    a1 = [q for q in json.loads((JSON_DIR / "a1_questions.json").read_text())["data"] if q.get("imagens")]
    for exam, annex in ANNEX.items():
        pdf, category = PDF_DIR / EXAMS[exam][0], EXAMS[exam][1]
        asked = questions(pdf, annex)
        with tempfile.TemporaryDirectory() as td:
            shown = pictures(pdf, asked, Path(td))
            data = []
            for q in asked:
                record = {"id": q["id"], "category": category, "title": q["title"],
                          "answer": q["answer"], "options": q["options"]}
                if q["id"] in shown:
                    twin = None if q["id"] in OWN_PICTURE else same_question(q, a1)
                    # both annexes number the shared questions alike, so one file serves the three banks
                    record["imagens"] = twin["imagens"] if twin else [f"q{q['id']}_a_b2a"]
                    if not twin:
                        Image.open(shown[q["id"]]).convert("RGB").save(
                            IMG_DIR / f"q{q['id']}_a_b2a.webp", quality=90)
                data.append(record)
        (JSON_DIR / f"{exam}_questions.json").write_text(
            json.dumps({"data": data}, ensure_ascii=False, indent=4))
        print(f"{exam}: {len(data)} questions, {len(shown)} with a picture, "
              f"{[q['id'] for q in data if q.get('imagens', [''])[0].endswith('_b2a')]} cut from the PDF")


if __name__ == "__main__":
    main()
