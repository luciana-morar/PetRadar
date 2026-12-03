####  DOCUMENTATIE.md ANDROID 1

# Documentație Tehnică - PetRadar

Acest document descrie procesul de creare a aplicației Android native **PetRadar**, structurat pe pași, cu explicații pentru fiecare componentă.

## Cuprins

1. [Configurare inițială](#1-configurare-inițială)
2. [Manifestul aplicației](#2-manifestul-aplicației)
3. [Structura pachetelor](#3-structura-pachetelor)
4. [Componente de bază (core)](#4-componente-de-bază-core)
5. [Autentificare (auth)](#5-autentificare-auth)
6. [Gestionare animale (pets)](#6-gestionare-animale-pets)
7. [Navigare (nav)](#7-navigare-nav)
8. [MainActivity](#8-mainactivity)
9. [Testare](#9-testare)

---

## 1. Configurare inițială

Proiectul a fost creat în Android Studio folosind șablonul **Empty Activity** (Jetpack Compose, Kotlin). Acesta generează automat structura de bază și tema Material 3.

## 2. Manifestul aplicației

Fișierul `AndroidManifest.xml` a fost modificat pentru a include:

- **Permisiunea de internet**: `<uses-permission android:name="android.permission.INTERNET" />`
- **Permisiunea de trafic cleartext**: `android:usesCleartextTraffic="true"` în tag-ul `<application>`

Acestea sunt necesare pentru ca aplicația să poată face cereri HTTP către serverul local (care nu folosește HTTPS).

## 3. Structura pachetelor

Pachetele au fost organizate pe funcționalități:

- `core` - componente comune (TokenStore, ApiClient, Errors)
- `auth.data` - API și repository pentru autentificare
- `auth.ui` - ViewModel și ecran pentru login
- `pets.data` - modele, API și repository pentru animale
- `pets.ui` - ViewModel-uri și ecrane pentru listă și editare
- `nav` - navigarea între ecrane

## 4. Componente de bază (core)

### 4.1 TokenStore.kt

Gestionează token-ul JWT folosind `SharedPreferences`. Este un **singleton** (obiect), accesibil global.

**Rol**: La login, serverul returnează un token. Acesta este salvat local și trimis la fiecare cerere ulterioară. La logout, token-ul este șters.

### 4.2 ApiClient.kt

Configurează **Retrofit** și **OkHttp** pentru comunicarea cu serverul.

**Rol**:
- Setează `BASE_URL` la `http://10.0.2.2:3000/` (adresa calculatorului gazdă din emulator).
- Adaugă un **interceptor** care inserează token-ul în header-ul `Authorization: Bearer <token>` la fiecare cerere.
- Folosește `GsonConverterFactory` pentru conversia JSON ↔ Kotlin.

### 4.3 Errors.kt

Funcții de extensie pentru tratarea erorilor:
- `isUnauthorized()` - verifică dacă eroarea este 401 (token invalid/expirat).
- `toMessage()` - returnează un mesaj prietenos pentru utilizator.

## 5. Autentificare (auth)

### 5.1 AuthApi.kt

Interfață Retrofit care definește endpoint-ul de login:
- `POST api/login` - primește `LoginRequest` și returnează `LoginResponse` (token, id, username).

### 5.2 AuthRepository.kt

Singurul loc care știe de unde vin datele de autentificare:
- `isLoggedIn()` - verifică dacă există token.
- `login()` - apelează API-ul și salvează token-ul.
- `logout()` - șterge token-ul.

### 5.3 LoginViewModel.kt

Ține starea ecranului de login:
- Câmpuri: `username`, `password`, `loading`, `error`.
- `login()` - pornește un coroutine, apelează repository-ul și tratează erorile.

### 5.4 LoginScreen.kt

Ecranul de login (Composable):
- Două câmpuri de text (utilizator, parolă).
- Buton de login (dezactivat în timpul încărcării).
- Afișează mesajul de eroare dacă există.

## 6. Gestionare animale (pets)

### 6.1 Pet.kt

Modele de date:
- `Pet` - reprezintă o alertă (id, name, species, description, location, status, photo).
- `PetsPage` - răspunsul serverului pentru listare (items, total, page, hasMore).

### 6.2 PetApi.kt

Interfață Retrofit cu endpoint-urile:
- `GET api/pets` - listare (cu paginare).
- `GET api/pets/{id}` - un singur animal.
- `POST api/pets` - creare.
- `PUT api/pets/{id}` - actualizare.
- `DELETE api/pets/{id}` - ștergere.

### 6.3 PetRepository.kt

Ascunde detaliile serverului:
- `getPets()` - returnează lista.
- `getPet(id)` - returnează un animal.
- `save(pet)` - decide între creare (id=0) și actualizare.
- `delete(id)` - șterge.

### 6.4 PetListViewModel.kt

Ține starea listei:
- `pets`, `loading`, `error`.
- `load()` - încarcă lista; la 401, deloghează și redirecționează.
- `delete()` - șterge un animal și actualizează lista locală.

### 6.5 PetListScreen.kt

Ecranul cu lista de alerte:
- `Scaffold` cu `TopAppBar` (titlu + buton Logout) și `FloatingActionButton` (adăugare).
- `LazyColumn` pentru afișarea eficientă a listei.
- Fiecare element este un `PetCard` cu nume, specie, status, locație și buton de ștergere.

### 6.6 PetEditViewModel.kt

ViewModel comun pentru adăugare și editare:
- `load(petId)` - încarcă datele dacă `petId != 0`.
- `save()` - validează și salvează.
- Păstrează `photo` pentru a nu-l pierde la editare.

### 6.7 PetEditScreen.kt

Ecranul de formular:
- Câmpuri pentru nume, specie, locație, descriere.
- `FilterChip` pentru status (Pierdut/Găsit).
- Buton de salvare.

## 7. Navigare (nav)

### AppNav.kt

Definește harta ecranelor cu `NavHost`:
- `login` - ecranul de autentificare.
- `pets` - lista de alerte.
- `edit/{id}` - formularul de adăugare/editare.

**Logica de start**: Dacă utilizatorul are token, pornește direct la `pets`; altfel, la `login`.

**Navigare**:
- După login, `popUpTo(LOGIN) { inclusive = true }` elimină login-ul din istoric.
- La logout, `popUpTo(PETS) { inclusive = true }` elimină lista din istoric.

## 8. MainActivity

Punctul de intrare al aplicației:
- Inițializează `TokenStore`.
- Setează conținutul Compose cu `PetRadarTheme` și `AppNav`.

## 9. Testare

### Pornire server

```bash
cd ionic/petradar-server
node server/server.js