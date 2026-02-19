# RPC sobre Sockets en Java

## Descripción
Este proyecto implementa un sistema de RPC (Remote Procedure Call) simple usando sockets en Java. Permite que un cliente ejecute métodos en un servidor remoto como si fueran llamadas locales.

## Objetivo
Demostrar los fundamentos de RPC:
- Comunicación cliente-servidor mediante sockets
- Definición de contratos (interfaces)
- Serialización/deserialización de datos
- Manejo de múltiples clientes con threads
- Protocolo de comunicación simple basado en texto

## Estructura del Proyecto
```
rpc/
├── CalculatorService.java      # Contrato (interfaz)
├── CalculatorServiceImpl.java  # Lógica del servidor
├── RpcProtocol.java            # Protocolo de comunicación
├── RpcServer.java              # Servidor multi-cliente
├── CalculatorClientStub.java   # Stub del cliente
└── RpcClientMain.java          # Programa de prueba
```

## Paso a Paso

### Paso 1: Definir el Contrato (CalculatorService.java)
Propósito: Define qué métodos estarán disponibles remotamente.

```java
public interface CalculatorService {
    int add(int a, int b);    // Suma dos números
    int square(int n);        // Calcula el cuadrado
}
```
Este contrato debe ser conocido tanto por el cliente como por el servidor.

### Paso 2: Implementar la Lógica (CalculatorServiceImpl.java)
Propósito: Implementa realmente la funcionalidad del lado del servidor.

```java
public class CalculatorServiceImpl implements CalculatorService {
    @Override
    public int add(int a, int b) {
        return a + b;          // Lógica real de la suma
    }
    
    @Override
    public int square(int n) {
        return n * n;          // Lógica real del cuadrado
    }
}
```
El servidor usará esta implementación para procesar las peticiones.

### Paso 3: Definir el Protocolo (RpcProtocol.java)
Propósito: Estandariza cómo se comunican cliente y servidor.

Formato de Petición (Request):
```
id=<uuid>;method=<nombre>;params=<valores>
```
Ejemplos:
```
id=123e4567;method=add;params=2,3
id=123e4567;method=square;params=9
```

Formato de Respuesta (Response):
```
id=<uuid>;ok=<true/false>;result=<valor>;error=<mensaje>
```
Ejemplos:
```
id=123e4567;ok=true;result=5
id=123e4567;ok=false;error=Invalid parameters
```

Funciones principales:
- parseLine(): Convierte texto a mapa clave-valor
- buildResponse(): Construye respuestas en formato estándar

### Paso 4: Implementar el Servidor (RpcServer.java)
Propósito: Escucha peticiones y las procesa multi-hilo.

Componentes clave:
- ServerSocket: Escucha en un puerto específico
```java
try (ServerSocket serverSocket = new ServerSocket(port)) { ... }
```
- Multi-hilo: Cada cliente en su propio thread
```java
while (true) {
    Socket client = serverSocket.accept();
    new Thread(() -> handleClient(client)).start();
}
```
Procesamiento: Lee petición, ejecuta método, devuelve resultado
```java
String line = in.readLine();                         // Lee petición
Map<String, String> req = RpcProtocol.parseLine(line);  // Parsea
int result = dispatch(method, params);               // Ejecuta
String response = buildResponse(id, true, result);   // Construye respuesta
```
Dispatch: Enruta a la implementación correcta
```java
switch (method) {
    case "add": return service.add(p[0], p[1]);
    case "square": return service.square(p[0]);
}
```

### Paso 5: Implementar el Stub del Cliente (CalculatorClientStub.java)
Propósito: Oculta la complejidad de la red y hace que las llamadas remotas parezcan locales.

Flujo de cada llamada:
```java
public int add(int a, int b) {
    // 1. Genera ID único
    String id = UUID.randomUUID().toString();
    
    // 2. Construye petición en formato del protocolo
    String request = "id=" + id + ";method=add;params=" + a + "," + b;
    
    // 3. Envía al servidor y espera respuesta
    String response = send(request);
    
    // 4. Parsea y valida respuesta
    return parseResultOrThrow(id, response);
}
```
Comunicación real (oculta al usuario):
```java
private String send(String request) {
    try (Socket socket = new Socket(host, port)) {
        // Envía petición
        out.write(request);
        
        // Recibe respuesta
        return in.readLine();
    }
}
```

### Paso 6: Programa de Prueba (RpcClientMain.java)
Propósito: Demuestra el uso transparente del RPC.

```java
public static void main(String[] args) {
    // El stub hace que parezca local
    CalculatorService calc = new CalculatorClientStub("127.0.0.1", 5000);
    
    // Llamadas remotas que parecen locales
    System.out.println("add(2,3) = " + calc.add(2, 3));      // 5
    System.out.println("square(9) = " + calc.square(9));     // 81
}
```

## Cómo Ejecutar
1. Compilar todo
```bash
javac rpc/*.java
```
2. Iniciar el servidor (Terminal 1)
```bash
java rpc.RpcServer
```
Verás:
```
[RPC] Server listening on port 5000
```
3. Ejecutar el cliente (Terminal 2)
```bash
java rpc.RpcClientMain
```
Verás:
```
add(2,3) = 5
square(9) = 81
```

## Conceptos Clave Demostrados
- RPC (Remote Procedure Call): Transparencia: El cliente llama a métodos remotos como si fueran locales.
- Stub: Objeto que oculta los detalles de red.
- Marshalling/Unmarshalling: Conversión de datos para transmisión.
- Multi-threading: Cada cliente en su propio hilo; el servidor puede atender múltiples clientes simultáneamente.

## Protocolo de Aplicación
- Formato basado en texto (fácil de depurar).
- Delimitador `;` para separar campos.
- Soporte para errores.

## Sockets
- Comunicación bidireccional.
- TCP como transporte confiable.
- Conexión por petición (simplificado).

## Ventajas del enfoque
- Simple y educativo.
- Fácil de depurar (protocolo texto).
- Multi-cliente.
- Separación de concerns.

## Limitaciones (intencionales)
1. 1 petición por conexión.
2. Sin persistencia de estado.
3. Sin seguridad.
4. Tipos limitados (solo int).

## Conclusión
Este proyecto demuestra los fundamentos de RPC de manera clara y educativa:
- Separación entre interfaz e implementación.
- Protocolo de comunicación definido.
- Stub que oculta complejidad.
- Servidor multi-hilo.
- Cliente que usa el servicio transparentemente.

Perfecto para entender cómo funcionan tecnologías como RMI, CORBA o gRPC por debajo.
