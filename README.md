
# Enunciado
## Contexto
Nos han encargado el diseño y desarrollo de Climalert, un Sistema de monitoreo climático y envío automático de alertas.

Climalert funcionará como un servicio autónomo, sin interfaz gráfica, cuya responsabilidad es conectarse periódicamente a un proveedor meteorológico externo, procesar los datos recibidos y notificar por correo electrónico a las entidades correspondientes cuando se detecten condiciones climáticas peligrosas o inusuales. Para esta primera iteración solamente consideraremos como “alerta” a una temperatura mayor a 35° y una humedad superior a 60%.

El Sistema debe desarrollarse utilizando Spring Boot y deberán tenerse en cuenta los siguientes puntos:
1. Integración con proveedor externo de clima.
	- El sistema deberá integrarse vía REST con WeatherAPI mediante su endpoint /current.json.
	- La ubicación consultada será fija (por ejemplo: CABA).
	-  Cada 5 minutos, el Sistema deberá obtener los datos climáticos actuales y almacenarlos localmente para registro histórico y análisis posterior.
	
2. Procesamiento de alertas meteorológicas
	- Cada 1 minuto, el Sistema deberá analizar la última información disponible del clima.
	- Si se detectan condiciones críticas deberá generarse una alerta (ver siguiente punto).
	
3. Notificación por correo electrónico
	- Al generarse una alerta, el Sistema deberá enviar un correo a los siguientes destinatarios:
	    - admin@clima.com
	    -	emergencias@clima.com
	    -	meteorologia@clima.com
	-	El correo deberá incluir el detalle completo del clima.

# Solución implementada

## Resumen

Climalert es un servicio Spring Boot (Java 21) sin interfaz gráfica, compuesto por dos tareas periódicas independientes (cron jobs) y un envío de correo asincrónico.

## Cron Jobs

Se usan dos `@Scheduled` separados porque el enunciado define dos frecuencias distintas y responsabilidades distintas:

- **`WeatherFetchScheduler`** (`cron = "0 */5 * * * *"`, cada 5 min): consulta WeatherAPI y guarda el resultado en un historial en memoria. Es el único responsable de "hablar" con el proveedor externo.
- **`AlertScheduler`** (`cron = "0 * * * * *"`, cada 1 min): solo lee la última medición ya guardada y evalúa la regla de alerta (temp > 35° y humedad > 60%). No vuelve a golpear la API — reutiliza el dato más reciente del historial.

Separar ambas responsabilidades en dos schedulers con distinta frecuencia evita acoplar "cada cuánto mido" con "cada cuánto reviso", tal como lo pide el enunciado.

## Asincronismo

El envío de correo (`AlertEmailService.sendAlertAsync`) está anotado con `@Async` y corre en un pool de hilos propio (`AsyncConfig`), separado del hilo de los `@Scheduled`. La razón: enviar un mail es una operación de red que puede demorar o fallar (timeouts, rate limits del proveedor SMTP, etc.). Si el envío fuera síncrono, una demora ahí retrasaría la próxima ejecución del cron de alertas —que debe correr puntualmente cada 1 minuto—. Con `@Async`, el scheduler dispara el envío y sigue, sin esperar la respuesta del servidor de correo.

## Almacenamiento

El historial climático se guarda en memoria (`WeatherHistoryService`, una lista thread-safe), no en una base de datos. Se eligió así para mantener el sistema simple dado el alcance de esta primera iteración; se pierde al reiniciar la aplicación.

## Cómo ejecutar

Requiere completar un archivo `.env` en la raíz del proyecto (ver `.env.example`) con:
- `WEATHER_API_KEY`: clave gratuita de [weatherapi.com](https://www.weatherapi.com/).
- `MAIL_USERNAME` / `MAIL_PASSWORD` (y opcionalmente `MAIL_HOST` / `MAIL_PORT`): credenciales SMTP (se recomienda [Mailtrap](https://mailtrap.io/) para pruebas, ya que los destinatarios fijos del enunciado son direcciones ficticias).

Luego:

```
mvn clean package -DskipTests
java -jar target/climalert-0.0.1-SNAPSHOT.jar
```

(Se recomienda `java -jar` en vez de `mvn spring-boot:run` en Windows).