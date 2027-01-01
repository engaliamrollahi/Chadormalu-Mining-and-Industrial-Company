#!/usr/bin/env python3
"""
Reproducible, zero-dependency PBR texture & glTF 2.0 binary (.glb) asset generator
for the Chadormalu modular industrial solar-power-plant environment.

Outputs:
  unity_project/Assets/_Chadormalu/Art/Textures/tex_*_{albedo,normal,mr}.png
  unity_project/Assets/_Chadormalu/Art/Models/*.glb
  unity_project/Assets/_Chadormalu/Art/asset_stats.json

Honesty & Provenance:
- All generated textures and meshes are original procedural project assets (License: CC0-1.0).
- Dimensions are representative industrial solar-plant starter specifications
  (NOT surveyed Chadormalu engineering drawings).
- `service_vehicle_proxy_lod0.glb` and `hse_engineer_proxy_lod0.glb` are explicitly
  static articulated PROXIES (unrigged), not final production character/vehicle art.
"""

from __future__ import annotations

import json
import math
import os
import random
import struct
import zlib
from pathlib import Path
from typing import Dict, List, Optional, Tuple

ROOT = Path(__file__).resolve().parents[1]
ART_DIR = ROOT / "Assets" / "_Chadormalu" / "Art"
TEX_DIR = ART_DIR / "Textures"
MODEL_DIR = ART_DIR / "Models"


# ---------------------------------------------------------------------------
# Minimal PNG writer (RGB 8-bit, zero dependencies)
# ---------------------------------------------------------------------------

def _png_chunk(tag: bytes, data: bytes) -> bytes:
    crc = zlib.crc32(tag + data) & 0xFFFFFFFF
    return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", crc)


def save_png_rgb(path: Path, width: int, height: int, pixels: bytes) -> bytes:
    """pixels: length = width * height * 3 (row-major RGB)."""
    assert len(pixels) == width * height * 3
    raw_rows = bytearray()
    stride = width * 3
    for y in range(height):
        raw_rows.append(0)  # filter type 0 (None)
        raw_rows.extend(pixels[y * stride : (y + 1) * stride])
    ihdr = struct.pack(">IIBBBBB", width, height, 8, 2, 0, 0, 0)
    idat = zlib.compress(bytes(raw_rows), level=6)
    png_bytes = b"\x89PNG\r\n\x1a\n" + _png_chunk(b"IHDR", ihdr) + _png_chunk(b"IDAT", idat) + _png_chunk(b"IEND", b"")
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(png_bytes)
    return png_bytes


def clamp01(v: float) -> float:
    return 0.0 if v < 0.0 else (1.0 if v > 1.0 else v)


def lerp(a: float, b: float, t: float) -> float:
    return a + (b - a) * t


def _hash2(ix: int, iy: int, seed: int, period: int) -> float:
    px = ix % period
    py = iy % period
    n = (px * 374761393 + py * 668265263 + seed * 1442695041) & 0xFFFFFFFF
    n = ((n ^ (n >> 13)) * 1274126177) & 0xFFFFFFFF
    return ((n ^ (n >> 16)) & 0xFFFFFF) / float(0x1000000)


def tileable_value_noise(u: float, v: float, period: int, seed: int) -> float:
    x = u * period
    y = v * period
    x0 = int(math.floor(x))
    y0 = int(math.floor(y))
    tx = x - x0
    ty = y - y0
    sx = tx * tx * (3.0 - 2.0 * tx)
    sy = ty * ty * (3.0 - 2.0 * ty)
    n00 = _hash2(x0, y0, seed, period)
    n10 = _hash2(x0 + 1, y0, seed, period)
    n01 = _hash2(x0, y0 + 1, seed, period)
    n11 = _hash2(x0 + 1, y0 + 1, seed, period)
    return lerp(lerp(n00, n10, sx), lerp(n01, n11, sx), sy)


def fbm_tileable(u: float, v: float, base_period: int, seed: int, octaves: int = 4) -> float:
    val = 0.0
    amp = 0.5
    norm = 0.0
    p = base_period
    for i in range(octaves):
        val += tileable_value_noise(u, v, p, seed + i * 31) * amp
        norm += amp
        amp *= 0.5
        p *= 2
    return val / norm


def height_to_normal_png(path: Path, width: int, height: int, hmap: List[float], strength: float) -> bytes:
    out = bytearray(width * height * 3)
    for y in range(height):
        ym = (y - 1) % height
        yp = (y + 1) % height
        for x in range(width):
            xm = (x - 1) % width
            xp = (x + 1) % width
            dx = (hmap[y * width + xp] - hmap[y * width + xm]) * strength
            dy = (hmap[yp * width + x] - hmap[ym * width + x]) * strength
            nx, ny, nz = -dx, dy, 1.0
            inv = 1.0 / math.sqrt(nx * nx + ny * ny + nz * nz)
            idx = (y * width + x) * 3
            out[idx] = int(clamp01(nx * inv * 0.5 + 0.5) * 255)
            out[idx + 1] = int(clamp01(ny * inv * 0.5 + 0.5) * 255)
            out[idx + 2] = int(clamp01(nz * inv * 0.5 + 0.5) * 255)
    return save_png_rgb(path, width, height, bytes(out))


# ---------------------------------------------------------------------------
# PBR Texture Generators (Albedo + Normal + MetallicRoughness [G=Rough, B=Metal])
# ---------------------------------------------------------------------------

