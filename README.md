# ReversSecurity

Plugin todo-en-uno de seguridad, moderación y anti-cheat para servidores **Paper/Spigot 1.20.1**. Diseñado para servidores que buscan una solución completa con staff mode, sistemas de sanción, detección de trampas, validación geográfica e integración con Discord.

---

## Estructura del proyecto

```
ReversSecurity/
├── pom.xml                        # Configuración de Maven y dependencias
├── .gitignore                     # Archivos ignorados por git
├── README.md                      # Documentación del plugin
├── LICENSE                        # Licencia MIT
├── src/
│   └── main/
│       ├── java/
│       │   └── com/revers/security/
│       │       ├── ReversSecurity.java          # Clase principal del plugin
│       │       ├── commands/                     # Comandos del plugin
│       │       │   ├── StaffCommand.java
│       │       │   ├── VanishCommand.java
│       │       │   ├── StaffChatCommand.java
│       │       │   ├── ReportCommand.java
│       │       │   ├── StaffSosCommand.java
│       │       │   ├── BanCommand.java
│       │       │   ├── TempBanCommand.java
│       │       │   ├── UnbanCommand.java
│       │       │   ├── MuteCommand.java
│       │       │   ├── UnmuteCommand.java
│       │       │   ├── KickCommand.java
│       │       │   ├── FreezeCommand.java
│       │       │   ├── WarnCommand.java
│       │       │   ├── WarningsCommand.java
│       │       │   ├── UnwarnCommand.java
│       │       │   ├── AltsCommand.java
│       │       │   ├── HistoryCommand.java
│       │       │   ├── WhoIsCommand.java
│       │       │   ├── NoteCommand.java
│       │       │   ├── ClearChatCommand.java
│       │       │   └── ReversCommand.java
│       │       ├── gui/                          # Interfaces gráficas (GUI)
│       │       │   ├── FreezeGui.java
│       │       │   ├── AltsGui.java
│       │       │   └── HistoryGui.java
│       │       ├── listeners/                    # Listeners del plugin
│       │       │   ├── AdvancedAntiCheatListener.java
│       │       │   ├── ScaffoldTowerListener.java
│       │       │   ├── OreAlertListener.java
│       │       │   ├── GeoIpLoginListener.java
│       │       │   ├── StaffToolListener.java
│       │       │   ├── VanishListener.java
│       │       │   ├── SocialSpyListener.java
│       │       │   ├── StaffChatListener.java
│       │       │   ├── ModerationListener.java
│       │       │   ├── FreezeGuiListener.java
│       │       │   ├── AltsGuiListener.java
│       │       │   └── HistoryGuiListener.java
│       │       ├── manager/                      # Gestores del plugin
│       │       │   ├── ConfigManager.java
│       │       │   ├── ConfigSettings.java
│       │       │   ├── ConfigValidator.java
│       │       │   ├── DatabaseManager.java
│       │       │   ├── StaffModeManager.java
│       │       │   ├── ModerationManager.java
│       │       │   ├── WarningManager.java
│       │       │   ├── OreAlertManager.java
│       │       │   ├── GeoIpManager.java
│       │       │   ├── WebhookManager.java
│       │       │   └── SoundManager.java
│       │       └── utils/
│       │           └── ColorUtil.java
│       └── resources/
│           ├── plugin.yml          # Configuración de plugin Bukkit/Paper
│           ├── config.yml          # Configuración principal del plugin
│           ├── messages.yml        # Mensajes personalizables
│           ├── countries.yml       # Base de datos Geo-IP de países
│           ├── oredata.yml         # Datos de minerales para Ore Alert
│           └── usernames.yml       # Registro de nombres de jugadores
└── target/                         # Archivos compilados (ignorado por git)
```

---

## Características

### 🛡️ Staff Mode
- Modo staff completo con herramientas físicas (brújula para TP, vara para freeze, blaze rod para inspección, libro para inventario, etc.)
- Auto-vanish y Social Spy al activar el modo
- Lista de staff online y teletransporte aleatorio a jugadores
- Chat de staff privado con `/sc`

### 👻 Vanish
- Invisibilidad persistente sin perder el efecto al cambiar de mundo
- Efecto de invisibilidad configurable
- Control de visibilidad en tab list

### 🚨 Anti-Cheat (6 detecciones)
- **Speed**: Velocidad horizontal y vertical anómala
- **Fly**: Vuelo no autorizado con umbrales ajustables
- **Reach**: Distancia de golpe superior al límite
- **Killaura**: Patrones de ataque automáticos (CPS, ángulo)
- **NoFall**: Caída sin recibir daño
- **Scaffold/Tower**: Colocación rápida de bloques y construcción vertical
- Sistema de **AutoBan** con límites por check
- Decaimiento de violaciones configurable
- Cooldown de alertas para evitar spam
- Lista blanca de jugadores y lista negra de mundos

