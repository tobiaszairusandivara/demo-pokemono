# Pokemon TCG - Backend Specification

> **Versión:** Original/Básica del juego de cartas coleccionables de Pokémon
> **Frontend:** Angular
> **Backend:** Spring Boot 4.x + Java 17

---

## Tabla de Contenidos

1. [Configuración del Proyecto](#1-configuración-del-proyecto)
2. [Gestión de Cartas](#2-gestión-de-cartas)
3. [Gestión de Mazos](#3-gestión-de-mazos)
4. [Sistema de Partidas](#4-sistema-de-partidas)
5. [Motor de Juego](#5-motor-de-juego)
6. [Gestión de Estados](#6-gestión-de-estados)
7. [Sistema de Turnos](#7-sistema-de-turnos)
8. [Combate y Ataques](#8-combate-y-ataques)
9. [Cartas de Entrenador](#9-cartas-de-entrenador)
10. [Gestión de Energia](#10-gestión-de-energía)
11. [Condiciones de Victoria/Derrota](#11-condiciones-de-victoria-derrota)
12. [API REST - Resumen de Endpoints](#12-api-rest---resumen-de-endpoints)

---

## 1. Configuración del Proyecto

### Dependencias Requeridas (pom.xml)

```xml
<!-- Spring Boot Starter Web -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<!-- Spring Boot Starter Data JPA -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<!-- Base de datos H2 para desarrollo -->
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>

<!-- Validación -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>

<!-- Lombok -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>

<!-- WebSocket para tiempo real -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-websocket</artifactId>
</dependency>

<!-- Testing -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

### Estructura de Paquetes

```
com.pokemontcg
├── config/
│   ├── WebSocketConfig.java
│   └── CorsConfig.java
├── controller/
│   ├── CartaController.java
│   ├── MazoController.java
│   ├── PartidaController.java
│   └── UsuarioController.java
├── dto/
│   ├── request/
│   └── response/
├── entity/
│   ├── Carta.java
│   ├── Mazo.java
│   ├── Partida.java
│   ├── Jugador.java
│   ├── Pokemon.java
│   ├── Energia.java
│   └── Enums/
├── enums/
│   ├── TipoCarta.java
│   ├── TipoPokemon.java
│   ├── CondicionEstado.java
│   └── FaseTurno.java
├── exception/
│   └── GlobalExceptionHandler.java
├── repository/
├── service/
│   ├── CartaService.java
│   ├── MazoService.java
│   ├── PartidaService.java
│   ├── TurnoService.java
│   ├── CombateService.java
│   └── MotorJuegoService.java
└── PokerTcgApplication.java
```

---

## 2. Gestión de Cartas

### 2.1 Tipos de Cartas (Enum)

```java
public enum TipoCarta {
    POKEMON,      // Cartas de Pokémon
    ENTRENADOR,   // Cartas de Entrenador
    ENERGIA       // Cartas de Energía
}
```

### 2.2 Tipos de Pokémon (Enum)

```java
public enum TipoPokemon {
    BASICO,           // Pokémon Básico
    EX,               // Pokémon EX (Premio doble)
    V,                // Pokémon V (Premio doble)
    VSTAR,            // Pokémon VSTAR
    VMAX,             // Pokémon VMAX
    GX,               // Pokémon GX
    TAG_TEAM,         // Tag Team (Premio triple)
    BREAK,            // Pokémon BREAK
    PRISM_STAR,       // Prism Star (único, se descarta al KO)
    RADIAL            // Radial Pokémon (máximo 1 en mazo)
}
```

### 2.3 Entidad: Carta

```java
@Entity
@Table(name = "cartas")
public class Carta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String nombre;
    
    @Enumerated(EnumType.STRING)
    private TipoCarta tipoCarta;
    
    @Enumerated(EnumType.STRING)
    private TipoPokemon tipoPokemon; // Solo para tipoCarta = POKEMON
    
    // Para Pokémon
    private Integer puntosVida;          // PS (HP)
    private Integer dañoBase;            // Daño del ataque básico
    private Integer costoEnergiaAtaque1;  // Energías requeridas para ataque 1
    private Integer costoEnergiaAtaque2;  // Energías requeridas para ataque 2 (opcional)
    private String nombreAtaque1;
    private String nombreAtaque2;
    private String efectoHabilidad;      // Efecto especial si existe
    private TipoEnergia tipoEnergia;      // Tipo elemental del Pokémon
    
    // Para Energía
    @Enumerated(EnumType.STRING)
    private TipoEnergia tipoEnergia;      // Si es energía especial
    
    // Para Entrenador
    private String efectoCarta;
    
    // Campos comunes
    private String urlImagen;
    private Integer reglasVariante;       // 1 = Original, 2 = Con variantes
}
```

### 2.4 Tipos de Energía (Enum)

```java
public enum TipoEnergia {
    AGUA,
    FUEGO,
    PLANTA,
    ELECTRICO,
    LUCHA,
    PSIQUICO,
    METAL,
    OSCURO,
    DRAGON,
    HADA,
    INCOLORO  // Energía básica genérica
}
```

### 2.5 Controller - CartaController

```java
@RestController
@RequestMapping("/api/v1/cartas")
@CrossOrigin(origins = "*")
public class CartaController {
    
    // ============================================
    // GET /api/v1/cartas
    // Descripción: Listar todas las cartas disponibles
    // Respuesta: List<CartaDTO>
    // ============================================
    @GetMapping
    public ResponseEntity<List<CartaDTO>> listarCartas();
    
    // ============================================
    // GET /api/v1/cartas/{id}
    // Descripción: Obtener detalles de una carta específica
    // Parámetros: id (Long) - ID de la carta
    // Respuesta: CartaDetalleDTO
    // ============================================
    @GetMapping("/{id}")
    public ResponseEntity<CartaDetalleDTO> obtenerCarta(@PathVariable Long id);
    
    // ============================================
    // GET /api/v1/cartas/tipo/{tipo}
    // Descripción: Filtrar cartas por tipo (POKEMON, TRAINER, ENERGIA)
    // Parámetros: tipo (TipoCarta)
    // Respuesta: List<CartaDTO>
    // ============================================
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<CartaDTO>> filtrarPorTipo(@PathVariable TipoCarta tipo);
    
    // ============================================
    // GET /api/v1/cartas/tipo-pokemon/{tipo}
    // Descripción: Filtrar Pokémon por tipo específico (BASICO, EX, V, etc.)
    // Parámetros: tipoPokemon (TipoPokemon)
    // Respuesta: List<PokemonDTO>
    // ============================================
    @GetMapping("/tipo-pokemon/{tipo}")
    public ResponseEntity<List<PokemonDTO>> filtrarPorTipoPokemon(
        @PathVariable TipoPokemon tipoPokemon);
    
    // ============================================
    // GET /api/v1/cartas/evoluciones/{id}
    // Descripción: Obtener línea evolutiva de un Pokémon
    // Parámetros: id (Long) - ID del Pokémon base
    // Respuesta: LineaEvolutivaDTO
    // ============================================
    @GetMapping("/evoluciones/{id}")
    public ResponseEntity<LineaEvolutivaDTO> obtenerLineaEvolutiva(@PathVariable Long id);
    
    // ============================================
    // POST /api/v1/cartas
    // Descripción: Crear una nueva carta (Admin)
    // Body: CartaRequestDTO
    // Respuesta: CartaDTO
    // ============================================
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CartaDTO> crearCarta(@RequestBody @Valid CartaRequestDTO dto);
    
    // ============================================
    // PUT /api/v1/cartas/{id}
    // Descripción: Actualizar una carta (Admin)
    // Parámetros: id (Long)
    // Body: CartaRequestDTO
    // Respuesta: CartaDTO
    // ============================================
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CartaDTO> actualizarCarta(
        @PathVariable Long id, 
        @RequestBody @Valid CartaRequestDTO dto);
    
    // ============================================
    // DELETE /api/v1/cartas/{id}
    // Descripción: Eliminar una carta (Admin)
    // Parámetros: id (Long)
    // Respuesta: 204 No Content
    // ============================================
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminarCarta(@PathVariable Long id);
    
    // ============================================
    // GET /api/v1/cartas/buscar?q={query}
    // Descripción: Buscar cartas por nombre
    // Parámetros: q (String) - Término de búsqueda
    // Respuesta: List<CartaDTO>
    // ============================================
    @GetMapping("/buscar")
    public ResponseEntity<List<CartaDTO>> buscarCartas(@RequestParam String q);
}
```

### 2.6 Reglas de Negocio - Cartas

| Regla | Descripción |
|-------|-------------|
| **R2.1** | Cada carta debe tener un identificador único |
| **R2.2** | Los nombres de cartas deben ser únicos |
| **R2.3** | Los Pokémon EX/V/VSTAR/VMAX/GX/Tag Team dan premio doble (2 cartas) |
| **R2.4** | Los Tag Team dan premio triple (3 cartas) |
| **R2.5** | Los Prism Star se descartan al ser採取ados (no van a la pila de descarte del oponente) |
| **R2.6** | Máximo 1 copy de cada carta en un mazo (excepto Energías Básicas) |
| **R2.7** | Los Radial Pokémon tienen máximo 1 por mazo |
| **R2.8** | Los Pokémon pueden tener 0, 1 o 2 ataques |
| **R2.9** | El daño de ataque no puede ser negativo |
| **R2.10** | Los puntos de vida (PS) van de 30 a 340 en la versión original |

---

## 3. Gestión de Mazos

### 3.1 Entidad: Mazo

```java
@Entity
@Table(name = "mazos")
public class Mazo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
    
    private String nombre;
    
    @ManyToMany
    @JoinTable(
        name = "mazo_cartas",
        joinColumns = @JoinColumn(name = "mazo_id"),
        inverseJoinColumns = @JoinColumn(name = "carta_id")
    )
    private List<Carta> cartas;
    
    private LocalDateTime fechaCreacion;
    private Boolean esPublico;
    private String formato; // STANDARD, EXPANDED, UNLIMITED
}
```

### 3.2 Controller - MazoController

```java
@RestController
@RequestMapping("/api/v1/mazos")
@CrossOrigin(origins = "*")
public class MazoController {
    
    // ============================================
    // GET /api/v1/mazos
    // Descripción: Listar mazos del usuario autenticado
    // Respuesta: List<MazoDTO>
    // ============================================
    @GetMapping
    public ResponseEntity<List<MazoDTO>> listarMisMazos(Authentication auth);
    
    // ============================================
    // GET /api/v1/mazos/{id}
    // Descripción: Obtener detalles de un mazo específico
    // Parámetros: id (Long)
    // Respuesta: MazoDetalleDTO (incluye lista de cartas)
    // ============================================
    @GetMapping("/{id}")
    public ResponseEntity<MazoDetalleDTO> obtenerMazo(@PathVariable Long id);
    
    // ============================================
    // POST /api/v1/mazos
    // Descripción: Crear un nuevo mazo
    // Body: CrearMazoRequestDTO
    // Respuesta: MazoDTO
    // Reglas: Ver R3.1 - R3.10
    // ============================================
    @PostMapping
    public ResponseEntity<MazoDTO> crearMazo(
        @RequestBody @Valid CrearMazoRequestDTO dto,
        Authentication auth);
    
    // ============================================
    // PUT /api/v1/mazos/{id}
    // Descripción: Actualizar un mazo existente
    // Parámetros: id (Long)
    // Body: ActualizarMazoRequestDTO
    // Respuesta: MazoDTO
    // ============================================
    @PutMapping("/{id}")
    public ResponseEntity<MazoDTO> actualizarMazo(
        @PathVariable Long id,
        @RequestBody @Valid ActualizarMazoRequestDTO dto,
        Authentication auth);
    
    // ============================================
    // DELETE /api/v1/mazos/{id}
    // Descripción: Eliminar un mazo
    // Parámetros: id (Long)
    // Respuesta: 204 No Content
    // ============================================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMazo(@PathVariable Long id, Authentication auth);
    
    // ============================================
    // POST /api/v1/mazos/{id}/cartas
    // Descripción: Agregar carta(s) a un mazo
    // Parámetros: id (Long) - ID del mazo
    // Body: { cartaId: Long, cantidad: Integer }
    // Respuesta: MazoDTO
    // ============================================
    @PostMapping("/{id}/cartas")
    public ResponseEntity<MazoDTO> agregarCartaAMazo(
        @PathVariable Long id,
        @RequestBody AgregarCartaRequestDTO dto,
        Authentication auth);
    
    // ============================================
    // DELETE /api/v1/mazos/{id}/cartas/{cartaId}
    // Descripción: Quitar carta de un mazo
    // Parámetros: id (Long), cartaId (Long)
    // Respuesta: MazoDTO
    // ============================================
    @DeleteMapping("/{id}/cartas/{cartaId}")
    public ResponseEntity<MazoDTO> quitarCartaDeMazo(
        @PathVariable Long id,
        @PathVariable Long cartaId,
        Authentication auth);
    
    // ============================================
    // GET /api/v1/mazos/validar/{id}
    // Descripción: Validar si un mazo cumple las reglas
    // Parámetros: id (Long)
    // Respuesta: ValidacionMazoDTO (errores o válido)
    // ============================================
    @GetMapping("/validar/{id}")
    public ResponseEntity<ValidacionMazoDTO> validarMazo(@PathVariable Long id);
    
    // ============================================
    // GET /api/v1/mazos/comunidad
    // Descripción: Ver mazos públicos de la comunidad
    // Query: pagina, tamaño, ordenar
    // Respuesta: Page<MazoDTO>
    // ============================================
    @GetMapping("/comunidad")
    public ResponseEntity<Page<MazoDTO>> mazosComunidad(
        @RequestParam(defaultValue = "0") int pagina,
        @RequestParam(defaultValue = "10") int tamaño);
    
    // ============================================
    // POST /api/v1/mazos/{id}/copiar
    // Descripción: Copiar un mazo público a mi colección
    // Parámetros: id (Long)
    // Respuesta: MazoDTO
    // ============================================
    @PostMapping("/{id}/copiar")
    public ResponseEntity<MazoDTO> copiarMazo(@PathVariable Long id, Authentication auth);
}
```

### 3.3 Reglas de Negocio - Mazos

| Regla | Descripción |
|-------|-------------|
| **R3.1** | Un mazo debe tener **mínimo 60 cartas** |
| **R3.2** | Un mazo puede tener máximo **4 copias** de cada carta |
| **R3.3** | Las cartas de Energía Básica no tienen límite de copias |
| **R3.4** | Un mazo puede tener máximo **1 carta ACE SPEC** |
| **R3.5** | Un mazo puede tener máximo **1 carta Prism Star** |
| **R3.6** | Un mazo puede tener máximo **1 Radial Pokémon** |
| **R3.7** | El mazo debe tener al menos **1 Pokémon Básico** para poder jugar |
| **R3.8** | El mazo solo puede contener cartas del formato seleccionado (Standard/Expanded) |
| **R3.9** | El nombre del mazo debe tener entre 3 y 50 caracteres |
| **R3.10** | Un usuario puede tener máximo **50 mazos** |
| **R3.11** | Las cartas con la regla "Regla de Juego" tienen sus propias restricciones específicas |

---

## 4. Sistema de Partidas

### 4.1 Entidad: Partida

```java
@Entity
@Table(name = "partidas")
public class Partida {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "jugador1_id")
    private Jugador jugador1;
    
    @ManyToOne
    @JoinColumn(name = "jugador2_id")
    private Jugador jugador2;
    
    @Enumerated(EnumType.STRING)
    private EstadoPartida estado; // ESPERANDO, EN_PROGRESO, TERMINADA
    
    @Enumerated(EnumType.STRING)
    private ResultadoPartida resultado; // JUGADOR1_GANA, JUGADOR2_GANA, EMPATE
    
    @ManyToOne
    @JoinColumn(name = "mazo_jugador1")
    private Mazo mazoJugador1;
    
    @ManyToOne
    @JoinColumn(name = "mazo_jugador2")
    private Mazo mazoJugador2;
    
    // Información de la partida
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private Integer turnosTotales;
    private String chatLog; // Log de acciones para replay
    
    @OneToMany(mappedBy = "partida", cascade = CascadeType.ALL)
    private List<Turno> turnos;
}
```

### 4.2 Entidad: Jugador (en contexto de partida)

```java
@Entity
@Table(name = "jugadores_partida")
public class JugadorPartida {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    private Usuario usuario;
    
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "mazo_id")
    private List<Carta> mazo; // Cartas restantes en el mazo
    
    @OneToMany
    @JoinColumn(name = "premios_id")
    private List<Carta> premios; // 6 cartas de premio
    
    @OneToMany
    @JoinColumn(name = "banco_id")
    private List<Carta> banco; // Máximo 5 Pokémon en banco
    
    @ManyToOne
    private Carta pokemonActivo; // Pokémon activo (1 en mesa)
    
    @OneToMany
    @JoinColumn(name = "mano_id")
    private List<Carta> mano; // Cartas en mano
    
    @OneToMany
    @JoinColumn(name = "pila_descarte_id")
    private List<Carta> pilaDescarte;
    
    @OneToMany
    @JoinColumn(name = "energias_adjuntas_id")
    private List<Carta> energiasAdjuntas; // Energías conectadas a Pokémon
    
    // Estado del turno
    @Enumerated(EnumType.STRING)
    private CondicionEstado condicionActivo; // NINGUNA, ENVENENADO, QUEMADO, DORMIDO, CONFUNDIDO, PARALIZADO
    
    private Integer danoEnvenenamiento; // 1 por turno
    private Integer danoQuemadura; // 2 por turno + lanzamiento moneda
    private Boolean yaAtaco; // Si ya atacó en este turno
    private Boolean puedeRetirarse; // Si puede retirarse este turno
    
    private Integer indicePrimerCartaRobada; // Para determinar quién robó primero
}
```

### 4.3 Controller - PartidaController

```java
@RestController
@RequestMapping("/api/v1/partidas")
@CrossOrigin(origins = "*")
public class PartidaController {
    
    // ============================================
    // POST /api/v1/partidas/crear
    // Descripción: Crear sala de partida privada
    // Body: { mazoId: Long }
    // Respuesta: PartidaDTO (estado ESPERANDO)
    // Reglas: Ver R4.1 - R4.5
    // ============================================
    @PostMapping("/crear")
    public ResponseEntity<PartidaDTO> crearPartida(
        @RequestBody @Valid CrearPartidaRequestDTO dto,
        Authentication auth);
    
    // ============================================
    // GET /api/v1/partidas/buscar
    // Descripción: Buscar partidas públicas disponibles
    // Query: pagina
    // Respuesta: Page<PartidaResumenDTO>
    // ============================================
    @GetMapping("/buscar")
    public ResponseEntity<Page<PartidaResumenDTO>> buscarPartidas(
        @RequestParam(defaultValue = "0") int pagina);
    
    // ============================================
    // POST /api/v1/partidas/{id}/unirse
    // Descripción: Unirse a una partida en espera
    // Parámetros: id (Long) - ID de la partida
    // Body: { mazoId: Long }
    // Respuesta: PartidaDTO
    // ============================================
    @PostMapping("/{id}/unirse")
    public ResponseEntity<PartidaDTO> unirseAPartida(
        @PathVariable Long id,
        @RequestBody @Valid UnirsePartidaRequestDTO dto,
        Authentication auth);
    
    // ============================================
    // GET /api/v1/partidas/{id}
    // Descripción: Obtener estado actual de la partida
    // Parámetros: id (Long)
    // Respuesta: PartidaCompletaDTO
    // ============================================
    @GetMapping("/{id}")
    public ResponseEntity<PartidaCompletaDTO> obtenerPartida(
        @PathVariable Long id,
        Authentication auth);
    
    // ============================================
    // GET /api/v1/partidas/{id}/mazo
    // Descripción: Obtener mi mazo (cartas restantes)
    // Parámetros: id (Long)
    // Respuesta: { cartas: List<CartaDTO>, cantidad: Integer }
    // ============================================
    @GetMapping("/{id}/mazo")
    public ResponseEntity<MazoRestanteDTO> obtenerMiMazo(
        @PathVariable Long id,
        Authentication auth);
    
    // ============================================
    // GET /api/v1/partidas/{id}/premios
    // Descripción: Ver mis cartas de premio
    // Parámetros: id (Long)
    // Respuesta: List<CartaDTO>
    // ============================================
    @GetMapping("/{id}/premios")
    public ResponseEntity<List<CartaDTO>> verMisPremios(
        @PathVariable Long id,
        Authentication auth);
    
    // ============================================
    // GET /api/v1/partidas/{id}/mano
    // Descripción: Ver mi mano actual
    // Parámetros: id (Long)
    // Respuesta: List<CartaDTO>
    // ============================================
    @GetMapping("/{id}/mano")
    public ResponseEntity<List<CartaDTO>> verMiMano(
        @PathVariable Long id,
        Authentication auth);
    
    // ============================================
    // GET /api/v1/partidas/{id}/historico
    // Descripción: Ver historial de turnos/acciones
    // Parámetros: id (Long)
    // Respuesta: List<AccionDTO>
    // ============================================
    @GetMapping("/{id}/historico")
    public ResponseEntity<List<AccionDTO>> verHistorico(
        @PathVariable Long id);
    
    // ============================================
    // DELETE /api/v1/partidas/{id}/abandonar
    // Descripción: Abandonar una partida (cuenta como derrota)
    // Parámetros: id (Long)
    // Respuesta: 200 OK
    // ============================================
    @DeleteMapping("/{id}/abandonar")
    public ResponseEntity<Void> abandonarPartida(
        @PathVariable Long id,
        Authentication auth);
    
    // ============================================
    // GET /api/v1/partidas/mis-partidas
    // Descripción: Ver historial de partidas jugadas
    // Query: pagina, estado
    // Respuesta: Page<PartidaResumenDTO>
    // ============================================
    @GetMapping("/mis-partidas")
    public ResponseEntity<Page<PartidaResumenDTO>> misPartidas(
        @RequestParam(defaultValue = "0") int pagina,
        @RequestParam(required = false) EstadoPartida estado,
        Authentication auth);
}
```

### 4.4 WebSocket - Partida en Tiempo Real

```java
@Configuration
@EnableWebSocket
public class WebSocketConfig {
    // Configurar endpoint: /ws/partida
}

@Singleton
public class PartidaWebSocketHandler {
    
    // ============================================
    // CONECTARSE A PARTIDA
    // URL: ws://host/ws/partida/{partidaId}?token={jwt}
    // Mensaje entrada: { tipo: "CONECTAR", jugadorId: Long }
    // Mensaje salida: { tipo: "CONECTADO", jugadores: [...] }
    // ============================================
    
    // ============================================
    // ACCIONES DE JUEGO (enviadas por cliente)
    // Tipos de mensaje:
    // - ROBAR_CARTA
    // - JUGAR_CARTA
    // - ATACAR
    // - USAR_HABILIDAD
    // - RETIRARSE
    // - JUGAR_ENTRENADOR
    // - ADJUNTAR_ENERGIA
    // - EVOLUCIONAR
    // - FIN_TURNO
    // ============================================
    
    // ============================================
    // ACTUALIZACIÓN DE ESTADO (enviadas por servidor)
    // Tipos de mensaje:
    // - ESTADO_PARTIDA: Estado completo actualizado
    // - ACCION_REALIZADA: Una acción fue completada
    // - ERROR_ACCION: Una acción no fue válida
    // - TURNO_CAMBIADO: Indica de quién es el turno
    // - PARTIDA_TERMINADA: Indica ganador
    // ============================================
}
```

### 4.5 Reglas de Negocio - Partidas

| Regla | Descripción |
|-------|-------------|
| **R4.1** | Una partida tiene **exactamente 2 jugadores** |
| **R4.2** | Cada jugador debe tener un mazo válido de mínimo 60 cartas |
| **R4.3** | Al iniciar la partida, cada jugador roba **7 cartas** |
| **R4.4** | El jugador con menos Pokémon Básicos en mano puede robar una carta extra (regla de mulligan) |
| **R4.5** | El jugador 1 se determina aleatoriamente (lanzamiento de moneda o dado) |
| **R4.6** | Los premios se establecen: **6 cartas boca abajo** para cada jugador |
| **R4.7** | Cada jugador elige 1 Pokémon Básico de su mano para poner como **Activo** |
| **R4.8** | Cada jugador puede poner hasta **5 Pokémon Básicos** en el **Banco** |
| **R4.9** | Si un jugador no tiene Pokémon Básico en mano al inicio, puede mezclar y robar de nuevo (mulligan) |
| **R4.10** | El primer turno del Jugador 1 no pueden atacar ni usar habilidades |

---

## 5. Motor de Juego

### 5.1 Entidad: Turno

```java
@Entity
@Table(name = "turnos")
public class Turno {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    private Partida partida;
    
    private Integer numeroTurno;
    
    @ManyToOne
    private JugadorPartida jugadorActual;
    
    @Enumerated(EnumType.STRING)
    private FaseTurno faseActual;
    
    @OneToMany(cascade = CascadeType.ALL)
    private List<Accion> acciones;
    
    private LocalDateTime horaInicio;
    private LocalDateTime horaFin;
}
```

### 5.2 Fases del Turno (Enum)

```java
public enum FaseTurno {
    INICIO,              // Fase de inicio (aplicar envenenamiento/quemadura)
    ROBAR_CARTA,         // Fase de robo de carta
    PRE_ACCION,         // Acciones previas (mano, estadio)
    ACCION_PRINCIPAL,    // Acciones principales (jugar cartas, atacar)
    FIN_TURNO,           // Fase final (efectos al fin del turno)
    CAMBIO_DE_TURNO      // Transición al siguiente jugador
}
```

### 5.3 Tipos de Acción (Enum)

```java
public enum TipoAccion {
    ROBAR_CARTA,
    JUGAR_CARTA,
    PONER_POKEMON_BANCO,
    PONER_POKEMON_ACTIVO,
    EVOLUCIONAR,
    JUGAR_ENTRENADOR,
    ADJUNTAR_ENERGIA,
    USAR_HABILIDAD,
    ATACAR,
    RETIRARSE,
    APLICAR_ESTADO,
    CURAR_ESTADO,
    TOMAR_PREMIO,
    DESCARTAR_CARTAS,
    MEZCLAR_MAZO,
    FIN_TURNO
}
```

### 5.4 Controller - MotorJuegoController

```java
@RestController
@RequestMapping("/api/v1/partidas/{partidaId}/motor")
@CrossOrigin(origins = "*")
public class MotorJuegoController {
    
    // ============================================
    // GET /api/v1/partidas/{partidaId}/motor/estado
    // Descripción: Obtener estado completo del juego
    // Parámetros: partidaId (Long)
    // Respuesta: EstadoJuegoDTO
    // ============================================
    @GetMapping("/estado")
    public ResponseEntity<EstadoJuegoDTO> obtenerEstadoJuego(
        @PathVariable Long partidaId,
        Authentication auth);
    
    // ============================================
    // GET /api/v1/partidas/{partidaId}/motor/fase-actual
    // Descripción: Ver fase y jugador actual
    // Parámetros: partidaId (Long)
    // Respuesta: FaseActualDTO
    // ============================================
    @GetMapping("/fase-actual")
    public ResponseEntity<FaseActualDTO> obtenerFaseActual(@PathVariable Long partidaId);
    
    // ============================================
    // POST /api/v1/partidas/{partidaId}/motor/iniciar
    // Descripción: Iniciar la partida (después de Mulligan)
    // Body: { pokemonActivoId, pokemonBancoIds: [] }
    // Respuesta: EstadoJuegoDTO
    // Reglas: Ver R5.1 - R5.8
    // ============================================
    @PostMapping("/iniciar")
    public ResponseEntity<EstadoJuegoDTO> iniciarPartida(
        @PathVariable Long partidaId,
        @RequestBody @Valid IniciarPartidaRequestDTO dto,
        Authentication auth);
    
    // ============================================
    // POST /api/v1/partidas/{partidaId}/motor/robar
    // Descripción: Robar carta del mazo
    // Parámetros: partidaId (Long)
    // Respuesta: { carta: CartaDTO } o error si no es tu turno
    // ============================================
    @PostMapping("/robar")
    public ResponseEntity<CartaRobadaDTO> robarCarta(
        @PathVariable Long partidaId,
        Authentication auth);
    
    // ============================================
    // POST /api/v1/partidas/{partidaId}/motor/mulligan
    // Descripción: Hacer Mulligan (repartir mano de nuevo)
    // Parámetros: partidaId (Long)
    // Respuesta: { cartasRobadas: List<CartaDTO> }
    // ============================================
    @PostMapping("/mulligan")
    public ResponseEntity<MulliganDTO> hacerMulligan(
        @PathVariable Long partidaId,
        Authentication auth);
    
    // ============================================
    // POST /api/v1/partidas/{partidaId}/motor/jugar-carta
    // Descripción: Jugar una carta de la mano
    // Body: { cartaId, posicion: "ACTIVO" | "BANCO", posicionBanco?: Integer }
    // Respuesta: EstadoJuegoDTO
    // Reglas: Ver R5.9 - R5.18
    // ============================================
    @PostMapping("/jugar-carta")
    public ResponseEntity<EstadoJuegoDTO> jugarCarta(
        @PathVariable Long partidaId,
        @RequestBody @Valid JugarCartaRequestDTO dto,
        Authentication auth);
    
    // ============================================
    // POST /api/v1/partidas/{partidaId}/motor/fin-turno
    // Descripción: Terminar mi turno
    // Parámetros: partidaId (Long)
    // Respuesta: EstadoJuegoDTO (cambia turno al oponente)
    // ============================================
    @PostMapping("/fin-turno")
    public ResponseEntity<EstadoJuegoDTO> finTurno(
        @PathVariable Long partidaId,
        Authentication auth);
    
    // ============================================
    // POST /api/v1/partidas/{partidaId}/motor/acciones
    // Descripción: Ver acciones válidas en el estado actual
    // Parámetros: partidaId (Long)
    // Respuesta: List<AccionValidaDTO>
    // ============================================
    @GetMapping("/acciones")
    public ResponseEntity<List<AccionValidaDTO>> obtenerAccionesValidas(
        @PathVariable Long partidaId,
        Authentication auth);
}
```

### 5.5 Reglas de Negocio - Motor de Juego

| Regla | Descripción |
|-------|-------------|
| **R5.1** | Solo puedes tener **1 Pokémon Activo** en el Área de Combate |
| **R5.2** | Puedes tener hasta **5 Pokémon en el Banco** |
| **R5.3** | Solo puedes jugar **1 carta de Estadio** por turno |
| **R5.4** | El Estadio anterior se descarta cuando juegas uno nuevo |
| **R5.5** | Solo puedes jugar cartas en tu turno (excepto respuestas) |
| **R5.6** | Al jugar un Pokémon, debe ser **Básico** o **Evolucionado** (si ya tienes el anterior) |
| **R5.7** | No puedes jugar cartas de Entrenador durante el turno del oponente (en versión básica) |
| **R5.8** | Las acciones se procesan en orden: mano del jugador → turno → acciones del oponente |
| **R5.9** | Solo el jugador cuyo turno es puede realizar acciones |
| **R5.10** | El turno del Jugador 1 en su primer turno no puede atacar |
| **R5.11** | Al robar carta, si el mazo está vacío, **pierdes la partida** |
| **R5.12** | Si tienes 0 cartas en mano y el mazo está vacío, no puedes hacer mulligan |
| **R5.13** | No puedes dejar el Área de Combate sin Pokémon (debes promover del Banco) |
| **R5.14** | Solo puedes tener cartas de **tu mano** para jugar |
| **R5.15** | Los efectos de Stadium se aplican mientras esté en juego |
| **R5.16** | Si un Stadium es jugado por el oponente, el tuyo se descarta |
| **R5.17** | Al final de tu turno, los efectos "al final del turno" se resuelven |
| **R5.18** | Las condiciones de estado se verifican según las reglas de condición |

---

## 6. Gestión de Estados

### 6.1 Enum: CondicionEstado

```java
public enum CondicionEstado {
    NINGUNA,
    ENVENENADO,      // 1 daño al final de cada turno
    QUEMADO,         // 2 daño al final de cada turno + lanzamiento moneda
    DORMIDO,         // No puede atacar ni retirarse; 50% despertar
    CONFUNDIDO,      // Al atacar: 50% retroceder 30 daño
    PARALIZADO       // No puede atacar ni retirarse; se cura al fin del turno
}
```

### 6.2 Controller - EstadosController

```java
@RestController
@RequestMapping("/api/v1/partidas/{partidaId}/estados")
@CrossOrigin(origins = "*")
public class EstadosController {
    
    // ============================================
    // GET /api/v1/partidas/{partidaId}/estados/mi-activo
    // Descripción: Ver estado de mi Pokémon activo
    // Parámetros: partidaId (Long)
    // Respuesta: PokemonEstadoDTO
    // ============================================
    @GetMapping("/mi-activo")
    public ResponseEntity<PokemonEstadoDTO> miActivo(
        @PathVariable Long partidaId,
        Authentication auth);
    
    // ============================================
    // GET /api/v1/partidas/{partidaId}/estados/oponente-activo
    // Descripción: Ver estado del Pokémon activo del oponente
    // Parámetros: partidaId (Long)
    // Respuesta: PokemonEstadoDTO (sin detalles ocultos)
    // ============================================
    @GetMapping("/oponente-activo")
    public ResponseEntity<PokemonEstadoDTO> oponenteActivo(
        @PathVariable Long partidaId,
        Authentication auth);
    
    // ============================================
    // GET /api/v1/partidas/{partidaId}/estados/mi-banco
    // Descripción: Ver estado de mi banco
    // Parámetros: partidaId (Long)
    // Respuesta: List<PokemonEstadoDTO>
    // ============================================
    @GetMapping("/mi-banco")
    public ResponseEntity<List<PokemonEstadoDTO>> miBanco(
        @PathVariable Long partidaId,
        Authentication auth);
    
    // ============================================
    // GET /api/v1/partidas/{partidaId}/estados/oponente-banco
    // Descripción: Ver estado del banco del oponente
    // Parámetros: partidaId (Long)
    // Respuesta: List<PokemonEstadoDTO>
    // ============================================
    @GetMapping("/oponente-banco")
    public ResponseEntity<List<PokemonEstadoDTO>> oponenteBanco(
        @PathVariable Long partidaId,
        Authentication auth);
    
    // ============================================
    // POST /api/v1/partidas/{partidaId}/estados/aplicar
    // Descripción: Aplicar condición de estado (normalmente por ataque)
    // Body: { targetId, condicion }
    // Respuesta: PokemonEstadoDTO
    // ============================================
    @PostMapping("/aplicar")
    public ResponseEntity<PokemonEstadoDTO> aplicarEstado(
        @PathVariable Long partidaId,
        @RequestBody @Valid AplicarEstadoRequestDTO dto,
        Authentication auth);
}
```

### 6.3 Reglas de Negocio - Condiciones de Estado

| Regla | Descripción |
|-------|-------------|
| **R6.1** | Un Pokémon puede tener **solo 1 condición de estado** a la vez |
| **R6.2** | **DORMIDO:** El Pokémon no puede atacar ni retirarse |
| **R6.3** | **DORMIDO:** Al final de tu turno, lanza moneda: CARA despierta al Pokémon |
| **R6.4** | **ENVENENADO:** Recibe 1 marca de daño al final de cada turno |
| **R6.5** | **ENVENENADO:** Se cura al final del turno del dueño (antes del daño) |
| **R6.6** | **QUEMADO:** Recibe 2 marcas de daño al final de cada turno |
| **R6.7** | **QUEMADO:** Al final del turno del dueño, lanza moneda: CARA cura la quemadura |
| **R6.8** | **CONFUNDIDO:** Al intentar atacar, lanza moneda: CARA ataca normalmente, CRUZ retrocede 30 daño a ti mismo |
| **R6.9** | **PARALIZADO:** El Pokémon no puede atacar ni retirarse |
| **R6.10** | **PARALIZADO:** Se cura al final del turno del dueño |
| **R6.11** | Los Pokémon con estado no pueden ser evolucionados |
| **R6.12** | Un Pokémon con estado **PUEDE** ser retirado (si no está dormido/paralizado) |
| **R6.13** | Si el activo es KO, los estados se borran al promover otro |
| **R6.14** | Las marcas de daño de envenenamiento/quemadura se aplican antes de los efectos "al final del turno" |

---

## 7. Sistema de Turnos

### 7.1 Controller - TurnoController

```java
@RestController
@RequestMapping("/api/v1/partidas/{partidaId}/turno")
@CrossOrigin(origins = "*")
public class TurnoController {
    
    // ============================================
    // GET /api/v1/partidas/{partidaId}/turno/info
    // Descripción: Ver información del turno actual
    // Parámetros: partidaId (Long)
    // Respuesta: TurnoInfoDTO
    // ============================================
    @GetMapping("/info")
    public ResponseEntity<TurnoInfoDTO> infoTurno(@PathVariable Long partidaId);
    
    // ============================================
    // POST /api/v1/partidas/{partidaId}/turno/iniciar
    // Descripción: Iniciar nuevo turno (llamado automáticamente)
    // Parámetros: partidaId (Long)
    // Respuesta: TurnoInfoDTO
    // ============================================
    @PostMapping("/iniciar")
    public ResponseEntity<TurnoInfoDTO> iniciarTurno(
        @PathVariable Long partidaId,
        Authentication auth);
    
    // ============================================
    // POST /api/v1/partidas/{partidaId}/turno/fase/{fase}
    // Descripción: Pasar a siguiente fase
    // Parámetros: partidaId, fase (FaseTurno)
    // Respuesta: FaseActualDTO
    // ============================================
    @PostMapping("/fase/{fase}")
    public ResponseEntity<FaseActualDTO> avanzarFase(
        @PathVariable Long partidaId,
        @PathVariable FaseTurno fase,
        Authentication auth);
}
```

### 7.2 Flujo de Turno

```
┌─────────────────────────────────────────────────────────┐
│                    TURNO DE JUGADOR                     │
├─────────────────────────────────────────────────────────┤
│                                                         │
│  1. FASE DE INICIO                                      │
│     └─ Aplicar daño de envenenamiento (si aplica)       │
│     └─ Aplicar daño de quemadura (si aplica)            │
│     └─ Lanzar moneda para quemadura (ver R6.7)          │
│     └─ Verificar si activo es KO → promover banco      │
│     └─ Curar paralizado (ver R6.10)                     │
│                                                         │
│  2. FASE DE ROBAR CARTA                                 │
│     └─ Robar 1 carta del mazo                           │
│     └─ Si mazo vacío → perder la partida                │
│     └─ Regla Mulligan (solo al inicio)                  │
│                                                         │
│  3. FASE PREVIA (ACCIONES PREVIAS)                      │
│     └─ Jugar cartas de Entrenador (Objeto, Seguidora)   │
│     └─ Jugar Estadio (reemplaza anterior)                │
│     └─ Usar habilidades                                  │
│                                                         │
│  4. FASE DE ACCIÓN PRINCIPAL                            │
│     └─ Jugar Pokémon del banco al activo                │
│     └─ Jugar Pokémon al banco                           │
│     └─ Evolucionar Pokémon                              │
│     └─ Adjuntar Energía                                 │
│     └─ Usar Trainer/Item cards                           │
│     └─ ATACAR (si no ha atacado)                       │
│     └─ RETIRARSE (si es posible)                        │
│                                                         │
│  5. FASE FINAL                                          │
│     └─ Efectos "al final del turno"                     │
│     └─ Curar envenenamiento (ver R6.5)                  │
│     └─ Aplicar daño de estado                           │
│                                                         │
│  6. CAMBIO DE TURNO                                     │
│     └─ Oponente inicia su turno                         │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

### 7.3 Reglas de Negocio - Turnos

| Regla | Descripción |
|-------|-------------|
| **R7.1** | Al inicio del turno, se aplican las condiciones de estado |
| **R7.2** | Siempre robas 1 carta al inicio de tu turno |
| **R7.3** | Si el mazo se acaba, pierdes inmediatamente |
| **R7.4** | Solo puedes atacar **1 vez por turno** |
| **R7.5** | Solo puedes retirarte **1 vez por turno** |
| **R7.6** | Para retirarte, debes tener Energía adecuada o la habilidad de retirada gratis |
| **R7.7** | No puedes retirarte si estás Dormido o Paralizado |
| **R7.8** | Si te retiras, tu Pokémon anterior va a la pila de descarte |
| **R7.9** | El primer turno del Jugador 1: no puede atacar ni usar habilidades |
| **R7.10** | Los efectos de "Al final de tu turno" se resuelven en ese momento |
| **R7.11** | No puedes jugar más cartas después de atacar |
| **R7.12** | El cambio de turno es automático al hacer "Fin de Turno" |

---

## 8. Combate y Ataques

### 8.1 Controller - CombateController

```java
@RestController
@RequestMapping("/api/v1/partidas/{partidaId}/combate")
@CrossOrigin(origins = "*")
public class CombateController {
    
    // ============================================
    // GET /api/v1/partidas/{partidaId}/combate/mi-ataque
    // Descripción: Ver información del ataque de mi activo
    // Parámetros: partidaId (Long)
    // Respuesta: InfoAtaqueDTO
    // ============================================
    @GetMapping("/mi-ataque")
    public ResponseEntity<InfoAtaqueDTO> miAtaque(
        @PathVariable Long partidaId,
        Authentication auth);
    
    // ============================================
    // GET /api/v1/partidas/{partidaId}/combate/oponente-ataque
    // Descripción: Ver daño potencial del ataque del oponente
    // Parámetros: partidaId (Long)
    // Respuesta: InfoAtaqueDTO (sin energías adjuntas visibles)
    // ============================================
    @GetMapping("/oponente-ataque")
    public ResponseEntity<InfoAtaqueDTO> oponenteAtaque(
        @PathVariable Long partidaId,
        Authentication auth);
    
    // ============================================
    // POST /api/v1/partidas/{partidaId}/combate/atacar
    // Descripción: Ejecutar ataque
    // Body: { ataqueIndex: Integer } // 0 = ataque 1, 1 = ataque 2
    // Respuesta: ResultadoAtaqueDTO
    // Reglas: Ver R8.1 - R8.15
    // ============================================
    @PostMapping("/atacar")
    public ResponseEntity<ResultadoAtaqueDTO> atacar(
        @PathVariable Long partidaId,
        @RequestBody @Valid AtacarRequestDTO dto,
        Authentication auth);
    
    // ============================================
    // POST /api/v1/partidas/{partidaId}/combate/retirarse
    // Descripción: Retirar mi Pokémon activo al banco
    // Body: { pokemonBancoIndex: Integer } // Índice del Pokémon a promover
    // Respuesta: EstadoJuegoDTO
    // Reglas: Ver R8.16 - R8.20
    // ============================================
    @PostMapping("/retirarse")
    public ResponseEntity<EstadoJuegoDTO> retirarse(
        @PathVariable Long partidaId,
        @RequestBody @Valid RetirarseRequestDTO dto,
        Authentication auth);
}
```

### 8.2 Reglas de Negocio - Combate

| Regla | Descripción |
|-------|-------------|
| **R8.1** | Para atacar, debes tener las Energías requeridas adjuntas |
| **R8.2** | El daño base del ataque se aplica + Modificadores |
| **R8.3** | Si el oponente está **CONFUNDIDO**, al atacar lanza moneda: CRUZ = 30 daño a ti mismo |
| **R8.4** | Si el oponente está **DORMIDO**, no puede ser objetivo de ataque (no aplica en básico) |
| **R8.5** | Al hacer daño, primero se verifica si el Pokémon es **KO** |
| **R8.6** | Un Pokémon es KO cuando su daño acumulado ≥ sus PS |
| **R8.7** | Al KO del Pokémon activo del oponente, tomas **1 carta de premio** |
| **R8.8** | Las habilidades/efectos que dicen "al hacer daño" se resuelven cuando el daño pasa de 0 |
| **R8.9** | Los ataques de múltiple币 daño se resuelven uno por uno |
| **R8.10** | No puedes atacar si tienes condición de estado que lo impida |
| **R8.11** | Si atacas a un Pokémon con menos daño restante que el daño de tu ataque, es KO |
| **R8.12** | Los Pokémon con regla "Regla de Juego" tienen efectos especiales de combate |
| **R8.13** | Los Pokémon EX/V/GX/etc al ser KO dan **2 premios** |
| **R8.14** | Los Tag Team al ser KO dan **3 premios** |
| **R8.15** | Los efectos de resistencia reducen el daño recibido (si aplica) |

### 8.3 Reglas de Negocio - Retirada

| Regla | Descripción |
|-------|-------------|
| **R8.16** | Para retirarse, necesitas tener el costo de Energía marcado |
| **R8.17** | Solo puedes retirarte si tienes al menos 1 Pokémon en el Banco |
| **R8.18** | Un Pokémon **DORMIDO** o **PARALIZADO** NO puede retirarse |
| **R8.19** | Al retirarte, todas las Energías adjuntas se descartan |
| **R8.20** | El Pokémon retirado va a la Pila de Descarte |

---

## 9. Cartas de Entrenador

### 9.1 Subtipos de Entrenador (Enum)

```java
public enum SubtipoEntrenador {
    OBJETO,           // Se juegan en cualquier momento del turno
    OBJETO_POKEMON,   // Requieren un Pokémon específico como objetivo
    ESTADIO,          // Permanecen en juego hasta ser reemplazados
    SEGUIDORA,        // Desde la mano al Banco
    SUPERVISORA,      // Efectos instantáneos
    MAQUINA          // Se adjuntan a Pokémon
}
```

### 9.2 Controller - EntrenadorController

```java
@RestController
@RequestMapping("/api/v1/partidas/{partidaId}/entrenador")
@CrossOrigin(origins = "*")
public class EntrenadorController {
    
    // ============================================
    // POST /api/v1/partidas/{partidaId}/entrenador/jugar
    // Descripción: Jugar carta de Entrenador
    // Body: { cartaId, targetId?, posicionBanco? }
    // Respuesta: ResultadoEntrenadorDTO
    // Reglas: Ver R9.1 - R9.12
    // ============================================
    @PostMapping("/jugar")
    public ResponseEntity<ResultadoEntrenadorDTO> jugarEntrenador(
        @PathVariable Long partidaId,
        @RequestBody @Valid JugarEntrenadorRequestDTO dto,
        Authentication auth);
    
    // ============================================
    // GET /api/v1/partidas/{partidaId}/entrenador/validos
    // Descripción: Ver cartas de Entrenador jugables en mano
    // Parámetros: partidaId (Long)
    // Respuesta: List<CartaEntrenadorDTO>
    // ============================================
    @GetMapping("/validos")
    public ResponseEntity<List<CartaEntrenadorDTO>> entrenadorValidos(
        @PathVariable Long partidaId,
        Authentication auth);
    
    // ============================================
    // GET /api/v1/partidas/{partidaId}/estadio
    // Descripción: Ver Estadio actual en juego
    // Parámetros: partidaId (Long)
    // Respuesta: EstadioDTO
    // ============================================
    @GetMapping("/estadio")
    public ResponseEntity<EstadioDTO> verEstadio(@PathVariable Long partidaId);
}
```

### 9.3 Reglas de Negocio - Entrenador

| Regla | Descripción |
|-------|-------------|
| **R9.1** | Las cartas **Objeto** se juegan desde la mano y su efecto se resuelve inmediatamente |
| **R9.2** | Las cartas **Objeto** van a la pila de descarte después de resolverse |
| **R9.3** | Las cartas **Estadio** se juegan y permanecen en juego |
| **R9.4** | Solo puedes tener **1 Estadio** en juego a la vez |
| **R9.5** | Al jugar un Estadio, el anterior se descarta |
| **R9.6** | Las cartas **Seguidora** ponen un Pokémon del Banco al Área de Combate |
| **R9.7** | Las Seguidoras no pueden usarse si el Banco está vacío |
| **R9.8** | Las cartas de **Objeto Pokémon** requieren un Pokémon específico como objetivo |
| **R9.9** | Los efectos de Entrenador se resuelven según el texto de la carta |
| **R9.10** | No puedes jugar Entrenador durante el turno del oponente (versión básica) |
| **R9.11** | Los Trainer Cards no cuestan Energía para jugar |
| **R9.12** | Algunas cartas de Entrenador tienen restricciones de uso por turno |

---

## 10. Gestión de Energía

### 10.1 Controller - EnergiaController

```java
@RestController
@RequestMapping("/api/v1/partidas/{partidaId}/energia")
@CrossOrigin(origins = "*")
public class EnergiaController {
    
    // ============================================
    // GET /api/v1/partidas/{partidaId}/energia/mi-activo
    // Descripción: Ver energías adjuntas a mi Pokémon activo
    // Parámetros: partidaId (Long)
    // Respuesta: List<EnergiaAdjuntaDTO>
    // ============================================
    @GetMapping("/mi-activo")
    public ResponseEntity<List<EnergiaAdjuntaDTO>> energiasMiActivo(
        @PathVariable Long partidaId,
        Authentication auth);
    
    // ============================================
    // GET /api/v1/partidas/{partidaId}/energia/mi-banco
    // Descripción: Ver energías adjuntas a Pokémon del banco
    // Parámetros: partidaId (Long)
    // Respuesta: Map<Integer, List<EnergiaAdjuntaDTO>>
    // ============================================
    @GetMapping("/mi-banco")
    public ResponseEntity<Map<Integer, List<EnergiaAdjuntaDTO>>> energiasMiBanco(
        @PathVariable Long partidaId,
        Authentication auth);
    
    // ============================================
    // POST /api/v1/partidas/{partidaId}/energia/adjuntar
    // Descripción: Adjuntar energía a un Pokémon
    // Body: { cartaEnergiaId, targetId: "ACTIVO" | "BANCO_0-4" }
    // Respuesta: PokemonEstadoDTO
    // ============================================
    @PostMapping("/adjuntar")
    public ResponseEntity<PokemonEstadoDTO> adjuntarEnergia(
        @PathVariable Long partidaId,
        @RequestBody @Valid AdjuntarEnergiaRequestDTO dto,
        Authentication auth);
    
    // ============================================
    // POST /api/v1/partidas/{partidaId}/energia/retirar
    // Descripción: Retirar energía adjunta (para retirarse)
    // Body: { targetId, energiaIds: [] }
    // Respuesta: PokemonEstadoDTO
    // ============================================
    @PostMapping("/retirar")
    public ResponseEntity<PokemonEstadoDTO> retirarEnergia(
        @PathVariable Long partidaId,
        @RequestBody @Valid RetirarEnergiaRequestDTO dto,
        Authentication auth);
}
```

### 10.2 Reglas de Negocio - Energía

| Regla | Descripción |
|-------|-------------|
| **R10.1** | Puedes adjuntar **1 Energía por turno** a tus Pokémon |
| **R10.2** | La Energía se adjunta a un Pokémon y permanece ahí |
| **R10.3** | Para calcular costos de ataque, cuenta las energías adjuntas |
| **R10.4** | Las energías pueden ser de cualquier tipo elemental |
| **R10.5** | Algunas cartas permiten adjuntar energía adicional |
| **R10.6** | Al retirarse, todas las energías adjuntas se descartan |
| **R10.7** | Las energías son cartas que van a la pila de descarte cuando su Pokémon es KO |
| **R10.8** | No puedes jugar una Energía desde tu mano sobre un Pokémon que no te pertenece |
| **R10.9** | Si un Pokémon tiene menos energías adjuntas que el costo, no puede atacar |
| **R10.10** | Los Pokémon solo pueden recibir 1 Energía por turno (regla base) |

---

## 11. Condiciones de Victoria/Derrota

### 11.1 Controller - ResultadoController

```java
@RestController
@RequestMapping("/api/v1/partidas/{partidaId}/resultado")
@CrossOrigin(origins = "*")
public class ResultadoController {
    
    // ============================================
    // GET /api/v1/partidas/{partidaId}/resultado/verificar
    // Descripción: Verificar si hay ganador
    // Parámetros: partidaId (Long)
    // Respuesta: ResultadoDTO o null
    // ============================================
    @GetMapping("/verificar")
    public ResponseEntity<ResultadoDTO> verificarVictoria(
        @PathVariable Long partidaId);
    
    // ============================================
    // GET /api/v1/partidas/{partidaId}/resultado
    // Descripción: Ver resultado de la partida (si terminó)
    // Parámetros: partidaId (Long)
    // Respuesta: ResultadoCompletoDTO
    // ============================================
    @GetMapping
    public ResponseEntity<ResultadoCompletoDTO> verResultado(
        @PathVariable Long partidaId);
}
```

### 11.2 DTO Resultado

```java
public class ResultadoDTO {
    private Boolean hayGanador;
    private String resultado; // JUGADOR1_GANA, JUGADOR2_GANA, EMPATE, NINGUNO
    private Long idGanador;
    private String nombreGanador;
    private String razonVictoria; // Enum RazonVictoria
    private Integer turnosTotales;
}

public enum RazonVictoria {
    PREMIOS,          // Tomó los 6 premios
    MAZO_VACIO,       // Oponente no puede robar carta
    TIEMPO_AGOTADO,   // (Si hay modo con tiempo)
    ABANDONO,         // Oponente abandonó
    KO_INFINITO       // (Regla special)
}
```

### 11.3 Reglas de Negocio - Victoria/Derrota

| Regla | Descripción |
|-------|-------------|
| **R11.1** | **Ganas** al tomar los **6 premios** del oponente |
| **R11.2** | **Pierdes** si tu mazo se acaba y no puedes robar carta |
| **R11.3** | **Pierdes** si tu último Pokémon en juego es puesto KO |
| **R11.4** | **Pierdes** si abandonas la partida |
| **R11.5** | Si ambos jugadores pierden simultáneamente, es **empate** |
| **R11.6** | La partida termina inmediatamente al cumplir condición de victoria |
| **R11.7** | El tiempo total de partida se registra |
| **R11.8** | El número de turnos totales se registra |
| **R11.9** | Se registra el método de victoria (premios, mazo, abandono) |

---

## 12. API REST - Resumen de Endpoints

### 12.1 Cartas

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/v1/cartas` | Listar todas las cartas |
| GET | `/api/v1/cartas/{id}` | Obtener carta por ID |
| GET | `/api/v1/cartas/tipo/{tipo}` | Filtrar por tipo (POKEMON, ENTRENADOR, ENERGIA) |
| GET | `/api/v1/cartas/tipo-pokemon/{tipo}` | Filtrar por tipo Pokémon |
| GET | `/api/v1/cartas/evoluciones/{id}` | Línea evolutiva |
| POST | `/api/v1/cartas` | Crear carta (Admin) |
| PUT | `/api/v1/cartas/{id}` | Actualizar carta (Admin) |
| DELETE | `/api/v1/cartas/{id}` | Eliminar carta (Admin) |
| GET | `/api/v1/cartas/buscar?q={query}` | Buscar por nombre |

### 12.2 Mazos

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/v1/mazos` | Mis mazos |
| GET | `/api/v1/mazos/{id}` | Detalle de mazo |
| POST | `/api/v1/mazos` | Crear mazo |
| PUT | `/api/v1/mazos/{id}` | Actualizar mazo |
| DELETE | `/api/v1/mazos/{id}` | Eliminar mazo |
| POST | `/api/v1/mazos/{id}/cartas` | Agregar carta |
| DELETE | `/api/v1/mazos/{id}/cartas/{cartaId}` | Quitar carta |
| GET | `/api/v1/mazos/validar/{id}` | Validar mazo |
| GET | `/api/v1/mazos/comunidad` | Mazos públicos |
| POST | `/api/v1/mazos/{id}/copiar` | Copiar mazo público |

### 12.3 Partidas

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/v1/partidas/crear` | Crear partida |
| GET | `/api/v1/partidas/buscar` | Buscar partidas disponibles |
| POST | `/api/v1/partidas/{id}/unirse` | Unirse a partida |
| GET | `/api/v1/partidas/{id}` | Estado de partida |
| GET | `/api/v1/partidas/{id}/mazo` | Mi mazo restante |
| GET | `/api/v1/partidas/{id}/premios` | Mis premios |
| GET | `/api/v1/partidas/{id}/mano` | Mi mano |
| GET | `/api/v1/partidas/{id}/historico` | Historial de acciones |
| DELETE | `/api/v1/partidas/{id}/abandonar` | Abandonar |
| GET | `/api/v1/partidas/mis-partidas` | Mi historial |

### 12.4 Motor de Juego

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/v1/partidas/{id}/motor/estado` | Estado completo |
| GET | `/api/v1/partidas/{id}/motor/fase-actual` | Fase actual |
| POST | `/api/v1/partidas/{id}/motor/iniciar` | Iniciar partida |
| POST | `/api/v1/partidas/{id}/motor/robar` | Robar carta |
| POST | `/api/v1/partidas/{id}/motor/mulligan` | Mulligan |
| POST | `/api/v1/partidas/{id}/motor/jugar-carta` | Jugar carta |
| POST | `/api/v1/partidas/{id}/motor/fin-turno` | Fin de turno |
| GET | `/api/v1/partidas/{id}/motor/acciones` | Acciones válidas |

### 12.5 Estados

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/v1/partidas/{id}/estados/mi-activo` | Mi Pokémon activo |
| GET | `/api/v1/partidas/{id}/estados/oponente-activo` | Activo del oponente |
| GET | `/api/v1/partidas/{id}/estados/mi-banco` | Mi banco |
| GET | `/api/v1/partidas/{id}/estados/oponente-banco` | Banco del oponente |
| POST | `/api/v1/partidas/{id}/estados/aplicar` | Aplicar estado |

### 12.6 Turno

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/v1/partidas/{id}/turno/info` | Info del turno |
| POST | `/api/v1/partidas/{id}/turno/iniciar` | Iniciar turno |
| POST | `/api/v1/partidas/{id}/turno/fase/{fase}` | Avanzar fase |

### 12.7 Combate

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/v1/partidas/{id}/combate/mi-ataque` | Mi ataque |
| GET | `/api/v1/partidas/{id}/combate/oponente-ataque` | Ataque oponente |
| POST | `/api/v1/partidas/{id}/combate/atacar` | Atacar |
| POST | `/api/v1/partidas/{id}/combate/retirarse` | Retirarse |

### 12.8 Entrenador

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/v1/partidas/{id}/entrenador/jugar` | Jugar Entrenador |
| GET | `/api/v1/partidas/{id}/entrenador/validos` | Entrenadores jugables |
| GET | `/api/v1/partidas/{id}/estadio` | Ver Estadio |

### 12.9 Energía

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/v1/partidas/{id}/energia/mi-activo` | Energías mi activo |
| GET | `/api/v1/partidas/{id}/energia/mi-banco` | Energías banco |
| POST | `/api/v1/partidas/{id}/energia/adjuntar` | Adjuntar energía |
| POST | `/api/v1/partidas/{id}/energia/retirar` | Retirar energía |

### 12.10 Resultado

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/v1/partidas/{id}/resultado/verificar` | Verificar victoria |
| GET | `/api/v1/partidas/{id}/resultado` | Ver resultado |

### 12.11 WebSocket

| Evento | Dirección | Descripción |
|--------|-----------|-------------|
| `CONECTAR` | Cliente → Servidor | Conectar a partida |
| `CONECTADO` | Servidor → Cliente | Confirmación de conexión |
| `ROBAR_CARTA` | Cliente → Servidor | Robar carta |
| `JUGAR_CARTA` | Cliente → Servidor | Jugar carta |
| `ATACAR` | Cliente → Servidor | Ejecutar ataque |
| `USAR_ENTRENADOR` | Cliente → Servidor | Usar carta Entrenador |
| `RETIRARSE` | Cliente → Servidor | Retirar Pokémon |
| `FIN_TURNO` | Cliente → Servidor | Terminar turno |
| `ESTADO_PARTIDA` | Servidor → Cliente | Estado actualizado |
| `ACCION_REALIZADA` | Servidor → Cliente | Acción completada |
| `ERROR_ACCION` | Servidor → Cliente | Error de acción |
| `TURNO_CAMBIADO` | Servidor → Cliente | Cambio de turno |
| `PARTIDA_TERMINADA` | Servidor → Cliente | Fin de partida |

---

## Anexo: DTOs Principales

### DTOs de Request

```java
// CrearPartidaRequestDTO
public record CrearPartidaRequestDTO(
    Long mazoId
) {}

// JugarCartaRequestDTO
public record JugarCartaRequestDTO(
    Long cartaId,
    String posicion,           // "ACTIVO" o "BANCO"
    Integer posicionBanco      // 0-4 si es banco
) {}

// AtacarRequestDTO
public record AtacarRequestDTO(
    Integer ataqueIndex         // 0 = ataque 1, 1 = ataque 2
) {}

// RetirarseRequestDTO
public record RetirarseRequestDTO(
    Integer pokemonBancoIndex   // 0-4
) {}

// JugarEntrenadorRequestDTO
public record JugarEntrenadorRequestDTO(
    Long cartaId,
    Long targetId,               // ID del Pokémon objetivo (si aplica)
    Integer posicionBanco
) {}

// AdjuntarEnergiaRequestDTO
public record AdjuntarEnergiaRequestDTO(
    Long cartaEnergiaId,
    String targetId              // "ACTIVO" o "BANCO_0", "BANCO_1", etc.
) {}
```

### DTOs de Response

```java
// EstadoJuegoDTO
public record EstadoJuegoDTO(
    Long partidaId,
    Integer numeroTurno,
    FaseTurno faseActual,
    Long jugadorActualId,
    Boolean esTuTurno,
    JugadorEstadoDTO miEstado,
    JugadorEstadoDTO oponenteEstado,
    List<AccionValidaDTO> accionesDisponibles
) {}

// JugadorEstadoDTO
public record JugadorEstadoDTO(
    Long jugadorId,
    String nombre,
    Integer cartasMazo,
    Integer cartasPremioRestantes,
    PokemonEstadoDTO pokemonActivo,
    List<PokemonEstadoDTO> banco,
    List<CartaDTO> mano,        // Solo para tu propio estado
    List<CartaDTO> descarte
) {}

// PokemonEstadoDTO
public record PokemonEstadoDTO(
    Long id,
    Carta carta,
    Integer puntosVida,
    Integer dañoRecibido,
    Integer vidaRestante,
    CondicionEstado condicion,
    List<EnergiaAdjuntaDTO> energias,
    Integer evolucionNivel,     // 1 = básico, 2 = Etapa 1, 3 = Etapa 2
    Boolean puedeAtacar
) {}
```

---

## Orden de Implementación Sugerido

### Fase 1: Fundamentos
1. Entidades base (Carta, Usuario)
2. CRUD de Cartas
3. CRUD de Mazos con validaciones (R3.1-R3.11)

### Fase 2: Sistema de Partidas
4. Creación y unión de partidas
5. Estructura de JugadorPartida
6. Inicio de partida (mulligan, setup inicial)

### Fase 3: Motor de Juego Core
7. Sistema de turnos y fases
8. Robo de cartas
9. Estado del juego

### Fase 4: Combate
10. Gestión de estados (R6.1-R6.14)
11. Sistema de ataques
12. Retirada

### Fase 5: Cartas Especiales
13. Cartas de Entrenador
14. Gestión de Energía

### Fase 6: Condiciones de Victoria
15. Verificación de victoria/derrota
16. Finalización de partidas

### Fase 7: Tiempo Real
17. WebSocket configuration
18. Actualizaciones en tiempo real

### Fase 8: polish
19. Validaciones completas
20. Historial y replay
21. Estadísticas

---

*Documento generado para Pokemon TCG - Versión Original/Básica*
