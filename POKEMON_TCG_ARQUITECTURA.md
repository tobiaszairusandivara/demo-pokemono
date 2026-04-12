# Pokemon TCG - Arquitectura Backend

> **Versión:** Original/Básica
> **Frontend:** Angular
> **Backend:** Spring Boot

---

## Índice

1. [Estructura del Proyecto](#1-estructura-del-proyecto)
2. [Gestión de Cartas](#2-gestión-de-cartas)
3. [Gestión de Mazos](#3-gestión-de-mazos)
4. [Sistema de Partidas](#4-sistema-de-partidas)
5. [Motor de Juego](#5-motor-de-juego)
6. [Gestión de Estados](#6-gestión-de-estados)
7. [Sistema de Turnos](#7-sistema-de-turnos)
8. [Combate y Ataques](#8-combate-y-ataques)
9. [Cartas de Entrenador](#9-cartas-de-entrenador)
10. [Gestión de Energía](#10-gestión-de-energía)
11. [Victoria/Derrota](#11-victoriaderrota)
12. [API REST - Resumen](#12-api-rest---resumen)
13. [Flujo General](#13-flujo-general)

---

## 1. Estructura del Proyecto

```
com.pokemontcg
├── config/              → Configuración (CORS, WebSocket, Security)
├── controller/          → Controladores REST
├── dto/                 → Objetos de transferencia
│   ├── request/         → DTOs de entrada
│   └── response/        → DTOs de salida
├── entity/              → Entidades JPA
│   └── enums/           → Enums del dominio
├── exception/           → Manejo de excepciones
├── repository/          → Repositorios JPA
└── service/             → Lógica de negocio
```

### Paquetes principales

| Paquete | Responsabilidad |
|---------|-----------------|
| `controller` | Recibir requests HTTP, delegar a service |
| `service` | Toda la lógica de negocio, validaciones, cálculos |
| `repository` | Acceso a datos (JPA) |
| `dto` | Formato de datos para API |
| `entity` | Modelo de datos persistido |

---

## 2. Gestión de Cartas

### Tipos de Carta

| Tipo | Descripción |
|------|-------------|
| **POKEMON** | Criaturas con PS, ataques, habilidades |
| **ENTRENADOR** | Cartas de objetos, estadios, seguidores |
| **ENERGIA** | Recursos para ataques |

### Tipos de Pokémon

| Tipo | Premio al KO | Notas |
|------|-------------|-------|
| Básico | 1 | Sin evolución previa |
| EX | 2 | - |
| V | 2 | - |
| VSTAR | 2 | Habilidad especial |
| VMAX | 2 | Ataque VMAX |
| GX | 2 | - |
| Tag Team | 3 | Premio triple |
| BREAK | 1 | Evoluciona sobre BREAK |
| Prism Star | Variable | Se descarta al KO (no va a premios) |
| Radial | Variable | Máximo 1 en mazo |

### Campos de una Carta Pokémon

- Identificador único
- Nombre
- Tipo elemental (agua, fuego, planta, etc.)
- Puntos de Vida (PS)
- Ataque(s):
  - Nombre
  - Costo de energía
  - Daño
  - Efecto especial (opcional)
- Habilidad (opcional)
- Etapa evolutiva (Básico / Etapa 1 / Etapa 2)
- Línea evolutiva (anterior / siguiente)

### Campos de Carta Energía

- Tipo de energía (elemental o básica incolora)

### Campos de Carta Entrenador

- Subtipo (Objeto, Estadio, Seguidora, Supervisora)
- Efecto de la carta

### Endpoints

```
GET    /api/v1/cartas                    → Listar todas
GET    /api/v1/cartas/{id}               → Detalle
GET    /api/v1/cartas/tipo/{tipo}        → Filtrar por tipo
GET    /api/v1/cartas/evoluciones/{id}   → Línea evolutiva
POST   /api/v1/cartas                    → Crear (Admin)
PUT    /api/v1/cartas/{id}               → Actualizar (Admin)
DELETE /api/v1/cartas/{id}               → Eliminar (Admin)
GET    /api/v1/cartas/buscar             → Buscar por nombre
```

### Reglas de Negocio

| # | Regla |
|---|-------|
| C1 | Cada carta tiene ID único |
| C2 | Los nombres deben ser únicos |
| C3 | EX/V/VSTAR/VMAX/GX dan premio doble (2) |
| C4 | Tag Team da premio triple (3) |
| C5 | Prism Star se descarta al KO (no va a premios del oponente) |

---

## 3. Gestión de Mazos

### Concepto

Un mazo es la colección de 60+ cartas que el jugador usa en partida.

### Endpoints

```
GET    /api/v1/mazos                     → Mis mazos
GET    /api/v1/mazos/{id}                → Detalle con cartas
POST   /api/v1/mazos                     → Crear
PUT    /api/v1/mazos/{id}                → Actualizar
DELETE /api/v1/mazos/{id}                → Eliminar
POST   /api/v1/mazos/{id}/cartas         → Agregar carta
DELETE /api/v1/mazos/{id}/cartas/{cartaId} → Quitar carta
GET    /api/v1/mazos/validar/{id}        → Validar reglas
GET    /api/v1/mazos/comunidad           → Mazos públicos
POST   /api/v1/mazos/{id}/copiar         → Copiar mazo público
```

### Reglas de Negocio

| # | Regla |
|---|-------|
| M1 | **Mínimo 60 cartas** |
| M2 | Máximo **4 copias** de cada carta |
| M3 | Máximo **1 ACE SPEC** por mazo |
| M4 | Máximo **1 Prism Star** por mazo |
| M5 | Máximo **1 Radial Pokémon** por mazo |
| M6 | Debe tener al menos **1 Pokémon Básico** |
| M7 | Solo cartas del **formato seleccionado** (Standard/Expanded) |
| M8 | Nombre entre 3 y 50 caracteres |
| M9 | Máximo **50 mazos** por usuario |

### Validaciones al crear/editar mazo

1. Contar cartas totales ≥ 60
2. Contar copias por carta ≤ 4
3. Verificar que no haya más de 1 ACE SPEC
4. Verificar que no haya más de 1 Prism Star
5. Verificar que no haya más de 1 Radial
6. Contar Pokémon Básicos ≥ 1
7. Todas las cartas son del formato válido

---

## 4. Sistema de Partidas

### Concepto

Una partida es una sesión entre 2 jugadores con estado completo del juego.

### Estructura de datos de Partida

```
Partida
├── ID único
├── Jugador 1 (Usuario + Mazo seleccionado)
├── Jugador 2 (Usuario + Mazo seleccionado)
├── Estado: ESPERANDO | EN_PROGRESO | TERMINADA
├── Resultado (al terminar)
├── Fecha inicio / fin
└── Turnos jugados
```

### Estructura de Jugador en Partida

```
JugadorPartida
├── Referencia a Usuario
├── Mazo (cartas restantes para robar)
├── Premios (6 cartas boca abajo)
├── Mano (cartas en mano)
├── Pokémon Activo (1 en mesa)
├── Banco (hasta 5 Pokémon)
├── Energías Adjuntas
├── Pila de Descarte
├── Condición de estado (si aplica)
└── Indicadores de turno (yaAtacó, puedeRetirarse)
```

### Endpoints

```
POST   /api/v1/partidas/crear              → Crear sala
GET    /api/v1/partidas/buscar            → Buscar partidas disponibles
POST   /api/v1/partidas/{id}/unirse       → Unirse a partida
GET    /api/v1/partidas/{id}              → Estado de partida
GET    /api/v1/partidas/{id}/mazo         → Mi mazo restante
GET    /api/v1/partidas/{id}/premios      → Mis premios
GET    /api/v1/partidas/{id}/mano          → Mi mano
GET    /api/v1/partidas/{id}/historico     → Historial de acciones
DELETE /api/v1/partidas/{id}/abandonar     → Abandonar
GET    /api/v1/partidas/mis-partidas       → Mi historial
```

### WebSocket (Tiempo Real)

```
Endpoint: /ws/partida/{partidaId}

Eventos cliente → servidor:
- ROBAR_CARTA
- JUGAR_CARTA
- ATACAR
- USAR_ENTRENADOR
- RETIRARSE
- FIN_TURNO

Eventos servidor → cliente:
- ESTADO_PARTIDA (actualización completa)
- ACCION_REALIZADA
- ERROR_ACCION
- TURNO_CAMBIADO
- PARTIDA_TERMINADA
```

### Reglas de Negocio

| # | Regla |
|---|-------|
| P1 | **Exactamente 2 jugadores** por partida |
| P2 | Cada jugador usa un mazo válido (≥60 cartas) |
| P3 | Al iniciar: cada jugador roba **7 cartas** |
| P4 | **Mulligan**: jugador con menos Básicos puede robar de nuevo |
| P5 | Jugador 1 se determina **aleatoriamente** |
| P6 | Se reparten **6 cartas de premio** boca abajo |
| P7 | Jugador elige 1 Básico para **Activo** |
| P8 | Puede poner hasta 5 Básicos en **Banco** |
| P9 | **Primer turno del Jugador 1**: no puede atacar ni usar habilidades |

### Inicio de Partida - Flujo

```
1. Jugador 1 crea sala con mazo seleccionado
2. Jugador 2 se une
3. Sistema baraja mazo de cada jugador
4. Sistema reparte 7 cartas a cada uno
5. Verificación Mulligan (si aplica)
6. Cada jugador elige:
   - 1 Pokémon para Activo
   - Hasta 5 Pokémon para Banco
7. Sistema determina Jugador 1 (moneda)
8. Comienza el turno del Jugador 1
```

---

## 5. Motor de Juego

### Concepto

El motor de juego gestiona el estado de la partida, procesa acciones y valida reglas.

### Endpoints

```
GET    /api/v1/partidas/{id}/motor/estado        → Estado completo
GET    /api/v1/partidas/{id}/motor/fase-actual   → Fase actual
POST   /api/v1/partidas/{id}/motor/iniciar        → Iniciar (post-setup)
POST   /api/v1/partidas/{id}/motor/robar           → Robar carta
POST   /api/v1/partidas/{id}/motor/mulligan        → Mulligan
POST   /api/v1/partidas/{id}/motor/jugar-carta    → Jugar carta
POST   /api/v1/partidas/{id}/motor/fin-turno       → Terminar turno
GET    /api/v1/partidas/{id}/motor/acciones       → Acciones válidas
```

### Estado del Juego (Response)

```json
{
  "partidaId": 123,
  "numeroTurno": 5,
  "faseActual": "ACCION_PRINCIPAL",
  "jugadorActualId": 1,
  "esTuTurno": true,
  "miEstado": {
    "mano": [...],
    "premiosRestantes": 5,
    "mazoCantidad": 23,
    "activo": {...},
    "banco": [...],
    "descarte": [...]
  },
  "oponenteEstado": {
    "premiosRestantes": 5,
    "mazoCantidad": 18,
    "activo": {...},
    "banco": [...]
  },
  "accionesDisponibles": [...]
}
```

### Reglas de Negocio

| # | Regla |
|---|-------|
| MJ1 | Solo el jugador del turno puede realizar acciones |
| MJ2 | Primer turno del Jugador 1: no atacar ni usar habilidades |
| MJ3 | Si mazo vacío al robar → **pierdes la partida** |
| MJ4 | Solo 1 **Estadio** en juego; jugar nuevo descarta el anterior |
| MJ5 | No puedes dejar Área de Combate sin Pokémon |
| MJ6 | Al final de turno: resolver efectos "al final del turno" |

---

## 6. Gestión de Estados

### Concepto

Los estados son condiciones que afectan a un Pokémon (envenenamiento, quemadura, etc.)

### Estados Disponibles

| Estado | Efecto | Duración |
|--------|--------|----------|
| **Envenenado** | Recibe 1 marca de daño/turno | Hasta que se cure |
| **Quemado** | Recibe 2 marcas de daño/turno + lanzamiento moneda | Hasta que se cure |
| **Dormido** | No puede atacar ni retirarse | Moneda al final de turno |
| **Confundido** | Al atacar: 50% retrocede 30 daño | Hasta que se cure |
| **Paralizado** | No puede atacar ni retirarse | Fin de turno del dueño |

### Endpoints

```
GET    /api/v1/partidas/{id}/estados/mi-activo       → Mi activo
GET    /api/v1/partidas/{id}/estados/oponente-activo  → Activo oponente
GET    /api/v1/partidas/{id}/estados/mi-banco         → Mi banco
GET    /api/v1/partidas/{id}/estados/oponente-banco   → Banco oponente
POST   /api/v1/partidas/{id}/estados/aplicar          → Aplicar estado
```

### Reglas de Negocio

| # | Regla |
|---|-------|
| E1 | Solo **1 condición** por Pokémon |
| E2 | **Dormido**: lanza moneda al final del turno → CARA despierta |
| E3 | **Envenenado**: daño al final del turno, se cura al final |
| E4 | **Quemado**: daño + moneda al final del turno → CARA cura |
| E5 | **Paralizado**: se cura al **fin del turno del dueño** |
| E6 | **Confundido**: al atacar lanza moneda; CRUZ = 30 daño a ti |
| E7 | Estado **no puede** ser aplicado si ya hay uno |
| E8 | Dormido/Paralizado **no pueden** retirarse |
| E9 | Si activo es KO, estados se borran al promover otro |

### Aplicación de Estados

- Generalmente por ataques (texto de carta)
- Se verifican antes de resolver daño
- Se aplican marcas de daño según corresponda

---

## 7. Sistema de Turnos

### Fases del Turno

```
TURNO
├── 1. INICIO
│       └─ Aplicar daño de estados
│       └─ Verificar si activo es KO
│       └─ Curar paralizado
├── 2. ROBAR CARTA
│       └─ Robar 1 carta del mazo
│       └─ Si mazo vacío → perder
├── 3. PREVIA (ACCIONES PREVIAS)
│       └─ Jugar Entrenador (Objeto, Seguidora)
│       └─ Jugar Estadio
├── 4. ACCIÓN PRINCIPAL
│       └─ Poner Pokémon del banco
│       └─ Jugar Pokémon
│       └─ Evolucionar
│       └─ Adjuntar Energía
│       └─ Atacar
│       └─ Retirarse
├── 5. FIN DE TURNO
│       └─ Efectos "al final del turno"
│       └─ Aplicar daño de estados
└── 6. CAMBIO DE TURNO
```

### Endpoints

```
GET    /api/v1/partidas/{id}/turno/info           → Info turno actual
POST   /api/v1/partidas/{id}/turno/iniciar        → Iniciar turno
POST   /api/v1/partidas/{id}/turno/fase/{fase}     → Avanzar fase
```

### Reglas de Negocio

| # | Regla |
|---|-------|
| T1 | Siempre robas **1 carta** al inicio del turno |
| T2 | Si mazo vacío → **pierdes** |
| T3 | Solo **1 ataque** por turno |
| T4 | Solo **1 retirada** por turno |
| T5 | Para retirarse: costo de Energía o habilidad gratis |
| T6 | No puedes retirarte si estás **Dormido o Paralizado** |
| T7 | Al retirarte: energías se descartan |
| T8 | **Primer turno Jugador 1**: no atacar ni usar habilidades |
| T9 | Efectos "al final del turno" se resuelven en ese momento |
| T10 | No puedes jugar más cartas **después de atacar** |

---

## 8. Combate y Ataques

### Concepto

El combate es el núcleo del juego: usar ataques para hacer daño y ganar premios.

### Requisitos para Atacar

1. Tener el **costo de Energía** requerido
2. **No haber atacado** este turno
3. **No estar** Dormido o Paralizado
4. Si estás Confundido: lanzamiento de moneda (posible daño propio)

### Endpoints

```
GET    /api/v1/partidas/{id}/combate/mi-ataque        → Mi ataque
GET    /api/v1/partidas/{id}/combate/oponente-ataque  → Ataque oponente
POST   /api/v1/partidas/{id}/combate/atacar            → Ejecutar ataque
POST   /api/v1/partidas/{id}/combate/retirarse         → Retirarse
```

### Resolución de Ataque

```
1. Verificar requisitos
2. Descontar Energía usada
3. Calcular daño base del ataque
4. Aplicar modificadores (efectos, estados)
5. Aplicar al Pokémon objetivo
6. Verificar si objetivo es KO
7. Si KO: objetivo toma carta de premio
8. Resolver efectos post-daño
```

### Reglas de Negocio

| # | Regla |
|---|-------|
| CO1 | Necesitas las **Energías requeridas** adjuntas |
| CO2 | Confundido: al atacar lanza moneda; CRUZ = 30 daño a ti |
| CO3 | **Daño >= PS** → Pokémon es KO |
| CO4 | Al KO del oponente: tomar **1 premio** |
| CO5 | Pokémon EX/V/GX al KO → tomar **2 premios** |
| CO6 | Tag Team al KO → tomar **3 premios** |
| CO7 | No puedes atacar si tu estado lo impide |
| CO8 | Efectos "al hacer daño" se resuelven cuando daño > 0 |
| CO9 | Efectos "antes del ataque" se resuelven antes |

### Reglas de Retirada

| # | Regla |
|---|-------|
| RE1 | Necesitas el **costo de Energía** indicado |
| RE2 | Debes tener al menos **1 Pokémon en Banco** |
| RE3 | **Dormido o Paralizado** → NO puedes retirarte |
| RE4 | Todas las **Energías** se descartan |
| RE5 | Solo **1 vez por turno** |

---

## 9. Cartas de Entrenador

### Subtipo

| Subtipo | Timing | Efecto |
|---------|--------|--------|
| **Objeto** | Cualquier momento del turno | Se resuelve inmediatamente |
| **Estadio** | Cualquier momento | Permanece en juego |
| **Seguidora** | Cualquier momento | Mueve Pokémon del Banco |
| **Supervisora** | Cualquier momento | Efecto instantáneo |

### Endpoints

```
POST   /api/v1/partidas/{id}/entrenador/jugar    → Jugar carta Entrenador
GET    /api/v1/partidas/{id}/entrenador/validos  → Entrenadores jugables
GET    /api/v1/partidas/{id}/estadio              → Estadio actual
```

### Reglas de Negocio

| # | Regla |
|---|-------|
| EN1 | **Objeto**: efecto inmediato, luego se descarta |
| EN2 | **Estadio**: permanece, solo 1 activo |
| EN3 | Al jugar Estadio: el anterior se **descarta** |
| EN4 | **Seguidora**: pone Pokémon del Banco al Combate |
| EN5 | Seguidora requiere que haya Pokémon en Banco |
| EN6 | Efectos según texto de la carta |
| EN7 | No se puede jugar durante turno del oponente (versión básica) |

---

## 10. Gestión de Energía

### Concepto

La Energía es el recurso para usar ataques. Se adjunta a Pokémon y permanece hasta que el Pokémon sea KO.

### Endpoints

```
GET    /api/v1/partidas/{id}/energia/mi-activo    → Energías activo
GET    /api/v1/partidas/{id}/energia/mi-banco      → Energías banco
POST   /api/v1/partidas/{id}/energia/adjuntar      → Adjuntar energía
POST   /api/v1/partidas/{id}/energia/retirar        → Retirar energía
```

### Reglas de Negocio

| # | Regla |
|---|-------|
| NG1 | **1 Energía por turno** como máximo |
| NG2 | La Energía queda **adjunta** al Pokémon |
| NG3 | Se cuentan energías adjuntas para el **costo de ataque** |
| NG4 | Al retirarse: energías se van a **descarte** |
| NG5 | Al ser KO: energías van a **descarte** |
| NG6 | No puedes adjuntar energía al Pokémon del oponente |

---

## 11. Victoria/Derrota

### Condiciones

| Condición | Resultado |
|-----------|-----------|
| Tomar los **6 premios** | Victoria |
| Oponente no puede robar carta | Victoria |
| Tu mazo se vacía | Derrota |
| Último Pokémon es KO | Derrota |
| Abandonas | Derrota |

### Endpoints

```
GET    /api/v1/partidas/{id}/resultado/verificar   → Verificar victoria
GET    /api/v1/partidas/{id}/resultado             → Ver resultado
```

### Reglas de Negocio

| # | Regla |
|---|-------|
| V1 | **Ganas** al tomar los **6 premios** |
| V2 | **Pierdes** si tu mazo se vacía |
| V3 | **Pierdes** si tu último Pokémon es KO |
| V4 | **Pierdes** si abandonas |
| V5 | Simultáneo = **Empate** |
| V6 | Partida termina **inmediatamente** |
| V7 | Se registra: método de victoria, turnos, tiempo |

---

## 12. API REST - Resumen

### Cartas
```
GET    /cartas
GET    /cartas/{id}
GET    /cartas/tipo/{tipo}
GET    /cartas/evoluciones/{id}
POST   /cartas
PUT    /cartas/{id}
DELETE /cartas/{id}
GET    /cartas/buscar?q={query}
```

### Mazos
```
GET    /mazos
GET    /mazos/{id}
POST   /mazos
PUT    /mazos/{id}
DELETE /mazos/{id}
POST   /mazos/{id}/cartas
DELETE /mazos/{id}/cartas/{cartaId}
GET    /mazos/validar/{id}
GET    /mazos/comunidad
POST   /mazos/{id}/copiar
```

### Partidas
```
POST   /partidas/crear
GET    /partidas/buscar
POST   /partidas/{id}/unirse
GET    /partidas/{id}
GET    /partidas/{id}/mazo
GET    /partidas/{id}/premios
GET    /partidas/{id}/mano
GET    /partidas/{id}/historico
DELETE /partidas/{id}/abandonar
GET    /partidas/mis-partidas
```

### Motor de Juego
```
GET    /partidas/{id}/motor/estado
GET    /partidas/{id}/motor/fase-actual
POST   /partidas/{id}/motor/iniciar
POST   /partidas/{id}/motor/robar
POST   /partidas/{id}/motor/mulligan
POST   /partidas/{id}/motor/jugar-carta
POST   /partidas/{id}/motor/fin-turno
GET    /partidas/{id}/motor/acciones
```

### Estados, Turno, Combate, Entrenador, Energía, Resultado
```
GET/POST /partidas/{id}/estados/...
GET/POST /partidas/{id}/turno/...
GET/POST /partidas/{id}/combate/...
GET/POST /partidas/{id}/entrenador/...
GET/POST /partidas/{id}/energia/...
GET      /partidas/{id}/resultado/...
```

---

## 13. Flujo General

```
┌─────────────────────────────────────────────────────────────┐
│                     CREACIÓN DE PARTIDA                      │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│  Usuario → Crea sala (selecciona mazo)                      │
│         → Sistema crea partida en estado ESPERANDO          │
│         → Otro usuario se une                               │
│         → Sistema reparte 7 cartas a cada uno               │
│         → Verificación Mulligan                             │
│         → Cada usuario configura: activo + banco            │
│         → Sistema determina Jugador 1                       │
│                                                              │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────────────┐
│                       TURNO DE JUGADOR                       │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│  FASE INICIO                                                 │
│  ├─ Aplicar estados (envenenamiento, quemadura)             │
│  └─ Curar paralizado                                        │
│                                                              │
│  FASE ROBAR                                                  │
│  └─ Robar 1 carta                                           │
│                                                              │
│  FASE PREVIA                                                 │
│  ├─ Jugar Entrenador (Objeto, Seguidora)                   │
│  └─ Jugar Estadio                                            │
│                                                              │
│  FASE ACCIÓN PRINCIPAL                                       │
│  ├─ Poner Pokémon del banco                                 │
│  ├─ Jugar Pokémon                                           │
│  ├─ Evolucionar                                             │
│  ├─ Adjuntar Energía                                        │
│  ├─ USAR ENTRENADOR                                         │
│  ├─ ATACAR (marca fin de acciones)                          │
│  └─ RETIRARSE                                               │
│                                                              │
│  FASE FIN                                                    │
│  └─ Efectos "al final del turno"                           │
│                                                              │
│  CAMBIO DE TURNO → Oponente                                 │
│                                                              │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────────────┐
│                      FIN DE PARTIDA                          │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│  Se cumple condición de victoria:                           │
│  ├─ 6 premios tomados                                       │
│  ├─ Oponente sin cartas para robar                          │
│  └─ Oponente abandona                                       │
│                                                              │
│  Sistema registra resultado y actualiza historial           │
│                                                              │
└─────────────────────────────────────────────────────────────┘
```

---

## Orden de Implementación Sugerido

### Fase 1: Base
1. Configuración Spring Boot + JPA + H2
2. Entidades (Carta, Usuario, Mazo)
3. CRUD Cartas
4. CRUD Mazos con validaciones

### Fase 2: Partidas
5. Crear/Unirse a partidas
6. Estructura JugadorPartida
7. Setup inicial (mulligan, premios, banco)

### Fase 3: Motor Core
8. Sistema de turnos y fases
9. Robo de cartas
10. Estados de juego

### Fase 4: Combate
11. Estados (condiciones)
12. Sistema de ataques
13. Retirada

### Fase 5: Especiales
14. Cartas Entrenador
15. Gestión de Energía
16. Condiciones de victoria

### Fase 6: Tiempo Real
17. WebSocket
18. Actualizaciones en vivo

---

*Documento de Arquitectura - Pokemon TCG Original*