### ⛏️ Ore Alert (Anti-X-Ray)
- Detección de minado sospechoso de minerales
- Umbrales por tipo de mineral en ventana de tiempo configurable
- Alertas en tiempo real al staff

### 🌍 Geo-IP y Anti-VPN
- Validación geográfica de conexiones (MaxMind GeoIP)
- Detección y bloqueo de VPN/Proxy
- Bloqueo configurable ante fallo de API

### ⚖️ Moderación
- **Sanciones**: Ban, TempBan, Mute, Kick, Warn
- **Freeze**: Congelación con GUI informativa y efectos visuales
- **Historial**: Registro completo de sanciones y notas por jugador
- **Alts**: Detección de cuentas alternativas por IP
- **Warnings**: Sistema de advertencias progresivas con mute automático al alcanzar el límite
- **Auto-unfreeze**: Descongelación automática tras tiempo configurable

### 📢 Sistema de Reportes y SOS
- **/report**: Jugadores reportan a otros con cooldown anti-spam
- **/ss (SOS)**: Sistema de emergencia para staff con cooldown configurable
- **Social Spy**: Visualización de mensajes privados de los jugadores

### 🔔 Discord Webhooks
- Canales separados por módulo: AntiCheat, Ore Alert, Staff Actions, Reportes, SOS
- Embeds personalizables (título, color, avatar, nombre)
- Mensajes configurables desde `messages.yml`

---

## Requisitos

- **Minecraft 1.20.1** (Paper o Spigot)
- **Java 17+**
- **(Opcional)** MySQL/MariaDB para base de datos centralizada

---

## Instalación

