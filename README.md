# AgroConnect POS — v4 (Jakarta EE / Tomcat 10)

## Estructura del proyecto

```
agroconnect_v4/
│
├── pom.xml                          ← Build Maven (recomendado)
├── agroconnect-pos.iml              ← Módulo IntelliJ
├── agroconnect_schema.sql           ← Script MySQL
├── lib/                             ← JARs si NO usas Maven
│   ├── jakarta.servlet-api-6.0.0.jar
│   └── mysql-connector-j-8.3.0.jar
│
├── .idea/                           ← Configuración IntelliJ
│   ├── compiler.xml
│   ├── encodings.xml
│   └── misc.xml                     ← Web Facet (Sources + Web Root)
│
└── src/
    └── main/
        ├── java/
        │   └── com/agroconnect/
        │       ├── dao/             ← Acceso a MySQL (JDBC)
        │       │   ├── AccountDAO.java
        │       │   ├── OrderDAO.java
        │       │   ├── ProductDAO.java
        │       │   └── SchemaInitializer.java
        │       ├── model/           ← Entidades (POJO + Serializable)
        │       │   ├── Account.java
        │       │   ├── BuyerInfo.java
        │       │   ├── CartItem.java
        │       │   ├── Order.java
        │       │   ├── OrderItem.java
        │       │   ├── Product.java
        │       │   └── User.java
        │       ├── service/         ← Lógica de negocio
        │       │   ├── AccountService.java
        │       │   ├── OrderService.java
        │       │   └── ProductService.java
        │       ├── servlet/         ← Controladores HTTP
        │       │   ├── BaseServlet.java
        │       │   ├── AdminServlet.java
        │       │   ├── CartServlet.java
        │       │   ├── LoginServlet.java
        │       │   ├── LogoutServlet.java
        │       │   ├── OrderServlet.java
        │       │   └── ProductServlet.java
        │       └── util/            ← Utilidades transversales
        │           ├── AppContextListener.java
        │           ├── ConnectionConfig.java
        │           └── DBConnection.java
        │
        ├── resources/               ← (vacío — disponible para logs, i18n)
        │
        └── webapp/                  ← ✅ Web Resource Directory
            ├── WEB-INF/
            │   ├── web.xml          ← Descriptor Jakarta EE 6.0
            │   ├── header.jsp       ← Fragmento compartido (include)
            │   └── footer.jsp       ← Fragmento compartido (include)
            ├── admin.jsp
            ├── cart.jsp
            ├── catalog.jsp
            ├── dashboard.jsp
            ├── error.jsp
            ├── farmer-orders.jsp
            ├── farmer-pos.jsp
            ├── farmer-publish.jsp
            ├── index.html
            ├── login.jsp
            ├── order-history.jsp
            ├── css/
            │   └── styles.css
            └── js/
                └── app.js
```

---

## Configurar en IntelliJ IDEA (paso a paso)

### Opción A — Con Maven (RECOMENDADA)

1. **File → Open** → selecciona la carpeta `agroconnect_v4`
2. IntelliJ detecta el `pom.xml` automáticamente
3. Espera a que Maven descargue las dependencias (barra de progreso inferior)
4. Verifica que en el panel **Maven** → **agroconnect-pos** aparezcan las dependencias
5. **File → Project Structure → Project** → Java SDK: selecciona **Java 17**
6. Listo — no hay errores de compilación

---

### Opción B — Sin Maven (solo IntelliJ)

#### Paso 1: Abrir el proyecto

```
File → Open → selecciona la carpeta agroconnect_v4
```

#### Paso 2: Marcar Sources Root

```
Click derecho en src/main/java
  → Mark Directory As → Sources Root
```

Debe quedar con icono azul 🔵

#### Paso 3: Marcar Web Resource Directory

```
Click derecho en src/main/webapp
  → Mark Directory As → Web Resource Directory
```

Debe quedar con icono de globo 🌐

#### Paso 4: Agregar los JARs como bibliotecas

```
File → Project Structure → Libraries → +  → Java
  → Seleccionar: lib/jakarta.servlet-api-6.0.0.jar
  → Apply

File → Project Structure → Libraries → + → Java
  → Seleccionar: lib/mysql-connector-j-8.3.0.jar
  → Apply
```

#### Paso 5: Marcar jakarta.servlet-api como "Provided"

```
File → Project Structure → Modules → Dependencies
  → jakarta.servlet-api → cambiar scope a "Provided"
```

Esto evita que se incluya en el WAR (Tomcat ya la provee).

#### Paso 6: Configurar Artifact (WAR)

```
File → Project Structure → Artifacts → + → Web Application: Archive
  → Name: agroconnect
  → Output directory: target/
  → En "Available Elements" añadir las clases compiladas y mysql-connector-j
  → Apply → OK
```

#### Paso 7: Configurar Tomcat en Run Configuration

```
Run → Edit Configurations → + → Tomcat Server → Local
  → Server tab: apunta al directorio de Tomcat (ej. /opt/tomcat)
  → Deployment tab: + → Artifact → agroconnect.war
  → Application context: /agroconnect
  → OK
```

---

## Base de datos

### Crear el esquema

```bash
mysql -u root -p < agroconnect_schema.sql
```

### Credenciales de conexión

Editar: `src/main/java/com/agroconnect/util/ConnectionConfig.java`

```java
String HOST     = "127.0.0.1";
String PORT     = "3306";
String DATABASE = "agroconnect";
String USER     = "root";
String PASSWORD = "";
```

---

## Compilar y desplegar con Maven

```bash
# Compilar
mvn compile

# Generar WAR
mvn package

# Desplegar en Tomcat (copia manualmente)
cp target/agroconnect.war /opt/tomcat/webapps/

# O con el plugin de Tomcat
mvn tomcat10:run
```

Acceder en: **http://localhost:8080/agroconnect/**

---

## Credenciales de prueba

| Rol          | Usuario            | Contraseña |
|--------------|--------------------|------------|
| Admin        | `admin`            | `admin123` |
| Campesino    | `demo_farmer`      | `1234`     |
| Distribuidor | `demo_distributor` | `1234`     |

---

## Por qué usamos jakarta y no javax

| Tomcat | API Servlet     | Paquete      |
|--------|-----------------|--------------|
| 9.x    | Servlet 4.0     | `javax.*`    |
| 10.x   | Servlet 5.0/6.0 | `jakarta.*`  |

Tomcat 10+ migró de `javax.servlet` a `jakarta.servlet` como parte de
la transición de Java EE a Jakarta EE. Si ves errores como
`cannot find symbol: HttpServlet`, es porque el JAR incluido es de
Tomcat 9 (javax). Asegúrate de usar el JAR de Tomcat 10+.