def generate_textures() -> Dict[str, bytes]:
    tex_bytes: Dict[str, bytes] = {}

    # 1. Solar Photovoltaic Half-Cell Module (256x256 embedded, crisp cells + busbars)
    w, h = 256, 256
    alb = bytearray(w * h * 3)
    mr = bytearray(w * h * 3)
    hmap = [0.5] * (w * h)
    cols, rows = 6, 12  # half-cut cell grid appearance
    for y in range(h):
        v = y / float(h)
        for x in range(w):
            u = x / float(w)
            idx = (y * w + x) * 3
            border = x < 5 or x >= w - 5 or y < 5 or y >= h - 5
            if border:
                # Anodized aluminum perimeter frame
                n = fbm_tileable(u, v, 8, 101, 2)
                c = int(172 + n * 30)
                alb[idx : idx + 3] = bytes((c, c + 4, c + 8))
                mr[idx : idx + 3] = bytes((255, int(0.36 * 255), int(0.86 * 255)))
                hmap[y * w + x] = 0.92
                continue
            cu = (u * cols) % 1.0
            cv = (v * rows) % 1.0
            gap = cu < 0.045 or cu > 0.955 or cv < 0.055 or cv > 0.945
            corner_cut = (cu < 0.09 and cv < 0.11) or (cu > 0.91 and cv < 0.11) or (cu < 0.09 and cv > 0.89) or (cu > 0.91 and cv > 0.89)
            busbar = abs(cu - 0.25) < 0.012 or abs(cu - 0.50) < 0.012 or abs(cu - 0.75) < 0.012
            finger = ((y % 4) == 0) and not gap
            dust = fbm_tileable(u, v, 6, 211, 3)
            if gap or corner_cut:
                # White/light-silver backsheet between monocrystalline cells
                alb[idx : idx + 3] = bytes((198, 204, 212))
                mr[idx : idx + 3] = bytes((255, int(0.42 * 255), int(0.10 * 255)))
                hmap[y * w + x] = 0.35
            elif busbar:
                alb[idx : idx + 3] = bytes((165, 178, 194))
                mr[idx : idx + 3] = bytes((255, int(0.24 * 255), int(0.82 * 255)))
                hmap[y * w + x] = 0.62
            else:
                cell_seed = _hash2(int(u * cols), int(v * rows), 55, 32)
                base_r = 12 + int(cell_seed * 8 + dust * 14)
                base_g = 28 + int(cell_seed * 12 + dust * 15)
                base_b = 64 + int(cell_seed * 20 + dust * 12)
                if finger:
                    base_r += 22
                    base_g += 24
                    base_b += 28
                alb[idx : idx + 3] = bytes((min(255, base_r), min(255, base_g), min(255, base_b)))
                rough = clamp01(0.12 + dust * 0.14)
                mr[idx : idx + 3] = bytes((255, int(rough * 255), int(0.28 * 255)))
                hmap[y * w + x] = 0.56 if finger else 0.52

    tex_bytes["pv_albedo"] = save_png_rgb(TEX_DIR / "tex_solar_pv_albedo.png", w, h, bytes(alb))
    tex_bytes["pv_normal"] = height_to_normal_png(TEX_DIR / "tex_solar_pv_normal.png", w, h, hmap, 3.0)
    tex_bytes["pv_mr"] = save_png_rgb(TEX_DIR / "tex_solar_pv_mr.png", w, h, bytes(mr))

    # 2. Desert Compacted Soil & Gravel (256x256 seamless, smooth organic multi-scale stones)
    alb = bytearray(w * h * 3)
    mr = bytearray(w * h * 3)
    hmap = [0.5] * (w * h)
    for y in range(h):
        v = y / float(h)
        for x in range(w):
            u = x / float(w)
            idx = (y * w + x) * 3
            macro = fbm_tileable(u, v, 4, 17, 4)
            mid = fbm_tileable(u, v, 12, 53, 3)
            micro = fbm_tileable(u, v, 28, 91, 3)
            ripple = 0.5 + 0.5 * math.sin((v * 8.0 + macro * 1.8) * math.pi * 2.0)
            pebble_raw = fbm_tileable(u, v, 36, 307, 2)
            t_peb = clamp01((pebble_raw - 0.56) / 0.24)
            pebble = t_peb * t_peb * (3.0 - 2.0 * t_peb)
            grit = tileable_value_noise(u, v, 64, 419)
            mineral = fbm_tileable(u, v, 8, 227, 2)

            hv = clamp01(macro * 0.42 + mid * 0.22 + micro * 0.16 + pebble * 0.14 + ripple * 0.06)
            hmap[y * w + x] = hv

            warmth = (mineral - 0.5) * 0.08
            r = int(clamp01(0.61 + (hv - 0.5) * 0.24 + pebble * 0.06 + grit * 0.03 + warmth) * 255)
            g = int(clamp01(0.50 + (hv - 0.5) * 0.20 + pebble * 0.05 + grit * 0.025 + warmth * 0.5) * 255)
            b = int(clamp01(0.36 + (hv - 0.5) * 0.15 + pebble * 0.04 + grit * 0.02 - warmth * 0.4) * 255)
            alb[idx : idx + 3] = bytes((r, g, b))
            rough = clamp01(0.87 + (0.5 - pebble) * 0.08 + (0.5 - macro) * 0.06)
            mr[idx : idx + 3] = bytes((255, int(rough * 255), 0))
    tex_bytes["desert_albedo"] = save_png_rgb(TEX_DIR / "tex_desert_gravel_albedo.png", w, h, bytes(alb))
    tex_bytes["desert_normal"] = height_to_normal_png(TEX_DIR / "tex_desert_gravel_normal.png", w, h, hmap, 4.2)
    tex_bytes["desert_mr"] = save_png_rgb(TEX_DIR / "tex_desert_gravel_mr.png", w, h, bytes(mr))

    # 3. Industrial Asphalt Road (256x256 seamless with desert shoulder dusting)
    alb = bytearray(w * h * 3)
    mr = bytearray(w * h * 3)
    hmap = [0.5] * (w * h)
    for y in range(h):
        v = y / float(h)
        for x in range(w):
            u = x / float(w)
            idx = (y * w + x) * 3
            grain = fbm_tileable(u, v, 32, 41, 3)
            patch = fbm_tileable(u, v, 4, 67, 3)
            tire = math.exp(-((u - 0.28) ** 2) / 0.008) + math.exp(-((u - 0.72) ** 2) / 0.008)
            dust_edge = math.exp(-((u - 0.0) ** 2) / 0.005) + math.exp(-((u - 1.0) ** 2) / 0.005)
            dust_amt = clamp01(dust_edge * (0.45 + 0.55 * patch))
            base = 0.21 + grain * 0.10 + (patch - 0.5) * 0.05 - tire * 0.03
            edge_line = (0.055 < u < 0.082) or (0.918 < u < 0.945)
            center_dash = (0.484 < u < 0.516) and (v % 0.25 < 0.12)
            if edge_line or center_dash:
                fade = 1.0 - dust_amt * 0.35
                alb[idx : idx + 3] = bytes((int(212 * fade), int(204 * fade), int(182 * fade)))
                rough = 0.78
            else:
                ar = base
                ag = base + 0.004
                ab = base + 0.012
                r = int(clamp01(lerp(ar, 0.58, dust_amt * 0.55)) * 255)
                g = int(clamp01(lerp(ag, 0.48, dust_amt * 0.55)) * 255)
                b = int(clamp01(lerp(ab, 0.35, dust_amt * 0.55)) * 255)
                alb[idx : idx + 3] = bytes((r, g, b))
                rough = clamp01(0.79 + (0.5 - tire) * 0.10 + grain * 0.07 + dust_amt * 0.10)
            mr[idx : idx + 3] = bytes((255, int(rough * 255), 0))
            hmap[y * w + x] = grain * 0.72 + patch * 0.28
    tex_bytes["asphalt_albedo"] = save_png_rgb(TEX_DIR / "tex_asphalt_road_albedo.png", w, h, bytes(alb))
    tex_bytes["asphalt_normal"] = height_to_normal_png(TEX_DIR / "tex_asphalt_road_normal.png", w, h, hmap, 3.8)
    tex_bytes["asphalt_mr"] = save_png_rgb(TEX_DIR / "tex_asphalt_road_mr.png", w, h, bytes(mr))

    # 4. Poured Concrete Slab (256x256 seamless with expansion joints)
    alb = bytearray(w * h * 3)
    mr = bytearray(w * h * 3)
    hmap = [0.5] * (w * h)
    for y in range(h):
        v = y / float(h)
        for x in range(w):
            u = x / float(w)
            idx = (y * w + x) * 3
            noise = fbm_tileable(u, v, 8, 131, 4)
            joint = (u % 0.5) < 0.012 or (v % 0.5) < 0.012
            val = 0.58 + (noise - 0.5) * 0.16 - (0.20 if joint else 0.0)
            r = int(clamp01(val * 1.02) * 255)
            g = int(clamp01(val * 1.00) * 255)
            b = int(clamp01(val * 0.96) * 255)
            alb[idx : idx + 3] = bytes((r, g, b))
            mr[idx : idx + 3] = bytes((255, int(clamp01(0.78 + noise * 0.14) * 255), 0))
            hmap[y * w + x] = 0.12 if joint else (0.55 + (noise - 0.5) * 0.25)
    tex_bytes["concrete_albedo"] = save_png_rgb(TEX_DIR / "tex_concrete_pad_albedo.png", w, h, bytes(alb))
    tex_bytes["concrete_normal"] = height_to_normal_png(TEX_DIR / "tex_concrete_pad_normal.png", w, h, hmap, 4.0)
    tex_bytes["concrete_mr"] = save_png_rgb(TEX_DIR / "tex_concrete_pad_mr.png", w, h, bytes(mr))

    # 5. Corrugated Industrial Steel Cladding (256x256 seamless)
    alb = bytearray(w * h * 3)
    mr = bytearray(w * h * 3)
    hmap = [0.5] * (w * h)
    for y in range(h):
        v = y / float(h)
        for x in range(w):
            u = x / float(w)
            idx = (y * w + x) * 3
            rib = math.sin(u * 2.0 * math.pi * 16.0) * 0.5 + 0.5
            weather = fbm_tileable(u, v, 6, 223, 3)
            val = 0.72 + (rib - 0.5) * 0.10 + (weather - 0.5) * 0.08
            r = int(clamp01(val * 0.98) * 255)
            g = int(clamp01(val * 1.00) * 255)
            b = int(clamp01(val * 1.03) * 255)
            alb[idx : idx + 3] = bytes((r, g, b))
            mr[idx : idx + 3] = bytes((255, int(clamp01(0.42 + weather * 0.16) * 255), int(0.55 * 255)))
            hmap[y * w + x] = rib
    tex_bytes["cladding_albedo"] = save_png_rgb(TEX_DIR / "tex_steel_cladding_albedo.png", w, h, bytes(alb))
    tex_bytes["cladding_normal"] = height_to_normal_png(TEX_DIR / "tex_steel_cladding_normal.png", w, h, hmap, 5.2)
    tex_bytes["cladding_mr"] = save_png_rgb(TEX_DIR / "tex_steel_cladding_mr.png", w, h, bytes(mr))

    # 6. Galvanized Steel Spangle (128x128 seamless)
    sw, sh = 128, 128
    alb = bytearray(sw * sh * 3)
    mr = bytearray(sw * sh * 3)
    hmap = [0.5] * (sw * sh)
    for y in range(sh):
        v = y / float(sh)
        for x in range(sw):
            u = x / float(sw)
            idx = (y * sw + x) * 3
            sp = fbm_tileable(u, v, 12, 77, 3)
            c = int(clamp01(0.52 + (sp - 0.5) * 0.24) * 255)
            alb[idx : idx + 3] = bytes((c, min(255, c + 4), min(255, c + 8)))
            mr[idx : idx + 3] = bytes((255, int(clamp01(0.32 + sp * 0.20) * 255), int(0.88 * 255)))
            hmap[y * sh + x] = sp
    tex_bytes["galv_albedo"] = save_png_rgb(TEX_DIR / "tex_galvanized_steel_albedo.png", sw, sh, bytes(alb))
    tex_bytes["galv_normal"] = height_to_normal_png(TEX_DIR / "tex_galvanized_steel_normal.png", sw, sh, hmap, 2.0)
    tex_bytes["galv_mr"] = save_png_rgb(TEX_DIR / "tex_galvanized_steel_mr.png", sw, sh, bytes(mr))

    return tex_bytes


