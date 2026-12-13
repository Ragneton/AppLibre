# AppLibre - Pokedex

## 1. Descripción de la aplicación

**AppLibre** es una aplicación móvil Android desarrollada en Kotlin cuya temática principal es Pokémon.

La aplicación combina una Pokédex para consultar información de los Pokémon con una comunidad donde los usuarios pueden crear su perfil, compartir publicaciones y mantener conversaciones privadas con otros usuarios.

El objetivo es reunir en una misma aplicación información sobre Pokémon y funcionalidades sociales.

## 2. Funcionalidades y pantallas

La aplicación cuenta con las siguientes pantallas y funcionalidades:

### Inicio de sesión y registro

- Registro de nuevos usuarios mediante nombre, correo electrónico y contraseña.
- Inicio de sesión con una cuenta existente.
- Cierre de sesión.

### Pantalla principal

- Acceso a las diferentes secciones de la aplicación.
- Navegación entre la Pokédex, el historial y las funcionalidades de comunidad.

### Pokédex

- Consulta de los primeros 151 Pokémon con posibilidad de poder enseñarlos todos.
- Visualización de sus nombres e imágenes.
- Posibilidad de consultar los detalles de cada Pokémon.
- Información sobre tipos, habilidades, altura y peso.
- Sistema para marcar Pokémon como favoritos y consultar la lista de favoritos.
- Almacenamiento local de los datos descargados para poder consultar información guardada cuando no hay conexión.

### Detalle de Pokémon

- Muestra información más completa del Pokémon seleccionado.
- Permite consultar sus características principales.

### Historial

- Consulta de los Pokémon guardados en el historial.
- Posibilidad de eliminar elementos.

### Perfiles y usuarios

- Consulta de otros usuarios registrados.
- Visualización de perfiles.
- Edición del nombre, descripción y fotografía del perfil propio.

### Comunidad

- Visualización de publicaciones de otros usuarios.
- Creación de publicaciones con texto e imágenes.
- Posibilidad de asociar una publicación a un Pokémon.
- Eliminación de publicaciones propias.

### Chat privado

- Conversaciones privadas entre usuarios.
- Envío y recepción de mensajes.
- Actualización de los mensajes en tiempo real.

## 3. Capturas de pantalla

En este apartado se incluirán capturas de las principales pantallas de la aplicación para mostrar su funcionamiento y diseño.

Las imágenes se guardarán en una carpeta llamada `capturas` en la raíz del proyecto.

**Capturas que se incluirán:**

- Inicio de sesión.
- ![Inicio de sesión](capturas/Inicio_Sesion.png)
  
- Pokédex.
- ![Pokedex](capturas/Pokedex.png)
  
- Detalle de un Pokémon.
- ![Detalle Pokemon](capturas/Detalle_pokemon.png)
  
- Historial.
- ![Historial](capturas/Historial.png)
  
- Perfil de usuario.
- ![Perfil usuario](capturas/Perfil.png)
  
- Comunidad.
- ![Comunidad](capturas/Comunidad.png)
  
- Chat privado.
- ![Chat privado](capturas/Chat_privado.png)

## 4. API y servicios utilizados

Para desarrollar las funcionalidades de la aplicación se utilizan diferentes API y servicios externos:

