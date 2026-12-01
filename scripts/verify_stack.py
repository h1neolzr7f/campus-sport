#!/usr/bin/env python3
"""Static architecture, MyBatis SQL-safety, and REST endpoint contract verifier for campus-sport."""
from __future__ import annotations

import argparse
import json
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
JAVA_ROOT = ROOT / "admin/src/main/java"
MAPPER_XML_DIR = ROOT / "admin/src/main/resources/mapper"
CONTROLLER_DIR = JAVA_ROOT / "com/example/project/controller"

MAPPING_RE = re.compile(
    r"@(RequestMapping|GetMapping|PostMapping|PutMapping|DeleteMapping)\s*(?:\(([^)]*)\))?"
)
VALUE_RE = re.compile(r'"([^"]*)"')


def _extract_path(arg_str: str | None) -> str:
    if not arg_str:
        return ""
    m = VALUE_RE.search(arg_str)
    return m.group(1) if m else ""


def audit_mappers() -> dict:
    xml_files = sorted(MAPPER_XML_DIR.glob("*.xml"))
    errors: list[str] = []
    sqli_hits: list[str] = []
    for xf in xml_files:
        raw = xf.read_text("utf-8", errors="replace")
        if "${" in raw:
            sqli_hits.append(xf.name)
        try:
            tree = ET.fromstring(raw)
        except ET.ParseError as exc:
            errors.append(f"{xf.name}: XML parse error: {exc}")
            continue
        ns = tree.attrib.get("namespace", "")
        if ns:
            java_file = JAVA_ROOT / (ns.replace(".", "/") + ".java")
            if not java_file.is_file():
                errors.append(f"{xf.name}: namespace {ns} missing Java interface")
    return {"mapper_xmls": len(xml_files), "sqli_dollar_hits": sqli_hits, "errors": errors}


def extract_endpoints() -> list[dict]:
    endpoints: list[dict] = []
    for cf in sorted(CONTROLLER_DIR.glob("*Controller.java")):
        src = cf.read_text("utf-8", errors="replace")
        class_pos = src.find("class ")
        prefix = ""
        if class_pos > 0:
            for m in MAPPING_RE.finditer(src[:class_pos]):
                if m.group(1) == "RequestMapping":
                    prefix = _extract_path(m.group(2))
        body = src[class_pos:] if class_pos > 0 else src
        for m in MAPPING_RE.finditer(body):
            ann = m.group(1)
            method = {
                "GetMapping": "GET",
                "PostMapping": "POST",
                "PutMapping": "PUT",
                "DeleteMapping": "DELETE",
                "RequestMapping": "ANY",
            }[ann]
            sub = _extract_path(m.group(2))
            full = "/" + "/".join(p.strip("/") for p in (prefix, sub) if p.strip("/"))
            endpoints.append({"controller": cf.stem, "method": method, "path": full})
    return endpoints


def write_api_markdown(endpoints: list[dict], out_path: Path) -> None:
    lines = [
        "# REST API Endpoint Inventory (`campus-sport`)",
        "",
        f"> Auto-extracted from `{len({e['controller'] for e in endpoints})}` Spring Boot controllers (**{len(endpoints)}** endpoints) via `python3 scripts/verify_stack.py --write-api-doc docs/API_ENDPOINTS.md`.",
        "",
        "| Controller | Method | Path |",
        "| --- | --- | --- |",
    ]
    for e in endpoints:
        lines.append(f"| `{e['controller']}` | `{e['method']}` | `{e['path']}` |")
    out_path.parent.mkdir(parents=True, exist_ok=True)
    out_path.write_text("\n".join(lines) + "\n", encoding="utf-8")


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--write-api-doc", type=Path, default=None)
    args = ap.parse_args()

    mappers = audit_mappers()
    endpoints = extract_endpoints()
    if args.write_api_doc:
        write_api_markdown(endpoints, args.write_api_doc)

    summary = {
        "controllers": len({e["controller"] for e in endpoints}),
        "rest_endpoints": len(endpoints),
        "mappers": mappers,
        "ok": not mappers["errors"] and not mappers["sqli_dollar_hits"],
    }
    print(json.dumps(summary, indent=2, ensure_ascii=False))
    return 0 if summary["ok"] else 1


if __name__ == "__main__":
    raise SystemExit(main())
