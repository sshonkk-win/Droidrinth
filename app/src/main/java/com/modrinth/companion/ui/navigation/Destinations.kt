package com.modrinth.companion.ui.navigation

sealed class Destination(val route: String) {
    data object Search : Destination("search")
    data object Collections : Destination("collections")
    data object Profile : Destination("profile")
    data object Login : Destination("login")

    data object ProjectDetail : Destination("project/{projectId}") {
        fun createRoute(projectId: String) = "project/$projectId"
    }

    data object CollectionDetail : Destination("collection/{collectionId}") {
        fun createRoute(collectionId: String) = "collection/$collectionId"
    }
}
