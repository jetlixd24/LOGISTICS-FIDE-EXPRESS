# LOGISTICS FIDE EXPRESS

Sistema de gestión logística de transporte de carga (Java + MySQL). Arquitectura en capas:
**vista → servicio → DAO**, con acceso a datos por JDBC.

## Integrantes
- Jetli [apellidos]
- Jhairo [apellidos]
- Lia [apellidos]
- Maribel [apellidos]

## Requisitos
- JDK 21 (o el que uses; el proyecto compila con javac.source/target configurados)
- Apache NetBeans (proyecto Ant)
- MySQL 8.x en `localhost:3306`
- Driver `mysql-connector-j-8.0.31.jar` (incluido en `lib/`)

## Instalación
1. Abrir MySQL Workbench y ejecutar el script `[nombre_del_archivo].sql`. Crea la base
   `logistics_fide_express` con tablas, vistas, procedimientos y datos de prueba.
2. Copiar `config.example.properties` como `config.properties` y editar la clave de MySQL:
   ```
   db.url=jdbc:mysql://localhost:3306/logistics_fide_express?serverTimezone=America/Lima
   db.user=root
   db.password=TU_CLAVE
   ```
3. Abrir la carpeta `PROYECTO_JAVA` en NetBeans y ejecutar **Clean and Build**, luego **Run**.

## Ejecutar desde consola
Estando **dentro de la carpeta `PROYECTO_JAVA`** (el programa lee `config.properties` de la
carpeta desde donde se lanza):
```
java -jar dist\PROYECTO_JAVA.jar
```

## Credenciales de prueba
| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@fide.com | admin123 |
| Cliente | [correo de prueba] | [clave de prueba] |

## Estructura
```
src/logisticsfideexpress/
  modelo/        entidades y enums
  dao/           acceso a MySQL (interfaz/ = contratos I...DAO)
  servicio/      reglas de negocio
  vista/         ventanas Swing (sin SQL)
  util/          validadores, sesión, config
  excepciones/   excepciones propias
```

## Funcionalidades
Usuarios, clientes, transportistas, vehículos, conductores, almacén, servicios de transporte,
seguimiento de carga, costos de viaje, liquidaciones, facturación (por cobrar / por pagar),
pagos y reportes con gráfico de ingresos vs egresos.

## Limitaciones conocidas
- Panel del transportista (RF41-RF50) no implementado.
- Sin consulta online de RUC/DNI; la validación es local (dígito verificador).
- Una conexión por operación (sin pool de conexiones).
- Algunas operaciones de varios pasos no son transaccionales a nivel de servicio.
- Sin pruebas automáticas.