package com.nuvio.app.features.persondiscovery

import kotlin.test.Test
import kotlin.test.assertEquals

class CastPersonResolverTest {

    @Test
    fun picksExactNameMatchForHailee() {
        val id = CastPersonResolver.pickBestSearchMatch(
            query = "Hailee Steinfeld",
            results = listOf(
                PersonSearchHit(id = 1, name = "Hailee Steinfeld", knownForDepartment = "Acting", popularity = 50.0),
                PersonSearchHit(id = 2, name = "Hailee Other", knownForDepartment = "Acting", popularity = 80.0),
            ),
            preferCrewDepartment = false,
        )
        assertEquals(1, id)
    }

    @Test
    fun prefersActingDepartmentForCastClicks() {
        val id = CastPersonResolver.pickBestSearchMatch(
            query = "Jeremy Renner",
            results = listOf(
                PersonSearchHit(id = 10, name = "Jeremy Renner", knownForDepartment = "Acting", popularity = 40.0),
                PersonSearchHit(id = 11, name = "Jeremy Renner", knownForDepartment = "Directing", popularity = 45.0),
            ),
            preferCrewDepartment = false,
        )
        assertEquals(10, id)
    }
}