1. Descarga el JAR desde [Releases](https://github.com/FeliponsioDev/reverssecurity/releases) o compila el proyecto.
2. Coloca el archivo JAR en la carpeta `plugins/` de tu servidor.
3. Reinicia el servidor o ejecuta `/reload` (no recomendado en producción).
4. Configura los archivos `config.yml` y `messages.yml` según tus necesidades.
5. Usa `/revers reload` para recargar la configuración sin reiniciar.

---

## Comandos

| Comando | Descripción | Permiso |
|---------|-------------|---------|
| `/staff` | Activa/desactiva modo staff | `revers.staff` |
| `/staff help` | Muestra la ayuda del modo staff | `revers.staff` |
| `/vanish` | Activa/desactiva vanish | `revers.vanish` |
| `/sc <mensaje>` | Envía mensaje al chat de staff | `revers.staff` |
| `/sc toggle` | Activa/desactiva el chat de staff | `revers.staff` |
| `/report <jugador> <razón>` | Reporta un jugador | `revers.report` |
| `/ss <razón>` | Envía SOS urgente al staff | `revers.staff` |
| `/alts <jugador>` | Muestra cuentas alternativas | `revers.staff` |
| `/history <jugador>` | Muestra historial de sanciones | `revers.staff` |
| `/whois <jugador>` | Información detallada del jugador | `revers.staff` |
| `/note <jugador> <texto>` | Agrega una nota interna | `revers.staff` |
| `/ban <jugador> <razón>` | Banea permanentemente | `revers.admin` |
| `/tempban <jugador> <min> <razón>` | Banea temporalmente | `revers.admin` |
| `/unban <jugador>` | Desbanea un jugador | `revers.admin` |
| `/mute <jugador> <min> <razón>` | Silencia un jugador | `revers.staff` |
| `/unmute <jugador>` | Desmutea un jugador | `revers.staff` |
| `/kick <jugador> <razón>` | Expulsa un jugador | `revers.staff` |
| `/freeze <jugador> [razón]` | Congela un jugador | `revers.staff` |
| `/warn <jugador> <razón>` | Advierte a un jugador | `revers.staff` |
| `/warnings <jugador>` | Muestra advertencias del jugador | `revers.staff` |
| `/unwarn <jugador> [ID\|última]` | Remueve una advertencia | `revers.admin` |
| `/clearchat` | Limpia el chat del servidor | `revers.staff` |
| `/revers reload` | Recarga la configuración | `revers.admin` |

---

## Permisos

| Permiso | Descripción | Default |
|---------|-------------|---------|
| `revers.admin` | Acceso total al plugin (hereda revers.staff y revers.vanish) | op |
| `revers.staff` | Acceso a herramientas de moderación y staff | op |
| `revers.vanish` | Uso del comando `/vanish` | op |
| `revers.report` | Uso del comando `/report` | true |
| `revers.bypass.anticheat` | Evade todas las detecciones anti-cheat | false |

---

## Configuración

### config.yml

La configuración principal se divide en secciones modulares.

#### Generales
```yml
settings:
  prefix: "&8[&5Revers&dSecurity&8] "
  language: "es_ES"

server:
  name: "ReversSecurity"
```

#### Base de datos
```yml
database:
  type: "sqlite"                   # sqlite o mysql
  sqlite:
    file: "reverssecurity.db"
  mysql:
    host: "127.0.0.1"
    port: 3306
    database: "reverssecurity"
    username: "root"
    password: "change-me"
    use-ssl: false
  pool:
    max-pool-size: 10
    connection-timeout-ms: 5000
```

#### Anti-Cheat
```yml
modules:
  anti-cheat:
    enabled: true
    checks:
      speed: true
      fly: true
      reach: true
      killaura: true
      nofall: true
      scaffold: true
      tower: true
    thresholds:
      max-reach: 3.5
      max-speed: 0.45
      max-vertical-speed: 0.5
      max-cps: 20
      max-angle-change: 90.0
      max-blocks-per-second: 15
      max-tower-blocks: 5
    alerts:
      cooldown-ms: 5000
      violation-decay-seconds: 30
    check-world-blacklist: []
    check-player-whitelist: []
    auto-ban:
      speed: 0        # 0 = desactivado
      fly: 5
      reach: 0
      killaura: 3
      nofall: 0
      scaffold: 10
      tower: 5
```

#### Discord Webhooks
Se configura por módulo. Cada canal tiene su propio webhook, nombre, avatar y color de embed:
- `discord.anticheat` — Alertas anti-cheat
- `discord.ore-alerts` — Alertas de minado sospechoso
- `discord.staff-actions` — Acciones del staff (baneos, muteos, etc.)
- `discord.report` — Reportes de jugadores
- `discord.staff-sos` — Sistema SOS del staff

```yml
discord:
  anticheat:
    enabled: true
    webhook-url: ""
    username: "ReversSecurity • AntiCheat"
    embed-title: "Alerta AntiCheat"
    embed-color: "#8F45FF"
```

#### Ore Alert (Anti-X-Ray)
```yml
modules:
  ore-alert:
    enabled: true
    window-minutes: 5
    excluded-worlds: []
    tracked-ores:
      DIAMOND_ORE: 5
      DEEPSLATE_DIAMOND_ORE: 5
      GOLD_ORE: 12
      EMERALD_ORE: 3
      ANCIENT_DEBRIS: 2
```

#### Staff Mode
```yml
modules:
  staff-mode:
    enabled: true
    enable-social-spy-by-default: true
    enable-auto-vanish: true
```

#### Warnings (Sistema progresivo)
```yml
modules:
  warnings:
    enabled: true
    threshold: 3
    expiration-days: 7
    mute-duration-minutes: 30
```

### messages.yml

Todos los mensajes enviados a los jugadores y los templates de Discord embeds son personalizables desde `messages.yml`. Los placeholders usan el formato `{prefix}`, `{player}`, `{reason}`, etc.

```yml
general:
  no-permission: "{prefix}&c✗ No tienes permisos para hacer eso."
  player-not-found: "{prefix}&c✗ Jugador no encontrado."
  reload-success: "{prefix}&a✓ Configuración recargada correctamente por &5{player}&a."
```

---

## Compilación

```bash
mvn clean package
```

El JAR generado estará en `target/ReversSecurity-1.0.0.jar`.

### Dependencias

| Dependencia | Versión | Propósito |
|-------------|---------|-----------|
| Paper API | 1.20.1-R0.1-SNAPSHOT | API de servidor |
| SQLite-JDBC | 3.46.0.0 | Base de datos SQLite |
| MySQL Connector | 9.3.0 | Base de datos MySQL |
| Gson | 2.11.0 | Serialización JSON |
| bStats | 3.2.1 | Estadísticas anónimas |

---

## Créditos

- **Autor**: FeliponsioDev
- **Estudio**: Revers Studio
- **Discord**: [Revers Studio](https://discord.gg/CAmec6cBv9)
- **GitHub**: [FeliponsioDev](https://github.com/FeliponsioDev)

---

## Licencia

Este proyecto está licenciado bajo la **MIT License**. Consulta el archivo [LICENSE](./LICENSE) para más detalles.
