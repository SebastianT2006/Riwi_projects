# 🐾 Huellas Sanas — Sistema de Gestión Veterinaria

Sistema interno desarrollado en **Java 17+** con arquitectura **MVC + DAO + JDBC** para la clínica veterinaria *Huellas Sanas*.

---

## 📋 Tabla de Contenidos
1. [Cómo resuelve los problemas del negocio](#problemas)
2. [Arquitectura MVC](#arquitectura)
3. [Estructura del proyecto](#estructura)
4. [Requisitos e instalación](#instalacion)
5. [Script de Base de Datos](#base-de-datos)
6. [Cambiar entre MySQL y PostgreSQL](#cambio-bd)
7. [Ejecutar la aplicación](#ejecucion)
8. [Ejecutar pruebas](#pruebas)

---

## 1. Cómo resuelve los problemas del negocio {#problemas}

| Problema original | Solución implementada |
|---|---|
| **Pérdida del historial médico** | Tabla `historial_medico` vinculada por `mascota_id` y `cita_id`. El módulo de Historial permite consultar diagnósticos, tratamientos y vacunas de cada paciente ordenados por fecha. |
| **Conflictos de agenda** | `CitaService.agendarCita()` llama a `ICitaDao.existeConflictoHorario()` antes de insertar. Si el veterinario ya tiene una cita activa a esa hora, lanza `IllegalStateException` y no persiste nada. La BD además tiene un índice `UNIQUE(veterinario_id, fecha_hora)` como segunda línea de defensa. |
| **Información desconectada** | Un `Cliente` puede tener N `Mascotas`. Cada `Mascota` tiene su historial completo. Los JOINs en los DAOs traen siempre el nombre del dueño junto a la mascota. |
| **Datos huérfanos al registrar** | El **Registro Integral** (`MascotaService.registroIntegral()`) inserta la mascota y su primera cita en una sola **Transacción JDBC** (`setAutoCommit(false)` → `commit()` / `rollback()`). Si la cita falla, la mascota tampoco queda guardada. |

---

## 2. Arquitectura MVC {#arquitectura}

```
┌─────────────────────────────────────────────────────────┐
│                    VISTA (View)                         │
│   ConsoleView              LoginFrame / MainFrame       │
│   (view/console)           (view/swing)                 │
│                                                         │
│   ⚠ Regla: NUNCA importa DAOs ni Services directamente │
└────────────────────┬────────────────────────────────────┘
                     │ llama a
┌────────────────────▼────────────────────────────────────┐
│                CONTROLADOR (Controller)                 │
│  AuthController  CitaController  MascotaController      │
│  ClienteController  HistorialMedicoController           │
│                                                         │
│  Son AGNÓSTICOS: consola y Swing usan los MISMOS        │
└────────────────────┬────────────────────────────────────┘
                     │ llama a
┌────────────────────▼────────────────────────────────────┐
│                  SERVICIO (Service)                     │
│  AuthService  CitaService  MascotaService               │
│  ClienteService  HistorialMedicoService                 │
│                                                         │
│  Lógica de negocio: validaciones, transacciones, BCrypt │
└────────────────────┬────────────────────────────────────┘
                     │ llama a
┌────────────────────▼────────────────────────────────────┐
│                     DAO                                 │
│  Interfaces:  IDao<T>  ICitaDao  IMascotaDao ...        │
│  Implementaciones: CitaDaoImpl  MascotaDaoImpl ...      │
│                                                         │
│  Solo SQL + JDBC. try-with-resources en todo.           │
└────────────────────┬────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────┐
│              BASE DE DATOS                              │
│   MySQL 8+ / PostgreSQL 15+  (configurable en          │
│   src/main/resources/database.properties)              │
└─────────────────────────────────────────────────────────┘
```

### Pilares de POO aplicados

| Pilar | Dónde se aplica |
|---|---|
| **Herencia** | `Persona` ← `Usuario`, `Cliente`, `Veterinario` |
| **Polimorfismo** | Método abstracto `getRol()` implementado distinto en cada subclase |
| **Encapsulamiento** | Todos los atributos son `private`/`protected` con getters y setters |
| **Abstracción** | Interfaz genérica `IDao<T>` + interfaces específicas por entidad |

---

## 3. Estructura del proyecto {#estructura}

```
huellas-sanas/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/huellassanas/
│   │   │   ├── Main.java                    ← Punto de entrada
│   │   │   ├── config/
│   │   │   │   └── DatabaseConnection.java  ← Singleton JDBC
│   │   │   ├── model/                       ← Modelos de dominio
│   │   │   │   ├── Persona.java (abstract)
│   │   │   │   ├── Usuario.java
│   │   │   │   ├── Cliente.java
│   │   │   │   ├── Veterinario.java
│   │   │   │   ├── Mascota.java
│   │   │   │   ├── Cita.java
│   │   │   │   └── HistorialMedico.java
│   │   │   ├── dao/
│   │   │   │   ├── interfaces/              ← Contratos DAO
│   │   │   │   │   ├── IDao.java (genérica)
│   │   │   │   │   ├── IUsuarioDao.java
│   │   │   │   │   ├── IClienteDao.java
│   │   │   │   │   ├── IMascotaDao.java
│   │   │   │   │   ├── ICitaDao.java
│   │   │   │   │   ├── IVeterinarioDao.java
│   │   │   │   │   └── IHistorialMedicoDao.java
│   │   │   │   └── impl/                   ← Implementaciones JDBC
│   │   │   │       ├── UsuarioDaoImpl.java
│   │   │   │       ├── ClienteDaoImpl.java
│   │   │   │       ├── MascotaDaoImpl.java
│   │   │   │       ├── CitaDaoImpl.java
│   │   │   │       ├── VeterinarioDaoImpl.java
│   │   │   │       └── HistorialMedicoDaoImpl.java
│   │   │   ├── service/                    ← Lógica de negocio
│   │   │   │   ├── AuthService.java
│   │   │   │   ├── ClienteService.java
│   │   │   │   ├── MascotaService.java     ← Transacción Registro Integral
│   │   │   │   ├── CitaService.java        ← Validación conflictos
│   │   │   │   ├── VeterinarioService.java
│   │   │   │   └── HistorialMedicoService.java
│   │   │   ├── controller/                 ← Agnósticos de vista
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── ClienteController.java
│   │   │   │   ├── MascotaController.java
│   │   │   │   ├── CitaController.java
│   │   │   │   ├── VeterinarioController.java
│   │   │   │   └── HistorialMedicoController.java
│   │   │   └── view/
│   │   │       ├── console/
│   │   │       │   └── ConsoleView.java    ← Vista de consola
│   │   │       └── swing/
│   │   │           ├── LoginFrame.java     ← Ventana de login
│   │   │           └── MainFrame.java      ← Ventana principal
│   │   └── resources/
│   │       ├── database.properties         ← Config MySQL/PostgreSQL
│   │       └── database.sql                ← Script de BD
│   └── test/java/com/huellassanas/service/
│       ├── CitaServiceTest.java            ← 6 tests de citas
│       ├── AuthServiceTest.java            ← 7 tests de autenticación
│       ├── MascotaServiceTest.java         ← 8 tests de mascotas
│       └── HistorialMedicoServiceTest.java ← 5 tests de historial
```

---

## 4. Requisitos e instalación {#instalacion}

- Java 17 o superior
- Maven 3.8+
- MySQL 8+ **o** PostgreSQL 15+

```bash
# Clonar el repositorio
git clone https://github.com/TU_USUARIO/huellas-sanas.git
cd huellas-sanas

# Instalar dependencias
mvn install
```

---

## 5. Script de Base de Datos {#base-de-datos}

El script completo está en `src/main/resources/database.sql`.

**MySQL:**
```bash
mysql -u root -p < src/main/resources/database.sql
```

**PostgreSQL:**
```bash
createdb huellas_sanas
psql -U postgres -d huellas_sanas -f src/main/resources/database.sql
# (descomenta las líneas PostgreSQL dentro del .sql antes de ejecutar)
```

---

## 6. Cambiar entre MySQL y PostgreSQL {#cambio-bd}

Edita `src/main/resources/database.properties`:

```properties
# ===== Para MySQL (activo por defecto) =====
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/huellas_sanas?useSSL=false&serverTimezone=UTC
db.user=root
db.password=TU_PASSWORD

# ===== Para PostgreSQL (comenta MySQL y descomenta esto) =====
# db.driver=org.postgresql.Driver
# db.url=jdbc:postgresql://localhost:5432/huellas_sanas
# db.user=postgres
# db.password=TU_PASSWORD
```

Y en `pom.xml`, comenta el conector de MySQL y descomenta el de PostgreSQL.

---

## 7. Ejecutar la aplicación {#ejecucion}

```bash
# Vista Swing (por defecto)
mvn exec:java

# Vista Consola
mvn exec:java -Dexec.args="console"
```

**Usuario de prueba:**
- Email: `admin@huellassanas.com`
- Contraseña: `Admin123!`

---

## 8. Ejecutar pruebas {#pruebas}

```bash
mvn test
```

Resultado esperado: **26 tests** ejecutados, 0 fallos.

```
[INFO] Tests run: 26, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### Qué validan las pruebas

| Clase de test | Tests | Qué valida |
|---|---|---|
| `CitaServiceTest` | 6 | Conflictos de horario, citas en el pasado, cancelación de estados |
| `AuthServiceTest` | 7 | Login, contraseñas incorrectas, usuario inactivo, BCrypt nunca texto plano |
| `MascotaServiceTest` | 8 | CRUD de mascotas, filtro por cliente, rollback en Registro Integral |
| `HistorialMedicoServiceTest` | 5 | Diagnóstico vacío/null, historial por mascota |
