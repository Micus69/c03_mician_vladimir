# KPGR1 – Úloha 2
## Transformace a zobrazení drátového modelu 3D tělesa

**Autor:** Vladimír Mičian  
**Předmět:** Počítačová grafika 1 (KPGR1)  
**Cvičení:** C03  
**Akademický rok:** 2026/2027  
**Programovací jazyk:** Java  
**Vývojové prostředí:** IntelliJ IDEA

---

## 1. Popis aplikace

Aplikace slouží k zobrazení a interaktivní manipulaci
s drátovými modely trojrozměrných těles.

Umožňuje ovládání kamery, výběr aktivního tělesa,
modelovací transformace, přepínání projekcí,
vykreslování kubických křivek a animaci těles.

Pro matematické operace je využita knihovna transform.

---

## 2. Implementovaná tělesa

| Těleso | Třída |
|---|---|
| Čtyřboká pyramida | Pyramid.java |
| Válec | Cylinder.java |
| Koule | Sphere.java |

Každé těleso je reprezentováno pomocí:

- Vertex bufferu – seznam vrcholů tělesa.
- Index bufferu – seznam indexů jednotlivých hran.
- Modelovací matice – transformace tělesa ve scéně.
- Barvy drátového modelu.

---

## 3. Ovládání aplikace

### Ovládání kamery

| Klávesa | Funkce |
|---|---|
| W | Pohyb dopředu |
| S | Pohyb dozadu |
| A | Pohyb doleva |
| D | Pohyb doprava |
| Q | Natočení doleva |
| E | Natočení doprava |
| SHIFT | Pohyb nahoru |
| CTRL | Pohyb dolů |
| Pravé tlačítko myši + pohyb | Rozhlížení kamerou |
| P | Přepnutí perspektivní a pravoúhlé projekce |

### Ovládání těles

| Klávesa | Funkce |
|---|---|
| Levé tlačítko myši | Výběr tělesa kliknutím na hranu |
| SPACE | Přepnutí aktivního tělesa |
| Šipka nahoru | Posunutí tělesa po kladné ose Z |
| Šipka dolů | Posunutí tělesa po záporné ose Z |
| Šipka doleva | Rotace kolem osy Z |
| Šipka doprava | Rotace kolem osy Z v opačném směru |
| NUM + | Zvětšení tělesa |
| NUM - | Zmenšení tělesa |
| L | Přepnutí lokálních a globálních transformací |
| T | Spuštění a zastavení animace |

### Ovládání kubických křivek

| Klávesa | Funkce |
|---|---|
| 1 | Bézierova kubika |
| 2 | Fergusonova kubika |
| 3 | Coonsova kubika |
| 4 | Skrytí kubické křivky |

---

## 4. Modelovací transformace

Aplikace podporuje následující modelovací transformace:

- Posunutí (Translation)
- Otočení (Rotation)
- Změna měřítka (Scaling)

Transformace lze provádět ve dvou režimech:

- Lokální transformace – vzhledem k vlastnímu
  souřadnicovému systému tělesa.
- Globální transformace – vzhledem ke světovému
  souřadnicovému systému scény.

Jednotlivé transformace jsou realizovány pomocí
násobení transformačních matic.

Aktivní těleso je zvýrazněno žlutou barvou
a doplněno o pomocné souřadnicové osy (gizmo).

---

## 5. Kamera a projekce

Kamera je implementována pomocí třídy Camera
z knihovny transform.

Aplikace podporuje dva typy projekce:

- Perspektivní projekce – Mat4PerspRH
- Pravoúhlá projekce – Mat4OrthoRH

Orientace kamery je určena pomocí azimutu a zenitu.

---

## 6. Vykreslovací proces

Vykreslování jednotlivých hran probíhá
v následujícím pořadí:

1. Modelovací transformace.
2. Pohledová transformace.
3. Projekční transformace.
4. Ořezávání zobrazovacím objemem (clipping).
5. Dehomogenizace.
6. Transformace do souřadnic obrazovky.
7. Rasterizace úsečky.

---

## 7. Ořezávání (Clipping)

Je implementováno přísné ořezávání hran
v homogenních souřadnicích.

Oba koncové body úsečky musí splňovat
následující podmínky:

- -w <= x <= w
- -w <= y <= w
- 0 <= z <= w
- w > 0

Pokud alespoň jeden koncový bod leží mimo
zobrazovací objem, celá úsečka je zahozena.

Ořezávání probíhá před dehomogenizací.

---

## 8. Výběr aktivního tělesa (Object Picking)

Výběr tělesa myší je realizován výpočtem
nejkratší vzdálenosti kurzoru od jednotlivých
promítnutých hran těles.

Pro výpočet vzdálenosti je použita metoda
Line2D.ptSegDist().

Pokud je nejkratší vzdálenost menší než 8 pixelů,
je příslušné těleso nastaveno jako aktivní.

---

## 9. Kubické křivky

Aplikace implementuje tři typy kubických křivek:

- Bézierova kubika
- Fergusonova kubika
- Coonsova kubika

Výpočet jednotlivých bodů křivek je realizován
pomocí bazických matic a třídy Cubic.

Parametr t nabývá hodnot v intervalu <0, 1>.

Každá křivka je aproximována pomocí 50 úseček,
které procházejí stejným vykreslovacím procesem
jako hrany prostorových těles.

---

## 10. Animace

Animace je implementována pomocí javax.swing.Timer.

Aktivní těleso se automaticky otáčí kolem osy Z.

Velikost úhlu rotace je vypočítána na základě
skutečně uplynulého času mezi jednotlivými snímky.

Rychlost rotace je nastavena na 30 stupňů za sekundu.

Animace respektuje aktuálně zvolený režim
lokálních nebo globálních transformací.

---

## 11. Parametrická plocha

Koule je generována parametricky pomocí
sférických souřadnic.

Použité parametrické rovnice:

- x = r * cos(phi) * cos(theta)
- y = r * cos(phi) * sin(theta)
- z = r * sin(phi)

Drátový model koule je vytvořen pomocí
rovnoběžek a poledníků.

---

## 12. Souřadnicový systém

Globální souřadnicový systém je reprezentován
třemi barevnými osami:

- X – červená
- Y – zelená
- Z – modrá

Globální osy jsou nezávislé na modelovacích
transformacích jednotlivých těles.

---

## 13. Struktura projektu

| Balíček | Účel |
|---|---|
| controller | Ovládání aplikace a správa scény |
| model | Základní geometrické objekty |
| raster | Implementace rastru |
| rasterize | Rasterizace úseček |
| renderer | Transformace a vykreslování 3D scény |
| solid | Definice prostorových těles a gizma |
| transform | Vektory, matice, kamera a kubiky |
| view | Grafické uživatelské rozhraní |

---

## 14. Spuštění aplikace

1. Otevřete projekt v IntelliJ IDEA.
2. Nastavte JDK 23.
3. Označte složku src jako Sources Root.
4. Spusťte metodu main() ve třídě Main.java.

Aplikace využívá standardní knihovny Java Swing,
Java AWT a přiloženou knihovnu transform.