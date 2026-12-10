# Banco 1.20.1 (Forge 47)

Banco Militar para Minecraft Forge 1.20.1, de ZXK Studio.

## Cómo funciona
- **Monedas:** cobre, plata y oro. 100 cobre = 1 plata, 100 plata = 1 oro.
- **Saldo global por jugador:** cualquier Banco Militar del mundo muestra la misma cuenta. Se guarda en `data/banco_saldos.dat` del mundo.
- **Conversión automática:** el saldo se guarda en cobre y se muestra ya convertido. Si depositas 150 de cobre, el banco muestra 1 de plata y 50 de cobre. La conversión solo pasa dentro del banco; en el inventario las monedas no cambian.
- **Retirar:** solo retira lo que entra en tu inventario. Si pides más plata de la que muestra el saldo, rompe una moneda mayor (ej.: 1 de oro pasa a 100 de plata).
- **MAX:** todo lo que tienes de esa moneda (en el banco al retirar, en el inventario al depositar).
- **Bloque:** se usa con clic derecho, es estático e irrompible (ni explosiones ni pistones). Solo un admin (op nivel 2) puede colocarlo, y solo un admin en creativo puede quitarlo.
- **Sonidos propios:** `banco:depositar`, `banco:retirar` y `banco:error`.
- Todos los textos están en español (también si el juego está en inglés).

## Cómo se consiguen las monedas
- **Matar cualquier entidad:** 60% de probabilidad de soltar de 3 a 5 monedas de cobre. Tiene que matarla un jugador (con flechas también cuenta). No cuentan jugadores ni soportes de armadura.
- **Picar cualquier mineral** (tag `forge:ores`, también de otros mods): 40% de probabilidad de soltar de 3 a 10 monedas de cobre. No da nada en creativo, con Toque de seda ni con una herramienta que no sirve para ese mineral.
- Todo se ajusta en `<mundo>/serverconfig/banco-server.toml` (probabilidad, mínimo y máximo), sin recompilar.

## Comandos de admin (op 2)
```
/banco ver <jugador>
/banco dar <jugador> <cantidad> <cobre|plata|oro>
/banco quitar <jugador> <cantidad> <cobre|plata|oro>
```

## Para tu mod de economía
Para leer o cambiar el saldo desde otro código:
```java
BancoData d = BancoData.get(server);
long saldoEnCobre = d.saldo(uuid);
d.fijar(uuid, saldoEnCobre + 500); // +5 de plata
```
Items: `banco:moneda_cobre`, `banco:moneda_plata`, `banco:moneda_oro`, `banco:banco_militar`.

## Texturas de la GUI
`textures/gui/gui_banco.png` y `widgets_banco.png` (256x256) siguen las coordenadas de `layout_interfaz.json`. Si tienes tus propias versiones, reemplaza los archivos con los mismos nombres. Los textos de botones y pestañas se dibujan por código.

## Compilar
`./gradlew build` → `build/libs/banco-forge-1.20.1-1.0.0.jar`. GitHub Actions también compila el jar en cada push (pestaña **Actions**, artefacto `banco-jar`).