# ---------------------------------------------------------------------------
# Minimal glTF 2.0 binary (.glb) builder
# ---------------------------------------------------------------------------

def _mat_mul_point(m: Tuple[float, ...], x: float, y: float, z: float) -> Tuple[float, float, float]:
    return (
        m[0] * x + m[4] * y + m[8] * z + m[12],
        m[1] * x + m[5] * y + m[9] * z + m[13],
        m[2] * x + m[6] * y + m[10] * z + m[14],
    )


def _mat_rot_vec(m: Tuple[float, ...], x: float, y: float, z: float) -> Tuple[float, float, float]:
    nx = m[0] * x + m[4] * y + m[8] * z
    ny = m[1] * x + m[5] * y + m[9] * z
    nz = m[2] * x + m[6] * y + m[10] * z
    l = math.sqrt(nx * nx + ny * ny + nz * nz)
    return (nx / l, ny / l, nz / l) if l > 1e-6 else (0.0, 1.0, 0.0)


def mat_trs(
    tx: float = 0.0, ty: float = 0.0, tz: float = 0.0,
    rx_deg: float = 0.0, ry_deg: float = 0.0, rz_deg: float = 0.0,
    sx: float = 1.0, sy: float = 1.0, sz: float = 1.0,
) -> Tuple[float, ...]:
    rx, ry, rz = math.radians(rx_deg), math.radians(ry_deg), math.radians(rz_deg)
    cx, sxr = math.cos(rx), math.sin(rx)
    cy, syr = math.cos(ry), math.sin(ry)
    cz, szr = math.cos(rz), math.sin(rz)
    # R = Ry * Rx * Rz (column-major)
    r00 = cy * cz + syr * sxr * szr
    r01 = cz * syr * sxr - cy * szr
    r02 = syr * cx
    r10 = cx * szr
    r11 = cx * cz
    r12 = -sxr
    r20 = cy * sxr * szr - syr * cz
    r21 = syr * szr + cy * sxr * cz
    r22 = cy * cx
    return (
        r00 * sx, r10 * sx, r20 * sx, 0.0,
        r01 * sy, r11 * sy, r21 * sy, 0.0,
        r02 * sz, r12 * sz, r22 * sz, 0.0,
        tx, ty, tz, 1.0,
    )


