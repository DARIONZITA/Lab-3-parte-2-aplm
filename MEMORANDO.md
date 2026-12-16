# Memorando

**Aplicações Móveis, 2026/2027**

**De:** [Nome do(a) estudante]  
**Nº de Matrícula:** [__________]  
**Assunto:** Laboratório 3 – Parte 2: Jetpack Compose, Navegação & MVVM  
**Data:** 17/12/2026  

---

## 1. Introdução

O presente trabalho teve como objectivo explorar o desenvolvimento de aplicações Android modernas utilizando **Jetpack Compose** para construção declarativa da interface, **Jetpack Navigation (Navigation Compose)** para gestão do fluxo entre ecrãs e o padrão arquitectural **MVVM (Model-View-ViewModel)** para separação de responsabilidades.

O laboratório foi dividido em três exercícios: (1) construção de uma calculadora simples em Compose com gestão de estado; (2) implementação de navegação entre múltiplos ecrãs com passagem de argumentos; e (3) desenvolvimento de uma aplicação de notas baseada em MVVM, com `ViewModel`, `StateFlow` e repositório em memória.

**Restrições/observações:** o desenvolvimento foi realizado no Android Studio, com projetos Gradle/Kotlin (Compose Material 3). Os projectos foram testados em emulador/dispositivo Android (inserir captura de ecrã da execução). A gestão de dependências seguiu as versões indicadas no enunciado (Navigation `2.9.8`, Lifecycle `2.10.0` no exercício de MVVM).

## 2. Experiências Realizadas

### 2.1. Exercício 1 – Introdução ao Jetpack Compose (Calculadora)

Foi criado o projecto `lab3p2` (pacote `ao.co.isptec.aplm.lab3p2`). A UI foi implementada com dois `OutlinedTextField` para os valores A e B, quatro botões (`+`, `-`, `*`, `/`) e um `Text` para o resultado. Para gestão de estado foi utilizado um `ViewModel` (`CalculatorViewModel`) expondo um `StateFlow<CalculatorUiState>`, observado na UI com `collectAsStateWithLifecycle()` — o que garante estado reactivo e sobrevivência a recomposições/configuration changes.

**Estrutura principal (Ex. 1):**

```text
lab3p2/app/src/main/java/ao/co/isptec/aplm/lab3p2/
├── MainActivity.kt
└── ui/calculator/
    ├── CalculatorScreen.kt
    ├── CalculatorUiState.kt
    └── CalculatorViewModel.kt
```

**Trecho relevante (lógica de cálculo e validação):**

```kotlin
fun calculate(operation: String) {
    val a = _uiState.value.a.toDoubleOrNull() ?: 0.0
    val b = _uiState.value.b.toDoubleOrNull() ?: 0.0
    val result = when (operation) {
        "+" -> a + b
        "-" -> a - b
        "*" -> a * b
        "/" -> if (b != 0.0) a / b else Double.NaN
        else -> 0.0
    }
    _uiState.value = _uiState.value.copy(result = result.toString())
}
```

**Validações:** entradas vazias/inválidas são tratadas com `toDoubleOrNull() ?: 0.0`; divisão por zero devolve `NaN` (evitando crash). Os campos usam `KeyboardType.Number` e `ImeAction` adequado.

*Figura 1 – Captura de ecrã da calculadora (inserir imagem em `img/ex1_calculadora.png`).*

### 2.2. Exercício 2 – Navegação com Jetpack Compose

Foi criado o projecto `lab3p2navegation` (pacote `ao.co.isptec.aplm.lab3p2_navegation`). Implementou-se navegação com `NavHost`/`rememberNavController()` e rotas tipadas numa `sealed class Screen`. Foram criadas três telas: **Home**, **Detail** e **Settings**.

- **HomeScreen:** apresenta mensagem de boas-vindas e uma lista de 5 itens (título, descrição e ID). Cada item é clicável e navega para o detalhe passando o `itemId`; a TopAppBar inclui acção para Definições.
- **DetailScreen:** recebe `itemId` via `navArgument(IntType)`, mostra detalhes do item e inclui botão de voltar (`popBackStack()`).
- **SettingsScreen:** contém 3 definições configuráveis (Dark Theme, Enable Notifications via `Switch`; Language via `RadioButton` para Português/English/Español) e botão "Save Settings" que navega para Home limpando a pilha (`popUpTo(Home) { inclusive = true }`).

**Definição de rotas:**

```kotlin
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Detail : Screen("detail/{itemId}") {
        fun createRoute(itemId: Int) = "detail/$itemId"
    }
    object Settings : Screen("settings")
}
```

**Passagem de argumento e registo do destino:**

```kotlin
composable(
    route = Screen.Detail.route,
    arguments = listOf(navArgument("itemId") { type = NavType.IntType })
) { backStackEntry ->
    val itemId = backStackEntry.arguments?.getInt("itemId") ?: -1
    DetailScreen(itemId = itemId, onBackClick = { navController.popBackStack() })
}
```

*Figura 2 – HomeScreen (lista de itens). Figura 3 – DetailScreen (detalhe com ID). Figura 4 – SettingsScreen (definições). (inserir imagens em `img/`).*

### 2.3. Exercício 3 – MVVM (Aplicação de Notas)

Foi criado o projecto `lab3p2mvvm` (pacote `ao.co.isptec.aplm.lab3p2_mvvm`), seguindo a estrutura proposta no enunciado.

**Estrutura do projecto (Ex. 3):**

