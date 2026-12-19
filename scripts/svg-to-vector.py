#!/usr/bin/env python3
"""Converts a simple Devicon SVG to an Android VectorDrawable. Exits 1 if it needs unsupported features."""
import re
import sys
import xml.etree.ElementTree as ET

UNSUPPORTED = {"defs", "linearGradient", "radialGradient", "clipPath", "mask", "use", "filter", "style", "image", "text", "pattern"}


def local(tag):
    return tag.rsplit("}", 1)[-1]


def color(value):
    if value in (None, "", "currentColor"):
        return "#9AA0A6"  # visible on light and dark surfaces
    if value == "none":
        return None
    if re.fullmatch(r"#[0-9a-fA-F]{6}", value):
        return value
    if re.fullmatch(r"#[0-9a-fA-F]{3}", value):
        return "#" + "".join(c * 2 for c in value[1:])
    named = {"white": "#FFFFFF", "black": "#000000"}
    if value in named:
        return named[value]
    raise ValueError(value)


def shape(e):
    tag, a = local(e.tag), e.attrib
    num = lambda k: float(re.sub(r"[a-z%]+", "", a.get(k, "0")))
    if tag == "path":
        return a["d"]
    if tag == "circle":
        cx, cy, r = num("cx"), num("cy"), num("r")
        return f"M{cx - r},{cy}a{r},{r} 0 1,0 {2 * r},0a{r},{r} 0 1,0 {-2 * r},0z"
    if tag == "rect":
        x, y, w, h = num("x"), num("y"), num("width"), num("height")
        return f"M{x},{y}h{w}v{h}h{-w}z"
    if tag == "polygon":
        return "M" + a["points"].strip() + "z"
    return None


def main(src, dst):
    root = ET.parse(src).getroot()
    box = [float(v) for v in root.attrib.get("viewBox", "0 0 128 128").replace(",", " ").split()]
    paths = []

    def walk(e, fill, rule):
        banned = {"transform", "style", "opacity", "fill-opacity", "rx", "ry"}
        if local(e.tag) in UNSUPPORTED or banned & set(e.attrib):
            raise ValueError(e.tag)
        fill, rule = e.attrib.get("fill", fill), e.attrib.get("fill-rule", rule)
        d = shape(e)
        if d and color(fill):
            paths.append((d, color(fill), rule))
        for child in e:
            walk(child, fill, rule)

    walk(root, None, "nonzero")
    if not paths:
        raise ValueError("empty")
    lines = [
        '<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" '
        f'android:height="24dp" android:viewportWidth="{box[2]:g}" android:viewportHeight="{box[3]:g}">'
    ]
    for d, c, rule in paths:
        fill_type = 'android:fillType="evenOdd" ' if rule == "evenodd" else ""
        lines.append(f'  <path android:fillColor="{c}" {fill_type}android:pathData="{d}"/>')
    lines.append("</vector>")
    open(dst, "w").write("\n".join(lines) + "\n")


if __name__ == "__main__":
    try:
        main(sys.argv[1], sys.argv[2])
    except (ValueError, KeyError, ET.ParseError):
        sys.exit(1)
