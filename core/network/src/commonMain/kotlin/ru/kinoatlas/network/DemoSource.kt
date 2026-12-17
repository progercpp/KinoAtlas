package ru.kinoatlas.network

import ru.kinoatlas.domain.*

class DemoSource : MovieSource {
    private val films = listOf(
        Movie(258687, "Интерстеллар", "Interstellar", 2014, 8.7, "фантастика", "США", "Пилот ищет новый дом для людей за пределами Солнечной системы."),
        Movie(370, "Унесённые призраками", "Sen to Chihiro no kamikakushi", 2001, 8.5, "аниме", "Япония", "Тихиро попадает в город духов."),
        Movie(683999, "Гранд Будапешт", "The Grand Budapest Hotel", 2014, 7.9, "комедия", "США", "История консьержа и его молодого напарника."),
    )

    override suspend fun catalog(page: Int) = MoviePage(films, 1, 1)
    override suspend fun details(id: Int) = films.first { it.id == id }
}
