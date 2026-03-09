# Proyecto Cajero Automático - Trabajo de la U

¡Hola! Este es mi proyecto para la clase de Base de Datos mi nombre es Katherine Benjumea cedula 1040745496. Es un simulador de un cajero automático hecho con Java y Spring Boot.

## 🛠️ ¿Qué usé para hacerlo?
- **Java** (para programar toda la lógica).
- **Spring Boot** (para armar el servidor web más fácil).
- **H2 Database** (es una base de datos pequeñita que vive en la memoria RAM, así que no hay que instalar nada extra). Decidi usar esta porque es mas facil de usar y no hay que instalar nada extra.
- **HTML, CSS y JavaScript** para la parte visual.

---

##  ¿Cómo prender el cajero?

1. Abre la terminal.
2. Entra a la carpeta del proyecto.
3. Prende el servidor escribiendo esto:
   ```bash
   mvn spring-boot:run
   ```
4. Ve a tu navegador y entra a esta página: **[http://localhost:8080/](http://localhost:8080/)**


##  Usuarios de prueba

Ya dejé creadas estas cuentas en la base de datos desde el principio:

| Nombre | Documento | PIN | Saldo |
| :--- | :--- | :--- | :--- |
| **Katherine Benjumea** | `11111111` | `1234` | $ 1.500.000 |
| **Cristian Gutierrez** | `222222` | `4321` | $ 2.500.000 |
| **Melisa Mesa** | `30003000` | `0000` | $ 200.000 |

Profe, si quiere cambiar los datos, lo puede hacer en el archivo `service/DataLoader.java`.

*(Ojo: Como la base de datos es en memoria, los datos se pierden si se apaga el servidor).*

---

## 📚 ¿Cómo está organizado el código?

Arquitectura MVC (Modelo-Vista-Controlador):

- **Controladores:** Son los que reciben la petición desde la página web.
- **Servicios:** Aquí está la parte más importante (la lógica). Aquí es donde el programa suma, resta el dinero o revisa que la clave sea correcta.
- **Repositorios:** Es el código que se encarga de guardar, buscar o actualizar los datos en H2.
- **Entidades:** Es el molde de las cosas que guardamos en la base de datos.
- **Parte Web:** Todo lo que ve el usuario final (los botones y colores)  está en `src/main/resources/static/`.

###  Clase `Cliente.java` (Lo más importante)
Esta es la clase que más nos importa en el ejercicio. Aquí es donde defino los atributos básicos que se piden de cada persona para la BD:
- `numeroDocumento` (lo elegí como la llave primaria o ID).
- `nombre`
- `pin` (la clave).
- `saldo` (la plata disponible en la cuenta).

Además de los "Getters y Setters", según las instrucciones le agregué estos 3 **MÉTODOS** básicos:
- `consultarSaldo()`: Retorna el valor del saldo.
- `consignar(monto)`: Recibe un número y se lo suma a la cuenta para aumentar el saldo.
- `retirar(monto)`: Recibe un número y lo resta de la cuenta para disminuir el saldo (siempre y cuando la persona tenga saldo suficiente para poder hacerlo).
