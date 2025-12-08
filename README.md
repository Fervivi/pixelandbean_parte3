# Pixel & Bean – Sistema de Gestión

Proyecto desarrollado como parte del módulo de Programación Orientada a Objetos.  
El sistema permite gestionar usuarios, productos, ventas, reportes y control de acceso mediante login seguro.

---

## 📌 Características principales

### 🔐 Autenticación y seguridad
- Login con validación de credenciales.
- Contraseñas almacenadas mediante **hash SHA-256**.
- Manejo de **roles**:
  - **ADMIN:** acceso total al sistema.
  - **OPERADOR:** acceso restringido (no puede gestionar usuarios).
- Control de cuentas **activas / bloqueadas**.
- Auditoría de accesos en **login-audit.log**.

### 👥 Gestión de Usuarios (ADMIN)
- Crear, editar y eliminar usuarios.
- Cambiar estado (activo / inactivo).
- Definir rol.
- Tabla con todos los usuarios registrados.

### 🛒 Gestión de Productos
- Listar productos por categorías.
- Crear, editar, eliminar o cambiar estado.
- Filtros por nombre y categoría.

### 💳 Módulo de Ventas
- Carrito de compras.
- Cálculo automático de subtotal y total.
- Registro persistente de ventas.
- Anulación de ventas.

### 📊 Reportes
- Filtro rápido (Hoy, Esta semana, Este mes).
- Filtro por rango de fechas.
- Totales de ventas.
- Exportación a CSV.
- Anulación desde panel de reportes.

### 📝 Auditoría
Registro detallado de actividad de login:

login-audit.log


Incluye:
- Fecha y hora.
- Usuario.
- Resultado (ÉXITO / FALLA).
- Razón del fallo en caso de error.

---

## 🚀 Tecnologías utilizadas

- **Java 17+**
- **Swing (GUI)**
- **MySQL / JDBC**
- **IntelliJ IDEA**
- **SHA-256** para hashing
- **CSV Writer** integrado  
- **JAR ejecutable** para distribución

---

## 📁 Estructura del proyecto


src/
└─ cl.fernando.pnb
├─ db/ (conexión a base de datos)
├─ model/ (clases de dominio)
├─ repository/ (interfaces)
├─ repository.jdbc/ (implementaciones JDBC)
├─ service/ (lógica de negocio)
├─ security/ (PasswordUtils, control login)
├─ gui/ (ventanas y paneles)
├─ audit/ (registro de auditorías)
└─ PixelAndBeans.java (punto de entrada)




---

## 🗄 Base de datos

Ejecutar el script SQL incluido en la carpeta:



La tabla de usuarios incluye usuarios de prueba:

| Usuario       | Rol      | Estado   |
|---------------|----------|----------|
| admin         | ADMIN    | Activo   |
| operador      | OPERADOR | Activo   |
| carlos.gomez  | OPERADOR | Inactivo |

---

## 📦 Generación del archivo JAR

En IntelliJ:

1. **File → Project Structure → Artifacts**
2. Crear un **JAR from Modules**
3. Seleccionar módulo `cl`
4. Agregar como Output Layout:
   - `cl compile output`
   - `META-INF` con `MANIFEST.MF`
   - MySQL Connector (extraído)
5. Marcar **Include in project build**
6. Aplicar / OK
7. Compilar con:

Build → Build Artifacts → PixelAndBeans.jar → Build


El archivo se genera en:

out/artifacts/PixelAndBeans_jar/PixelAndBeans.jar

---

## ▶ Ejecutar el programa

Abrir consola en el directorio del .jar:


cd out/artifacts/PixelAndBeans_jar


Ejecutar:

java -cp cl.jar cl.fernando.pnb.PixelAndBeans

---

## 👤 Autor

**Fernando Villalobos**  
Proyecto académico – Pixel & Bean

---