class PrimitiveMesh:
    def __init__(self, material_name: str):
        self.material_name = material_name
        self.positions: List[Tuple[float, float, float]] = []
        self.normals: List[Tuple[float, float, float]] = []
        self.uvs: List[Tuple[float, float]] = []
        self.indices: List[int] = []

    def add_quad(
        self,
        p0: Tuple[float, float, float],
        p1: Tuple[float, float, float],
        p2: Tuple[float, float, float],
        p3: Tuple[float, float, float],
        n: Tuple[float, float, float],
        uv0: Tuple[float, float],
        uv1: Tuple[float, float],
        uv2: Tuple[float, float],
        uv3: Tuple[float, float],
    ) -> None:
        base = len(self.positions)
        self.positions.extend((p0, p1, p2, p3))
        self.normals.extend((n, n, n, n))
        self.uvs.extend((uv0, uv1, uv2, uv3))
        self.indices.extend((base, base + 1, base + 2, base, base + 2, base + 3))

    def add_box(
        self,
        w: float, h: float, d: float,
        tx: float = 0.0, ty: float = 0.0, tz: float = 0.0,
        rx: float = 0.0, ry: float = 0.0, rz: float = 0.0,
        uv_scale: float = 1.0,
        stretch_uv: bool = False,
    ) -> None:
        m = mat_trs(tx, ty, tz, rx, ry, rz)
        hx, hy, hz = w * 0.5, h * 0.5, d * 0.5
        faces = [
            # (p0, p1, p2, p3, normal, uw, vh)
            ((-hx, -hy, hz), (hx, -hy, hz), (hx, hy, hz), (-hx, hy, hz), (0, 0, 1), w, h),
            ((hx, -hy, -hz), (-hx, -hy, -hz), (-hx, hy, -hz), (hx, hy, -hz), (0, 0, -1), w, h),
            ((hx, -hy, hz), (hx, -hy, -hz), (hx, hy, -hz), (hx, hy, hz), (1, 0, 0), d, h),
            ((-hx, -hy, -hz), (-hx, -hy, hz), (-hx, hy, hz), (-hx, hy, -hz), (-1, 0, 0), d, h),
            ((-hx, hy, hz), (hx, hy, hz), (hx, hy, -hz), (-hx, hy, -hz), (0, 1, 0), w, d),
            ((-hx, -hy, -hz), (hx, -hy, -hz), (hx, -hy, hz), (-hx, -hy, hz), (0, -1, 0), w, d),
        ]
        for a, b, c, e, n, fw, fh in faces:
            su = 1.0 if stretch_uv else max(fw * uv_scale, 0.01)
            sv = 1.0 if stretch_uv else max(fh * uv_scale, 0.01)
            self.add_quad(
                _mat_mul_point(m, *a),
                _mat_mul_point(m, *b),
                _mat_mul_point(m, *c),
                _mat_mul_point(m, *e),
                _mat_rot_vec(m, *n),
                (0.0, sv), (su, sv), (su, 0.0), (0.0, 0.0),
            )

    def add_cylinder(
        self,
        radius: float, height: float, segments: int = 12,
        tx: float = 0.0, ty: float = 0.0, tz: float = 0.0,
        rx: float = 0.0, ry: float = 0.0, rz: float = 0.0,
        caps: bool = True,
    ) -> None:
        m = mat_trs(tx, ty, tz, rx, ry, rz)
        hy = height * 0.5
        for i in range(segments):
            t0 = (i / float(segments)) * 2.0 * math.pi
            t1 = ((i + 1) / float(segments)) * 2.0 * math.pi
            c0, s0 = math.cos(t0), math.sin(t0)
            c1, s1 = math.cos(t1), math.sin(t1)
            p0 = _mat_mul_point(m, c0 * radius, -hy, s0 * radius)
            p1 = _mat_mul_point(m, c1 * radius, -hy, s1 * radius)
            p2 = _mat_mul_point(m, c1 * radius, hy, s1 * radius)
            p3 = _mat_mul_point(m, c0 * radius, hy, s0 * radius)
            base = len(self.positions)
            n0 = _mat_rot_vec(m, c0, 0.0, s0)
            n1 = _mat_rot_vec(m, c1, 0.0, s1)
            self.positions.extend((p0, p1, p2, p3))
            self.normals.extend((n0, n1, n1, n0))
            u0 = i / float(segments)
            u1 = (i + 1) / float(segments)
            self.uvs.extend(((u0, 1.0), (u1, 1.0), (u1, 0.0), (u0, 0.0)))
            self.indices.extend((base, base + 2, base + 1, base, base + 3, base + 2))
            if caps:
                top_c = _mat_mul_point(m, 0.0, hy, 0.0)
                tn = _mat_rot_vec(m, 0.0, 1.0, 0.0)
                bi = len(self.positions)
                self.positions.extend((top_c, p3, p2))
                self.normals.extend((tn, tn, tn))
                self.uvs.extend(((0.5, 0.5), (0.5 + c0 * 0.5, 0.5 + s0 * 0.5), (0.5 + c1 * 0.5, 0.5 + s1 * 0.5)))
                self.indices.extend((bi, bi + 2, bi + 1))

                bot_c = _mat_mul_point(m, 0.0, -hy, 0.0)
                bn = _mat_rot_vec(m, 0.0, -1.0, 0.0)
                bi2 = len(self.positions)
                self.positions.extend((bot_c, p0, p1))
                self.normals.extend((bn, bn, bn))
                self.uvs.extend(((0.5, 0.5), (0.5 + c0 * 0.5, 0.5 + s0 * 0.5), (0.5 + c1 * 0.5, 0.5 + s1 * 0.5)))
                self.indices.extend((bi2, bi2 + 2, bi2 + 1))


class GlbSceneBuilder:
    def __init__(self, name: str, materials: Dict[str, dict], images: Dict[str, bytes]):
        self.name = name
        self.materials = materials
        self.images = images
        self.primitives: Dict[str, PrimitiveMesh] = {}

    def prim(self, mat_name: str) -> PrimitiveMesh:
        if mat_name not in self.primitives:
            self.primitives[mat_name] = PrimitiveMesh(mat_name)
        return self.primitives[mat_name]

    def export(self, out_path: Path) -> dict:
        bin_buf = bytearray()
        buffer_views: List[dict] = []
        accessors: List[dict] = []
        gltf_images: List[dict] = []
        gltf_textures: List[dict] = []
        gltf_materials: List[dict] = []

        def align4() -> None:
            rem = len(bin_buf) % 4
            if rem:
                bin_buf.extend(b"\x00" * (4 - rem))

        def push_bv(data: bytes, target: Optional[int] = None) -> int:
            align4()
            off = len(bin_buf)
            bin_buf.extend(data)
            bv = {"buffer": 0, "byteOffset": off, "byteLength": len(data)}
            if target is not None:
                bv["target"] = target
            buffer_views.append(bv)
            return len(buffer_views) - 1

        used_mats = [m for m, p in self.primitives.items() if p.indices]
        used_img_keys: Dict[str, int] = {}

        def ensure_tex(key: str) -> int:
            if key not in used_img_keys:
                bv_idx = push_bv(self.images[key])
                img_idx = len(gltf_images)
                gltf_images.append({"bufferView": bv_idx, "mimeType": "image/png", "name": key})
                tex_idx = len(gltf_textures)
                gltf_textures.append({"source": img_idx})
                used_img_keys[key] = tex_idx
            return used_img_keys[key]

        mat_index_map: Dict[str, int] = {}
        for mname in used_mats:
            spec = self.materials[mname]
            pbr: dict = {
                "baseColorFactor": spec.get("baseColor", [1.0, 1.0, 1.0, 1.0]),
                "metallicFactor": spec.get("metallic", 0.0),
                "roughnessFactor": spec.get("roughness", 0.7),
            }
            if "albedoTex" in spec:
                pbr["baseColorTexture"] = {"index": ensure_tex(spec["albedoTex"])}
            if "mrTex" in spec:
                pbr["metallicRoughnessTexture"] = {"index": ensure_tex(spec["mrTex"])}
            mat_obj: dict = {"name": mname, "pbrMetallicRoughness": pbr}
            if "normalTex" in spec:
                mat_obj["normalTexture"] = {"index": ensure_tex(spec["normalTex"]), "scale": spec.get("normalScale", 1.0)}
            mat_index_map[mname] = len(gltf_materials)
            gltf_materials.append(mat_obj)

        gltf_prims: List[dict] = []
        total_verts = 0
        total_tris = 0
        for mname in used_mats:
            p = self.primitives[mname]
            pos_bytes = bytearray()
            norm_bytes = bytearray()
            uv_bytes = bytearray()
            idx_bytes = bytearray()
            xs = [v[0] for v in p.positions]
            ys = [v[1] for v in p.positions]
            zs = [v[2] for v in p.positions]
            for v in p.positions:
                pos_bytes.extend(struct.pack("<fff", *v))
            for n in p.normals:
                norm_bytes.extend(struct.pack("<fff", *n))
            for uv in p.uvs:
                uv_bytes.extend(struct.pack("<ff", *uv))
            for i in p.indices:
                idx_bytes.extend(struct.pack("<I", i))

            pos_bv = push_bv(bytes(pos_bytes), 34962)
            norm_bv = push_bv(bytes(norm_bytes), 34962)
            uv_bv = push_bv(bytes(uv_bytes), 34962)
            idx_bv = push_bv(bytes(idx_bytes), 34963)

            pos_acc = len(accessors)
            accessors.append({
                "bufferView": pos_bv, "componentType": 5126, "count": len(p.positions),
                "type": "VEC3",
                "min": [min(xs), min(ys), min(zs)],
                "max": [max(xs), max(ys), max(zs)],
            })
            norm_acc = len(accessors)
            accessors.append({"bufferView": norm_bv, "componentType": 5126, "count": len(p.normals), "type": "VEC3"})
            uv_acc = len(accessors)
            accessors.append({"bufferView": uv_bv, "componentType": 5126, "count": len(p.uvs), "type": "VEC2"})
            idx_acc = len(accessors)
            accessors.append({"bufferView": idx_bv, "componentType": 5125, "count": len(p.indices), "type": "SCALAR"})

            gltf_prims.append({
                "attributes": {"POSITION": pos_acc, "NORMAL": norm_acc, "TEXCOORD_0": uv_acc},
                "indices": idx_acc,
                "material": mat_index_map[mname],
                "mode": 4,
            })
            total_verts += len(p.positions)
            total_tris += len(p.indices) // 3

        align4()
        gltf_doc = {
            "asset": {
                "version": "2.0",
                "generator": "Chadormalu generate_solar_plant_assets.py (CC0-1.0)",
            },
            "scene": 0,
            "scenes": [{"name": self.name, "nodes": [0]}],
            "nodes": [{"name": self.name, "mesh": 0}],
            "meshes": [{"name": self.name, "primitives": gltf_prims}],
            "materials": gltf_materials,
            "textures": gltf_textures,
            "images": gltf_images,
            "accessors": accessors,
            "bufferViews": buffer_views,
            "buffers": [{"byteLength": len(bin_buf)}],
        }
        json_bytes = json.dumps(gltf_doc, separators=(",", ":")).encode("utf-8")
        while len(json_bytes) % 4 != 0:
            json_bytes += b" "

        total_len = 12 + 8 + len(json_bytes) + 8 + len(bin_buf)
        glb = bytearray()
        glb.extend(struct.pack("<III", 0x46546C67, 2, total_len))
        glb.extend(struct.pack("<II", len(json_bytes), 0x4E4F534A))
        glb.extend(json_bytes)
        glb.extend(struct.pack("<II", len(bin_buf), 0x004E4942))
        glb.extend(bin_buf)

        out_path.parent.mkdir(parents=True, exist_ok=True)
        out_path.write_bytes(bytes(glb))
        return {
            "file": out_path.name,
            "vertices": total_verts,
            "triangles": total_tris,
            "materials": len(gltf_materials),
            "embeddedImages": len(gltf_images),
            "bytes": len(glb),
        }


