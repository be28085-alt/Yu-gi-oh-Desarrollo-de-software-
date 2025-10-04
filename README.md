# Yu-Gi-Oh! Duel Simulator

POR  ALEJANDRO SAENZ GARZON-2266195
     BRAYAN ESTIVEN BOHORQUEZ ESCOBAR-2266040

Aplicación de escritorio en Java Swing que simula un duelo sencillo de Yu-Gi-Oh! entre un jugador y la máquina, utilizando datos obtenidos en vivo desde la API YGOProDeck.

## Características

###  Interfaz Completa:
- Obtención de cartas Monster aleatorias desde la API de YGOProDeck
- Visualización de 3 cartas para el jugador y la máquina
- Muestra atributos: Nombre destacado, Atributo, Nivel
- Panel lateral de información del duelo en tiempo real
- Log de batallas detallado con historial

###  Sistema de Duelo:
- **Turno inicial aleatorio**: El primer turno se define aleatoriamente (50% jugador / 50% IA)
- **Sistema de turnos**
- **Modos de batalla aleatorios**: Cada carta se pone en modo ATK o DEF aleatoriamente
- **Gestión de cartas usadas**: Las cartas se marcan como usadas visualmente
- **Detección de ganador**: El primero en ganar 2 rondas gana el duelo
- **Reinicio de juego**: Botón para recargar cartas y empezar nuevo duelo

## Cómo Jugar
1. Haz clic en el botón **"CARGAR CARTAS"** para obtener cartas aleatorias de la API
2. Espera a que las 6 cartas se carguen (3 tuyas + 3 de la máquina)
3. **Turno inicial aleatorio**: El juego decide quién empieza primero
4. **Si es tu turno**:
   - Selecciona una de tus cartas haciendo clic sobre ella
   - La IA responderá automáticamente con una de sus cartas
3. **Si es el turno de la IA**:
   - La IA seleccionará su carta automáticamente
   - Luego TÚ eliges con cuál de tus cartas quieres responder
4. **Combate**:
   - Cada carta se pone en modo **ATK** o **DEF** aleatoriamente
   - Las cartas se comparan según su modo:
     - ATK vs ATK → Gana el mayor ATK
     - DEF vs DEF → Gana el mayor DEF
     - ATK vs DEF → ATK del atacante vs DEF del defensor
   - El ganador obtiene 1 punto
5. Los turnos se alternan después de cada ronda
6. Las cartas usadas se marcarán en gris
7. El **primer jugador en ganar 2 rondas gana el duelo**
8. Observa el panel lateral para ver el turno actual, marcador y historial

### Nuevo Duelo:
- Haz clic en **"RECARGAR CARTAS"** para empezar un nuevo duelo con nuevas cartas

## API Utilizada
**YGOProDeck API**: https://db.ygoprodeck.com/api/v7/cardinfo.php

**solo cartas de tipo MONSTRUO** (Normal, Effect, Ritual, Fusion)
