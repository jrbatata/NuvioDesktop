package com.nuvio.app.features.persondiscovery

data class PersonSearchHit(
    val id: Int,
    val name: String,
    val knownForDepartment: String? = null,
    val popularity: Double = 0.0,
)