# ---------------------------------------------------------------------------
# Modular Solar Power Plant Asset Definitions (1 unit = 1 meter, Y-up, origin ground center)
# ---------------------------------------------------------------------------

def build_material_library() -> Dict[str, dict]:
    return {
        "mat_solar_pv": {"albedoTex": "pv_albedo", "normalTex": "pv_normal", "mrTex": "pv_mr", "metallic": 1.0, "roughness": 1.0},
        "mat_galvanized": {"albedoTex": "galv_albedo", "normalTex": "galv_normal", "mrTex": "galv_mr", "metallic": 1.0, "roughness": 1.0},
        "mat_concrete": {"albedoTex": "concrete_albedo", "normalTex": "concrete_normal", "mrTex": "concrete_mr", "metallic": 1.0, "roughness": 1.0},
        "mat_cladding": {"albedoTex": "cladding_albedo", "normalTex": "cladding_normal", "mrTex": "cladding_mr", "metallic": 1.0, "roughness": 1.0},
        "mat_asphalt": {"albedoTex": "asphalt_albedo", "normalTex": "asphalt_normal", "mrTex": "asphalt_mr", "metallic": 1.0, "roughness": 1.0},
        "mat_desert": {"albedoTex": "desert_albedo", "normalTex": "desert_normal", "mrTex": "desert_mr", "metallic": 1.0, "roughness": 1.0},
        "mat_steel_dark": {"baseColor": [0.16, 0.19, 0.22, 1.0], "metallic": 0.78, "roughness": 0.44},
        "mat_cabinet_light": {"baseColor": [0.74, 0.77, 0.79, 1.0], "metallic": 0.35, "roughness": 0.48},
        "mat_transformer_grey": {"baseColor": [0.36, 0.40, 0.43, 1.0], "metallic": 0.55, "roughness": 0.46},
        "mat_accent_blue": {"baseColor": [0.06, 0.34, 0.58, 1.0], "metallic": 0.38, "roughness": 0.36},
        "mat_window_glass": {"baseColor": [0.08, 0.18, 0.26, 1.0], "metallic": 0.25, "roughness": 0.12},
        "mat_safety_orange": {"baseColor": [0.92, 0.40, 0.05, 1.0], "metallic": 0.0, "roughness": 0.55},
        "mat_safety_yellow": {"baseColor": [0.95, 0.76, 0.08, 1.0], "metallic": 0.08, "roughness": 0.34},
        "mat_reflective_stripe": {"baseColor": [0.88, 0.92, 0.90, 1.0], "metallic": 0.42, "roughness": 0.22},
        "mat_porcelain": {"baseColor": [0.44, 0.24, 0.16, 1.0], "metallic": 0.0, "roughness": 0.22},
        "mat_rubber": {"baseColor": [0.08, 0.08, 0.09, 1.0], "metallic": 0.0, "roughness": 0.88},
        "mat_vehicle_white": {"baseColor": [0.88, 0.89, 0.90, 1.0], "metallic": 0.20, "roughness": 0.28},
        "mat_denim_navy": {"baseColor": [0.12, 0.18, 0.28, 1.0], "metallic": 0.0, "roughness": 0.86},
        "mat_skin": {"baseColor": [0.80, 0.62, 0.48, 1.0], "metallic": 0.0, "roughness": 0.68},
        "mat_lamp_red": {"baseColor": [0.78, 0.10, 0.08, 1.0], "metallic": 0.05, "roughness": 0.20},
    }


