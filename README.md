# MacroSuper - Activitat 06 (Menú i Llista)

## 1. Pantalla inicial (Splash Screen)
Hem creat una activitat inicial (`SplashActivity`) configurada com a pantalla d'arrencada al `AndroidManifest.xml`. Mostra el logotip vectorial de l'aplicació al centre amb una animació d'aparició i escalat (canviant `alpha`, `scaleX` i `scaleY`). Passats 3 segons, utilitzem un `Handler` per navegar automàticament a la pantalla següent i tanquem l'activitat amb `finish()` perquè l'usuari no hi pugui tornar enrere.

## 2. Menús de navegació
Per moure'ns per l'aplicació hem combinat dos tipus de navegació:

* **Navegació entre pantalles principals (Menú inferior i lateral):** Hem implementat un *Bottom Navigation* i un *Navigation Drawer* (desplegable des de la barra superior) vinculats a diferents `Fragments` (`Llista`, `Preferències` i `Perfil`). D'aquesta manera, l'usuari pot canviar de secció fàcilment des de qualsevol punt.
* **Navegació d'accés (Login i Registre):** A les pantalles d'inici de sessió i registre fem servir `Intent` i `setOnClickListener` als botons per passar d'una activitat a una altra (entrar amb compte, accedir com a convidat o anar al registre), amb comprovacions bàsiques amb `if` per validar camps buits o contrasenyes coincidents.

## 3. Llista dinàmica (RecyclerView, Adapter i ViewHolder)
Per mostrar els productes de prova fem servir un `RecyclerView` dins del `HomeFragment`, que treballa amb la *data class* `Producto` i la classe `ProductoAdapter`:

* **`ProductoViewHolder`:** Guarda les referències als elements visuals de cada targeta (`item_producto.xml`), com el nom del producte, el preu, les proteïnes, les calories i els botons d'editar i esborrar. Això evita que l'app hagi de buscar les vistes constantment i millora el rendiment.
* **`ProductoAdapter`:** S'encarrega de gestionar la llista de dades. Crea el disseny de cada fila amb `onCreateViewHolder`, omple cada targeta amb la seva informació a `onBindViewHolder` i indica quants elements hi ha amb `getItemCount`.
* **Events programats:** Hem programat la interacció dels botons **Editar** i **Esborrar** dins l'`Adapter`, i el botó flotant **Afegir (`+`)** al `HomeFragment`. De moment, totes tres accions mostren un avís immediat a l'usuari amb un `Toast` i deixen un registre al `Logcat` per verificar-ne el funcionament.

## 4. Usabilitat i Accessibilitat
Durant el desenvolupament hem aplicat diverses mesures per fer l'aplicació més còmoda i accessible:

* **Mida tàctil adequada:** Els botons i camps interactius tenen una alçada mínima de `48dp` (`android:minHeight="48dp"`) per facilitar-ne la pulsació a persones amb dificultats motrius o poca precisió.
* **Descripcions per a lectors de pantalla:** Hem afegit l'atribut `android:contentDescription` als elements gràfics i botons sense text (com el logotip del Splash Screen i el botó flotant `+`).
* **Alt contrast visual:** Utilitzem un tema fosc combinat amb textos blancs i colors destacats (verd i taronja) per garantir una lectura clara.
* **Feedback immediat i navegació simple:** Els *sliders* de proteïnes i calories actualitzen el seu valor numèric en temps real en moure'ls, els botons d'acció responen amb missatges `Toast` i l'usuari pot arribar a qualsevol secció principal en un sol clic des del menú.



# MacroSuper - Activitat 07.1 (ViewModel i Observabilitat)

## 1. Objectiu i arquitectura MVVM
En aquesta pràctica hem refactoritzat les pantalles d'accés de l'aplicació (**Login** i **Registre**) aplicant el patró d'arquitectura **MVVM (Model - View - ViewModel)**. 

L'objectiu principal és separar la interfície gràfica de la lògica de negoci i validació:
* **View (`LoginActivity` i `RegisterActivity`):** S'encarrega únicament de capturar el que escriu l'usuari als `EditText` i mostrar els missatges d'error o navegar a la pantalla següent. No conté regles de validació.
* **ViewModel (`LoginViewModel` i `RegisterViewModel`):** Emmagatzema l'estat de la pantalla i executa totes les comprovacions de format. A més, sobreviu als canvis de configuració del dispositiu (com girar la pantalla) sense perdre els missatges d'error actius.

## 2. Implementació de l'observabilitat amb `LiveData`
Per comunicar el `ViewModel` amb l'`Activity` de manera reactiva i segura respecte al cicle de vida, hem utilitzat `LiveData`:
* Dins de cada `ViewModel` definim variables privades de tipus `MutableLiveData` (per exemple, `_errorEmail` o `_registroExitoso`) que només es poden modificar des de dins de la pròpia classe.
* Exposem versions públiques de només lectura de tipus `LiveData` perquè l'`Activity` no pugui alterar l'estat directament.
* A les `Activity`, instanciem el `ViewModel` mitjançant `by viewModels()` i fem servir el mètode `.observe(this)` per escoltar qualsevol canvi. Quan un error deixa de ser `null`, s'assigna automàticament a la propietat `etCampo.error` per mostrar l'avís visual a l'usuari.

## 3. Detall de les pantalles implementades

### Pantalla d'Inici de Sessió (`LoginActivity` + `LoginViewModel`)
Quan l'usuari prem el botó d'iniciar sessió, l'`Activity` delega les dades a la funció `validarLogin(email, pass)` del `LoginViewModel`, que comprova:
* **Correu electrònic:** Que no estigui en blanc (`isBlank()`) i que compleixi el patró estàndard d'email (`Patterns.EMAIL_ADDRESS`).
* **Contrasenya:** Que tingui una longitud mínima de 6 caràcters.
* **Resultat:** Si ambdues validacions són correctes, `loginExitoso` passa a `true`, l'`Activity` mostra un `Toast` de confirmació i navega cap a la pantalla principal.

### Pantalla de Registre (`RegisterActivity` + `RegisterViewModel`)
En el formulari de creació de compte, `RegisterActivity` envia els quatre camps principals a la funció `validarRegistro(username, email, pass, confirmPass)` del `RegisterViewModel`:
* **Nom d'usuari:** Verifica que el camp no estigui buit.
* **Correu electrònic:** Verifica que no estigui buit i que tingui format vàlid (`@` i domini).
* **Contrasenya:** Comprova que tingui un mínim de 6 caràcters.
* **Confirmació de contrasenya:** Verifica que no estigui buida i que coincideixi exactament amb la primera contrasenya introduïda (`pass == confirmPass`).
* **Resultat:** Quan tots els observadors d'error queden a `null`, `registroExitoso` emet `true`, s'informa l'usuari mitjançant un `Toast` i s'accedeix a la pantalla principal de l'aplicació.

## 4. Millores prèvies d'estructura i qualitat (Correcció ACT06)
Abans d'integrar MVVM, s'han resolt els punts pendents de l'activitat anterior:
* **Llista dinàmica real:** `ProductoAdapter` treballa ara amb una `MutableList<Producto>` permetent afegir, modificar i eliminar productes en temps real, connectant el botó d'edició amb `EditItemActivity` mitjançant `ActivityResultLauncher`.
* **Navegació i recursos:** S'ha eliminat el *Navigation Drawer* innecessari, s'ha migrat a l'API oficial `androidx.core:core-splashscreen`, s'ha creat un layout propi per a `PreferencesFragment` i s'han extret els textos literals a `strings.xml` afegint etiquetes accessibles `contentDescription`.
