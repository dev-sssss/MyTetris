package com.sssss.mytetris

enum class Tetromino(val colorCode: Int, val shapes: List<List<List<Int>>>) {
    I(
        colorCode = 1,
        shapes = listOf(
            listOf(listOf(0,0,0,0), listOf(1,1,1,1), listOf(0,0,0,0), listOf(0,0,0,0)),
            listOf(listOf(0,1,0,0), listOf(0,1,0,0), listOf(0,1,0,0), listOf(0,1,0,0)),
            listOf(listOf(0,0,0,0), listOf(0,0,0,0), listOf(1,1,1,1), listOf(0,0,0,0)),
            listOf(listOf(0,0,1,0), listOf(0,0,1,0), listOf(0,0,1,0), listOf(0,0,1,0)),
        )
    ),
    J(
        colorCode = 2,
        shapes = listOf(
            listOf(listOf(1,0,0), listOf(1,1,1), listOf(0,0,0)),
            listOf(listOf(0,1,1), listOf(0,1,0), listOf(0,1,0)),
            listOf(listOf(0,0,0), listOf(1,1,1), listOf(0,0,1)),
            listOf(listOf(0,1,0), listOf(0,1,0), listOf(1,1,0))
        )
    ),
    L(
        colorCode = 3,
        shapes = listOf(
            listOf(listOf(0,0,1), listOf(1,1,1), listOf(0,0,0)),
            listOf(listOf(0,1,0), listOf(0,1,0), listOf(0,1,1)),
            listOf(listOf(0,0,0), listOf(1,1,1), listOf(1,0,0)),
            listOf(listOf(1,1,0), listOf(0,1,0), listOf(0,1,0))
        )
    ),
    O(
        colorCode = 4,
        shapes = listOf(
            listOf(listOf(1,1), listOf(1,1))
        )
    ),
    S(
        colorCode = 5,
        shapes = listOf(
            listOf(listOf(0,1,1), listOf(1,1,0), listOf(0,0,0)),
            listOf(listOf(0,1,0), listOf(0,1,1), listOf(0,0,1)),
            listOf(listOf(0,0,0), listOf(0,1,1), listOf(1,1,0)),
            listOf(listOf(1,0,0), listOf(1,1,0), listOf(0,1,0))
        )
    ),
    T(
        colorCode = 6,
        shapes = listOf(
            listOf(listOf(0,1,0), listOf(1,1,1), listOf(0,0,0)),
            listOf(listOf(0,1,0), listOf(0,1,1), listOf(0,1,0)),
            listOf(listOf(0,0,0), listOf(1,1,1), listOf(0,1,0)),
            listOf(listOf(0,1,0), listOf(1,1,0), listOf(0,1,0))
        )
    ),
    Z(
        colorCode = 7,
        shapes = listOf(
            listOf(listOf(1,1,0), listOf(0,1,1), listOf(0,0,0)),
            listOf(listOf(0,0,1), listOf(0,1,1), listOf(0,1,0)),
            listOf(listOf(0,0,0), listOf(1,1,0), listOf(0,1,1)),
            listOf(listOf(0,1,0), listOf(1,1,0), listOf(1,0,0))
        )
    )
}
