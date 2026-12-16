# PetRadar 

Aplicație Android nativă pentru gestionarea alertelor de animale pierdute sau găsite. Proiectul reprezintă portarea aplicației web (Ionic) într-o aplicație mobilă nativă folosind **Kotlin** și **Jetpack Compose**.

## Funcționalități

- **Autentificare**: Login cu utilizator și parolă, cu păstrarea sesiunii (token JWT salvat local).
- **Listă alerte**: Afișarea alertelor existente, cu posibilitatea de a adăuga, edita sau șterge.
- **Gestionare alerte**: Formular pentru adăugarea/editarea detaliilor unui animal (nume, specie, locație, status).
- **Persistență**: Token-ul este salvat în `SharedPreferences`, astfel încât utilizatorul rămâne logat după închiderea aplicației.

## Tehnologii folosite

- **Limbaj**: Kotlin
- **UI**: Jetpack Compose (Material 3)
- **Arhitectură**: MVVM (Model-View-ViewModel)
- **Rețea**: Retrofit + OkHttp + Gson
- **Navigare**: Navigation Compose
- **Stocare locală**: SharedPreferences (pentru token)

## Cerințe preliminare

- **Android Studio** (versiunea Ladybug sau mai recentă)
- **JDK 17** sau mai recent
- **Serverul local** (Node.js) care rulează pe `http://localhost:3000` (sau `http://10.0.2.2:3000` din emulator)

## Cum se rulează

1. **Pornește serverul local**:
   ```bash
   cd ionic/petradar-server
   npm install   
   node server/server.js
   
   Verifică în browser că http://localhost:3000/api/ping returnează {"ok":true}.

2. **Deschide proiectul în Android Studio și așteaptă sincronizarea Gradle.**

3. **Selectează un emulator (ex. Pixel 6 API 35) din bara de sus.**

4. **Apasă butonul Run ▶ (sau Shift+F10).**

5. **Autentifică-te cu utilizatorul ana și parola 1234.**

## Structura proiect
```
com.example.petradar/
├── core/              # Componente comune (TokenStore, ApiClient, Errors)
├── auth/              # Autentificare (data, ui)
│   ├── data/          # AuthApi, AuthRepository
│   └── ui/            # LoginViewModel, LoginScreen
├── pets/              # Gestionare animale (data, ui)
│   ├── data/          # Pet, PetApi, PetRepository
│   └── ui/            # PetListViewModel, PetListScreen, PetEditViewModel, PetEditScreen
├── nav/               # Navigare (AppNav)
└── MainActivity.kt    # Punctul de intrare
```

## Note
Aplicația folosește http://10.0.2.2:3000/ pentru a accesa serverul local din emulator. Pe un telefon real, înlocuiește cu IP-ul calculatorului din rețeaua Wi-Fi.

Token-ul JWT expiră după 2 ore; la expirare, utilizatorul este redirecționat automat la login.