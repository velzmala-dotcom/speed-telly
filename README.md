# Hitboxes (Fabric, client-side)

Perbesar hitbox target supaya bisa kena pukul di luar hitbox default.

**Buka GUI:** Right Shift (bisa diganti di Controls -> Hitboxes).

GUI: tombol Hitboxes Enable/Disable, slider Width 0-100, slider Height 0-100,
tombol Show Hitbox, toggle Players / Mobs / Animals. 1 poin slider = 0,05 block per sisi.
Kotak putih = hitbox asli, kotak merah = hitbox yang diperbesar. Config: `config/hitboxes.properties`.

Jarak serang tetap 3 block (vanilla); yang diperbesar cuma area yang bisa dikenai crosshair.

## Build (GitHub Actions)
Push repo ini ke GitHub, buka tab Actions -> Build Hitboxes, jar ada di Artifacts:

| Artifact | Minecraft |
|---|---|
| hitboxes-mc1.18-1.19.2 | 1.18 - 1.19.2 |
| hitboxes-mc1.19.3-1.19.4 | 1.19.3 - 1.19.4 |
| hitboxes-mc1.21-1.21.1 | 1.21 - 1.21.1 |

Butuh Fabric Loader + Fabric API.
