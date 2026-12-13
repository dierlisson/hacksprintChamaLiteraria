<div align="center">

# 📖 Chama Literária

**Quando vou terminar este livro?**

<img width="70%" alt="capa-06-quando-vou-terminar" src="https://github.com/user-attachments/assets/1cc8a688-c6be-4c67-88c6-c7d4556745d1" />

App Android da **Equipe 6** na HackSprint Nova Era Tech 2026

![Android 7.0+](https://img.shields.io/badge/Android-7.0%2B-3DDC84) ![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF) ![Offline](https://img.shields.io/badge/funciona-offline-972B19)

[▶️ Vídeo](#-vídeo) · [Telas](#-telas) · [Funcionalidades](#-funcionalidades) · [Como rodar](#-como-rodar) · [Equipe](#-equipe-6)

</div>

Você escolhe quantas páginas quer ler por dia e registra onde parou. A cada leitura, a previsão de término acompanha o seu avanço, e uma chama marca quantos dias seguidos você dedicou aos livros. 🔥

## ▶️ Vídeo

[![Assista à demonstração no YouTube](docs/thumbnail.png)](https://youtu.be/xVqUlRCoHjQ)

## 📱 Telas

| Busca | Leitura | Registrar |
| :---: | :---: | :---: |
| <img src="docs/capturas/5-busca.png" width="240" alt="Resultados da busca com capas"> | <img src="docs/capturas/1-leitura.png" width="240" alt="Tela de leitura com a chama"> | <img src="docs/capturas/2-registrar.png" width="240" alt="Registro de leitura"> |

| Calendário | Biblioteca |
| :---: | :---: |
| <img src="docs/capturas/3-calendario.png" width="240" alt="Calendário da chama"> | <img src="docs/capturas/4-biblioteca.png" width="240" alt="Biblioteca com capas"> |

## ✨ Funcionalidades

| | O que faz |
| --- | --- |
| 🔎 **Busca de livros** | Pesquisa no Google Books, com capa e número de páginas, e preenche o cadastro |
| ✍️ **Cadastro manual** | Funciona sem internet; pede o total de páginas quando a busca não informa |
| 🎯 **Meta diária** | Quantas páginas você quer ler por dia, para cada livro |
| 📝 **Registro de leitura** | "Li tantas páginas" ou "parei na página", vendo o impacto antes de salvar |
| 📅 **Previsão de término** | Páginas restantes divididas pela meta: 55 páginas a 10 por dia são 6 dias |
| 🔥 **Chama** | Acende com 5 páginas no dia, somando todos os livros, e conta os dias seguidos |
| 📚 **Biblioteca** | Filtros Todos, Lendo e Concluídos, busca local e progresso de cada livro |

Cadastro, registros, calendário e biblioteca funcionam **sem internet** e continuam salvos ao fechar o app. Só a busca e o primeiro carregamento das capas precisam de conexão.

## 🚀 Como rodar

Requisitos: Android Studio recente (o projeto usa o Android Gradle Plugin 9.4.1), SDK Android 37 e um aparelho ou emulador com Android 7.0 (API 24) ou superior.

1. Clone o repositório e abra a pasta no Android Studio.
2. **Para testar a busca, você precisa da sua própria chave da API do Google Books.** Crie uma chave da [Books API](https://console.cloud.google.com/apis/library/books.googleapis.com) e acrescente ao arquivo `local.properties`, na raiz do projeto:
   ```
   BOOKS_API_KEY=sua_chave
   ```
   Esse arquivo não vai para o Git. Sem a chave o app funciona, mas a busca responde que o limite de uso foi atingido.
3. Rode pelo botão **Run** do Android Studio.

### Gerar o APK

```
./gradlew testDebugUnitTest assembleRelease
```

O arquivo sai em `app/build/outputs/apk/release/app-release.apk`. Ele é assinado com a chave de debug, adequada só para demonstração, e leva a chave da Books API dentro dele.

## 🧱 Por dentro

**Tecnologias:** Kotlin, Jetpack Compose, Material 3, Room, Coil, Google Books API e JUnit.

```
app/src/main/java/com/g6hacksprint/chamaliteraria/
├── data/     banco de dados (Room) e cliente do Google Books
├── domain/   regras da chama, da previsão e da validação
└── ui/       telas, componentes, calendário e tema
```

**Testes:** os testes automáticos cobrem previsão, chama, virada de mês e de ano, limites de validação e o cliente da busca. O roteiro manual está em [docs/testes-manuais.md](docs/testes-manuais.md).

## 🚧 Limitações conhecidas

- Não há edição nem exclusão de livros e registros.
- Livros cadastrados manualmente, ou sem capa no Google Books, mostram a inicial do título.
- As telas de meta anual e de resultados com dados de exemplo estão no código, mas fora da navegação.

## 👥 Equipe 6

| Integrante | Contribuições |
| --- | --- |
| Dierlisson Santos Justiniano | Tema e fontes, banco de dados (Room), regras da chama e da previsão, navegação, cliente do Google Books, ícones e abertura, integração da busca com o cadastro, ajustes finais e testes |
| Fábio Oliveira | Primeiras versões de quatro telas, tela de pesquisa com estados de carregando, vazio e erro, testes de validação |
| Francisco Cleonis Costa de Souza | Primeiras versões da grade mensal do calendário |
| Isabela Viana Miléo | Cartão de livro compartilhado com a inicial do título, estado de biblioteca vazia e ajustes de textos |