```text
app/src/main/java/ao/co/isptec/aplm/lab3p2_mvvm/
├── data/
│   ├── model/Note.kt
│   └── repository/NoteRepository.kt
├── ui/
│   ├── components/ (NoteItem.kt, NoteInput.kt)
│   ├── screens/NotesScreen.kt
│   └── theme/ (Color.kt, Theme.kt, Type.kt)
├── viewmodel/NotesViewModel.kt
└── MainActivity.kt
```

**Model:** `Note` é uma `data class` com `id` (UUID), `title`, `content` e `timestamp`. `NoteRepository` mantém a lista em memória com `MutableStateFlow<List<Note>>` e expõe `Flow` imutável (`asStateFlow()`), com operações `addNote` e `deleteNote` usando `update {}` (actualização atómica).

**ViewModel:** `NotesViewModel` expõe `notes` como `StateFlow` (via `stateIn` no `viewModelScope`, `WhileSubscribed(5000)`), e os campos de entrada (`noteTitle`, `noteContent`) como `MutableStateFlow`/`StateFlow`. A função `saveNote()` valida entradas vazias, cria a `Note`, persiste no repositório e limpa os campos.

**View (Compose):** `NotesScreen` recolhe estado com `collectAsState()` e delega eventos ao ViewModel (`updateNoteTitle`, `updateNoteContent`, `saveNote`, `deleteNote`). `NoteInput` contém os `OutlinedTextField` e o botão de adicionar; `NoteItem` apresenta título, conteúdo, data formatada e acção de remoção. A lista é renderizada com `LazyColumn` + `items(key = { it.id })`.

*Figura 5 – Ecrã de notas (adição/listagem/remoção). (inserir imagem em `img/ex3_notes.png`).*

## 3. Desafios

### 3.1. Desenho da interface móvel (Wireframe)

**Exercício 1 (Calculadora):**
```text
+----------------------------------+
|          Calculadora             |
|  [ Value A  _____________ ]      |
|  [ Value B  _____________ ]      |
|   [ + ] [ - ] [ * ] [ / ]       |
|   Result: <valor>                |
+----------------------------------+
```

**Exercício 2 (Navegação):**
```text
Home                         Detail (itemId)
+----------------------+     +----------------------+
| My App        [*]    |     | <- Item Details      |
| Welcome...           | --> | Item N               |
| > Item 1  (desc)     |     | Details for Item N   |
| > Item 2  (desc)     |     | [ Go Back ]          |
| > Item 3  (desc)     |     +----------------------+
| > Item 4  (desc)     |
| > Item 5  (desc)     |     Settings
+----------------------+     +----------------------+
                             | <- Settings          |
                             | Dark Theme      [ ]  |
                             | Notifications   [x]  |
                             | Language (o) PT EN ES|
                             | [ Save Settings ]    |
                             +----------------------+
```

**Exercício 3 (Notas / MVVM):**
```text
+----------------------------------+
|  [ Title  ________________ ]     |
|  [ Note   ________________ ]     |
|  [ Note   ________________ ]     |
|                 [ + Add Note ]   |
|  --------------------------------|
|  | Title        [del]          | |
|  | Content...                  | |
|  | Date                        | |
|  --------------------------------|
|  | ...                         | |
+----------------------------------+
```

O fluxo do Ex. 2 segue uma navegação hierárquica simples (Home -> Detail/Settings) com retorno pela back stack; o botão "Save Settings" faz pop até à Home. No Ex. 3, a UI é reactiva: qualquer alteração no `StateFlow` do ViewModel recompõe automaticamente a lista.

### 3.2. Detalhes de implementação

- **Arquitectura:** Ex. 1 usa Compose + ViewModel (estado unidirecional via `UiState`). Ex. 2 usa Navigation Compose com rotas seladas e callbacks de navegação desacoplados dos composables. Ex. 3 aplica MVVM completo (Model/Repository/ViewModel/View) com `StateFlow`.
- **Gestão de estado:** `remember`/`mutableStateOf`/`rememberSaveable` (settings) e `StateFlow` + `collectAsState()`/`collectAsStateWithLifecycle()` para estado exposto pelo ViewModel.
- **Navegação:** `NavHost` com `startDestination = home`; argumentos tipados (`NavType.IntType`); retorno com `popBackStack()`; limpeza de pilha com `popUpTo`.
- **Dados (Ex. 3):** repositório em memória (sem persistência em disco/Room), adequado ao objectivo didáctico; IDs gerados com `UUID`.
- **Build/execução:** abrir cada pasta de projecto no Android Studio, sincronizar Gradle, e executar (`Run > Run 'app'`) num emulador ou dispositivo físico (API compatível com o `minSdk` do projecto).

## 4. Referências Bibliográficas

- Documentação oficial Jetpack Compose — https://developer.android.com/jetpack/compose
- Navigation with Compose — https://developer.android.com/develop/ui/compose/navigation
- Guide to app architecture (MVVM) — https://developer.android.com/topic/architecture
- ViewModel e StateFlow — https://developer.android.com/topic/libraries/architecture/viewmodel
- State and Jetpack Compose — https://developer.android.com/develop/ui/compose/state
- Material 3 para Compose — https://developer.android.com/develop/ui/compose/designsystems/material3
- Enunciado do Laboratório 3 - Parte 2 (APLM, 2026/2027).

## 5. Repositório GitHub

Repositório: https://github.com/DARIONZITA/Lab-3-parte-2-aplm.git

Convite de colaborador enviado ao utilizador GitHub: `joaojdacosta`.

Comandos utilizados para publicação (executados na pasta `lab3`):

```bash
git init
git add .
git commit -m "Lab 3 Parte 2 - Jetpack Compose, Navegação e MVVM"
git remote add origin https://github.com/DARIONZITA/Lab-3-parte-2-aplm.git
git branch -M main
git push -u origin main
```
