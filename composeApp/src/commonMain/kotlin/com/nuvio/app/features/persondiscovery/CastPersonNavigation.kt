package com.nuvio.app.features.persondiscovery

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.nuvio.app.core.ui.NuvioToastController
import com.nuvio.app.features.details.MetaPerson
import com.nuvio.app.features.details.MetaDetails
import com.nuvio.app.features.details.primaryReleaseYear
import com.nuvio.app.navigation.NuvioNavigator
import com.nuvio.app.navigation.PersonDetailRoute
import kotlinx.coroutines.launch
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.person_resolving_filmography
import nuvio.composeapp.generated.resources.tmdb_sources_person_not_found
import org.jetbrains.compose.resources.stringResource

internal fun isCrewRole(
    role: String?,
    directorRole: String,
    writerRole: String,
    creatorRole: String,
): Boolean {
    val r = role?.trim().orEmpty()
    if (r.isEmpty()) return false
    return r.equals("Director", ignoreCase = true) ||
        r.equals(directorRole, ignoreCase = true) ||
        r.equals("Writer", ignoreCase = true) ||
        r.equals(writerRole, ignoreCase = true) ||
        r.equals("Creator", ignoreCase = true) ||
        r.equals(creatorRole, ignoreCase = true)
}

@Composable
internal fun rememberCastPersonClickHandler(
    navController: NuvioNavigator,
    contextMeta: MetaDetails?,
    directorRole: String,
    writerRole: String,
    creatorRole: String,
): (MetaPerson, String?) -> Unit {
    val scope = rememberCoroutineScope()
    val resolvingLabel = stringResource(Res.string.person_resolving_filmography)
    val notFoundLabel = stringResource(Res.string.tmdb_sources_person_not_found)
    val releaseYear = contextMeta?.primaryReleaseYear()

    return remember(navController, contextMeta?.id, releaseYear, directorRole, writerRole, creatorRole) {
        { person, avatarTransitionKey ->
            val preferCrew = isCrewRole(person.role, directorRole, writerRole, creatorRole)
            val existingId = person.tmdbId?.takeIf { it > 0 }
            if (existingId != null) {
                navController.navigate(
                    PersonDetailRoute(
                        personId = existingId,
                        personName = person.name,
                        personPhoto = person.photo,
                        castAvatarTransitionKey = avatarTransitionKey,
                        preferCrew = preferCrew,
                    ),
                )
            } else {
            scope.launch {
                NuvioToastController.show(resolvingLabel)
                val resolvedId = CastPersonResolver.resolveTmdbPersonId(
                    name = person.name,
                    releaseYear = releaseYear,
                    preferCrewDepartment = preferCrew,
                )
                if (resolvedId == null) {
                    NuvioToastController.show(notFoundLabel)
                    return@launch
                }
                navController.navigate(
                    PersonDetailRoute(
                        personId = resolvedId,
                        personName = person.name,
                        personPhoto = person.photo,
                        castAvatarTransitionKey = avatarTransitionKey,
                        preferCrew = preferCrew,
                    ),
                )
            }
            }
        }
    }
}