def make_pv_table_lod0(mats: dict, imgs: dict) -> dict:
    b = GlbSceneBuilder("pv_tracker_table_lod0", mats, imgs)
    galv = b.prim("mat_galvanized")
    conc = b.prim("mat_concrete")
    pv = b.prim("mat_solar_pv")
    dark = b.prim("mat_steel_dark")

    # Concrete piers grounded at Y=0
    for px in (-2.4, 2.4):
        conc.add_cylinder(0.24, 0.42, 10, tx=px, ty=0.21, tz=0.0)
        galv.add_cylinder(0.09, 1.68, 10, tx=px, ty=1.22, tz=0.0)
        galv.add_box(0.42, 0.06, 0.42, tx=px, ty=0.45, tz=0.0, uv_scale=1.0)
        # Diagonal brace struts
        galv.add_box(0.06, 0.06, 1.1, tx=px, ty=1.68, tz=0.0, rx=26.0, uv_scale=1.0)

    # Torque tube & cross rails tilted 26 deg around X
    galv.add_box(6.4, 0.14, 0.16, tx=0.0, ty=2.04, tz=0.0, uv_scale=0.5)
    for rx_pos in (-2.6, -1.3, 0.0, 1.3, 2.6):
        galv.add_box(0.08, 0.09, 3.25, tx=rx_pos, ty=2.12, tz=0.0, rx=26.0, uv_scale=0.5)

    # 2 rows x 3 sub-panel modules for visible seam breaks & cell crispness
    tilt_rad = math.radians(26.0)
    for rz_i, local_z in enumerate((-0.86, 0.86)):
        for cx_i, local_x in enumerate((-2.14, 0.0, 2.14)):
            wy = 2.22 - local_z * math.sin(tilt_rad)
            wz = local_z * math.cos(tilt_rad)
            dark.add_box(2.08, 0.055, 1.64, tx=local_x, ty=wy - 0.02, tz=wz, rx=26.0, uv_scale=1.0)
            pv.add_box(2.02, 0.03, 1.58, tx=local_x, ty=wy + 0.025, tz=wz, rx=26.0, stretch_uv=True)

    return b.export(MODEL_DIR / "pv_tracker_table_lod0.glb")


def make_pv_table_lod1(mats: dict, imgs: dict) -> dict:
    b = GlbSceneBuilder("pv_tracker_table_lod1", mats, imgs)
    galv = b.prim("mat_galvanized")
    pv = b.prim("mat_solar_pv")
    for px in (-2.4, 2.4):
        galv.add_box(0.16, 2.0, 0.16, tx=px, ty=1.0, tz=0.0, uv_scale=0.5)
    galv.add_box(6.4, 0.12, 0.14, tx=0.0, ty=2.02, tz=0.0, uv_scale=0.5)
    pv.add_box(6.32, 0.08, 3.36, tx=0.0, ty=2.22, tz=0.0, rx=26.0, stretch_uv=True)
    return b.export(MODEL_DIR / "pv_tracker_table_lod1.glb")


def make_inverter_station(mats: dict, imgs: dict) -> dict:
    b = GlbSceneBuilder("inverter_station_lod0", mats, imgs)
    conc = b.prim("mat_concrete")
    cab = b.prim("mat_cabinet_light")
    dark = b.prim("mat_steel_dark")
    blue = b.prim("mat_accent_blue")
    yel = b.prim("mat_safety_yellow")
    galv = b.prim("mat_galvanized")

    conc.add_box(5.6, 0.34, 2.8, tx=0.0, ty=0.17, tz=0.0, uv_scale=0.45)
    cab.add_box(4.8, 2.35, 1.9, tx=0.0, ty=1.51, tz=0.0, uv_scale=0.5)
    blue.add_box(4.92, 0.24, 2.02, tx=0.0, ty=2.76, tz=0.0, uv_scale=0.5)
    yel.add_box(4.84, 0.08, 1.94, tx=0.0, ty=0.44, tz=0.0, uv_scale=0.5)
    for bx in (-1.6, 0.0, 1.6):
        dark.add_box(1.1, 1.55, 0.08, tx=bx, ty=1.42, tz=0.98)
        galv.add_box(0.84, 0.36, 0.06, tx=bx, ty=1.95, tz=1.02)
        dark.add_box(0.18, 0.06, 0.12, tx=bx + 0.38, ty=1.35, tz=1.02)
    # DC/AC cable conduits descending to plinth
    for cx in (-1.9, -1.5, 1.5, 1.9):
        galv.add_cylinder(0.06, 0.9, 8, tx=cx, ty=0.55, tz=-1.05)
    # Side cooling louver bank
    for ly in (1.0, 1.25, 1.5, 1.75, 2.0):
        dark.add_box(0.10, 0.09, 1.2, tx=2.42, ty=ly, tz=0.0)
        dark.add_box(0.10, 0.09, 1.2, tx=-2.42, ty=ly, tz=0.0)
    return b.export(MODEL_DIR / "inverter_station_lod0.glb")


def make_pad_transformer(mats: dict, imgs: dict) -> dict:
    b = GlbSceneBuilder("pad_transformer_lod0", mats, imgs)
    conc = b.prim("mat_concrete")
    body = b.prim("mat_transformer_grey")
    dark = b.prim("mat_steel_dark")
    porc = b.prim("mat_porcelain")
    yel = b.prim("mat_safety_yellow")

    conc.add_box(4.2, 0.28, 3.4, tx=0.0, ty=0.14, tz=0.0, uv_scale=0.5)
    body.add_box(2.2, 2.1, 1.55, tx=0.0, ty=1.33, tz=0.0)
    # Radiator fin banks
    for side in (-1.0, 1.0):
        for i in range(5):
            fx = -0.8 + i * 0.4
            dark.add_box(0.08, 1.55, 0.52, tx=fx, ty=1.28, tz=side * 1.03)
    # Conservator oil expansion tank
    body.add_cylinder(0.32, 1.65, 12, tx=0.0, ty=2.82, tz=-0.25, rz=90.0)
    dark.add_box(0.12, 0.45, 0.12, tx=-0.55, ty=2.55, tz=-0.25)
    dark.add_box(0.12, 0.45, 0.12, tx=0.55, ty=2.55, tz=-0.25)
    # Three HV porcelain bushings
    for bx in (-0.62, 0.0, 0.62):
        porc.add_cylinder(0.11, 0.72, 10, tx=bx, ty=2.74, tz=0.45)
        dark.add_cylinder(0.03, 0.22, 6, tx=bx, ty=3.18, tz=0.45)
    # Safety bollards
    for bx in (-1.75, 1.75):
        for bz in (-1.35, 1.35):
            yel.add_cylinder(0.09, 0.92, 8, tx=bx, ty=0.72, tz=bz)
    return b.export(MODEL_DIR / "pad_transformer_lod0.glb")


def make_electrical_cabinet(mats: dict, imgs: dict) -> dict:
    b = GlbSceneBuilder("electrical_cabinet_lod0", mats, imgs)
    conc = b.prim("mat_concrete")
    cab = b.prim("mat_cabinet_light")
    dark = b.prim("mat_steel_dark")
    yel = b.prim("mat_safety_yellow")
    galv = b.prim("mat_galvanized")

    conc.add_box(1.9, 0.18, 1.1, tx=0.0, ty=0.09, tz=0.0, uv_scale=1.0)
    cab.add_box(1.5, 1.95, 0.68, tx=0.0, ty=1.16, tz=0.0)
    dark.add_box(1.58, 0.10, 0.80, tx=0.0, ty=2.18, tz=0.02)
    dark.add_box(0.04, 1.68, 0.04, tx=0.0, ty=1.14, tz=0.35)
    dark.add_box(0.08, 0.22, 0.08, tx=-0.12, ty=1.14, tz=0.37)
    dark.add_box(0.08, 0.22, 0.08, tx=0.12, ty=1.14, tz=0.37)
    yel.add_box(0.28, 0.24, 0.03, tx=0.42, ty=1.62, tz=0.355)
    galv.add_cylinder(0.045, 0.55, 8, tx=-0.45, ty=0.28, tz=-0.28)
    galv.add_cylinder(0.045, 0.55, 8, tx=0.45, ty=0.28, tz=-0.28)
    return b.export(MODEL_DIR / "electrical_cabinet_lod0.glb")


