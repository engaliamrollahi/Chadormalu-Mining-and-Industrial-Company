#!/usr/bin/env python3
"""Recomputes Play-safe SHA-256 hashes for dlc/graphic_engine/ inside dlc/manifest.json.
Never indexes .cs, .py, .apk, .dex, .jar, or .so files.
"""
import hashlib
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent  # dlc/
GE_ROOT = ROOT / "graphic_engine"
MANIFEST_PATH = ROOT / "manifest.json"
ALLOWED_EXTS = {
    "json", "glb", "gltf",
    "png", "jpg", "jpeg", "webp",
    "wav", "ogg", "mp3", "m4a", "flac",
    "md", "txt",
}

def is_safe_dlc_file(p: Path) -> bool:
    rel_parts = p.relative_to(ROOT).parts
    # Skip full Unity Editor source trees (unity_project/) from mobile DLC manifest
    if "unity_project" in rel_parts:
        return False
    ext = p.suffix.lower().lstrip(".")
    return ext in ALLOWED_EXTS

def main():
    ge_files = []
    for p in sorted(GE_ROOT.rglob("*")):
        if p.is_file() and is_safe_dlc_file(p):
            data = p.read_bytes()
            ge_files.append({
                "path": p.relative_to(ROOT).as_posix(),
                "sizeBytes": len(data),
                "sha256": hashlib.sha256(data).hexdigest().lower(),
            })

    manifest = json.loads(MANIFEST_PATH.read_text(encoding="utf-8"))
    modules = manifest.get("modules", [])
    updated = False
    for m in modules:
        if m.get("moduleId") == "graphic_engine":
            m["fileCount"] = len(ge_files)
            m["totalBytes"] = sum(f["sizeBytes"] for f in ge_files)
            m["files"] = ge_files
            updated = True
            break
    if not updated:
        raise RuntimeError("graphic_engine module missing in dlc/manifest.json")

    manifest["totalFiles"] = sum(len(m.get("files", [])) for m in modules)
    manifest["totalBytes"] = sum(sum(f.get("sizeBytes", 0) for f in m.get("files", [])) for m in modules)
    MANIFEST_PATH.write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"Synced graphic_engine: {len(ge_files)} safe DLC files, {sum(f['sizeBytes'] for f in ge_files)} bytes")

if __name__ == "__main__":
    main()
