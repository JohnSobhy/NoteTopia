package com.john_halaka.noteTopia.navigation

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Delete
import com.composables.icons.materialicons.filled.Lock
import notetopia.shared.generated.resources.Res
import notetopia.shared.generated.resources.deleted
import notetopia.shared.generated.resources.favorites
import notetopia.shared.generated.resources.locked_notes
import notetopia.shared.generated.resources.notes
import notetopia.shared.generated.resources.todo_list
import notetopia.shared.generated.resources.unselected_fav
import notetopia.shared.generated.resources.unselected_note
import notetopia.shared.generated.resources.unselected_todo
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.reflect.KClass

sealed interface DrawerIcon {
    data class Vector(val imageVector: ImageVector) : DrawerIcon
    data class Drawable(val resource: DrawableResource) : DrawerIcon
}

data class DrawerItem(
    val label: String,
    val icon: DrawerIcon,
    val routeKClass: KClass<out Any>,
    val onClick: () -> Unit,
)

@Composable
fun AppDrawerContent(
    currentDestination: NavDestination?,
    onNavigate: (DrawerDestination) -> Unit,
) {
    val items = buildDrawerItems(onNavigate)

    ModalDrawerSheet {
        Spacer(Modifier.height(16.dp))
        items.forEach { item ->
            val selected = currentDestination?.hasRoute(item.routeKClass) == true
            NavigationDrawerItem(
                label = { Text(item.label) },
                selected = selected,
                onClick = item.onClick,
                icon = {
                    DrawerIcon(item.icon, item.label)
                },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
            )
        }
    }
}

@Composable
private fun DrawerIcon(icon: DrawerIcon, contentDescription: String) {
    when (icon) {
        is DrawerIcon.Vector -> Icon(
            imageVector = icon.imageVector,
            contentDescription = contentDescription,
        )
        is DrawerIcon.Drawable -> Icon(
            painter = painterResource(icon.resource),
            contentDescription = contentDescription,
            tint = Color.Unspecified,
        )
    }
}

@Composable
private fun buildDrawerItems(onNavigate: (DrawerDestination) -> Unit): List<DrawerItem> = listOf(
    DrawerItem(
        label = stringResource(Res.string.notes),
        icon = DrawerIcon.Drawable(Res.drawable.unselected_note),
        routeKClass = NoteListRoute::class,
        onClick = { onNavigate(DrawerDestination.Notes) },
    ),
    DrawerItem(
        label = stringResource(Res.string.todo_list),
        icon = DrawerIcon.Drawable(Res.drawable.unselected_todo),
        routeKClass = TodoListRoute::class,
        onClick = { onNavigate(DrawerDestination.TodoList) },
    ),
    DrawerItem(
        label = stringResource(Res.string.favorites),
        icon = DrawerIcon.Drawable(Res.drawable.unselected_fav),
        routeKClass = FavNotesRoute::class,
        onClick = { onNavigate(DrawerDestination.Favorites) },
    ),
    DrawerItem(
        label = stringResource(Res.string.deleted),
        icon = DrawerIcon.Vector(MaterialIcons.Filled.Delete),
        routeKClass = DeletedNotesRoute::class,
        onClick = { onNavigate(DrawerDestination.Deleted) },
    ),
    DrawerItem(
        label = stringResource(Res.string.locked_notes),
        icon = DrawerIcon.Vector(MaterialIcons.Filled.Lock),
        routeKClass = LockedNotesRoute::class,
        onClick = { onNavigate(DrawerDestination.Locked) },
    ),
)

enum class DrawerDestination {
    Notes, TodoList, Favorites, Deleted, Locked
}