def make_control_building(mats: dict, imgs: dict) -> dict:
    b = GlbSceneBuilder("control_building_lod0", mats, imgs)
    conc = b.prim("mat_concrete")
    clad = b.prim("mat_cladding")
    dark = b.prim("mat_steel_dark")
    blue = b.prim("mat_accent_blue")
    glass = b.prim("mat_window_glass")
    galv = b.prim("mat_galvanized")
    yel = b.prim("mat_safety_yellow")

    conc.add_box(18.0, 0.45, 11.4, tx=0.0, ty=0.225, tz=0.0, uv_scale=0.25)
    clad.add_box(16.4, 5.4, 9.6, tx=0.0, ty=3.15, tz=0.0, uv_scale=0.35)
    # Parapet & architectural blue fascia
    blue.add_box(17.0, 0.62, 10.2, tx=0.0, ty=6.12, tz=0.0, uv_scale=0.3)
    conc.add_box(16.6, 0.22, 9.8, tx=0.0, ty=5.90, tz=0.0, uv_scale=0.25)
    # Structural columns along front & back facades
    for cx in (-8.1, -4.05, 0.0, 4.05, 8.1):
        dark.add_box(0.32, 5.5, 0.32, tx=cx, ty=3.20, tz=4.84)
        dark.add_box(0.32, 5.5, 0.32, tx=cx, ty=3.20, tz=-4.84)
    # Roll-up maintenance bay door
    galv.add_box(3.6, 3.6, 0.14, tx=-4.2, ty=2.25, tz=4.85, uv_scale=0.6)
    yel.add_box(3.8, 0.18, 0.18, tx=-4.2, ty=4.12, tz=4.86)
    # Recessed control room glazing band + awning
    glass.add_box(7.2, 1.55, 0.12, tx=3.6, ty=3.45, tz=4.84)
    dark.add_box(7.6, 0.16, 1.05, tx=3.6, ty=4.42, tz=5.32)
    # Entrance door & canopy
    dark.add_box(1.15, 2.2, 0.14, tx=6.4, ty=1.55, tz=4.85)
    # Rooftop HVAC condenser units
    for hx in (-4.8, -1.6):
        dark.add_box(1.9, 1.15, 1.35, tx=hx, ty=6.60, tz=-1.4)
        galv.add_cylinder(0.45, 0.14, 12, tx=hx, ty=7.22, tz=-1.4)
    # Concrete steps
    conc.add_box(1.8, 0.22, 1.1, tx=6.4, ty=0.11, tz=5.35, uv_scale=0.5)
    return b.export(MODEL_DIR / "control_building_lod0.glb")


def make_fence_segment(mats: dict, imgs: dict) -> dict:
    b = GlbSceneBuilder("perimeter_fence_segment_lod0", mats, imgs)
    galv = b.prim("mat_galvanized")
    conc = b.prim("mat_concrete")
    dark = b.prim("mat_steel_dark")

    for px in (-2.0, 2.0):
        conc.add_cylinder(0.14, 0.26, 8, tx=px, ty=0.13, tz=0.0)
        galv.add_cylinder(0.05, 2.35, 8, tx=px, ty=1.30, tz=0.0)
        # Y-arm barbed wire brackets
        galv.add_box(0.04, 0.45, 0.04, tx=px, ty=2.62, tz=0.16, rx=34.0)
        galv.add_box(0.04, 0.45, 0.04, tx=px, ty=2.62, tz=-0.16, rx=-34.0)
    # Horizontal top, mid, bottom rails
    galv.add_box(4.0, 0.05, 0.05, tx=0.0, ty=2.36, tz=0.0)
    galv.add_box(4.0, 0.04, 0.04, tx=0.0, ty=1.30, tz=0.0)
    galv.add_box(4.0, 0.05, 0.05, tx=0.0, ty=0.28, tz=0.0)
    # Vertical intermediate balusters (clean silhouette without heavy alpha planes)
    for i in range(1, 8):
        galv.add_box(0.025, 2.08, 0.025, tx=-2.0 + i * 0.5, ty=1.32, tz=0.0)
    dark.add_box(4.0, 0.015, 0.015, tx=0.0, ty=2.76, tz=0.28)
    dark.add_box(4.0, 0.015, 0.015, tx=0.0, ty=2.76, tz=-0.28)
    return b.export(MODEL_DIR / "perimeter_fence_segment_lod0.glb")


def make_road_and_cable_route(mats: dict, imgs: dict) -> dict:
    b = GlbSceneBuilder("service_road_cable_trench_lod0", mats, imgs)
    road = b.prim("mat_asphalt")
    conc = b.prim("mat_concrete")
    grav = b.prim("mat_desert")

    grav.add_box(8.8, 0.08, 10.0, tx=0.0, ty=0.04, tz=0.0, uv_scale=0.35)
    road.add_box(5.6, 0.14, 10.0, tx=-0.7, ty=0.07, tz=0.0, uv_scale=0.18)
    # Concrete curb & covered HV cable trench route alongside road
    conc.add_box(0.24, 0.20, 10.0, tx=2.22, ty=0.10, tz=0.0, uv_scale=0.5)
    conc.add_box(0.92, 0.22, 10.0, tx=3.02, ty=0.11, tz=0.0, uv_scale=0.6)
    return b.export(MODEL_DIR / "service_road_cable_trench_lod0.glb")


