package com.g6hacksprint.chamaliteraria.domain

/** Valida o cadastro de livro. Devolve a mensagem de erro, ou null se estiver tudo certo. */
fun validateNewBook(title: String, totalPages: Int?, dailyGoal: Int?): String? = when {
    title.isBlank() -> "Informe o título do livro."
    totalPages == null || totalPages <= 0 -> "Informe o total de páginas (maior que zero)."
    totalPages > 10000 -> "O total de páginas parece alto demais. Confira o valor."
    dailyGoal == null || dailyGoal <= 0 -> "Informe uma meta diária maior que zero."
    dailyGoal > totalPages -> "A meta diária não pode passar do total de páginas."
    else -> null
}

/** Valida a nova página de um registro de leitura. */
fun validateNewPage(newPage: Int, currentPage: Int, totalPages: Int): String? = when {
    newPage < 0 -> "A página não pode ser negativa."
    newPage <= currentPage -> "Informe uma página maior que a atual (página $currentPage)."
    newPage > totalPages -> "O livro tem só $totalPages páginas."
    else -> null
}
