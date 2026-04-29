package com.kenyancharades.domain.model

import java.util.UUID

data class Team(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val color: Long,           // color hex int, e.g. 0xFFBF0000
    var score: Int = 0
)