def make_service_vehicle_proxy(mats: dict, imgs: dict) -> dict:
    """Explicit static multi-part PROXY (NOT rigged/production vehicle)."""
    b = GlbSceneBuilder("service_vehicle_proxy_lod0", mats, imgs)
    body = b.prim("mat_vehicle_white")
    dark = b.prim("mat_steel_dark")
    rub = b.prim("mat_rubber")
    galv = b.prim("mat_galvanized")
    glass = b.prim("mat_window_glass")
    yel = b.prim("mat_safety_yellow")
    red = b.prim("mat_lamp_red")

    # Undercarriage & bumpers
    dark.add_box(1.78, 0.28, 4.72, tx=0.0, ty=0.56, tz=0.0)
    dark.add_box(1.92, 0.26, 0.24, tx=0.0, ty=0.54, tz=2.40)
    dark.add_box(1.92, 0.24, 0.22, tx=0.0, ty=0.54, tz=-2.40)
    # Hood, cab, pickup bed
    body.add_box(1.88, 0.62, 1.48, tx=0.0, ty=0.98, tz=1.52)
    body.add_box(1.86, 1.24, 1.85, tx=0.0, ty=1.30, tz=0.05)
    body.add_box(1.88, 0.66, 1.58, tx=0.0, ty=1.00, tz=-1.56)
    dark.add_box(1.62, 0.14, 1.42, tx=0.0, ty=1.28, tz=-1.56)
    # Windshield & rear/side glass
    glass.add_box(1.68, 0.52, 0.08, tx=0.0, ty=1.56, tz=0.94, rx=-20.0)
    glass.add_box(1.89, 0.44, 1.28, tx=0.0, ty=1.56, tz=0.04)
    # Side steps & mirrors
    galv.add_box(0.16, 0.07, 1.75, tx=1.0, ty=0.42, tz=0.05)
    galv.add_box(0.16, 0.07, 1.75, tx=-1.0, ty=0.42, tz=0.05)
    dark.add_box(0.22, 0.14, 0.12, tx=1.04, ty=1.36, tz=0.72)
    dark.add_box(0.22, 0.14, 0.12, tx=-1.04, ty=1.36, tz=0.72)
    # Roll bar + amber strobe beacon
    galv.add_cylinder(0.05, 0.68, 8, tx=0.78, ty=1.64, tz=-0.88)
    galv.add_cylinder(0.05, 0.68, 8, tx=-0.78, ty=1.64, tz=-0.88)
    galv.add_box(1.62, 0.08, 0.08, tx=0.0, ty=1.96, tz=-0.88)
    yel.add_cylinder(0.14, 0.18, 10, tx=0.0, ty=2.01, tz=0.22)
    # Headlights & taillights
    yel.add_box(0.32, 0.16, 0.06, tx=-0.64, ty=0.98, tz=2.28)
    yel.add_box(0.32, 0.16, 0.06, tx=0.64, ty=0.98, tz=2.28)
    red.add_box(0.26, 0.22, 0.06, tx=-0.74, ty=1.02, tz=-2.36)
    red.add_box(0.26, 0.22, 0.06, tx=0.74, ty=1.02, tz=-2.36)
    # Four tires & alloy hubs grounded at Y=0 (radius 0.40 -> center Y=0.40)
    for wx in (-0.94, 0.94):
        for wz in (-1.45, 1.48):
            rub.add_cylinder(0.40, 0.26, 14, tx=wx, ty=0.40, tz=wz, rz=90.0)
            galv.add_cylinder(0.22, 0.29, 10, tx=wx, ty=0.40, tz=wz, rz=90.0)
    return b.export(MODEL_DIR / "service_vehicle_proxy_lod0.glb")


def make_hse_engineer_proxy(mats: dict, imgs: dict) -> dict:
    """Explicit static multi-part PROXY (1.78m height, unrigged — NOT production character)."""
    b = GlbSceneBuilder("hse_engineer_proxy_lod0", mats, imgs)
    boot = b.prim("mat_rubber")
    pants = b.prim("mat_denim_navy")
    vest = b.prim("mat_safety_orange")
    stripe = b.prim("mat_reflective_stripe")
    skin = b.prim("mat_skin")
    helmet = b.prim("mat_safety_yellow")
    dark = b.prim("mat_steel_dark")

    # Boots grounded at Y=0
    for sx in (-0.11, 0.11):
        boot.add_box(0.11, 0.12, 0.24, tx=sx, ty=0.06, tz=0.04)
        pants.add_cylinder(0.075, 0.78, 10, tx=sx, ty=0.51, tz=0.0)
    # Pelvis & torso high-vis vest
    pants.add_box(0.32, 0.18, 0.20, tx=0.0, ty=0.90, tz=0.0)
    vest.add_box(0.38, 0.50, 0.23, tx=0.0, ty=1.22, tz=0.0)
    stripe.add_box(0.39, 0.045, 0.24, tx=0.0, ty=1.10, tz=0.0)
    stripe.add_box(0.39, 0.045, 0.24, tx=0.0, ty=1.30, tz=0.0)
    # Arms & gloved hands
    for sx in (-0.25, 0.25):
        vest.add_cylinder(0.055, 0.46, 8, tx=sx, ty=1.20, tz=0.0)
        boot.add_box(0.075, 0.10, 0.075, tx=sx, ty=0.92, tz=0.0)
    # Neck, head, protective goggles, safety helmet + brim + headlamp
    skin.add_cylinder(0.055, 0.10, 8, tx=0.0, ty=1.50, tz=0.0)
    skin.add_box(0.18, 0.22, 0.19, tx=0.0, ty=1.62, tz=0.01)
    dark.add_box(0.17, 0.055, 0.05, tx=0.0, ty=1.65, tz=0.11)
    helmet.add_cylinder(0.125, 0.13, 12, tx=0.0, ty=1.74, tz=0.0)
    helmet.add_box(0.24, 0.025, 0.30, tx=0.0, ty=1.69, tz=0.03)
    dark.add_box(0.06, 0.045, 0.04, tx=0.0, ty=1.75, tz=0.13)
    # Utility belt & radio pouch
    dark.add_box(0.36, 0.06, 0.22, tx=0.0, ty=0.98, tz=0.0)
    dark.add_box(0.06, 0.12, 0.05, tx=0.19, ty=1.02, tz=0.08)
    return b.export(MODEL_DIR / "hse_engineer_proxy_lod0.glb")


def validate_glb(path: Path) -> None:
    data = path.read_bytes()
    assert len(data) >= 20, f"{path}: too short"
    magic, version, declared = struct.unpack_from("<III", data, 0)
    assert magic == 0x46546C67 and version == 2 and declared == len(data), f"{path}: invalid header"
    json_len, json_type = struct.unpack_from("<II", data, 12)
    assert json_type == 0x4E4F534A, f"{path}: missing JSON chunk"
    doc = json.loads(data[20 : 20 + json_len].decode("utf-8").strip())
    assert doc["asset"]["version"] == "2.0"
    assert len(doc["meshes"]) >= 1 and len(doc["meshes"][0]["primitives"]) >= 1
    bin_off = 20 + json_len
    bin_len, bin_type = struct.unpack_from("<II", data, bin_off)
    assert bin_type == 0x004E4942 and bin_off + 8 + bin_len <= len(data)


def main() -> None:
    TEX_DIR.mkdir(parents=True, exist_ok=True)
    MODEL_DIR.mkdir(parents=True, exist_ok=True)

    imgs = generate_textures()
    mats = build_material_library()

    stats = [
        make_pv_table_lod0(mats, imgs),
        make_pv_table_lod1(mats, imgs),
        make_inverter_station(mats, imgs),
        make_pad_transformer(mats, imgs),
        make_electrical_cabinet(mats, imgs),
        make_control_building(mats, imgs),
        make_fence_segment(mats, imgs),
        make_road_and_cable_route(mats, imgs),
        make_service_vehicle_proxy(mats, imgs),
        make_hse_engineer_proxy(mats, imgs),
    ]

    for entry in stats:
        validate_glb(MODEL_DIR / entry["file"])

    report = {
        "generator": "unity_project/Tools/generate_solar_plant_assets.py",
        "license": "CC0-1.0",
        "note": "Representative procedural starter assets (NOT surveyed Chadormalu drawings). Vehicle & HSE engineer are static unrigged PROXIES.",
        "textures": sorted(p.name for p in TEX_DIR.glob("*.png")),
        "models": stats,
    }
    (ART_DIR / "asset_stats.json").write_text(json.dumps(report, indent=2), encoding="utf-8")
    print(f"Generated {len(report['textures'])} PBR textures and {len(stats)} validated GLB models.")
    for s in stats:
        print(f"  - {s['file']}: {s['vertices']} verts, {s['triangles']} tris, {s['mats'] if 'mats' in s else s['materials']} mats, {s['embeddedImages']} imgs, {s['bytes']} B")


if __name__ == "__main__":
    main()
