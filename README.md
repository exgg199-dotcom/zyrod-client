# Zyrod Client

Minecraft **Java 1.21.1** (1.21.x) için Fabric tabanlı utility client.

## Kurulum
1. [Fabric Loader](https://fabricmc.net/use/) 1.21.1 kurun.
2. [Fabric API](https://modrinth.com/mod/fabric-api) (1.21.1) jar'ını `mods` klasörüne atın.
3. `./gradlew build` ile derleyin, `build/libs/zyrod-client-1.0.0.jar` dosyasını `mods` klasörüne kopyalayın.

Bazı modüller açık kaynak client'lardaki (Meteor, Wurst, LiquidBounce) yaygın özelliklerden esinlenerek sıfırdan yazılmıştır; bu projelerden kod kopyalanmamıştır.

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
| Combat | Velocity | Anti-KB: vurulma ve patlama geri tepmesini azaltır/kaldırır (Horizontal%, Vertical%) |
| Combat | Criticals | Her vuruş kritik vuruş olur |
| Movement | Fly (F) | Hayatta kalmada uçuş (Speed, AntiKick) |
| Movement | Speed | Hızlı hareket (Speed, AutoJump) |
| Movement | Sprint | Sürekli koşma |
| Movement | Step | Bloklara zıplamadan çıkma (Height) |
| Movement | Spider | Duvara tırmanma |
| Movement | NoSlow | Yemek yerken / kalkan tutarken yavaşlamazsın |
| Movement | Jesus | Su ve lav üstünde yürüme (eğilerek dalarsın) |
| Movement | Scaffold | Ayağının altına otomatik blok koyar (Tower) |
| Movement | AirJump | Havada zıplama |
| Movement | AutoWalk | Otomatik ileri yürüme |
| Player | NoFall | Düşme hasarını tamamen engeller (düşüş sırasında da) |
| Player | FastPlace | Blok koyma gecikmesi yok |
| Player | AutoRespawn | Otomatik yeniden doğma |
| Player | AutoTool | Kazarken en hızlı aleti seçer |
| Player | ChestStealer | Sandık/fıçı/shulker içeriğini otomatik alır |
| Player | AutoArmor | Envanterdeki en iyi zırhı otomatik giyer (elytrayı ellemez) |
| Player | AutoEat | Açlık eşiğin altına düşünce hotbardaki yemeği yer (zehirli yemekleri atlar) |
| Render | HUD | Watermark, ArrayList, koordinat (Rainbow) |
| Render | Fullbright | Gece görüşü |
| Render | ESP | Varlıkları duvar arkasından kutu + isim + can ile gösterir (mobilde de çalışır), isteğe bağlı Glow |
| Render | NoHurtCam | Hasar kamera sallanmasını kapatır |
| Render | XRay (X) | Sadece madenleri, spawner, sandık ve lavı gösterir |
| Render | Tracers | Ekran ortasından oyunculara/moblara çizgi çeker |
| Render | StorageESP | Sandık, fıçı, shulker, ender sandığı ve spawner'ları duvar arkasından gösterir |
| Render | Zoom (C) | Yakınlaştırma (Level) |
| Render | Freecam | Kamerayı bedenden ayırıp serbestçe gezdirir, karakter yerinde kalır |

> XRay, Sodium yüklüyse otomatik olarak Sodium'un yöntemini kullanır (0.5 / 0.6 / 0.8 destekli); Sodium yoksa vanilla + Fabric API yöntemi çalışır.

## Anticheat testi (Paper 1.21.1 + GrimAC 2.3.75)
Hilesiz oynanışta Grim hiç alarm vermedi. Modüllerin Grim'e karşı sonuçları:

| Grim'in yakaladıkları | Grim'in yakalamadıkları |
|---|---|
| Speed, Fly, Spider, Jesus (Simulation) | Sprint, TriggerBot |
| NoFall, Criticals (GroundSpoof) | AutoTotem, FastPlace, ChestStealer, AutoTool |
| Velocity (AntiKB) | ESP, XRay, Fullbright, NoHurtCam, HUD (sadece istemci tarafı) |
| KillAura (AimDuplicateLook) | |
| Scaffold (RotationPlace, Post) | |
| AirJump, Step, NoSlow (az sayıda) | |

### Daha agresif kurulum: Lightning Grim 2.3.75 + Intave 14.9.7 (aynı anda)
| Modül | Lightning Grim | Intave (ücretsiz sürüm, bulut kapalı) |
|---|---|---|
| Hilesiz oynanış | alarm yok | alarm yok |
| Sprint, AutoTotem, FastPlace, ChestStealer | alarm yok | alarm yok |
| ESP, XRay, Fullbright | alarm yok | alarm yok |
| Speed | Simulation | physics |
| Spider, Jesus | Simulation | physics (yüksek VL) |
| Velocity (Anti-KB) | AntiKB, Simulation | physics (yüksek VL) |
| Fly, NoFall, Criticals | Simulation / GroundSpoof | alarm yok |
| KillAura | AimDuplicateLook | alarm yok (dövüş kontrolleri buluta bağlı) |
| Scaffold | RotationPlace, PositionPlace, AirLiquidPlace | physics |
| Step, AirJump, NoSlow | birkaç alarm | alarm yok |

## Not
Tek oyunculu dünyalar veya buna izin veren sunucular içindir. Çoğu sunucuda bu tür modlar
kurallara aykırıdır ve anti-cheat tarafından tespit edilip ban'e yol açabilir.

## Geliştirme
Yeni modül: `Module`'den türet, `ModuleManager.init()` içine ekle. `./gradlew runClient` ile test et.