- **[PokéAPI](https://pokeapi.co/):** API REST utilizada para obtener la información de los Pokémon. Se utiliza para consultar el listado y los detalles de los primeros 151 Pokémon, incluyendo sus imágenes, tipos, habilidades y características.

- **[Firebase Authentication](https://firebase.google.com/products/auth):** servicio utilizado para gestionar el registro, inicio y cierre de sesión de los usuarios.

- **[Firebase Cloud Firestore](https://firebase.google.com/products/firestore):** base de datos en la nube utilizada para almacenar los perfiles, las publicaciones y los mensajes. También permite actualizar el contenido de la comunidad y los chats en tiempo real.

- **[Cloudinary](https://cloudinary.com/):** servicio utilizado para subir y almacenar las imágenes de perfil y las imágenes de las publicaciones.

Además, se utiliza **Room** como base de datos local para guardar información de los Pokémon en el dispositivo.

## 5. Tecnologías utilizadas

- Kotlin.
- Android Studio.
- Android SDK.
- XML para los diseños de las interfaces.
- Firebase Authentication.
- Firebase Cloud Firestore.
- Room.
- Retrofit para las peticiones HTTP.
- Gson para la conversión de datos JSON.
- Glide para cargar imágenes.
- Coroutines y Flow para gestionar operaciones asíncronas y datos en tiempo real.
- Cloudinary para la gestión de imágenes.

## 6. Arquitectura y capas

La aplicación sigue una arquitectura basada en **MVVM (Model-View-ViewModel)**. Esta arquitectura permite separar la interfaz de usuario de la lógica de presentación y del acceso a los datos.

Las partes principales son:

- **View:** está formada por las Activities y los diseños XML. Se encarga de mostrar la información y gestionar las interacciones del usuario.
- **ViewModel:** contiene la lógica de presentación de las pantallas y prepara los datos que necesita la interfaz.
- **Data:** contiene los modelos de datos, la base de datos local, el DAO y los repositorios que gestionan el acceso a la información.
- **Network:** contiene las interfaces y configuraciones necesarias para comunicarse con las API y servicios externos.
- **Adapters:** contiene los adaptadores utilizados por los RecyclerView para mostrar listas de elementos, como Pokémon, usuarios, publicaciones y mensajes.

Esta organización permite separar las responsabilidades y facilita el mantenimiento y la ampliación de la aplicación.

## 7. Estructura de carpetas

La estructura principal del proyecto está organizada de la siguiente manera:

```text
AppLibre/
│
├── app/
│   ├── src/
│   │   └── main/
│   │       │
│   │       ├── java/
│   │       │   └── com/example/applibre/
│   │       │       │
│   │       │       ├── adapters/
│   │       │       │   └── ... (adaptadores de RecyclerView)
│   │       │       │
│   │       │       ├── data/
│   │       │       │   ├── AppDatabase.kt
│   │       │       │   ├── PokeDAO.kt
│   │       │       │   ├── PokemonEntity.kt
│   │       │       │   ├── PokemonRepository.kt
│   │       │       │   ├── ComunidadRepository.kt
│   │       │       │   └── ...
│   │       │       │
│   │       │       ├── network/
│   │       │       │   ├── PokemonApi.kt
│   │       │       │   ├── PokemonDetalle.kt
│   │       │       │   ├── PokemonResponse.kt
│   │       │       │   ├── RetrofitClient.kt
│   │       │       │   ├── CloudinaryApi.kt
│   │       │       │   └── ...
│   │       │       │
│   │       │       ├── viewmodels/
│   │       │       │   ├── AuthViewModel.kt
│   │       │       │   ├── ChatViewModel.kt
│   │       │       │   ├── FeedViewModel.kt
│   │       │       │   ├── HistorialViewModel.kt
│   │       │       │   ├── MainViewModel.kt
│   │       │       │   ├── PerfilViewModel.kt
│   │       │       │   ├── PokedexViewModel.kt
│   │       │       │   ├── PokemonDetalleViewModel.kt
│   │       │       │   └── UsuarioViewModel.kt
│   │       │       │
│   │       │       ├── ui/
│   │       │       │   └── theme/
│   │       │       │
│   │       │       └── ... (Activities y otras clases)
│   │       │
│   │       ├── res/
│   │       │   ├── drawable/
│   │       │   ├── layout/
│   │       │   ├── mipmap/
│   │       │   └── values/
│   │       │
│   │       └── AndroidManifest.xml
│   │
│   └── build.gradle.kts
│
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── capturas/
│   └── ... (imágenes de las pantallas)
└── README.md
```

## 8. Instalación y ejecución

### Requisitos

- Android Studio.
- Android SDK.
- Dispositivo Android o emulador con Android 7.0 (API 24) o superior.
- Conexión a Internet para utilizar las API y servicios externos.

### Ejecutarlo

- Importar el proyecto desde github en android studio
- Con darle al botón de ejecutar funionaría
