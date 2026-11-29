# Zyrod Client

Minecraft **Java 1.21.1** (1.21.x) için Fabric tabanlı utility client.

## Kurulum
1. [Fabric Loader](https://fabricmc.net/use/) 1.21.1 kurun.
2. [Fabric API](https://modrinth.com/mod/fabric-api) (1.21.1) jar'ını `mods` klasörüne atın.
3. `./gradlew build` ile derleyin, `build/libs/zyrod-client-1.0.0.jar` dosyasını `mods` klasörüne kopyalayın.

## Kullanım
Menüyü (ClickGUI) açmanın 3 yolu:
- **Sağ Shift** tuşu (PC — Kontroller menüsünden değiştirilebilir)
- Sohbete **`/zyrod`** yaz
- **ESC / duraklat menüsü** → sol üstteki **Zyrod** butonu (telefon / iPhone launcher'ları için)
- Sohbete **`/zyrod <modül>`** yazarak modül aç/kapat (örn. `/zyrod XRay`)

ClickGUI: **Dokun / sol tık** aç/kapat · **[+]** veya sağ tık ayarlar · **Orta tık** tuş ata (ESC/DELETE = kaldır) · başlığı sürükleyerek paneli taşı · **X** kapat

> Mobil (Zenith / Amethyst / Pojav vb.): Minecraft sürümü **1.21 veya 1.21.1** olmalı, Fabric Loader ve Fabric API kurulu olmalı.
- Ayarlar `.minecraft/config/zyrod.json` dosyasına kaydedilir.

## Modüller
| Kategori | Modül | Açıklama |
|---|---|---|
| Combat | KillAura (R) | Menzildeki oyuncu/düşman/pasif moblara otomatik vurur (Range, Rotate, Cooldown) |
| Combat | TriggerBot | Nişangahtaki varlığa vurur |
| Combat | AutoTotem | Sol ele otomatik Totem koyar |
| Movement | Fly (F) | Hayatta kalmada uçuş (Speed, AntiKick) |
| Movement | Speed | Hızlı hareket (Speed, AutoJump) |
| Movement | Sprint | Sürekli koşma |
| Movement | Step | Bloklara zıplamadan çıkma (Height) |
| Movement | Spider | Duvara tırmanma |
| Player | NoFall | Düşme hasarını tamamen engeller (düşüş sırasında da) |
| Player | FastPlace | Blok koyma gecikmesi yok |
| Player | AutoRespawn | Otomatik yeniden doğma |
| Render | HUD | Watermark, ArrayList, koordinat (Rainbow) |
| Render | Fullbright | Gece görüşü |
| Render | ESP | Varlıkları duvar arkasından kutu + isim + can ile gösterir (mobilde de çalışır), isteğe bağlı Glow |
| Render | NoHurtCam | Hasar kamera sallanmasını kapatır |
| Render | XRay (X) | Sadece madenleri, spawner, sandık ve lavı gösterir |

> XRay, Sodium / Embeddium gibi render modlarıyla birlikte çalışmaz (vanilla + Fabric API ile çalışır).

## Not
Tek oyunculu dünyalar veya buna izin veren sunucular içindir. Çoğu sunucuda bu tür modlar
kurallara aykırıdır ve anti-cheat tarafından tespit edilip ban'e yol açabilir.

## Geliştirme
Yeni modül: `Module`'den türet, `ModuleManager.init()` içine ekle. `./gradlew runClient` ile test et.
