package com.g6hacksprint.chamaliteraria.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.g6hacksprint.chamaliteraria.R
import com.g6hacksprint.chamaliteraria.domain.ReadingStats
import com.g6hacksprint.chamaliteraria.ui.calendar.CalendarScreen
import com.g6hacksprint.chamaliteraria.ui.screens.BibliotecaScreen
import com.g6hacksprint.chamaliteraria.ui.screens.CadastrarLivroScreen
import com.g6hacksprint.chamaliteraria.ui.screens.ManualScreen
import com.g6hacksprint.chamaliteraria.ui.screens.MinhaLeituraScreen
import com.g6hacksprint.chamaliteraria.ui.screens.PesquisaScreen
import java.time.LocalDate

private enum class Tab(val label: String, val icon: ImageVector) {
    READING("Leitura", NavIcons.Book),
    CALENDAR("Calendário", NavIcons.Calendar),
    LIBRARY("Biblioteca", NavIcons.Library)
}

private enum class Route { MAIN, REGISTER, SEARCH, NEW_BOOK }

/** Raiz do app: barra inferior com Leitura, Calendário e Biblioteca, mais as telas Registrar leitura e Novo livro. */
@Composable
fun ChamaLiterariaRoot(
    viewModel: LibraryViewModel = viewModel(),
    searchViewModel: SearchViewModel = viewModel()
) {
    val booksOrNull by viewModel.books.collectAsState()
    val logs by viewModel.logs.collectAsState()

    var tabIndex by rememberSaveable { mutableIntStateOf(0) }
    var route by rememberSaveable { mutableStateOf(Route.MAIN.name) }
    var registerBookId by rememberSaveable { mutableLongStateOf(-1L) }
    var registerError by rememberSaveable { mutableStateOf<String?>(null) }

    // Dados do livro escolhido na busca, usados para preencher o cadastro.
    var prefillTitle by rememberSaveable { mutableStateOf("") }
    var prefillAuthor by rememberSaveable { mutableStateOf("") }
    var prefillPages by rememberSaveable { mutableStateOf<Int?>(null) }
    var prefillCover by rememberSaveable { mutableStateOf<String?>(null) }

    val books = booksOrNull
    // Enquanto o banco carrega, mostra só o fundo para não piscar a tela vazia.
    if (books == null) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        return
    }

    val today = LocalDate.now()
    val current = Route.valueOf(route)

    fun goToMain() {
        route = Route.MAIN.name
        registerError = null
    }

    fun openRegister(bookId: Long) {
        registerBookId = bookId
        registerError = null
        route = Route.REGISTER.name
    }

    fun openNewBook() {
        searchViewModel.clear()
        route = Route.SEARCH.name
    }

    fun openBookForm(title: String, author: String, pages: Int?, coverUrl: String?) {
        prefillCover = coverUrl
        prefillTitle = title
        prefillAuthor = author
        prefillPages = pages
        route = Route.NEW_BOOK.name
    }

    BackHandler(enabled = current != Route.MAIN) {
        if (current == Route.NEW_BOOK) route = Route.SEARCH.name else goToMain()
    }

    when (current) {
        Route.REGISTER -> {
            val book = books.firstOrNull { it.id == registerBookId && !it.isFinished }
            if (book == null) {
                goToMain()
            } else {
                ManualScreen(
                    bookTitle = book.title,
                    totalPages = book.totalPages,
                    startPage = book.currentPage,
                    dailyGoal = book.dailyGoal,
                    currentStreak = ReadingStats.streak(logs, today),
                    flameAlreadyOnToday = ReadingStats.isFlameOn(logs, today),
                    errorMessage = registerError,
                    onSave = { newPage ->
                        viewModel.registerReading(book.id, newPage) { error ->
                            if (error == null) {
                                tabIndex = Tab.READING.ordinal
                                goToMain()
                            } else {
                                registerError = error
                            }
                        }
                    },
                    onBack = ::goToMain
                )
            }
        }

        Route.SEARCH -> PesquisaScreen(
            query = searchViewModel.query,
            searchedQuery = searchViewModel.searchedQuery,
            outcome = searchViewModel.outcome,
            loading = searchViewModel.loading,
            onQueryChange = { searchViewModel.query = it },
            onSearch = searchViewModel::search,
            onSelectBook = { book ->
                val author = if (book.author == "Autor desconhecido") "" else book.author
                openBookForm(book.title, author, book.totalPages, book.coverUrl)
            },
            onManualRegister = { openBookForm("", "", null, null) },
            onBack = ::goToMain
        )

        Route.NEW_BOOK -> CadastrarLivroScreen(
            initialTitle = prefillTitle,
            initialAuthor = prefillAuthor,
            initialPages = prefillPages,
            onSave = { title, author, pages, goal ->
                viewModel.addBook(title, author, pages, goal, prefillCover) {
                    tabIndex = Tab.LIBRARY.ordinal
                    goToMain()
                }
            },
            onBack = { route = Route.SEARCH.name }
        )

        Route.MAIN -> Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = { BrandBar(onNewBook = ::openNewBook) },
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest) {
                    Tab.entries.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = tabIndex == index,
                            onClick = { tabIndex = index },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.surfaceContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        ) { padding ->
            val modifier = Modifier.padding(padding)
            when (Tab.entries[tabIndex]) {
                Tab.READING -> MinhaLeituraScreen(
                    books = books,
                    logs = logs,
                    onRegister = ::openRegister,
                    onNewBook = ::openNewBook,
                    modifier = modifier,
                    today = today
                )

                Tab.CALENDAR -> CalendarScreen(books = books, logs = logs, modifier = modifier, today = today)
                Tab.LIBRARY -> BibliotecaScreen(
                    books = books,
                    onOpenBook = ::openRegister,
                    modifier = modifier,
                    today = today
                )
            }
        }
    }
}

/** Cabeçalho com a marca e o atalho "Novo livro". */
@Composable
private fun BrandBar(onNewBook: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Image(
                painter = painterResource(R.drawable.ic_logo),
                contentDescription = "Logo Chama Literária",
                modifier = Modifier.height(30.dp),
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
            )
            Text(
                text = "Chama Literária",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        OutlinedButton(onClick = onNewBook) {
            Text("+ Novo livro", style = MaterialTheme.typography.labelMedium)
        }
    }
}